# Hachimi - 2A ISN ACL

Projet réalisé dans le cadre du module **Analyse et Conception de Logiciels** à l'INP Lorraine - ENSEM. 

Ce projet consiste à développer un jeu de type Pac-Man en Java, en mettant en pratique les principes de la programmation orientée objet, la conception logicielle avec UML, les tests logiciels, les méthodes Agiles, la gestion de versions avec Git et la configuration du processus de construction avec Maven.

---

## 📁 Structure du Projet

Le projet suit une architecture inspirée du Modèle-vue-contrôleur avec la structure Maven suivante:

```text
hachimi
└───src
    └───fr
        └───ul
            └───acl
                ├───model
                ├───view
                ├───controller
                ├───engine
                ├───resource
                ├───start
                └───tests
```

## Niveaux de difficulté

Au lancement, le joueur accède à un écran de sélection proposant trois mondes : **Island**, **Cave** et **Dungeon**, chacun introduisant des mécaniques et des défis spécifiques.

- **Island** : monde destiné à la prise en main du jeu, avec des labyrinthes permettant de découvrir les déplacements et les mécaniques de base.
- **Cave** : monde introduisant de nouvelles difficultés, notamment l'obscurité et les pièges explosifs.
- **Dungeon** : monde proposant un défi plus poussé, avec de nombreux mécanismes, pièges et interactions à maîtriser.

La progression se fait niveau par niveau au sein de chaque monde : le joueur doit terminer un niveau pour débloquer le suivant. Les mondes suivants se débloquent progressivement en fonction de l'avancement du joueur.

## Installation et exécution

### Prérequis

- **Java JDK 17** ou supérieur
- **Apache Maven 3.9** ou supérieur
- **Git**

### Lancement du projet

Cloner le dépôt :

```bash
git clone https://github.com/baraeerriyachy/hachimi.git
cd hachimi
```

Compiler le projet et lancer le jeu :

```bash
mvn clean compile
mvn exec:java

```
### Sauvegarde de la progression

La progression du joueur est sauvegardée automatiquement dans un fichier `properties`, qui conserve notamment :

- Les niveaux débloqués.
- Les étoiles obtenues pour chaque niveau.

Le fichier de sauvegarde (`save/progress.properties`) est créé automatiquement lors de l'utilisation du jeu et mis à jour au fil de la progression. Il peut être supprimé manuellement pour réinitialiser la progression du joueur.

