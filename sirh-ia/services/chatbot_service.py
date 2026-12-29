from .nlp_engine import embed, similarite_cosinus
from .rag_service import generer_reponse_rag
import numpy as np
import unicodedata

# ── Intentions personnelles (le backend Spring Boot complète avec les données DB de l'employé) ────
INTENTIONS = {
    "mon_poste": [
        "quel est mon poste actuel",
        "quel poste j'occupe",
        "dans quel poste je travaille",
        "mon poste",
        "quel est mon intitulé de poste"
    ],
    "mes_competences": [
        "quelles sont mes compétences",
        "liste de mes compétences",
        "mes compétences enregistrées",
        "quelles compétences j'ai"
    ],
    "competences_manquantes": [
        "quelles compétences me manquent",
        "que dois-je apprendre pour mon poste",
        "quelles formations me sont recommandées",
        "mes lacunes de compétences",
        "qu'est-ce que je dois améliorer"
    ],
    "mon_manager": [
        "qui est mon manager",
        "qui est mon responsable",
        "qui dirige mon équipe",
        "quel est le nom de mon manager"
    ],
    "mon_equipe": [
        "quelle est mon équipe",
        "dans quelle équipe je suis",
        "mon département",
        "à quelle équipe j'appartiens"
    ],
    "mon_grade": [
        "quel est mon grade",
        "quel est mon échelon",
        "mon grade actuel",
        "quel est mon salaire"
    ],
    "mon_age": [
        "quel est mon âge",
        "combien mon âge",
        "j'ai quel âge",
        "quel âge ai-je",
        "mon âge actuel",
        "quelle est mon âge"
    ],
    "mes_informations": [
        "donner tous mes informations personnelles",
        "donner toutes mes informations personnelles",
        "mes informations personnelles",
        "toutes mes informations",
        "donne moi mes informations",
        "donner mon profil complet",
        "afficher mon profil",
        "quels sont mes renseignements personnels"
    ]
}

_MOTS_SALUTATION = {
    "bonjour", "bonsoir", "salut", "hi", "hello", "hey", "coucou",
    "salam", "cc", "bjr", "slt"
}

_MOTS_POLITESSE = {
    "ca", "va", "comment", "tu", "vous", "allez", "bien", "tres",
    "merci", "beaucoup", "ok", "oui", "et", "toi"
}


def _normaliser(texte: str) -> str:
    nfkd = unicodedata.normalize("NFKD", texte.lower())
    sans_accents = "".join(c for c in nfkd if not unicodedata.combining(c))
    return " ".join("".join(c if c.isalnum() else " " for c in sans_accents).split())


def _reponse_politesse(question: str):
    q_norm = _normaliser(question)
    if not q_norm or len(q_norm) > 60:
        return None

    tokens = q_norm.split()
    reste = [t for t in tokens if t not in _MOTS_SALUTATION and t not in _MOTS_POLITESSE]

    if not reste and any(t in _MOTS_SALUTATION for t in tokens):
        return {
            "type": "salutation",
            "reponse": (
                "Bonjour ! Je suis votre assistant RH d'ArabSoft. "
                "Je peux répondre à vos questions sur votre poste, vos compétences, votre âge, "
                "vos informations personnelles, ou les procédures RH (congés, télétravail, formations...). "
                "Comment puis-je vous aider ?"
            ),
            "confidence": 100.0
        }

    if not reste and "merci" in tokens:
        return {
            "type": "salutation",
            "reponse": "Avec plaisir ! N'hésitez pas si vous avez d'autres questions.",
            "confidence": 100.0
        }

    tokens_sans_salutation = list(tokens)
    while tokens_sans_salutation and tokens_sans_salutation[0] in _MOTS_SALUTATION:
        tokens_sans_salutation.pop(0)
    q_compact = " ".join(tokens_sans_salutation)
    phrases_aide = {
        "qui es tu", "tu es qui", "c est quoi ton role", "quel est ton role",
        "que peux tu faire", "tu peux faire quoi", "qu est ce que tu peux faire",
        "quelles sont tes fonctions", "quelle est ta fonction", "aide moi", "aide", "help"
    }
    if q_compact in phrases_aide:
        return {
            "type": "salutation",
            "reponse": (
                "Je suis l'assistant RH intelligent d'ArabSoft. Voici ce que je peux faire :\n"
                "- Répondre sur votre profil : poste, âge, grade, équipe, manager, compétences\n"
                "- Donner toutes vos informations personnelles enregistrées\n"
                "- Vous renseigner sur les politiques RH : congés, télétravail, avantages sociaux, formations\n\n"
                "Essayez par exemple : « Combien j'ai d'âge ? » ou « Donner tous mes informations personnelles »."
            ),
            "confidence": 100.0
        }

    return None


def _detecter_intention_lexicale(question: str):
    q_norm = _normaliser(question)
    tokens = q_norm.split()

    if "age" in tokens and any(
        expr in q_norm
        for expr in ("mon age", "quel age", "combien", "age ai", "moi", "j ai", "j'ai")
    ):
        return "mon_age"

    if any(
        expr in q_norm
        for expr in (
            "mes informations", "mes infos", "informations personn", "infos personn",
            "mon profil", "mon dossier", "donnees personn", "renseignements personn"
        )
    ):
        return "mes_informations"

    return None

_intentions_vecs_cache = None


def _get_intentions_vecs():
    global _intentions_vecs_cache
    if _intentions_vecs_cache is None:
        _intentions_vecs_cache = {}
        for intent, exemples in INTENTIONS.items():
            _intentions_vecs_cache[intent] = embed(exemples)
    return _intentions_vecs_cache


def analyser_question(question: str, seuil_intent: float = 85.0, seuil_rag: float = 40.0) -> dict:
    """
    Pipeline Hybride RAG + Intent Routing :
    1. Si la question vise les données privées de l'employé connecté
       (poste, manager, grade, équipe, compétences), on renvoie l'intention
       pour que Spring Boot injecte les données réelles de la base SQL.
    2. Pour toute question sur les politiques RH, procédures, règlements,
       congés, télétravail, formations, démissions, etc., le moteur RAG
       recherche dans les documents ArabSoft indexés dans ChromaDB et
       génère une réponse argumentée avec citations de sources.
    3. Si aucun document ne correspond, un fallback courtois oriente vers les RH.
    """
    reponse_politesse = _reponse_politesse(question)
    if reponse_politesse is not None:
        return reponse_politesse

    intention_lexicale = _detecter_intention_lexicale(question)
    if intention_lexicale is not None:
        return {
            "type": intention_lexicale,
            "reponse": None,
            "confidence": 95.0
        }

    vec_question = embed([question])[0]

    # 1. Vérifier si c'est une intention personnelle sur le profil de l'employé
    intentions_vecs = _get_intentions_vecs()
    meilleur_intent = None
    meilleur_score_intent = 0.0

    for intent, vecs in intentions_vecs.items():
        for v in vecs:
            score = similarite_cosinus(vec_question, v)
            if score > meilleur_score_intent:
                meilleur_score_intent = score
                meilleur_intent = intent

    if meilleur_score_intent >= seuil_intent:
        return {
            "type": meilleur_intent,
            "reponse": None,
            "confidence": round(meilleur_score_intent, 2)
        }

    # 2. Pipeline RAG (Retrieval-Augmented Generation) sur la base documentaire ArabSoft
    resultat_rag = generer_reponse_rag(question)
    
    if resultat_rag.get("type") == "rag" and resultat_rag.get("confidence", 0) >= seuil_rag:
        return {
            "type": "rag",
            "reponse": resultat_rag["reponse"],
            "sources": resultat_rag.get("sources", []),
            "confidence": round(resultat_rag["confidence"], 2)
        }

    # 3. Fallback si l'information n'est pas présente dans les documents
    return {
        "type": "inconnu",
        "reponse": (
            "Je n'ai pas trouvé de procédure ou de document interne correspondant précisément à votre demande. "
            "Vous pouvez reformuler votre question ou contacter directement le service RH d'ArabSoft."
        ),
        "confidence": round(resultat_rag.get("confidence", 0), 2)
    }
