# Quiz Mind AI

Une application Spring Boot + React qui intègre Spring AI avec OpenAI pour créer des quiz intelligents avec gestion en temps réel via WebSocket.

## 🚀 Technologies

### Backend
- **Spring Boot 3.3.6**
- **Spring AI 1.0.0-M6** avec intégration OpenAI (GPT-4)
- **Spring Security** avec JWT
- **Spring Data JPA** + Hibernate
- **WebSocket** pour la communication en temps réel
- **MySQL 8** (production) / **H2** (développement)
- **Java 17**

### Frontend
- **React 19** avec **Vite**
- **Axios** pour les appels API
- **STOMP.js** pour WebSocket
- **Lucide React** pour les icônes
- **React Router** pour la navigation

## ⚙️ Configuration

### Prérequis
- Java 17 ou supérieur
- Maven 3.6+
- Node.js 18+ et npm
- MySQL 8.0+ (pour la production)
- Clé API OpenAI

### Configuration de l'API OpenAI

Dans `src/main/resources/application.yml` :

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: openai/gpt-4o-mini
          temperature: 0.7
          max-tokens: 2000
```

> **Note :** Définissez la clé API via la variable d'environnement `OPENAI_API_KEY` pour plus de sécurité.

### Base de données MySQL

Configuration dans `src/main/resources/application.yml` :

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/quizmindai?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password:           # ← Mets ton mot de passe MySQL ici
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    open-in-view: false
```

## 🚀 Lancement

### Backend (Spring Boot)
```bash
# Lancer le backend sur le port 8081
.\mvnw.cmd spring-boot:run
```

### Frontend (React)
```bash
# Dans le dossier frontend/
cd frontend
npm install
npm run dev
```

### Accès aux applications
- **Backend API** : http://localhost:8081
- **Frontend React** : http://localhost:5173
- **API Documentation** : http://localhost:8081/swagger-ui.html (si activé)

## 👤 Comptes de démonstration

Données initiales créées automatiquement via `data.sql` :

- **Professeur** : `prof@quizmindai.com` / mot de passe : `prof123`
- **Étudiant** : `etudiant@quizmindai.com` / mot de passe : `etudiant123`

## 📡 Endpoints API

### Authentification
- `POST /api/auth/login` - Connexion
- `POST /api/auth/register` - Inscription

### Quiz
- `GET /api/quizzes` - Lister les quiz
- `POST /api/quizzes` - Créer un quiz
- `GET /api/quizzes/{id}` - Détails d'un quiz

### IA
- `POST /api/ai/generate` - Générer des questions avec IA
- `POST /api/ai/explain` - Obtenir des explications

### WebSocket
- `/ws/quiz/{id}` - Communication en temps réel pour les quiz
- `/ws/exam/{id}` - Communication en temps réel pour les examens

## 🛠️ Développement

### Structure du projet
```
quiz_mind_ai/
├── backend/
│   ├── src/main/java/com/quizmindai/
│   │   ├── controller/     # REST Controllers
│   │   ├── service/        # Services métier
│   │   ├── repository/     # JPA Repositories
│   │   ├── entity/         # Entités JPA
│   │   ├── dto/           # Data Transfer Objects
│   │   ├── security/       # JWT + Security
│   │   ├── websocket/      # WebSocket Controllers
│   │   └── config/        # Configuration
│   └── src/main/resources/
│       ├── application.yml  # Configuration principale
│       └── data.sql       # Données initiales
└── frontend/
    ├── src/
    │   ├── components/     # Composants React
    │   ├── pages/         # Pages principales
    │   ├── services/      # Services API
    │   └── utils/         # Utilitaires
    ├── public/
    └── package.json
```

### Tests
```bash
# Tests backend
mvn test

# Tests frontend (si configurés)
cd frontend
npm test
```

## 🔧 Configuration avancée

### JWT
- **Secret** : Configuré dans `application.yml`
- **Expiration** : 24h (access token), 7 jours (refresh token)

### CORS
Origines autorisées : `http://localhost:3000`, `http://localhost:5173`, `http://localhost:8080`, `http://localhost:8081`

### Upload de fichiers
- **Taille max** : 10MB
- **Types supportés** : PDF pour l'extraction de texte

## 🤝 Contribution

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/nouvelle-fonctionnalite`)
3. Commit les changements (`git commit -am 'Ajout nouvelle fonctionnalité'`)
4. Push sur la branche (`git push origin feature/nouvelle-fonctionnalite`)
5. Créer un Pull Request

## 📄 Licence

Ce projet est sous licence MIT.

## Développement

### Structure du projet
```
src/
├── main/
│   ├── java/com/quizmindai/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   └── config/
│   └── resources/
│       ├── application.properties
│       └── static/
└── test/
```

### Tests
Lancez les tests avec :
```bash
mvn test
```

## Contribution

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/nouvelle-fonctionnalite`)
3. Commit les changements (`git commit -am 'Ajout nouvelle fonctionnalité'`)
4. Push sur la branche (`git push origin feature/nouvelle-fonctionnalite`)
5. Créer un Pull Request

## Licence

Ce projet est sous licence MIT.
