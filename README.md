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

Au lancement, le joueur accède à un écran de sélection proposant trois difficultés : **Facile**, **Moyen** et **Difficile**.

- **Facile** : labyrinthes adaptés à une première prise en main.
- **Moyen** : labyrinthes plus grands et plus complexes, demandant davantage de réflexion.
- **Difficile** : labyrinthes plus vastes et exigeants, avec davantage d'obstacles et de défis.

La progression se fait niveau par niveau et difficulté par difficulté : le joueur doit terminer une carte pour débloquer la suivante. Une fois tous les niveaux d'une difficulté terminés, la difficulté supérieure est débloquée.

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

### 02/12/2026 
#####   João PAULINO ######
### Sprint 4 – Ajout d'un chronomètre dans l'interface du jeu

Dans le cadre de l'amélioration de l'interface graphique du jeu Hachimi, un chronomètre a été ajouté en haut à droite de l'écran afin d'afficher le temps écoulé et l'objectif de temps fixé à 2 minutes.

Cette fonctionnalité réutilise le système de gestion du temps déjà présent dans le projet, sans modifier la logique du jeu. L'affichage change de couleur lorsque le joueur approche ou dépasse le temps de référence.

Des tests manuels ont été effectués pour vérifier le bon fonctionnement du chronomètre lors de la mise en pause, de la reprise et du redémarrage d'un niveau. Les trois tests ont été validés avec succès.

Enfin, l'exécution de `mvn clean test` a confirmé la réussite des **118 tests unitaires**, sans échec ni erreur.
