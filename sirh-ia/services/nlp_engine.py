from sentence_transformers import SentenceTransformer
from sklearn.metrics.pairwise import cosine_similarity
import numpy as np

# Le modèle se charge une seule fois au démarrage
_model = None

def get_model() -> SentenceTransformer:
    global _model
    if _model is None:
        print("Chargement du modèle NLP all-MiniLM-L6-v2...")
        _model = SentenceTransformer("all-MiniLM-L6-v2")
        print("Modèle chargé.")
    return _model

def embed(texts: list[str]) -> np.ndarray:
    """Génère les embeddings pour une liste de textes."""
    model = get_model()
    return model.encode(texts, convert_to_numpy=True)

def similarite_cosinus(vec1: np.ndarray, vec2: np.ndarray) -> float:
    """Calcule la similarité cosinus entre deux vecteurs, retourne 0-100."""
    if vec1.ndim == 1:
        vec1 = vec1.reshape(1, -1)
    if vec2.ndim == 1:
        vec2 = vec2.reshape(1, -1)
    score = cosine_similarity(vec1, vec2)[0][0]
    return float(round(score * 100, 2))

def trouver_competences_similaires(
    libelle_cv: str,
    competences_connues: list[dict],
    seuil: float = 60.0
) -> list[dict]:
    """
    Trouve les compétences du référentiel qui correspondent
    sémantiquement à un terme extrait du CV.
    """
    if not competences_connues:
        return []

    labels = [c["libelle"] for c in competences_connues]
    vec_cv = embed([libelle_cv])
    vecs_ref = embed(labels)

    resultats = []
    for i, vec_ref in enumerate(vecs_ref):
        score = similarite_cosinus(vec_cv, vec_ref)
        if score >= seuil:
            resultats.append({
                "id": competences_connues[i]["id"],
                "libelle": competences_connues[i]["libelle"],
                "score": score
            })

    return sorted(resultats, key=lambda x: x["score"], reverse=True)

def calculer_score_pondere(
    coverage_score: float,
    nb_competences_candidat: int,
    annees_experience: int | None
) -> float:
    """
    Combine couverture des compétences, richesse du profil et expérience
    pour éviter que deux candidats à 100% de couverture soient à égalité.
    """
    richness_score = min(nb_competences_candidat / 10, 1.0) * 100
    experience_score = min((annees_experience or 0) / 10, 1.0) * 100

    score_final = (
        coverage_score * 0.60 +
        experience_score * 0.25 +
        richness_score * 0.15
    )
    return round(score_final, 2)