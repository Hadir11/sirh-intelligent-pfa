import pdfplumber
import re
from io import BytesIO

# Mots-clés techniques qu'on cherche dans le CV
# Complétés dynamiquement par le référentiel de compétences
SECTIONS_CV = [
    "compétences", "skills", "technologies", "outils", "expérience",
    "formation", "languages", "frameworks", "certifications"
]

def extraire_texte_pdf(contenu_pdf: bytes) -> tuple[str, int]:
    """
    Extrait le texte brut d'un PDF.
    Retourne (texte, nombre_pages).
    """
    texte_complet = []
    nb_pages = 0

    with pdfplumber.open(BytesIO(contenu_pdf)) as pdf:
        nb_pages = len(pdf.pages)
        for page in pdf.pages:
            texte = page.extract_text()
            if texte:
                texte_complet.append(texte)

    return "\n".join(texte_complet), nb_pages

def tokeniser_cv(texte: str) -> list[str]:
    """
    Extrait les tokens candidats du texte du CV
    (mots, expressions techniques, acronymes).
    """
    # Nettoyer le texte
    texte = texte.lower()
    texte = re.sub(r"[^\w\s\+\#\.\-]", " ", texte)

    # Extraire mots simples et expressions de 2-3 mots
    mots = texte.split()
    tokens = set()

    # Mots simples (longueur > 2)
    for mot in mots:
        mot = mot.strip(".-")
        if len(mot) > 2:
            tokens.add(mot)

    # Bigrammes et trigrammes (expressions composées)
    for i in range(len(mots) - 1):
        bigramme = f"{mots[i]} {mots[i+1]}"
        tokens.add(bigramme)

    for i in range(len(mots) - 2):
        trigramme = f"{mots[i]} {mots[i+1]} {mots[i+2]}"
        tokens.add(trigramme)

    return list(tokens)

def filtrer_tokens_pertinents(tokens: list[str], texte_original: str) -> list[str]:
    """
    Filtre les tokens pour ne garder que les candidats pertinents :
    - Acronymes (ex: SQL, API, JWT)
    - Mots près des sections CV
    - Termes techniques connus
    """
    pertinents = []
    texte_lower = texte_original.lower()

    for token in tokens:
        # Garder les acronymes
        if token.upper() == token and len(token) >= 2:
            pertinents.append(token)
            continue

        # Garder les tokens près des sections CV
        for section in SECTIONS_CV:
            idx = texte_lower.find(section)
            if idx != -1:
                zone = texte_lower[idx:idx+500]
                if token.lower() in zone:
                    pertinents.append(token)
                    break

        # Garder les tokens de longueur raisonnable
        if 3 <= len(token) <= 30:
            pertinents.append(token)

    return list(set(pertinents))