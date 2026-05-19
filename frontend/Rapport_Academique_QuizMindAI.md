# 🧠 RAPPORT ACADÉMIQUE DE PROJET DE FIN D'ÉTUDES

---

## 📄 FICHE DE PRÉSENTATION DU PROJET
* **Nom du Projet** : QuizMind AI
* **Type de Projet** : Système d'Évaluation Intelligente et Proctored en Temps Réel
* **Auteurs** : Équipe de Développement QuizMind AI
* **Cadre** : Rapport de Projet Académique / Soutenance de Fin d'Études
* **Stack Technique** : Spring Boot 3 (Java 17), React 19 (Vite), MySQL, WebSockets STOMP, Groq Llama-3 AI

---

# 📖 TABLE DES MATIÈRES
1. **Introduction Générale**
   * 1.1 Contexte et opportunités
   * 1.2 Problématique du e-learning
   * 1.3 Objectifs de QuizMind AI
2. **Étude de l'Existant & État de l'Art**
   * 2.1 Analyse comparative des solutions actuelles
   * 2.2 Positionnement et valeur ajoutée de QuizMind AI
3. **Architecture Système & Modélisation**
   * 3.1 Vue d'ensemble de l'architecture
   * 3.2 Modélisation de la base de données (JPA Entities)
   * 3.3 Protocoles de communication (REST & WebSockets)
4. **Implémentation Technique & Fonctionnalités Clés**
   * 4.1 Authentification sécurisée (JWT & Spring Security)
   * 4.2 Le Moteur IA (Génération PDF/Texte & Auto-correction Groq Llama 3)
   * 4.3 Système de Surveillance Temps Réel (Lobby & Timer Synchrone)
   * 4.4 Système anti-fraude intégré (Proctoring & Détection des comportements)
5. **Charte Graphique & Expérience Utilisateur**
   * 5.1 Identité visuelle (Dark Mode Premium & Glassmorphisme)
   * 5.2 Responsive Design & Adaptabilité
6. **Bilan, Limites et Perspectives**
   * 6.1 Compétences acquises
   * 6.2 Limites actuelles du système
   * 6.3 Évolutions futures
7. **Conclusion Générale**

---

# 1. Introduction Générale

### 1.1 Contexte et opportunités
La transition vers l’enseignement hybride et à distance a transformé en profondeur les méthodes pédagogiques traditionnelles. Les plateformes de gestion de l'apprentissage (LMS) se sont multipliées, mais l’évaluation des connaissances en ligne reste l’un des maillons les plus complexes de cette transformation numérique. 

### 1.2 Problématique du e-learning
Les enseignants font face à trois défis majeurs lors des évaluations à distance :
1. **La charge de travail administrative** liée à la création manuelle de questionnaires variés et pertinents.
2. **La correction chronophage** des questions ouvertes et de réflexion, souvent délaissées au profit de QCM simplistes.
3. **Le manque de contrôle et d'intégrité académique** lors de sessions d'examen en ligne non surveillées (triche par changement d'onglet, communication externe).

### 1.3 Objectifs de QuizMind AI
**QuizMind AI** a été conçu pour résoudre ces problématiques en fournissant un outil unifié, intelligent et hautement sécurisé :
* **Automatisation intelligente** : Permettre aux professeurs d'importer directement leurs cours (PDF ou texte brut) pour générer des questionnaires complets en quelques secondes via l'IA.
* **Correction hybride assistée par IA** : Analyser, noter et donner un feedback constructif immédiat sur les réponses ouvertes rédigées par les étudiants.
* **Surveillance active en direct (Proctoring)** : Fournir aux enseignants une console temps réel affichant la progression des copies et détectant instantanément les comportements de triche (sorties d'onglet, utilisation d'outils développeurs).

---

# 2. Étude de l'Existant & État de l'Art

### 2.1 Analyse comparative des solutions actuelles
Les outils d'évaluation traditionnels (Google Forms, Kahoot, Socrative) sont populaires mais présentent des limites claires :

| Fonctionnalités | Google Forms | Kahoot / Wooclap | Proctorio | **QuizMind AI** |
| :--- | :---: | :---: | :---: | :---: |
| **Génération auto par IA** | ❌ Non | ❌ Non | ❌ Non | **✅ Oui (Groq / Llama 3)** |
| **Correction des textes** | ❌ Manuel | ❌ Impossible | ❌ Non | **✅ Oui (Feedback IA)** |
| **Surveillance temps réel** | ❌ Non | ❌ Non | ✅ Oui (Intrusif/Payant) | **✅ Oui (Légère & Intégrée)** |
| **Salle d'attente (Lobby)** | ❌ Non | ✅ Oui (Synchrone) | ❌ Non | **✅ Oui (Synchrone)** |
| **Coût d'infrastructure** | Gratuit | Payant (SaaS cher) | Très élevé | **Optimisé (Groq API)** |

### 2.2 Positionnement et valeur ajoutée de QuizMind AI
QuizMind AI se positionne comme un système d'évaluation académique complet à faible coût opérationnel. Il intègre nativement des fonctionnalités de surveillance discrètes et une IA d'évaluation performante, évitant aux institutions d'avoir à combiner plusieurs logiciels tiers coûteux et complexes.

---

# 3. Architecture Système & Modélisation

### 3.1 Vue d'ensemble de l'architecture
L'application repose sur un découpage découplé en trois tiers garantissant extensibilité, sécurité et performance :
1. **Couche Présentation (React SPA)** : Interface utilisateur construite avec React 19 et packagée avec Vite, offrant une fluidité instantanée sans rechargement de page.
2. **Couche Métier (Spring Boot 3)** : API RESTful sécurisée développée en Java 17, gérant les règles métiers, l'authentification JWT, l'intégration des requêtes IA et le routage des messages temps réel.
3. **Couche Données (MySQL)** : Base de données relationnelle persistée par le biais d'un ORM (Hibernate via Spring Data JPA).

```
   ┌──────────────────────────────────────────────────────────┐
   │                  React 19 Frontend                       │
   └──────────┬────────────────────────────▲──────────────────┘
              │ REST API + JWT Token       │ WebSockets (STOMP Broker)
              ▼                            ▼
   ┌──────────────────────────────────────────────────────────┐
   │                Spring Boot 3 Backend                     │
   └──────────┬──────────────┬─────────────┬──────────────────┘
              │              │             │
              ▼              ▼             ▼
      ┌──────────────┐┌──────────────┐┌──────────────┐
      │ MySQL DB     ││ Groq AI API  ││ Apache PDFBox│
      └──────────────┘└──────────────┘└──────────────┘
```

### 3.2 Modélisation de la base de données (JPA Entities)
Le schéma relationnel est optimisé pour stocker les sessions d'évaluation et les soumissions en direct :
* **`User`** : Enregistre les comptes utilisateurs avec leurs informations d'authentification cryptées en BCrypt.
* **`Exam`** : Définit les sessions d'évaluation contrôlées caractérisées par un PIN d'accès unique, un statut (`LOBBY`, `ACTIVE`, `FINISHED`) et des limites temporelles.
* **`Submission`** : Représente la copie finale d'un étudiant. Elle encapsule le score brut, le pourcentage de réussite, le feedback synthétisé par l'IA ainsi que l'historique complet des réponses associées (`StudentAnswer`).

> 📸 **[CAPTURE D'ÉCRAN N°1 : Diagramme physique ou Modèle relationnel de la Base de Données (MySQL)]**
> *Description : Insérer ici une capture du schéma des tables ou du diagramme de classe UML représentant les relations entre les tables `User`, `Exam`, `Submission`, etc.*

### 3.3 Protocoles de communication (REST & WebSockets)
Le projet utilise deux types de flux réseau distincts :
* **REST (Representational State Transfer)** : Utilisé pour les opérations CRUD classiques, le chargement des questions, la création de quiz et l'authentification utilisateur.
* **WebSockets (STOMP over SockJS)** : Utilisé pour diffuser les états critiques des examens (lancement par le professeur, décompte temporel synchronisé sur le serveur, et signalement temps réel des fraudes).

---

# 4. Implémentation Technique & Fonctionnalités Clés

### 4.1 Authentification sécurisée (JWT & Spring Security)
La sécurité de la plateforme est assurée par un filtre d'authentification stateless JWT (JSON Web Tokens) :
* Lors d'une connexion réussie, le serveur génère un token crypté contenant l'identifiant et les rôles de l'utilisateur.
* Ce token est stocké dans le navigateur de l'étudiant ou de l'enseignant et inclus dans les en-têtes d'autorisation de chaque requête REST ultérieure (`Authorization: Bearer <token>`).
* Spring Security intercepte les requêtes et applique un contrôle strict basé sur les rôles (`ROLE_PROF` ou `ROLE_ETUDIANT`).

> 📸 **[CAPTURE D'ÉCRAN N°2 : Page de Connexion Épurée (Login Page)]**
> *Description : Capturez l'interface d'authentification responsive en Dark Mode après la suppression du bloc de démo, démontrant le rendu premium de la page.*

### 4.2 Moteur d'IA Générative et Corrective (`AIService.java`)
L'intégration de l'IA est optimisée pour minimiser la latence de traitement :
* **Parseur PDF & Synthèse textuelle** : Le backend s'appuie sur la bibliothèque **Apache PDFBox** pour extraire le texte brut des fichiers uploadez. Ce texte est ensuite formatté dans un prompt d'analyse envoyé à l'API Groq.
* **Algorithme de Correction de JSON** : Les modèles de langage peuvent parfois retourner des structures JSON incomplètes. Un algorithme propriétaire de réparation de chaînes (`repairTruncatedJson`) a été écrit pour ajouter dynamiquement les accolades et crochets manquants afin de garantir la désérialisation Java.
* **Auto-Correction des Questions Ouvertes** : L'IA compare la réponse rédigée par l'étudiant à la clé de correction fournie par le professeur, applique un barème juste, et formule un retour personnalisé ciblant précisément les points d'amélioration de l'apprenant.

> 📸 **[CAPTURE D'ÉCRAN N°3 : Interface du Générateur de Questions IA]**
> *Description : Capture d'écran du formulaire de configuration de génération de quiz à partir d'un cours ou d'un fichier PDF, montrant la prévisualisation des questions générées.*

### 4.3 Système de Surveillance Temps Réel (Lobby & Timer Synchrone)
Pour éliminer les risques de triche liés aux décalages temporels des horloges des ordinateurs locaux :
* Le serveur Spring Boot héberge le chronomètre de référence de l'examen via une tâche planifiée (`@Scheduled`).
* Toutes les secondes, le serveur diffuse le nombre de secondes restantes sur le topic `/topic/exam/{id}`.
* Si le temps imparti est écoulé, le serveur émet une notification prioritaire de fermeture (`TIME_UP`), déclenchant immédiatement la soumission automatique et forcée de la copie de chaque étudiant actif.

> 📸 **[CAPTURE D'ÉCRAN N°4 : Tableau de Bord Professeur & Suivi en Direct (Lobby / Live Monitor)]**
> *Description : Capture d'écran de l'interface en direct du professeur montrant la salle d'attente (Lobby) ou la progression des étudiants actifs, avec les statistiques globales.*

### 4.4 Système anti-fraude intégré (Proctoring Temps Réel)
Le système anti-fraude est l'une des prouesses techniques majeures de ce projet :
* **Verrouillage de la page étudiant** : Dès que l'examen passe à l'état actif, le frontend React active des écouteurs globaux sur l'interface du navigateur :
  * Détection du changement de focus via le protocole HTML5 `visibilitychange` et l'écouteur `blur` de la fenêtre globale.
  * Interdiction d'accès aux fichiers sources ou à l'inspection du DOM par l'interception de l'événement `contextmenu` (bloquant le clic droit).
  * Blocage des touches d'inspection développeur (touche `F12`, combinaisons `Ctrl+Shift+I`, `Ctrl+Shift+J`, `Ctrl+Shift+C`, `Ctrl+U`).
* **Diffusion instantanée sans latence (Bypass Technique)** :
  Dès qu'une infraction est détectée sur la machine d'un étudiant, le client émet immédiatement une trame STOMP directement sur le canal de diffusion `/topic/exam/{id}`. 
  Ce message contient le type précis de triche commise (ex. `TAB_SWITCH`, `F12_DEVTOOLS`). Grâce à l'utilisation directe du canal Broker simple de Spring, l'alerte contourne tout temps de traitement Java et s'affiche instantanément sur la console du professeur sous forme d'une notification rouge d'urgence clignotante.

> 📸 **[CAPTURE D'ÉCRAN N°5 : Détection Anti-Triche côté Étudiant & Alerte live côté Enseignant]**
> *Description : Double capture d'écran juxtaposée : à gauche, la boîte d'alerte sur la copie de l'étudiant avec son compteur d'infractions (ex. ⚠️ 10 infractions), et à droite, le toast d'alerte rouge clignotant s'affichant en direct sur la console du professeur.*

---

# 5. Charte Graphique & Expérience Utilisateur

### 5.1 Identité visuelle (Dark Mode Premium & Glassmorphisme)
L'application se distingue par un design moderne, haut de gamme et immersif :
* **Base Colorimétrique** : L'interface utilise une palette sombre reposant sur des variables HSL et hexadécimales cohérentes (`#0f111a` pour le fond principal, `#1a1d27` pour les cartes de contenu), évitant la fatigue oculaire lors des examens prolongés.
* **Accents Visuels** : Des couleurs vibrantes délimitent clairement les états importants : un violet électrique (`#6c63ff`) pour les boutons principaux, un vert émeraude (`#00d4aa`) pour les succès et un rouge/rose fluorescent (`#ff4d6d`) pour les alertes de fraude.
* **Effet Verre Dépoli (Glassmorphism)** : Les boîtes modales et les menus latéraux profitent d'effets de translucidité avancés via la propriété CSS `backdrop-filter: blur(12px)` couplée à des bordures semi-transparentes blanches de `1px` pour un rendu extrêmement moderne.

### 5.2 Responsive Design & Adaptabilité
Tous les tableaux de bord et composants de l'application ont été développés avec des techniques CSS responsives modernes (Grids auto-ajustables et Flexbox fluides) :
* **Système de Menu Tiroir** : Sur les appareils mobiles et tablettes, le menu latéral se replie et s'ouvre par le biais d'un panneau coulissant déclenché de manière fluide. Un dispositif de fermeture automatique (`closeMobileSidebar`) replie le menu dès qu'une option est cliquée pour une ergonomie parfaite.
* **Correction des Tableaux Larges** : L'adaptation de la zone de contenu principale (`.main-content` à `min-width: 0`) élimine tout défilement horizontal parasite de la page globale sur mobile. Les tableaux denses d'examen glissent indépendamment au sein de leur enveloppe interne (`.table-wrapper`).

> 📸 **[CAPTURE D'ÉCRAN N°6 : Version Mobile / Tablette & Menu Tiroir Coulissant]**
> *Description : Insérer ici une vue responsive démontrant le repliage de la barre latérale sur mobile et l'adaptation parfaite des cartes de statistiques sans aucun défilement horizontal.*

---

# 6. Bilan, Limites et Perspectives

### 6.1 Compétences acquises
La réalisation de QuizMind AI a permis de consolider des savoir-faire complexes :
* Gestion de flux de données asynchrones bidirectionnels en temps réel avec WebSockets et protocole STOMP.
* Conception d'interfaces SPA réactives et de designs CSS avancés (Glassmorphisme et Responsive strict).
* Intégration de modèles de langage (LLMs) via l'API Groq avec traitement robuste des réponses structurées JSON.

### 6.2 Limites actuelles du système
Le système présente encore quelques axes d'amélioration :
1. Les infractions de triche sont actuellement transmises de manière volatile au professeur. Si ce dernier rafraîchit sa page web, l'historique local des alertes reçues par le WebSocket est réinitialisé.
2. L'accès à l'API Groq est dépendant d'une connexion internet externe permanente.

### 6.3 Évolutions futures
* **Persistance des alertes de triche** : Stocker le nombre exact d'infractions commises dans l'entité `Submission` de la base de données MySQL pour une historisation permanente.
* **Système de Reconnexion Automatique** : Améliorer la résilience du WebSocket STOMP côté étudiant en gérant une file d'attente de reconnexion automatique transparente en cas de micro-coupure de leur connexion Wi-Fi.

---

# 7. Conclusion Générale
**QuizMind AI** est une solution complète, moderne et performante qui répond efficacement aux exigences contemporaines de l'évaluation pédagogique numérique. En combinant judicieusement l'Intelligence Artificielle générative pour assister l'enseignant, la communication temps réel pour dynamiser les épreuves, et une surveillance anti-fraude intégrée pour préserver la valeur académique des diplômes, ce projet démontre la puissance des architectures modernes découplées (Spring Boot & React). Il constitue une base solide pour le futur des plateformes de e-learning intelligentes.
