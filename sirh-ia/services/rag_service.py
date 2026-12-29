import os
import glob
import re
import unicodedata
from typing import List, Dict, Any, Optional
import chromadb
from chromadb.config import Settings
import numpy as np

from .nlp_engine import embed, similarite_cosinus

# Dossiers de travail
BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOCS_DIR = os.path.join(BASE_DIR, "data", "documents")
CHROMA_DIR = os.path.join(BASE_DIR, "data", "chroma_db")

# Initialisation du client persistant ChromaDB
_chroma_client = None
_collection = None


def get_chroma_collection():
    """Initialise ou récupère la collection ChromaDB pour les documents RH."""
    global _chroma_client, _collection
    if _collection is None:
        os.makedirs(CHROMA_DIR, exist_ok=True)
        _chroma_client = chromadb.PersistentClient(path=CHROMA_DIR)
        _collection = _chroma_client.get_or_create_collection(
            name="arabsoft_rh_docs",
            metadata={"description": "Documents internes RH ArabSoft pour le RAG"}
        )
    return _collection


def decouper_texte(texte: str, source_name: str, max_words: int = 180, overlap: int = 40) -> List[Dict[str, Any]]:
    """
    Découpe un texte en chunks sémantiques basés sur les sections Markdown (##)
    ou sur une fenêtre glissante si la section est volumineuse.
    """
    chunks = []
    
    # Séparation par sections de titre si présentes (lookahead pour conserver le titre dans sa section)
    sections = re.split(r'\n(?=##\s+)', texte)
    
    chunk_index = 0
    for sec in sections:
        sec = sec.strip()
        if not sec:
            continue
        
        # Extraction du titre de section
        match_titre = re.match(r'^##\s+(.+)', sec)
        titre_section = match_titre.group(1).strip() if match_titre else "Général"
        
        mots = sec.split()
        if len(mots) <= max_words:
            chunk_id = f"{source_name}_{chunk_index}"
            chunks.append({
                "id": chunk_id,
                "text": sec,
                "metadata": {
                    "source": source_name,
                    "section": titre_section,
                    "chunk_index": chunk_index
                }
            })
            chunk_index += 1
        else:
            # Découpage avec overlap
            start = 0
            while start < len(mots):
                end = min(start + max_words, len(mots))
                sous_texte = " ".join(mots[start:end])
                chunk_id = f"{source_name}_{chunk_index}"
                chunks.append({
                    "id": chunk_id,
                    "text": f"[{titre_section}] {sous_texte}",
                    "metadata": {
                        "source": source_name,
                        "section": titre_section,
                        "chunk_index": chunk_index
                    }
                })
                chunk_index += 1
                if end == len(mots):
                    break
                start += (max_words - overlap)
                
    return chunks


def indexer_documents_rh(force_reindex: bool = False) -> Dict[str, Any]:
    """
    Parcourt le dossier data/documents, découpe les fichiers texte/markdown/pdf,
    calcule leurs embeddings avec SBERT et les indexe dans ChromaDB.
    """
    collection = get_chroma_collection()
    
    count_actuel = collection.count()
    if count_actuel > 0 and not force_reindex:
        return {
            "status": "already_indexed",
            "message": f"Base vectorielle déjà indexée ({count_actuel} chunks disponibles).",
            "chunks_count": count_actuel
        }
    
    if force_reindex and count_actuel > 0:
        # Réinitialisation
        client = chromadb.PersistentClient(path=CHROMA_DIR)
        client.delete_collection("arabsoft_rh_docs")
        global _collection
        _collection = client.get_or_create_collection(name="arabsoft_rh_docs")
        collection = _collection

    os.makedirs(DOCS_DIR, exist_ok=True)
    fichiers = glob.glob(os.path.join(DOCS_DIR, "*.*"))
    
    all_chunks = []
    
    for fichier_path in fichiers:
        nom_fichier = os.path.basename(fichier_path)
        ext = os.path.splitext(nom_fichier)[1].lower()
        
        texte = ""
        if ext in [".txt", ".md"]:
            with open(fichier_path, "r", encoding="utf-8", errors="ignore") as f:
                texte = f.read()
        elif ext == ".pdf":
            try:
                import pdfplumber
                with pdfplumber.open(fichier_path) as pdf:
                    pages_text = [p.extract_text() or "" for p in pdf.pages]
                    texte = "\n".join(pages_text)
            except Exception as e:
                print(f"Erreur lecture PDF {nom_fichier} : {e}")
                continue
                
        if texte.strip():
            chunks = decouper_texte(texte, nom_fichier)
            all_chunks.extend(chunks)
            
    if not all_chunks:
        return {
            "status": "warning",
            "message": "Aucun document trouvé à indexer dans data/documents.",
            "chunks_count": 0
        }
        
    # Calcul des embeddings via SBERT
    textes_a_encoder = [c["text"] for c in all_chunks]
    embeddings = embed(textes_a_encoder)
    
    # Ajout par lots dans ChromaDB
    collection.add(
        ids=[c["id"] for c in all_chunks],
        embeddings=embeddings.tolist(),
        documents=textes_a_encoder,
        metadatas=[c["metadata"] for c in all_chunks]
    )
    
    return {
        "status": "success",
        "message": f"Indexation RAG réussie : {len(all_chunks)} chunks indexés depuis {len(fichiers)} documents.",
        "chunks_count": len(all_chunks),
        "documents": [os.path.basename(f) for f in fichiers]
    }


_STOPWORDS_RAG = {
    "quelles", "quelle", "quels", "quel", "combien", "comment", "dans", "pour", "avec",
    "avoir", "sont", "est", "une", "des", "les", "aux", "sur", "que", "qui", "avez",
    "vous", "nous", "mes", "mon", "ma", "ses", "leur", "leurs", "plus", "moins", "peut"
}


def _normaliser_mots(texte: str) -> str:
    nfkd = unicodedata.normalize("NFKD", texte.lower())
    sans_accents = "".join(c for c in nfkd if not unicodedata.combining(c))
    return " ".join("".join(c if c.isalnum() else " " for c in sans_accents).split())


def _mots_significatifs(question: str) -> List[str]:
    resultats = []
    for mot in _normaliser_mots(question).split():
        if len(mot) < 4 or mot in _STOPWORDS_RAG:
            continue
        if mot.endswith("s") and len(mot) > 4:
            mot = mot[:-1]
        if mot not in resultats:
            resultats.append(mot)
    return resultats


def _bonus_lexical(question: str, texte_chunk: str) -> float:
    mots = _mots_significatifs(question)
    if not mots:
        return 0.0
    texte_norm = _normaliser_mots(texte_chunk)
    nb_matches = sum(1 for m in mots if m in texte_norm)
    return round(10.0 * (nb_matches / len(mots)), 2)


def rechercher_contexte(question: str, top_k: int = 3, seuil_similarite: float = 0.35) -> List[Dict[str, Any]]:
    """
    Recherche hybride : pré-sélection vectorielle dans ChromaDB puis classement
    par similarité cosinus + bonus de présence des mots-clés de la question.
    """
    collection = get_chroma_collection()
    if collection.count() == 0:
        indexer_documents_rh()

    count = collection.count()
    vec_query = embed([question])[0]
    n_candidats = min(max(top_k * 4, 12), count)

    results = collection.query(
        query_embeddings=[vec_query.tolist()],
        n_results=n_candidats,
        include=["documents", "metadatas", "distances"]
    )

    chunks_trouves = []
    if results and "documents" in results and results["documents"]:
        docs = results["documents"][0]
        metas = results["metadatas"][0]

        for doc, meta in zip(docs, metas):
            if len(doc.split()) < 25 and meta.get("section", "Général") == "Général":
                continue
            score_cos = similarite_cosinus(vec_query, embed([doc])[0])
            if score_cos >= (seuil_similarite * 100):
                score_combine = min(100.0, round(score_cos + _bonus_lexical(question, doc), 2))
                chunks_trouves.append({
                    "texte": doc,
                    "source": meta.get("source", "Document interne"),
                    "section": meta.get("section", "Section"),
                    "chunk_index": meta.get("chunk_index", 0),
                    "score": score_combine
                })

    chunks_trouves.sort(key=lambda x: x["score"], reverse=True)
    if chunks_trouves:
        top_score = chunks_trouves[0]["score"]
        top_source = chunks_trouves[0]["source"]
        chunks_trouves = [
            c for c in chunks_trouves
            if c["score"] >= 0.85 * top_score
            or (c["source"] == top_source and c["score"] >= 0.75 * top_score)
        ]
    return chunks_trouves[:top_k]


def _formater_section_lisible(contenu: str) -> str:
    lignes = contenu.strip().splitlines()
    if not lignes:
        return ""
    premiere = lignes[0].strip()
    if premiere.startswith("#"):
        titre = premiere.lstrip("#").strip()
        corps = " ".join(lignes[1:]).strip()
    else:
        titre = ""
        corps = " ".join(lignes).strip()

    corps = re.sub(r'^##\s+', '', corps)
    corps = re.sub(r'\s+\*\s+', '\n  - ', corps)
    corps = re.sub(r'\s+-\s+', '\n- ', corps)
    corps = re.sub(r'[ \t]+', ' ', corps).strip()

    return f"{titre}\n{corps}" if titre else corps


def generer_reponse_rag(question: str, top_k: int = 3) -> Dict[str, Any]:
    """
    Pipeline complet RAG (Retrieval-Augmented Generation) :
    1. Retrieval : recherche des chunks pertinents dans la base documentaire.
    2. Augmentation & Génération : synthèse d'une réponse claire, précise et sourcée.
    """
    chunks = rechercher_contexte(question, top_k=top_k)
    
    if not chunks:
        return {
            "type": "rag_fallback",
            "reponse": (
                "Je n'ai pas trouvé d'information spécifique dans la documentation RH interne d'ArabSoft "
                "concernant cette question. Vous pouvez vous adresser directement au service RH "
                "ou à votre manager pour obtenir une réponse précise."
            ),
            "sources": [],
            "confidence": 0.0
        }
        
    # Vérification présence éventuelle d'une clé LLM externe ou Ollama
    reponse_llm = _essayer_generation_llm(question, chunks)
    if reponse_llm:
        return {
            "type": "rag",
            "reponse": reponse_llm,
            "sources": list({f"{c['source']} ({c['section']})" for c in chunks}),
            "confidence": chunks[0]["score"]
        }
        
    # Générateur de synthèse contextuelle robuste (Local Synth Engine)
    # Extrait fidèlement les éléments de réponse des passages trouvés
    lignes_reponse = []
    
    # Formulation introductive bienveillante
    meilleur_chunk = chunks[0]
    lignes_reponse.append(f"D'après les procédures internes d'ArabSoft ({meilleur_chunk['source']}, {meilleur_chunk['section']}) :")
    
    chunks_lisibles = sorted(chunks, key=lambda c: (c["source"], c.get("chunk_index", 0)))
    for c in chunks_lisibles:
        contenu = _formater_section_lisible(c["texte"])
        contenu = re.sub(r'^\[[^\]]+\]\s*', '', contenu).strip()
        if contenu:
            lignes_reponse.append(f"\n{contenu}")
            
    sources_uniques = list({f"{c['source']} — {c['section']}" for c in chunks})
    sources_str = "\n\n**Sources documentaires officielles :**\n" + "\n".join([f"- {s}" for s in sources_uniques])
    
    reponse_finale = "\n".join(lignes_reponse) + sources_str
    
    return {
        "type": "rag",
        "reponse": reponse_finale,
        "sources": sources_uniques,
        "confidence": chunks[0]["score"]
    }


def _essayer_generation_llm(question: str, chunks: List[Dict[str, Any]]) -> Optional[str]:
    """
    Tente d'appeler un LLM génératif si disponible :
    - Ollama en local (http://localhost:11434)
    - Ou Gemini / Groq / OpenAI si configuré via variable d'environnement
    """
    contexte_texte = "\n\n---\n\n".join([f"[{c['source']} - {c['section']}]:\n{c['texte']}" for c in chunks])
    
    system_prompt = (
        "Tu es l'assistant RH intelligent de l'entreprise ArabSoft. "
        "Réponds à la question du collaborateur en t'appuyant EXCLUSIVEMENT sur les extraits "
        "documentaires officiels fournis ci-dessous. "
        "Sois concis, professionnel, structuré (avec des tirets si besoin) et cite les sources en fin de réponse. "
        "Si l'extrait ne contient pas la réponse, indique poliment de contacter le service RH."
    )
    
    prompt_complet = f"{system_prompt}\n\nDOCUMENTS INTERNES ARABSOFT :\n{contexte_texte}\n\nQUESTION DU COLLABORATEUR : {question}\n\nRÉPONSE :"
    
    # 1. Test Ollama en local
    try:
        import httpx
        resp = httpx.post(
            "http://localhost:11434/api/generate",
            json={"model": "mistral", "prompt": prompt_complet, "stream": False},
            timeout=10.0
        )
        if resp.status_code == 200:
            return resp.json().get("response", "").strip()
    except Exception:
        pass
        
    # 2. Test Gemini API si variable configurée
    gemini_key = os.getenv("GEMINI_API_KEY")
    if gemini_key:
        try:
            import httpx
            url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContentekey={gemini_key}"
            payload = {
                "contents": [{"parts": [{"text": prompt_complet}]}]
            }
            resp = httpx.post(url, json=payload, timeout=12.0)
            if resp.status_code == 200:
                data = resp.json()
                return data["candidates"][0]["content"]["parts"][0]["text"].strip()
        except Exception:
            pass
            
    return None
