import numpy as np
from .nlp_engine import embed, similarite_cosinus, calculer_score_pondere


def matching_global(candidats: list[dict], offres: list[dict]) -> dict:
    """Calcule le matching bidirectionnel :

    - Pour chaque candidat → détail de toutes les offres + meilleure
    suggestion
    - Pour chaque offre → classement des candidats
    """

    resultats_candidats = []
    resultats_offres = []

    # ==============================
    # Pré-calcul embeddings candidats
    # ==============================
    vecs_candidats = {}

    for candidat in candidats:
        labels = [c["libelle"] for c in candidat.get("competences", [])]
        if labels:
            vecs_candidats[candidat["candidatId"]] = embed(labels)
        else:
            vecs_candidats[candidat["candidatId"]] = None

    # ==============================
    # Matching par offre
    # ==============================
    for offre in offres:
        labels_poste = [
            c["libelle"] for c in offre.get("competencesPoste", [])
        ]

        if not labels_poste:
            continue

        vecs_poste = embed(labels_poste)
        scores_offre = []

        for candidat in candidats:
            vecs_c = vecs_candidats.get(candidat["candidatId"])

            if vecs_c is None:
                score = 0.0
            else:
                scores_par_comp = []

                # Pour chaque compétence du poste, chercher la plus proche chez le candidat
                for i in range(len(labels_poste)):
                    meilleur = 0.0
                    for j in range(len(vecs_c)):
                        s = similarite_cosinus(vecs_poste[i], vecs_c[j])
                        meilleur = max(meilleur, s)

                    scores_par_comp.append(meilleur)

                score_coverage = (
                    float(np.mean(scores_par_comp)) if scores_par_comp else 0.0
                )

                score = calculer_score_pondere(
                    score_coverage,
                    len(candidat.get("competences", [])),
                    candidat.get("anneesExperience"),
                )

            scores_offre.append({
                "candidatId": candidat["candidatId"],
                "candidatNom": candidat["candidatNom"],
                "candidatEmail": candidat["candidatEmail"],
                "offreId": offre["offreId"],
                "offreTitre": offre["offreTitre"],
                "score": round(score, 2),
                "dejaCandidature": candidat["candidatId"]
                in offre.get("candidatsExistants", []),
            })

        # Trier les candidats pour cette offre
        scores_offre_tries = sorted(
            scores_offre, key=lambda x: x["score"], reverse=True
        )

        # Ajouter le rang
        for rang, item in enumerate(scores_offre_tries):
            item["rang"] = rang + 1

        resultats_offres.append({
            "offreId": offre["offreId"],
            "offreTitre": offre["offreTitre"],
            "posteIntitule": offre.get("posteIntitule", ""),
            "classement": scores_offre_tries,
        })

    # ==============================
    # Pour chaque candidat → détail de toutes les offres + meilleure suggestion
    # ==============================
    for candidat in candidats:
        toutes_offres_candidat = []
        meilleur_score = -1.0
        meilleure_offre = None

        for offre_result in resultats_offres:
            for item in offre_result["classement"]:
                if item["candidatId"] == candidat["candidatId"]:
                    toutes_offres_candidat.append({
                        "offreId": offre_result["offreId"],
                        "offreTitre": offre_result["offreTitre"],
                        "score": item["score"],
                        "dejaCandidature": item["dejaCandidature"],
                    })
                    if (
                        not item["dejaCandidature"]
                        and item["score"] > meilleur_score
                    ):
                        meilleur_score = item["score"]
                        meilleure_offre = {
                            "offreId": offre_result["offreId"],
                            "offreTitre": offre_result["offreTitre"],
                        }

        toutes_offres_candidat_triees = sorted(
            toutes_offres_candidat, key=lambda x: x["score"], reverse=True
        )

        resultats_candidats.append({
            "candidatId": candidat["candidatId"],
            "candidatNom": candidat["candidatNom"],
            "candidatEmail": candidat["candidatEmail"],
            "meilleureOffreId": meilleure_offre["offreId"]
            if meilleure_offre
            else None,
            "meilleureOffreTitre": meilleure_offre["offreTitre"]
            if meilleure_offre
            else None,
            "score": round(meilleur_score, 2) if meilleur_score >= 0 else 0.0,
            "competences": [
                c["libelle"] for c in candidat.get("competences", [])
            ],
            "toutesOffres": toutes_offres_candidat_triees,
            "message": None
            if meilleure_offre
            else "Ce candidat a déjà postulé à toutes les offres disponibles pour son profil.",
        })

    return {
        "parCandidat": sorted(
            resultats_candidats, key=lambda x: x["score"], reverse=True
        ),
        "parOffre": resultats_offres,
    }