from fastapi import FastAPI, File, UploadFile, Form, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from services.chatbot_service import analyser_question
from services.rag_service import indexer_documents_rh, generer_reponse_rag, get_chroma_collection
from models.schemas import (
    ChatbotRequest,
    ChatbotResponse,
    RagQueryRequest,
    RagQueryResponse,
    ScoreMatchingRequest,
    ScoreMatchingResponse,
    ExtractCompetencesRequest,
    ExtractCompetencesResponse,
    CompetencesManquantesRequest,
    CompetencesManquantesResponse,
    MatchingGlobalRequest,
    GpecCompetencesManquantesRequest,
    TalentsCachesRequest,
    MatchingInterneRequest
)

from services.matcher import (
    calculer_score_matching,
    extraire_competences_cv,
    calculer_competences_manquantes
)

from services.matching_global import matching_global

from services.gpec_service import (
    analyser_competences_manquantes,
    detecter_talents_caches,
    matching_interne
)

import json


app = FastAPI(
    title="SIRH IA — Microservice Python",
    description="Matching NLP, extraction CV, GPEC — ArabSoft",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:8082", "http://localhost:4200"],
    allow_methods=["*"],
    allow_headers=["*"]
)


# -- Health check --
@app.get("/health")
def health():
    return {"status": "ok", "service": "sirh-ia", "version": "1.0.0"}


# -- Score de matching Poste / Candidat --
@app.post("/score-matching", response_model=ScoreMatchingResponse)
def score_matching(request: ScoreMatchingRequest):
    try:
        result = calculer_score_matching(
            [c.dict() for c in request.competencesPoste],
            [c.dict() for c in request.competencesCandidat],
            request.intitulePoste or "",
            request.niveauPoste or "",
            request.anneesExperienceCandidat
        )
        return ScoreMatchingResponse(**result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/chatbot/analyser", response_model=ChatbotResponse)
def chatbot_analyser(request: ChatbotRequest):
    try:
        result = analyser_question(request.question)
        return ChatbotResponse(**result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
# ── Extraction compétences depuis CV PDF ─────────────────────
@app.post("/extraire-competences", response_model=ExtractCompetencesResponse)
async def extraire_competences(
    cv: UploadFile = File(...),
    data: str = Form(...)
):
    try:
        request_data = json.loads(data)
        competences_connues = request_data.get("competencesConnues", [])

        contenu = await cv.read()
        if not contenu:
            raise HTTPException(status_code=400, detail="Fichier CV vide")

        result = extraire_competences_cv(contenu, competences_connues)
        return ExtractCompetencesResponse(**result)

    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Erreur extraction : {str(e)}")


# ── Compétences manquantes (GPEC) ─────────────────────────────
@app.post("/competences-manquantes", response_model=CompetencesManquantesResponse)
def competences_manquantes(request: CompetencesManquantesRequest):
    try:
        result = calculer_competences_manquantes(
            [c.dict() for c in request.competencesPoste],
            [c.dict() for c in request.competencesEmploye],
            request.intitulePoste or ""
        )
        return CompetencesManquantesResponse(**result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# ── GPEC : compétences manquantes ─────────────────────────────
@app.post("/gpec/competences-manquantes")
def gpec_competences_manquantes(request: GpecCompetencesManquantesRequest):
    try:
        employes = [e.dict() for e in request.employes]
        return analyser_competences_manquantes(employes)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

# ── GPEC : talents cachés ─────────────────────────────────────
@app.post("/gpec/talents-caches")
def gpec_talents_caches(request: TalentsCachesRequest):
    try:
        employes = [e.dict() for e in request.employes]
        postes = [p.dict() for p in request.postes]
        return detecter_talents_caches(employes, postes)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# ── GPEC : matching interne ───────────────────────────────────
@app.post("/gpec/matching-interne")
def gpec_matching_interne(request: MatchingInterneRequest):
    try:
        employes = [e.dict() for e in request.employes]
        poste = request.poste.dict()
        return matching_interne(employes, poste)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# ── Matching Global ───────────────────────────────────────────
@app.post("/matching-global")
def endpoint_matching_global(request: MatchingGlobalRequest):
    try:
        candidats = [c.dict() for c in request.candidats]
        offres = [o.dict() for o in request.offres]
        return matching_global(candidats, offres)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# ── RAG (Retrieval-Augmented Generation) ───────────────────────
@app.on_event("startup")
def startup_rag_indexing():
    """Vérifie et indexe la base documentaire RH ArabSoft au démarrage."""
    try:
        res = indexer_documents_rh(force_reindex=False)
        print(f"RAG Startup : {res.get('message')}")
    except Exception as e:
        print(f"Avertissement indexation RAG au démarrage : {e}")


@app.post("/rag/interroger", response_model=RagQueryResponse)
def endpoint_rag_interroger(request: RagQueryRequest):
    """
    Interroge directement le pipeline RAG sur la base documentaire RH ArabSoft.
    """
    try:
        result = generer_reponse_rag(request.question, top_k=request.top_k or 3)
        return RagQueryResponse(
            type=result.get("type", "rag"),
            reponse=result.get("reponse", ""),
            sources=result.get("sources", []),
            confidence=float(result.get("confidence", 0.0))
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/rag/reindexer")
def endpoint_rag_reindexer():
    """
    Force la réindexation complète de tous les documents présents dans data/documents.
    """
    try:
        return indexer_documents_rh(force_reindex=True)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/rag/statut")
def endpoint_rag_statut():
    """
    Retourne l'état de la base vectorielle ChromaDB et des documents indexés.
    """
    try:
        collection = get_chroma_collection()
        return {
            "collection": "arabsoft_rh_docs",
            "chunks_count": collection.count(),
            "status": "ready" if collection.count() > 0 else "empty"
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
