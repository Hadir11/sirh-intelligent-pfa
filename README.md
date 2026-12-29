# SIRH Intelligent — ArabSoft (PFA)

Système d'Information des Ressources Humaines intelligent développé dans le cadre d'un Projet de Fin d'Année (PFA) avec **ArabSoft**.
L'application couvre le recrutement assisté par IA (NLP), la gestion des talents (GPEC), la sélection automatisée et un assistant RH conversationnel (chatbot + RAG).

---

## 1. Fonctionnalités principales

- **Authentification & sécurité (JWT)** : gestion fine des accès par rôle (`ADMIN_RH`, `RECRUTEUR`, `MANAGER`, `EMPLOYE`, `CANDIDAT`) sur l'API (Spring Security) et sur les routes Angular.
- **Recrutement de bout en bout** :
  - Gestion des offres d'emploi et portail public de consultation des offres (`/accueil`).
  - Postulation publique ou depuis un compte candidat avec upload de CV (PDF) et photo (optionnel).
  - **Extraction automatique des compétences du CV** et **score de matching NLP** avec le poste (intitulé, niveau, années d'expérience).
  - Workflow de sélection : shortlist, notation, invitations à confirmation avec token et date d'expiration, traitement des acceptations/refus, proposition au rang suivant, transformation candidat → employé.
  - Planification et suivi des entretiens (présentiel, visio, téléphone).
- **Espace candidat** : tableau de bord personnel, offres disponibles, suivi de « Mes candidatures », upload CV et accès au chatbot RH.
- **GPEC & mobilité interne** : référentiel de compétences, postes, grades et départements ; analyse des compétences manquantes, détection de talents cachés, matching interne et recommandations de formations.
- **Chatbot RH intelligent (LLM-free, intents + RAG)** :
  - Détection d'intentions par similarité sémantique (`SentenceTransformers` / `all-MiniLM-L6-v2`).
  - Réponses personnalisées sur les données réelles du profil (poste, grade, âge, manager, équipe, compétences) ou du dossier candidat (candidatures, statuts, compétences).
  - Questions RH générales traitées par **RAG (Retrieval-Augmented Generation)** avec **ChromaDB** sur 5 documents RH d'ArabSoft (congés, règlement intérieur / télétravail, formations, avantages sociaux, mobilité / GPEC), avec sources citées.
- **Emails transactionnels robustes (mode non bloquant)** :
  - Confirmations de candidature, refus, entretiens, matching global, mobilité, formations envoyés via SMTP (Gmail).
  - **Tolérance à la panne SMTP** : si l'envoi d'email échoue ou n'est pas configuré, la candidature et le compte sont quand même créés (HTTP 200), l'erreur est journalisée proprement (`WARN`) et un **mot de passe temporaire de secours est affiché à l'écran** pour permettre la connexion immédiate. Aucun mot de passe n'est affiché lorsque l'email part correctement.
  - Idéal pour une **soutenance démontrable même sans accès SMTP / hors-ligne**.

---

## 2. Architecture et stack technique

```text
Navigateur (Angular 19 + Material)  ──HTTP/JWT──▶  Backend Spring Boot 3 (Java 17)  ──JPA──▶  PostgreSQL 16
      http://localhost:4200                           http://localhost:8082                     localhost:5432
                                                               │
                                                               ├──JDBC──▶ PostgreSQL 16
                                                               └──REST──▶ Microservice IA FastAPI (Python 3.12)
                                                                              http://sirh-ia:8000 (host :8000)
                                                                              • Matching NLP / Extraction CV (SBERT)
                                                                              • Chatbot intents + RAG (ChromaDB)
```

| Composant | Dossier | Technologies |
|---|---|---|
| Frontend Web | `sirh-front/` | Angular 19, TypeScript, Angular Material, RxJS, Nginx (en Docker) |
| Backend API | `SIRH/` | Spring Boot 3.4, Java 17, Spring Security + JWT, Spring Data JPA / Hibernate, JavaMailSender |
| Microservice IA | `sirh-ia/` | Python 3.12, FastAPI, SentenceTransformers (`all-MiniLM-L6-v2`), ChromaDB, scikit-learn, pdfplumber |
| Base de données | — | PostgreSQL 16 |
| Orchestration | `docker-compose.yml` | Docker Compose (4 services + volumes persistants + healthchecks) |

### Structure du dépôt

```text
.
├── SIRH/                       # Backend Spring Boot (src/main, src/test, Dockerfile, mvnw)
├── sirh-front/                 # Frontend Angular (src/app, Dockerfile, nginx.conf)
├── sirh-ia/                    # Microservice Python (main.py, services/, models/, data/documents/, tests/)
├── docker-compose.yml          # Stack complète Docker
├── .env.example                # Modèle des variables d'environnement (sans secrets)
├── package-delivery.ps1        # Génère un ZIP de livraison propre (sans secrets ni dépendances lourdes)
└── README.md
```

---

## 3. Démarrage rapide avec Docker (recommandé pour la soutenance)

### Prérequis
- **Docker Desktop** installé et démarré (c'est tout : Java, Node et Python ne sont pas nécessaires sur la machine hôte).

### Étapes

1. **Récupérer le projet et se placer à la racine** :
   ```powershell
   git clone <url-du-repo> sirh-pfa
   cd sirh-pfa
   ```
   *(ou ouvrir directement le dossier du projet `C:\Projets`)*

2. **Créer le fichier de configuration `.env`** :
   ```powershell
   copy .env.example .env
   ```
   Le fichier `.env` est ignoré par Git (aucun secret n'est commité). Valeurs par défaut à adapter si besoin :
   - `DB_PASSWORD` : mot de passe PostgreSQL (défaut `change_me`).
   - `JWT_SECRET` : clé secrète JWT (au moins 32 caractères, idéalement ≥ 256 bits).
   - `MAIL_USERNAME` et `MAIL_PASSWORD` *(optionnel)* : adresse Gmail et **mot de passe d'application** (App Password 16 caractères, pas le mot de passe du compte).
     - **Laissez-les vides ou inutilisés si vous n'avez pas Internet/SMTP** : le fallback affiche le mot de passe temporaire à l'écran et toute la démonstration reste fonctionnelle !

3. **Construire et lancer les 4 services** :
   ```powershell
   docker compose up --build -d
   docker compose ps
   ```
   - Au premier build, l'image `sirh-ia` télécharge le modèle NLP (~90 Mo) et le cache dans l'image.
   - Au premier démarrage sur une base vide :
     - `DataLoader` (backend) insère automatiquement les données de démonstration (comptes, employés, équipes, grades, postes, offres, candidature d'exemple).
     - `sirh-ia` indexe automatiquement les 5 documents RH dans ChromaDB (vérifier via `curl.exe http://localhost:8000/rag/statut` → `"status": "ready"`).

4. **Accéder à l'application** :
   - **Frontend** : http://localhost:4200 (penser à faire `Ctrl+F5` après un rebuild pour vider le cache navigateur)
   - **API Backend** : http://localhost:8082
   - **Healthcheck IA** : http://localhost:8000/health

### Comptes de démonstration (créés par `DataLoader` sur base vide)

| Rôle | Email | Mot de passe | Ce qu'on peut montrer |
|---|---|---|---|
| Admin RH | `admin@sirh.com` | `admin123` | Tableau de bord KPIs, employés, départements, grades, postes, compétences, équipes, GPEC, chatbot RH |
| Manager | `manager@sirh.com` | `manager123` | Dashboard équipe, « Mon équipe », chatbot RH (poste, manager, équipe, compétences manquantes) |
| Recruteur | `recruteur@sirh.com` | `recruteur123` | Offres, candidatures, matching global IA, entretiens, sélection, chatbot RH |
| Candidat | `candidat@gmail.com` | `candidat123` | Dashboard candidat, offres disponibles, mes candidatures, chatbot RH (dossier candidat + RAG) |

### Scénario de démonstration conseillé

1. **Parcours candidat public + IA** (sans être connecté) : ouvrir `/accueil` → choisir une offre → postuler avec un CV PDF (PDF texte contenant des compétences comme `Java`, `Spring Boot`, `Docker`, `Angular`, `Python`).
   - Montrer le score NLP calculé, l'extraction des compétences du CV.
   - Si SMTP est configuré : message « identifiants envoyés par email » ; sinon : encadré **mot de passe temporaire** avec bouton **Copier** et bouton **Se connecter** (email pré-rempli automatiquement).
2. **Chatbot RH candidat** : se connecter avec le compte candidat créé → menu « Chatbot RH » → poser « Quelles sont mes candidatures et leur statut ? », « Quelles sont mes compétences ? », « Quelle est la politique de télétravail ? » (RAG avec sources).
3. **Côté Recruteur / Admin RH** : ouvrir « Candidatures » (voir le score et les compétences extraites, valider/rejeter), « Matching Global IA », « Offres d'emploi », « Entretiens », ou « Analyse GPEC » (admin).
4. **Chatbot RH manager** : avec `manager@sirh.com`, demander « Quel est mon poste ? », « Qui est dans mon équipe ? », « Quelles compétences me manquent ? ».

---

## 4. Tests

### Backend Java (JUnit 5 + MockMvc + H2 en mémoire, aucun service externe requis)
```powershell
cd SIRH
.\mvnw.cmd test        # Windows PowerShell
# ou ./mvnw test sous Linux / macOS / Git Bash
```
Résultat attendu : **19 tests** → 18 exécutés OK (sécurité JWT/rôles, chatbot employé/candidat, emails SMTP non bloquants) et 1 ignoré (`SmtpTest`, désactivé sauf `SMTP_TEST=true`).

Test SMTP réel (envoie un email à `MAIL_USERNAME`, optionnel) :
```powershell
$env:SMTP_TEST="true"
$env:MAIL_USERNAME="votre.email@gmail.com"
$env:MAIL_PASSWORD="votre_app_password"
.\mvnw.cmd test -Dtest=SmtpTest
```

### Microservice IA Python (`unittest` standard)
En Docker (recommandé, dépendances déjà installées) :
```powershell
docker compose exec -T sirh-ia python -m unittest discover -s tests -v
```
En local (dans un environnement virtuel `pip install -r requirements.txt`) :
```powershell
cd sirh-ia
python -m unittest discover -s tests -v
```

### Build de production Frontend Angular
```powershell
cd sirh-front
npm ci
npm run build
```
(ou vérifié directement par `docker compose build frontend`).

---

## 5. Lancement hors Docker (développement local)

Prérequis : Java 17+, Node.js 20+, Python 3.12, PostgreSQL 16 (`CREATE DATABASE sirh_db;`).

1. **Microservice IA** :
   ```powershell
   cd sirh-ia
   python -m venv venv
   .\venv\Scripts\Activate.ps1
   pip install -r requirements.txt
   uvicorn main:app --host 0.0.0.0 --port 8000
   ```
2. **Backend** (variables `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `MAIL_*` exportées, voir `SIRH/.env.example`) :
   ```powershell
   cd SIRH
   .\mvnw.cmd spring-boot:run
   ```
3. **Frontend** :
   ```powershell
   cd sirh-front
   npm ci
   npm start
   ```

---

## 6. Maintenance et dépannage pour la démo

- **Réinitialiser complètement la démo (base propre + volumes ChromaDB/CV)** :
  ```powershell
  docker compose down -v
  docker compose up -d --build
  ```
  *(Attention : `down -v` efface les données PostgreSQL, les CV uploadés dans le volume Docker et l'index vectoriel — `DataLoader` et l'indexation RAG recréent tout au démarrage.)*
- **Reconstruire un seul service après modification du code** :
  ```powershell
  docker compose up -d --build backend
  docker compose up -d --build frontend
  docker compose up -d --build sirh-ia
  ```
- **Mettre à jour les documents RH du RAG** : modifier/ajouter des `.txt` ou `.md` dans `sirh-ia/data/documents/`, puis appeler :
  ```powershell
  curl.exe -X POST http://localhost:8000/rag/reindexer
  curl.exe http://localhost:8000/rag/statut
  ```
  *(Ne jamais lancer `indexer_documents_rh(force_reindex=True)` depuis un script Python externe au conteneur : passer par l'endpoint `/rag/reindexer` pour que le processus Uvicorn recharge sa collection en mémoire.)*
- **SMTP indisponible / erreur 535** : ce n'est pas bloquant. Vérifier que le mot de passe dans `.env` est un *App Password* Google (16 caractères, 2FA activée) sans espaces, puis `docker compose up -d backend`. Sans SMTP valide, utiliser le mot de passe temporaire affiché à la postulation.
- **Port 4200 ou 8082 déjà utilisé** : modifier `FRONT_PORT` dans `.env` pour le front, ou libérer le port avant `docker compose up -d`.

---

## 7. Sécurité et livraison

- `/api/auth/register` est réservé au rôle `ADMIN_RH` : pas de création de compte privilégié par un visiteur anonyme ou candidat.
- Les secrets (`JWT_SECRET`, mots de passe DB et SMTP) sont externalisés via variables d'environnement (`.env` non commité).
- Le mot de passe temporaire de secours n'est retourné dans la réponse HTTP **que si un nouveau compte a été créé ET que l'envoi d'email a échoué**.
- Pour générer une archive de livraison propre (sans `.env`, `.git/`, `node_modules/`, `venv/`, `target/`, CV uploadés) :
  ```powershell
  .\package-delivery.ps1
  ```
  → produit `SIRH_PFA_livraison.zip` à la racine.
