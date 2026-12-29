from .nlp_engine import embed, similarite_cosinus, trouver_competences_similaires, calculer_score_pondere
from .cv_extractor import extraire_texte_pdf, tokeniser_cv
import numpy as np

def calculer_score_matching(
    competences_poste: list[dict],
    competences_candidat: list[dict],
    intitule_poste: str = "",
    niveau_poste: str = "",
    annees_experience: int | None = None
) -> dict:
    if not competences_poste:
        return {
            "score": 0.0, "surqualifie": False,
            "commentaireIA": "Aucune compétence requise définie pour ce poste.",
            "competencesMatchees": [], "competencesManquantes": []
        }

    if not competences_candidat:
        return {
            "score": 0.0, "surqualifie": False,
            "commentaireIA": "Aucune compétence détectée pour ce candidat.",
            "competencesMatchees": [],
            "competencesManquantes": [c["libelle"] for c in competences_poste]
        }

    labels_poste = [c["libelle"] for c in competences_poste]
    labels_candidat = [c["libelle"] for c in competences_candidat]

    vecs_poste = embed(labels_poste)
    vecs_candidat = embed(labels_candidat)

    scores_par_competence = []
    matchees = []
    manquantes = []

    for i, label_p in enumerate(labels_poste):
        meilleur_score = 0.0
        meilleur_match = None
        for j, label_c in enumerate(labels_candidat):
            score = similarite_cosinus(vecs_poste[i], vecs_candidat[j])
            if score > meilleur_score:
                meilleur_score = score
                meilleur_match = label_c
        scores_par_competence.append(meilleur_score)
        if meilleur_score >= 65.0:
            matchees.append(f"{label_p} ↔ {meilleur_match} ({meilleur_score:.0f}%)")
        else:
            manquantes.append(label_p)

    coverage_score = float(np.mean(scores_par_competence)) if scores_par_competence else 0.0

    # Score final pondéré : couverture + expérience + richesse du profil
    score_final = calculer_score_pondere(
        coverage_score, len(competences_candidat), annees_experience
    )

    nb_candidat = len(competences_candidat)
    nb_poste = len(competences_poste)
    surqualifie = coverage_score >= 90.0 and nb_candidat > nb_poste * 1.5

    commentaire = generer_commentaire(
        score_final, len(matchees), len(manquantes), surqualifie, intitule_poste
    )
    if annees_experience is not None:
        commentaire += f" ({annees_experience} an(s) d'expérience, {nb_candidat} compétence(s) au total.)"

    return {
        "score": score_final,
        "surqualifie": surqualifie,
        "commentaireIA": commentaire,
        "competencesMatchees": matchees,
        "competencesManquantes": manquantes
    }

def extraire_competences_cv(
    contenu_pdf: bytes,
    competences_connues: list[dict]
) -> dict:
    """
    Extrait les compétences d'un CV PDF en les comparant
    au référentiel de compétences connu.
    """
    texte, nb_pages = extraire_texte_pdf(contenu_pdf)

    if not texte.strip():
        return {
            "competencesDetectees": [],
            "texteExtrait": "",
            "nbPagesLues": nb_pages
        }

    tokens = tokeniser_cv(texte)
    competences_detectees = []
    ids_deja_ajoutes = set()

    for token in tokens:
        if len(token) < 2:
            continue
        similaires = trouver_competences_similaires(token, competences_connues, seuil=72.0)
        for comp in similaires[:1]:  # On garde le meilleur match par token
            if comp["id"] not in ids_deja_ajoutes:
                competences_detectees.append({
                    "id": comp["id"],
                    "libelle": comp["libelle"]
                })
                ids_deja_ajoutes.add(comp["id"])

    return {
        "competencesDetectees": competences_detectees,
        "texteExtrait": texte[:500],  # Extrait pour debug
        "nbPagesLues": nb_pages
    }

def calculer_competences_manquantes(
    competences_poste: list[dict],
    competences_employe: list[dict],
    intitule_poste: str = ""
) -> dict:
    """
    Identifie les compétences manquantes entre un employé et un poste cible.
    """
    if not competences_poste:
        return {
            "manquantes": [],
            "score": 100.0,
            "commentaire": "Aucune compétence requise pour ce poste."
        }

    if not competences_employe:
        return {
            "manquantes": competences_poste,
            "score": 0.0,
            "commentaire": f"L'employé ne possède aucune compétence requise pour le poste {intitule_poste}."
        }

    labels_poste = [c["libelle"] for c in competences_poste]
    labels_employe = [c["libelle"] for c in competences_employe]

    vecs_poste = embed(labels_poste)
    vecs_employe = embed(labels_employe)

    manquantes = []
    scores = []

    for i, label_p in enumerate(labels_poste):
        meilleur_score = 0.0
        for j in range(len(labels_employe)):
            score = similarite_cosinus(vecs_poste[i], vecs_employe[j])
            meilleur_score = max(meilleur_score, score)

        scores.append(meilleur_score)
        if meilleur_score < 65.0:
            manquantes.append(competences_poste[i])

    score_global = float(np.mean(scores)) if scores else 0.0

    if not manquantes:
        commentaire = f"Le profil couvre toutes les compétences requises pour le poste {intitule_poste}."
    else:
        labels_manquants = [m["libelle"] for m in manquantes]
        commentaire = (
            f"Pour le poste {intitule_poste}, il manque : "
            f"{', '.join(labels_manquants)}. "
            f"Score de couverture : {score_global:.0f}%."
        )

    return {
        "manquantes": manquantes,
        "score": round(score_global, 2),
        "commentaire": commentaire
    }

def generer_commentaire(
    score: float,
    nb_matchees: int,
    nb_manquantes: int,
    surqualifie: bool,
    intitule_poste: str
) -> str:
    poste = intitule_poste or "ce poste"

    if surqualifie:
        return (
            f"Profil surqualifié pour {poste} (score {score:.0f}%). "
            f"Le candidat possède plus de compétences que le poste n'en exige. "
            f"Risque d'insatisfaction à moyen terme."
        )
    if score >= 80:
        return f"Excellent profil pour {poste} (score {score:.0f}%). {nb_matchees} compétence(s) correspondent parfaitement."
    if score >= 60:
        return f"Bon profil pour {poste} (score {score:.0f}%). {nb_manquantes} compétence(s) à développer."
    if score >= 40:
        return f"Profil partiellement adapté à {poste} (score {score:.0f}%). Plusieurs compétences manquantes."
    return f"Profil peu adapté à {poste} (score {score:.0f}%). Formation complémentaire recommandée."