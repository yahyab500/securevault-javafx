# 🛡️ Gestionnaire de Mots de Passe (Password Manager JavaFX)

Projet académique Java Avancé — **Sujet n°25**  
**Établissement :** EMSI (École Marocaine des Sciences de l'Ingénieur)  
**Technologies :** Java 17+, JavaFX 21, JPA / Hibernate 6, MySQL 8, Maven, JUnit 5, BCrypt, AES-256-GCM.

---

## 👥 Équipe & Répartition des Rôles (Tranches Verticales)

Chaque membre possède une tranche verticale complète (Entités JPA, Repositories, Services métier, Tests unitaires et Vues JavaFX) :

### 🔹 Membre 1 : Ihssane Fouah — Lead Sécurité & Noyau
* **F1 Inscription et Connexion :** Hachage BCrypt du mot de passe maître (facteur de coût 12).
* **F2 Rôles et Accès :** Contrôle d'accès basé sur les rôles (`USER` et `ADMIN`).
* **F3 Chiffrement du Coffre :** Chiffrement symétrique **AES-256-GCM**, dérivation de clé avec **PBKDF2WithHmacSHA256** (100 000 itérations) et sel cryptographique aléatoire unique par utilisateur.
* **F11 Verrouillage de Compte :** Blocage temporaire pendant 15 minutes après 5 échecs consécutifs.
* **Écrans JavaFX :** `LoginView`, `RegisterView`.

### 🔹 Membre 2 : Yahya Boujabit — Données & Logique Métier
* **F4 Gestion des Identifiants :** CRUD complet du coffre-fort (titre, login, mot de passe chiffré, URL, notes).
* **F5 Gestion des Catégories :** Organisation des comptes (Banque, Réseaux Sociaux, Travail, etc.).
* **F7 Journal d'Audit :** Traçabilité complète des événements de sécurité sans jamais inscrire de secret.
* **F10 Règle Métier Principale :** Politique de sécurité (rejet des mots de passe faibles, expiration après N jours, interdiction stricte des doublons dans le coffre).
* **Base de données :** Scripts SQL de création (`sql/schema.sql`) et jeu de données de test (`sql/data.sql`).
* **Écrans JavaFX :** `VaultView` (tableau, recherche, dialogue d'ajout/modification).

### 🔹 Membre 3 : Rayan Sdaq — Interface, Outils & Tableau de Bord
* **F8 Générateur de Mots de Passe :** Génération aléatoire hautement sécurisée basée sur `SecureRandom` avec critères paramétrables.
* **F9 Analyse de la Force :** Calcul d'entropie de Shannon, détection de répétitions et analyse de dictionnaires.
* **F12 Tableau de Bord :** Indicateurs clés de sécurité (total, faibles, doublons, expirés) et graphiques `PieChart`.
* **F6 Administration :** Gestion des comptes utilisateurs (activation/désactivation, déblocage manuel).
* **Navigation :** Orchestration globale des vues via `SceneManager` et barre latérale ergonomique.
* **Écrans JavaFX :** `GeneratorView`, `DashboardView`, `AdminView`.

---

## 🏛️ Architecture du Projet

L'application respecte rigoureusement une architecture en 4 couches découplées :

```
pswrd_java/
├── pom.xml                               # Configuration Maven & dépendances
├── sql/
│   ├── schema.sql                        # Schéma relationnel MySQL
│   └── data.sql                          # Données de démonstration
├── src/
│   ├── main/
│   │   ├── java/com/emsi/passwordmanager/
│   │   │   ├── App.java                  # Point d'entrée JavaFX
│   │   │   ├── config/
│   │   │   │   └── JpaUtil.java          # Gestionnaire de sessions et transactions JPA
│   │   │   ├── model/                    # Couche Modèle (Entités JPA)
│   │   │   │   ├── User.java
│   │   │   │   ├── Role.java
│   │   │   │   ├── Category.java
│   │   │   │   ├── Credential.java
│   │   │   │   ├── AuditLog.java
│   │   │   │   └── AuditAction.java
│   │   │   ├── repository/               # Couche Accès aux Données (Repositories)
│   │   │   │   ├── CrudRepository.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   ├── CredentialRepository.java
│   │   │   │   └── AuditLogRepository.java
│   │   │   ├── service/                  # Couche Métier (Sans dépendance JavaFX)
│   │   │   │   ├── CryptoService.java
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── VaultService.java
│   │   │   │   ├── CategoryService.java
│   │   │   │   ├── PasswordPolicyService.java
│   │   │   │   ├── PasswordGeneratorService.java
│   │   │   │   ├── PasswordStrengthService.java
│   │   │   │   ├── DashboardService.java
│   │   │   │   ├── AdminService.java
│   │   │   │   └── UserSession.java
│   │   │   └── ui/                       # Couche Présentation (JavaFX & MVC)
│   │   │       ├── SceneManager.java
│   │   │       └── controller/
│   │   │           ├── LoginController.java
│   │   │           ├── RegisterController.java
│   │   │           ├── MainController.java
│   │   │           ├── VaultController.java
│   │   │           ├── GeneratorController.java
│   │   │           ├── DashboardController.java
│   │   │           └── AdminController.java
│   │   └── resources/
│   │       ├── META-INF/persistence.xml  # Configuration JPA (MySQL & H2 test)
│   │       └── com/emsi/passwordmanager/ui/
│   │           ├── css/style.css         # Thème moderne sombre
│   │           └── view/                 # Vues FXML
│   └── test/java/com/emsi/passwordmanager/service/
│       ├── CryptoServiceTest.java        # Tests unitaires AES-GCM & BCrypt
│       ├── PasswordPolicyServiceTest.java# Tests validation règles & politiques
│       └── PasswordStrengthServiceTest.java# Tests entropie & résistance
```

---

## 🔒 Principes Cryptographiques & Règles de Sécurité

1. **Aucun mot de passe en clair :** Ni dans le code source, ni en base de données, ni dans les fichiers de logs.
2. **Chiffrement Authentifié AES-256-GCM :** Assure la confidentialité ET l'intégrité des secrets chiffrés. Toute altération en base déclenche une exception cryptographique immédiate.
3. **Vecteur d'Initialisation (IV) Unique :** Chaque chiffrement génère un nouvel IV de 12 octets via `SecureRandom`. Même deux identifiants possédant le même mot de passe produisent des chaînes chiffrées totalement différentes.
4. **Dérivation PBKDF2 :** La clé de chiffrement du coffre est dérivée à la volée en mémoire vive avec 100 000 itérations et un sel aléatoire stocké en base. Elle n'est jamais persistée sur le disque.
5. **Effacement du Presse-papiers (V2) :** Tout secret copié dans le presse-papiers est automatiquement purgé après 30 secondes pour prévenir les fuites.

---

## 🚀 Installation & Exécution

### 1. Prérequis
* **JDK 17 ou supérieur** (ex: OpenJDK 17, 21 ou 25).
* **Apache Maven 3.8+**.
* **MySQL Server** (ex: via XAMPP démarré sur le port 3306).

### 2. Configuration de la base de données
1. Ouvrez phpMyAdmin ou votre terminal MySQL.
2. Exécutez le script [sql/schema.sql](file:///c:/Users/ihssane/Desktop/pswrd_java/sql/schema.sql).
3. Optionnel : Exécutez le script [sql/data.sql](file:///c:/Users/ihssane/Desktop/pswrd_java/sql/data.sql) pour charger des données de démonstration.

### 3. Comptes de démonstration
* **Administrateur :** Identifiant `admin` / Mot de passe `Admin@2026!`
* **Utilisateur :** Identifiant `ihssane` / Mot de passe `Pass@2026!`

### 4. Lancement des tests unitaires
```bash
mvn test
```

### 5. Lancement de l'application JavaFX
```bash
mvn javafx:run
```

