# Quiz Mind AI

Une application Spring Boot qui intègre Spring AI avec OpenAI pour créer des quiz intelligents.

## Technologies

- **Spring Boot 3.3.6**
- **Spring AI 1.0.0-M6** avec intégration OpenAI
- **Thymeleaf** pour les vues web
- **Spring Security**
- **Spring Data JPA**
- **WebSocket**
- **H2 Database** (dev) / **MySQL** (prod)
- **Java 17**

## Configuration

### Prérequis
- Java 17 ou supérieur
- Maven 3.6+
- Clé API OpenAI

### Configuration de l'API OpenAI

Ajoutez votre clé API OpenAI dans `src/main/resources/application.properties` :

```properties
spring.application.name=quiz_mind_ai

# Configuration OpenAI
spring.ai.openai.api-key=${OPENAI_API_KEY:votre-clé-api-ici}
spring.ai.openai.chat.options.model=gpt-3.5-turbo
spring.ai.openai.chat.options.temperature=0.7
```

> **Note :** Il est recommandé de définir la clé API via la variable d'environnement `OPENAI_API_KEY` plutôt que de l'écrire en dur dans ce fichier.

### Base de données

#### Développement (H2)
La base de données H2 est configurée par défaut pour le développement.

#### Production (MySQL)
Configurez les propriétés MySQL pour la production :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/quiz_mind_ai
spring.datasource.username=votre-username
spring.datasource.password=votre-password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

## Lancement

### Étape 1 : Cloner le projet (si ce n'est pas déjà fait)
```bash
git clone https://github.com/elansari111/quiz_mind_ai.git
cd quiz_mind_ai
```

### Étape 2 : Lancer avec Maven Wrapper (Recommandé)
Assurez-vous qu'aucun autre service n'utilise le port 8080. Sous Windows, utilisez :
```powershell
.\mvnw.cmd spring-boot:run
```
Sous Linux/Mac :
```bash
./mvnw spring-boot:run
```

### Étape 3 : Accéder à l'application
Ouvrez votre navigateur et allez sur : **http://localhost:8080**

### Comptes de démonstration
Vous pouvez vous connecter avec les identifiants suivants (le mot de passe est la première partie de l'email + `123`) :
- **Professeur** : `prof@quizmindai.com` / mot de passe : `prof123`
- **Étudiant** : `student@quizmindai.com` / mot de passe : `student123`
- **Admin** : `admin@quizmindai.com` / mot de passe : `admin123`

## Endpoints

L'application expose un portail web sur `/` et plusieurs endpoints REST (`/api/quizzes`) et WebSocket (`/ws`) pour la gestion des quiz en temps réel.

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
