from .nlp_engine import embed, similarite_cosinus
import numpy as np

def analyser_competences_manquantes(
    employes: list[dict],
    seuil_manquant: float = 60.0
) -> list[dict]:
    """
    Pour chaque employé, calcule les compétences manquantes
    par rapport aux exigences de son poste actuel.
    """
    resultats = []

    for emp in employes:
        competences_employe = emp.get("competences", [])
        competences_poste   = emp.get("competencesPoste", [])

        if not competences_poste:
            resultats.append({
                "employeId": emp["employeId"],
                "employeNom": emp["employeNom"],
                "posteIntitule": emp.get("posteIntitule", ""),
                "scoreCompatibilite": 100.0,
                "competencesManquantes": [],
                "competencesPresentes": [c["libelle"] for c in competences_employe],
                "commentaire": "Aucune compétence requise définie pour ce poste."
            })
            continue

        if not competences_employe:
            resultats.append({
                "employeId": emp["employeId"],
                "employeNom": emp["employeNom"],
                "posteIntitule": emp.get("posteIntitule", ""),
                "scoreCompatibilite": 0.0,
                "competencesManquantes": [c["libelle"] for c in competences_poste],
                "competencesPresentes": [],
                "commentaire": f"L'employé ne possède aucune compétence requise pour le poste {emp.get('posteIntitule', '')}."
            })
            continue

        labels_poste   = [c["libelle"] for c in competences_poste]
        labels_employe = [c["libelle"] for c in competences_employe]

        vecs_poste   = embed(labels_poste)
        vecs_employe = embed(labels_employe)

        manquantes = []
        presentes  = []
        scores     = []

        for i, label_p in enumerate(labels_poste):
            meilleur = 0.0
            for j in range(len(labels_employe)):
                s = similarite_cosinus(vecs_poste[i], vecs_employe[j])
                meilleur = max(meilleur, s)
            scores.append(meilleur)
            if meilleur >= seuil_manquant:
                presentes.append(label_p)
            else:
                manquantes.append(label_p)

        score_global = float(np.mean(scores)) if scores else 0.0

        if not manquantes:
            commentaire = f"Profil complet pour le poste {emp.get('posteIntitule', '')} (score {score_global:.0f}%)."
        elif score_global >= 70:
            commentaire = f"Bon profil pour {emp.get('posteIntitule', '')} ({score_global:.0f}%). Quelques compétences à renforcer : {', '.join(manquantes)}."
        else:
            commentaire = f"Écart significatif pour {emp.get('posteIntitule', '')} ({score_global:.0f}%). Formation recommandée en : {', '.join(manquantes)}."

        resultats.append({
            "employeId": emp["employeId"],
            "employeNom": emp["employeNom"],
            "posteIntitule": emp.get("posteIntitule", ""),
            "scoreCompatibilite": round(score_global, 2),
            "competencesManquantes": manquantes,
            "competencesPresentes": presentes,
            "commentaire": commentaire
        })

    # Trier par score croissant (ceux qui ont le plus de lacunes en premier)
    return sorted(resultats, key=lambda x: x["scoreCompatibilite"])


def detecter_talents_caches(employes, postes, seuil_talent=70.0):
    talents = []

    for emp in employes:
        competences_employe = emp.get("competences", [])
        poste_actuel_id = emp.get("posteActuelId")
        competences_poste_actuel = next(
            (p["competences"] for p in postes if p["posteId"] == poste_actuel_id), []
        )
        labels_poste_actuel = {c["libelle"] for c in competences_poste_actuel}

        # Compétences de l'employé NON utilisées par son poste actuel
        competences_non_exploitees = [
            c for c in competences_employe
            if c["libelle"] not in labels_poste_actuel
        ]

        if not competences_non_exploitees:
            continue  # Toutes ses compétences sont déjà exploitées

        # Chercher si un AUTRE poste correspond bien à CES compétences non exploitées
        labels_non_exploitees = [c["libelle"] for c in competences_non_exploitees]
        vecs_non_exploitees = embed(labels_non_exploitees)

        meilleur_score = 0.0
        meilleur_poste = None

        for poste in postes:
            if poste["posteId"] == poste_actuel_id or not poste.get("competences"):
                continue

            labels_poste = [c["libelle"] for c in poste["competences"]]
            vecs_poste = embed(labels_poste)

            scores = []
            for i in range(len(labels_poste)):
                meilleur = 0.0
                for j in range(len(vecs_non_exploitees)):
                    s = similarite_cosinus(vecs_poste[i], vecs_non_exploitees[j])
                    meilleur = max(meilleur, s)
                scores.append(meilleur)

            score = float(np.mean(scores)) if scores else 0.0
            if score > meilleur_score:
                meilleur_score = score
                meilleur_poste = poste

        if meilleur_poste and meilleur_score >= seuil_talent:
            talents.append({
                "employeId": emp["employeId"],
                "employeNom": emp["employeNom"],
                "posteActuel": emp.get("posteIntitule", ""),
                "scorePoteActuel": 100.0,  # déjà exploité sur son poste
                "posteSuggere": meilleur_poste["posteIntitule"],
                "posteSuggereId": meilleur_poste["posteId"],
                "scoreMeilleurPoste": round(meilleur_score, 2),
                "ecart": round(meilleur_score, 2),
                "competencesEmploye": labels_non_exploitees,
                "commentaire": (
                    f"{emp['employeNom']} possède des compétences non exploitées "
                    f"dans son poste actuel ({', '.join(labels_non_exploitees)}) "
                    f"qui correspondent fortement au poste '{meilleur_poste['posteIntitule']}' "
                    f"(score {meilleur_score:.0f}%)."
                )
            })

    return sorted(talents, key=lambda x: x["scoreMeilleurPoste"], reverse=True)

def matching_interne(
    employes: list[dict],
    poste: dict
) -> list[dict]:
    """
    Classe tous les employés par compatibilité avec un poste cible.
    Utilisé pour suggérer une promotion/mutation interne.
    """
    if not poste.get("competences"):
        return []

    labels_poste = [c["libelle"] for c in poste["competences"]]
    vecs_poste   = embed(labels_poste)
    resultats    = []

    for emp in employes:
        competences_employe = emp.get("competences", [])
        if not competences_employe:
            resultats.append({
                "employeId": emp["employeId"],
                "employeNom": emp["employeNom"],
                "posteActuel": emp.get("posteIntitule", ""),
                "score": 0.0,
                "competencesMatchees": [],
                "competencesManquantes": labels_poste
            })
            continue

        labels_employe = [c["libelle"] for c in competences_employe]
        vecs_employe   = embed(labels_employe)

        matchees   = []
        manquantes = []
        scores     = []

        for i, label_p in enumerate(labels_poste):
            meilleur = 0.0
            meilleur_match = None
            for j, label_e in enumerate(labels_employe):
                s = similarite_cosinus(vecs_poste[i], vecs_employe[j])
                if s > meilleur:
                    meilleur = s
                    meilleur_match = label_e
            scores.append(meilleur)
            if meilleur >= 65:
                matchees.append(f"{label_p} ↔ {meilleur_match}")
            else:
                manquantes.append(label_p)

        score_global = float(np.mean(scores)) if scores else 0.0

        resultats.append({
            "employeId": emp["employeId"],
            "employeNom": emp["employeNom"],
            "posteActuel": emp.get("posteIntitule", ""),
            "score": round(score_global, 2),
            "competencesMatchees": matchees,
            "competencesManquantes": manquantes
        })

    return sorted(resultats, key=lambda x: x["score"], reverse=True)