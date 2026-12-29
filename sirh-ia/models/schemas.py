from pydantic import BaseModel
from typing import List, Optional

class CompetenceItem(BaseModel):
    id: Optional[int] = None
    libelle: str

class ScoreMatchingRequest(BaseModel):
    competencesPoste: List[CompetenceItem]
    competencesCandidat: List[CompetenceItem]
    intitulePoste: Optional[str] = None
    niveauPoste: Optional[str] = None
    anneesExperienceCandidat: Optional[int] = None

class ScoreMatchingResponse(BaseModel):
    score: float
    surqualifie: bool = False
    commentaireIA: str = ""

class ExtractCompetencesRequest(BaseModel):
    competencesConnues: List[CompetenceItem]

class ExtractCompetencesResponse(BaseModel):
    competencesDetectees: List[CompetenceItem]
    texteExtrait: str
    nbPagesLues: int

class CompetencesManquantesRequest(BaseModel):
    competencesPoste: List[CompetenceItem]
    competencesEmploye: List[CompetenceItem]
    intitulePoste: Optional[str] = None

class CompetencesManquantesResponse(BaseModel):
    manquantes: List[CompetenceItem]
    score: float
    commentaire: str

class AnalyseEmployeItem(BaseModel):
    employeId: int
    employeNom: str
    posteIntitule: Optional[str] = None
    posteActuelId: Optional[int] = None
    competences: List[CompetenceItem] = []
    competencesPoste: List[CompetenceItem] = []

class PosteItem(BaseModel):
    posteId: int
    posteIntitule: str
    competences: List[CompetenceItem] = []

class GpecCompetencesManquantesRequest(BaseModel):
    employes: List[AnalyseEmployeItem]

class TalentsCachesRequest(BaseModel):
    employes: List[AnalyseEmployeItem]
    postes: List[PosteItem]

class MatchingInterneRequest(BaseModel):
    employes: List[AnalyseEmployeItem]
    poste: PosteItem


class CandidatMatchingItem(BaseModel):
    candidatId: int
    candidatNom: str
    candidatEmail: str
    competences: List[CompetenceItem] = []
    candidatsExistants: List[int] = []  # IDs candidats déjà en candidature sur cette offre
    anneesExperience: Optional[int] = None
class OffreMatchingItem(BaseModel):
    offreId: int
    offreTitre: str
    posteIntitule: Optional[str] = None
    competencesPoste: List[CompetenceItem] = []
    candidatsExistants: List[int] = []

class MatchingGlobalRequest(BaseModel):
    candidats: List[CandidatMatchingItem]
    offres: List[OffreMatchingItem]

class ChatbotRequest(BaseModel):
    question: str

class ChatbotResponse(BaseModel):
    type: str
    reponse: Optional[str] = None
    confidence: float
    sources: Optional[List[str]] = []

class RagQueryRequest(BaseModel):
    question: str
    top_k: Optional[int] = 3

class RagQueryResponse(BaseModel):
    type: str
    reponse: str
    sources: List[str] = []
    confidence: float