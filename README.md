# 🎓 Quiz Mind AI

> **Plateforme intelligente de création et gestion de quiz avec IA**

Une application **full-stack** Spring Boot + React qui intègre **Spring AI** avec **OpenRouter/OpenAI** pour générer des questions intelligentes, avec gestion en temps réel via **WebSocket** et authentification sécurisée par **JWT**.

![Version](https://img.shields.io/badge/version-0.0.1--SNAPSHOT-blue)
![License](https://img.shields.io/badge/license-MIT-green)
![Java](https://img.shields.io/badge/Java-17%2B-orange)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react)

---

## ✨ Fonctionnalités Clés

- ✅ **Authentification JWT** - Login/Register avec rôles (Professeur/Étudiant)
- ✅ **Génération IA** - Création automatique de questions via OpenRouter/OpenAI
- ✅ **Quiz Temps Réel** - Communication bidirectionnelle WebSocket + STOMP
- ✅ **Gestion Quiz** - CRUD complet pour quiz, questions, réponses
- ✅ **Notation Automatique** - Évaluation des soumissions en temps réel
- ✅ **Upload PDF** - Extraction de texte via Apache PDFBox
- ✅ **Dashboard** - Vues spécialisées Prof/Étudiant
- ✅ **Mode Examen** - Timer, restrictions, soumission temps limité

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
| **IA Integration** | Spring AI (OpenRouter/OpenAI) | 1.0.0-M6 |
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
./mvnw.cmd spring-boot:run

# Ou avec Maven direct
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
SUBSCRIBE: /topic/exam/{examId}      # Recevoir mises à jour
SEND:      /app/exam/{examId}/submit # Soumettre examen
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
  
  # Spring AI (OpenRouter)
  ai:
    openai:
      base-url: https://openrouter.ai/api
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: openrouter/free
          temperature: 0.7
          max-tokens: 4096
  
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

## 📁 Structure du Projet

```
quiz_mind_ai/
├── src/main/java/com/quizmindai/
│   ├── controller/              # REST API endpoints
│   ├── service/                 # Business logic
│   ├── repository/              # JPA data access
│   ├── entity/                  # Domain models (JPA)
│   ├── dto/                     # Data Transfer Objects
│   ├── security/                # JWT + Auth
│   ├── websocket/               # WebSocket/STOMP
│   ├── exception/               # Error handling
│   ├── config/                  # Spring configuration
│   ├── ai/                      # IA services
│   └── QuizMindAiApplication.java
│
├── src/main/resources/
│   ├── application.yml          # Configuration principale
│   └── data.sql                 # Données démo
│
├── frontend/                    # React + Vite
│   ├── src/
│   │   ├── components/          # React components
│   │   ├── pages/               # Page components
│   │   ├── services/            # API clients
│   │   ├── utils/               # Utilities
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── public/
│   ├── vite.config.js
│   └── package.json
│
├── pom.xml                      # Maven configuration
├── mvnw / mvnw.cmd              # Maven wrapper
├── .gitignore                   # Git ignore rules
└── README.md                    # This file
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
- [ ] Mobile app responsive
- [ ] Dark mode UI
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
- **OpenRouter:** https://openrouter.ai

---

## 👥 Auteur

**Quiz Mind AI** - Plateforme d'évaluation intelligente avec IA

---

**Dernière mise à jour:** 17 mai 2026 | **Version:** 0.0.1-SNAPSHOT | **Maintainer:** [@elansari111](https://github.com/elansari111)
