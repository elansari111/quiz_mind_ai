# 🎓 Quiz Mind AI

> **Plateforme intelligente de création et gestion de quiz avec IA**

Une application **full-stack** Spring Boot + React qui intègre **Spring AI** avec **Groq Cloud (Llama 3)** pour générer des questions intelligentes, avec gestion en temps réel via **WebSocket** et authentification sécurisée par **JWT**.

![Version](https://img.shields.io/badge/version-0.0.1--SNAPSHOT-blue)
![License](https://img.shields.io/badge/license-MIT-green)
![Java](https://img.shields.io/badge/Java-17%2B-orange)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react)

---

## ✨ Fonctionnalités Clés

- ✅ **Authentification JWT** - Login/Register avec rôles (Professeur/Étudiant)
- ✅ **Génération IA** - Création automatique de questions via Groq Cloud (Llama 3)
- ✅ **Quiz Temps Réel** - Communication bidirectionnelle WebSocket + STOMP
- ✅ **Gestion Quiz** - CRUD complet pour quiz, questions, réponses
- ✅ **Notation Automatique** - Évaluation des soumissions en temps réel
- ✅ **Upload PDF** - Extraction de texte via Apache PDFBox
- ✅ **Dashboard** - Vues spécialisées Prof/Étudiant
- ✅ **Mode Examen** - Timer, restrictions, soumission temps limité
- ✅ **Système Proctoring Anti-Triche** - Détection temps réel (changements d'onglet, raccourcis F12/devtools, clic droit) avec diffusion instantanée via WebSockets
- ✅ **Responsive Design Premium** - Layout Dark Mode fluide avec tiroir de navigation mobile intelligent et correction d'overflow de tableaux

---

## 🏗️ Stack Technique

### Backend
| Component | Technology | Version |
|-----------|-----------|---------|
| **Runtime** | Java | 17+ |
| **Framework** | Spring Boot | 3.3.6 |
| **Security** | Spring Security + JWT | jjwt 0.11.5 |
| **Database** | MySQL / H2 | 8.0+ / test |
| **ORM** | Spring Data JPA + Hibernate | - |
| **IA Integration** | Spring AI (Groq / Llama 3) | 1.0.0-M6 |
| **Real-time** | WebSocket + STOMP | - |
| **PDF Processing** | Apache PDFBox | 3.0.2 |
| **Utils** | Lombok | 1.18.34 |
| **Mapping** | MapStruct | 1.5.5 |
| **Build** | Maven | 3.6+ |

### Frontend
| Component | Technology | Version |
|-----------|-----------|---------|
| **Framework** | React | 19.2.6 |
| **Build Tool** | Vite | 8.0.12 |
| **Routing** | React Router | 7.15.0 |
| **HTTP Client** | Axios | 1.16.0 |
| **WebSocket** | STOMP.js + SockJS | 7.3.0 / 1.6.1 |
| **Notifications** | react-hot-toast | 2.6.0 |
| **Icons** | Lucide React | 1.14.0 |
| **Linting** | ESLint | 10.3.0 |
| **Runtime** | Node.js | 18+ |

---

## 🏛️ Architecture Technique & Diagrammes de Flux

L'application repose sur un couplage découplé et asynchrone entre un frontend React et un backend Spring Boot 3, communiquant à la fois via des requêtes REST (sécurisées par des jetons éphémères JWT) et via des flux WebSockets (protocolés par STOMP).

### 1. Diagramme d'Architecture Globale (Monorepo)

```mermaid
graph TB
    subgraph Client [⚛️ Client Web Frontend - React 19]
        UI[UI Components / Pages]
        AuthC[Auth Context - JWT Session]
        WSClient[STOMP.js + SockJS Client]
        AntiTriche[Anti-Cheat Listeners / Proctoring]
    end

    subgraph Server [☕ Serveur d'Applications - Spring Boot 3]
        SecFilter[Spring Security & JWT Filter]
        RESTController[REST Controllers / JSON endpoints]
        WSBroker[STOMP Message Broker / WebSocket]
        AIServ[AI Service - Groq Orchestrator]
        PDFServ[PDF Extraction - Apache PDFBox]
    end

    subgraph Database [💾 Persistance]
        MySQL[(Base de Données MySQL)]
    end

    subgraph Cloud [☁️ Services Cloud Externes]
        Groq[API Cloud Groq - Llama-3.3-70b]
    end

    %% Connexions
    UI -->|REST request + JWT| SecFilter
    SecFilter -->|Authorise & Dispatch| RESTController
    WSClient <-->|Liaison Bidirectionnelle /ws| WSBroker
    AntiTriche -->|Bypass Broker /topic/exam/id| WSBroker
    RESTController -->|Spring Data JPA| MySQL
    RESTController --> AIServ
    RESTController --> PDFServ
    AIServ -->|Requêtes HTTP / ChatCompletion| Groq
```

### 2. Flux Temps Réel de Surveillance et Anti-Triche (Proctoring Sequence)

Le schéma ci-dessous illustre comment les infractions commises par un étudiant (sortie d'onglet, devtools) sont relayées instantanément au professeur en moins de 10ms grâce à l'utilisation directe du canal Broker simple (`/topic`), court-circuitant tout temps de traitement applicatif Java :

```mermaid
sequenceDiagram
    autonumber
    actor Etudiant as 👨‍🎓 Étudiant (Navigateur)
    participant Broker as 📡 STOMP Message Broker
    actor Professeur as 👨‍🏫 Professeur (Dashboard)

    Note over Etudiant: Examen Actif & Verrouillé
    Etudiant->>Etudiant: L'étudiant presse la touche F12 ou change d'onglet
    Note over Etudiant: Déclenchement de l'écouteur de comportement
    Etudiant->>Broker: Émission directe sur /topic/exam/{id} (STUDENT_CHEAT_ATTEMPT)
    Note over Broker: Redirection instantanée du message aux abonnés du canal
    Broker-->>Professeur: Diffusion du paquet JSON
    Note over Professeur: Réception en temps réel
    Professeur->>Professeur: Affichage du Toast Rouge & Ajout à l'Activité Live en Direct !
```

---

## 📦 Focus sur les Dépendances Spring Boot (`pom.xml`)

Le backend tire profit de l'écosystème modulaire de **Spring Boot 3.3.6** pour adresser des problématiques architecturales spécifiques :

### 1. `spring-boot-starter-web` (REST API & MVC)
* **Rôle** : Fournit le serveur web de production intégré **Apache Tomcat** et configure l'architecture Spring MVC.
* **Utilité** : Gère la réception des appels REST, l'analyse des corps de requête en JSON (via la bibliothèque Jackson intégrée), et expose les routes de création de compte, d'édition de quiz et de statistiques.

### 2. `spring-boot-starter-data-jpa` & `mysql-connector-j` (Persistance de Données)
* **Rôle** : Encapsule l'implémentation de référence JPA (**Hibernate**) et fournit le driver natif MySQL.
* **Utilité** : Supprime l'écriture de requêtes SQL manuelles complexes. Permet d'historiser automatiquement les entités métier (`User`, `Exam`, `Submission`) et d'assurer les transactions d'écriture en base de données.

### 3. `spring-boot-starter-security` & `jjwt` (Sécurité & Authentification)
* **Rôle** : Implémente le module de sécurité web étendu de Spring ainsi que les composants de gestion cryptographique JWT.
* **Utilité** : Bloque l'accès aux données des examens aux utilisateurs non authentifiés. Filtre les privilèges en n'autorisant que les utilisateurs possédant le rôle `ROLE_PROF` à modifier ou supprimer les épreuves.

### 4. `spring-boot-starter-websocket` (Réseau Temps Réel Synchrone)
* **Rôle** : Offre le support des connexions persistantes WebSockets et du sous-protocole STOMP.
* **Utilité** : Permet la synchronisation en temps réel à double sens. Assure la liaison du chronomètre centralisé de l'examen et la réception des alertes instantanées de triche.

### 5. `spring-ai-openai-spring-boot-starter` (Intégration d'Intelligence Artificielle)
* **Rôle** : Starter Spring AI pour le raccordement avec les endpoints d'IA générative ChatCompletion.
* **Utilité** : Utilisé pour se connecter aux modèles de pointe hébergés sur Groq Cloud (ex: `Llama-3.3-70b-versatile`) afin de générer automatiquement des questions de cours complexes ou de corriger intelligemment les copies ouvertes d'étudiants.

### 6. `spring-boot-starter-validation` (Intégrité des Données)
* **Rôle** : Intègre le validateur d'entités standard de Java (Hibernate Validator).
* **Utilité** : Filtre les entrées utilisateurs aux bornes de l'API (ex: vérification qu'un email est valide, qu'un code PIN d'examen comporte le bon nombre de caractères, ou que les questions possèdent des points valides).

### 7. `pdfbox` (Traitement de Documents PDF)
* **Rôle** : Moteur d'extraction et de manipulation de PDF d'Apache.
* **Utilité** : Permet aux professeurs d'uploader leurs supports de cours PDF au format brut. L'application en extrait le texte complet en quelques millisecondes avant de l'envoyer au module Spring AI pour modélisation.

---

## 🚀 Démarrage Rapide

### Prérequis

```bash
✓ Java 17+
✓ Maven 3.6+
✓ Node.js 18+ avec npm
✓ MySQL 8.0+ (production) ou H2 (développement)
✓ Clé API OpenRouter ou OpenAI
```

### 1️⃣ Configuration Base de Données

```bash
# MySQL setup
mysql -u root -p
CREATE DATABASE quizmindai;
EXIT;
```

### 2️⃣ Variables d'Environnement

```bash
# Linux/macOS
export OPENAI_API_KEY=sk-or-v1-xxxxxxxxxxxx

# Windows (PowerShell)
$env:OPENAI_API_KEY = "sk-or-v1-xxxxxxxxxxxx"
```

### 3️⃣ Lancer le Backend

```bash
# Terminal 1: Backend
cd backend
./mvnw.cmd spring-boot:run

# Ou avec Maven direct
cd backend
./mvnw.cmd clean install
java -jar target/quizmindai-0.0.1-SNAPSHOT.jar
```

Backend: **http://localhost:8081** ✅

### 4️⃣ Lancer le Frontend

```bash
# Terminal 2: Frontend
cd frontend
npm install
npm run dev
```

Frontend: **http://localhost:5173** ✅

---

## 👤 Comptes de Démonstration

Créés automatiquement au démarrage (`data.sql`):

| Rôle | Email | Mot de passe |
|------|-------|-------------|
| 👨‍🏫 Professeur | `prof@quizmindai.com` | `prof123` |
| 👨‍🎓 Étudiant | `etudiant@quizmindai.com` | `etudiant123` |

---

## 📡 API REST Endpoints

### Authentification
```
POST   /api/auth/login              # Connexion
POST   /api/auth/register           # Inscription
POST   /api/auth/refresh            # Renouveler token
```

### Quiz Management
```
GET    /api/quizzes                 # Lister tous les quiz
POST   /api/quizzes                 # Créer quiz (Prof)
GET    /api/quizzes/{id}            # Détails quiz
PUT    /api/quizzes/{id}            # Modifier quiz (Prof)
DELETE /api/quizzes/{id}            # Supprimer quiz (Prof)
```

### Questions & Réponses
```
POST   /api/quizzes/{quizId}/questions     # Ajouter question
PUT    /api/questions/{id}                 # Modifier question
DELETE /api/questions/{id}                 # Supprimer question
GET    /api/questions/{id}/answers         # Réponses question
```

### Soumissions & Notation
```
POST   /api/submissions              # Soumettre quiz
GET    /api/submissions/{id}         # Détails soumission
GET    /api/submissions/student/{id} # Soumissions étudiant
```

### IA Features
```
POST   /api/ai/generate              # Générer questions IA
POST   /api/ai/explain               # Expliquer concept
POST   /api/ai/import-questions      # Importer questions générées
```

### Examens
```
GET    /api/exams                    # Lister examens
POST   /api/exams                    # Créer examen
GET    /api/exams/{id}               # Détails examen
```

---

## 🔌 WebSocket Endpoints

### Configuration STOMP
- **Endpoint:** `/ws` (avec fallback SockJS)
- **App Prefix:** `/app`
- **Broker Prefix:** `/topic`, `/queue`

### Quiz WebSocket
```
SUBSCRIBE: /topic/quiz/{quizId}      # Recevoir mises à jour
SEND:      /app/quiz/{quizId}/answer # Envoyer réponse
```

### Exam WebSocket
```
SUBSCRIBE: /topic/exam/{examId}      # Recevoir mises à jour (start, timer, submit) & alertes triche (STUDENT_CHEAT_ATTEMPT)
SEND:      /app/exam/{examId}/submit # Soumettre examen
SEND:      /topic/exam/{examId}      # Émettre alertes triche en temps réel (Bypass direct broker)
```

---

## 🔐 Sécurité

### JWT Configuration
- **Algorithm:** HS512
- **Access Token:** 24 heures
- **Refresh Token:** 7 jours
- **Secret Key:** Configuré dans `application.yml` (variable d'env recommandée)

### CORS Configuration
Origines autorisées:
- `http://localhost:3000`
- `http://localhost:5173`
- `http://localhost:8080`
- `http://localhost:8081`

### Spring Security
- ✅ Authentification JWT sur tous les endpoints protégés
- ✅ Autorisation basée sur les rôles (PROFESSOR/STUDENT)
- ✅ CSRF protection
- ✅ Password hashing avec BCrypt (à implémenter)

---

## ⚙️ Configuration Avancée

### Application YAML (`src/main/resources/application.yml`)

```yaml
spring:
  application:
    name: quiz_mind_ai
  
  # Base de données
  datasource:
    url: jdbc:mysql://localhost:3306/quizmindai?createDatabaseIfNotExist=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: YOUR_DB_PASSWORD
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    open-in-view: false
  
  # Spring AI (Groq Cloud API)
  ai:
    openai:
      base-url: https://api.groq.com/openai/v1
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: llama-3.3-70b-versatile
          temperature: 0.7
          max-tokens: 1800
  
  # File upload
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

# Server
server:
  port: 8081

# JWT
application:
  security:
    jwt:
      secret-key: 404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
      expiration: 86400000        # 24h
      refresh-token:
        expiration: 604800000     # 7 jours

# File storage
file:
  upload-dir: ./uploads/pdf

# Logging
logging:
  level:
    com.quizmindai: DEBUG
```

### Upload de Fichiers
- **Répertoire:** `./uploads/pdf`
- **Taille Max:** 10MB
- **Types supportés:** PDF (extraction texte)

---

## 📁 Structure du Projet & Architecture Monorepo

Le projet est conçu sous la forme d'un **Monorepo** propre et modulaire, séparant clairement les responsabilités du client web et du serveur d'applications :

```
quiz_mind_ai/
├── backend/                     # ☕ Serveur d'applications Spring Boot 3
│   ├── src/main/java/com/quizmindai/
│   │   ├── config/              # Configurations Spring (Security, CORS, Websocket)
│   │   ├── controller/          # Endpoints d'API REST
│   │   ├── dto/                 # Objets de Transfert de Données (DTOs)
│   │   ├── entity/              # Entités de Modélisation JPA / Hibernate
│   │   ├── repository/          # Interfaces d'accès aux données Spring Data JPA
│   │   ├── service/             # Logique métier et orchestrateur Groq AI
│   │   ├── websocket/           # Gestionnaires de WebSocket STOMP
│   │   └── QuizMindAiApplication.java
│   │
│   ├── src/main/resources/
│   │   ├── application.yml      # Propriétés et clés API du projet
│   │   └── data.sql             # Données et comptes de démo injectés
│   │
│   ├── pom.xml                  # Déclaration des dépendances Maven
│   └── mvnw / mvnw.cmd          # Wrapper Maven
│
├── frontend/                    # ⚛️ Application client SPA React 19 + Vite
│   ├── src/
│   │   ├── api/                 # Connecteurs Axios pour les requêtes REST
│   │   ├── components/          # Composants réutilisables (Sidebar, Modals...)
│   │   ├── context/             # États globaux et authentification JWT
│   │   ├── hooks/               # Hooks React personnalisés (WebSocket, Timer...)
│   │   ├── pages/               # Pages applicatives (Dashboard, ExamPage...)
│   │   ├── utils/               # Outils d'aide génériques
│   │   ├── App.jsx              # Configuration des routes de l'application
│   │   ├── App.css              # Styles généraux
│   │   ├── index.css            # Charte graphique (Dark theme, Glassmorphism)
│   │   └── main.jsx             # Point d'entrée de l'application React
│   │
│   ├── vite.config.js           # Configuration de compilation Vite
│   └── package.json             # Dépendances NPM et scripts d'exécution
│
├── docs/                        # 📝 Spécifications et analyses
├── LICENSE                      # Licence MIT
└── README.md                    # Documentation globale du dépôt (ce fichier)
```

---

## 🧪 Tests

### Backend

```bash
# Tous les tests
mvn test

# Test spécifique
mvn test -Dtest=AuthControllerTest

# Avec couverture de code
mvn test jacoco:report
```

### Frontend

```bash
cd frontend
npm test

# Avec couverture
npm test -- --coverage
```

---

## 🔧 Build & Deploy

### Production Build

```bash
# Backend
mvn clean package -DskipTests

# Frontend
cd frontend
npm run build
```

### Docker (optionnel)

```bash
# À implémenter
docker build -t quiz-mind-ai:latest .
docker run -p 8081:8081 quiz-mind-ai:latest
```

---

## ⚠️ Points d'Attention & TODO

### Sécurité
- [ ] 🔴 **API Key exposée** en YAML → Utiliser `${OPENAI_API_KEY}` via env vars
- [ ] 🔴 **Mots de passe démo** en clair → Hasher avec BCrypt
- [ ] 🟡 CORS hard-coded → Rendre configurable via properties
- [ ] 🟡 `show-sql: true` en DEBUG → Désactiver en production

### Performance & Scalabilité
- [ ] Ajouter caching Redis
- [ ] Pagination API (limit, offset)
- [ ] Compression assets frontend (gzip, brotli)
- [ ] Database indexing (queries fréquentes)
- [ ] Rate limiting sur endpoints IA

### Fonctionnalités Futures
- [ ] Export quiz en PDF
- [ ] Statistiques avancées (graphiques, trends)
- [ ] Notifications email (quiz résultats)
- [x] Mobile app responsive (Développé et intégré !)
- [x] Dark mode UI (Développé et intégré !)
- [ ] Internationalization (i18n)

### Infrastructure & DevOps
- [ ] CI/CD pipeline (GitHub Actions)
- [ ] Docker containers (backend + frontend)
- [ ] Cloud deployment (AWS/Azure/GCP)
- [ ] Database backups automatiques
- [ ] Monitoring & Logging (ELK Stack)

---

## 🤝 Contribution

Nous accueillons les contributions! Suivez ce workflow:

1. **Fork** le projet
2. **Créer** une branche feature (`git checkout -b feature/awesome-feature`)
3. **Commit** vos changements (`git commit -am 'Add awesome feature'`)
4. **Push** vers la branche (`git push origin feature/awesome-feature`)
5. **Créer** une Pull Request

### Guidelines
- Respect du code existant
- Tests requis pour nouvelles features
- Documentation à jour
- Commits sémantiques

---

## 📄 Licence

Ce projet est sous licence **MIT**. Voir [LICENSE](LICENSE) pour plus de détails.

---

## 📞 Support & Ressources

- **GitHub:** https://github.com/elansari111/quiz_mind_ai
- **Spring Boot:** https://spring.io/projects/spring-boot
- **Spring AI:** https://spring.io/projects/spring-ai
- **React:** https://react.dev
- **Vite:** https://vitejs.dev
- **Groq Cloud:** https://groq.com

---

## 👥 Auteur

**Quiz Mind AI** - Plateforme d'évaluation intelligente avec IA

---

**Dernière mise à jour:** 17 mai 2026 | **Version:** 0.0.1-SNAPSHOT | **Maintainer:** [@elansari111](https://github.com/elansari111)
