# **Sprint 4 — Revue du backlog**

**Objectif :** Finaliser le jeu Hachimi en améliorant l'expérience utilisateur, la progression du joueur et la stabilité générale du jeu, tout en consolidant l'architecture et la documentation du projet.

### **Priorité haute**

| Tâche                                                                                                                                 | Contributeur(s)                                                   | Statut                           |
| ------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- | -------------------------------- |
| Refactorisation du MapReader pour prendre en charge les cartes au format JSON/XML de Tiled                                            | Alson                                                             | Terminé                          |
| Création et intégration de niveaux jouables pour chaque difficulté                                                                    | Alson +  Barae | En cours            |
| Mise en place d'un système de sauvegarde et de reprise de la progression du joueur (niveaux débloqués, étoiles obtenues et résultats) | Alson                                                             | Terminé  |
| Tests d'intégration et de régression sur l'ensemble des mécaniques et des niveaux du jeu                                              | Paulino                                                           | Terminé  |

### **Priorité moyenne**

| Tâche                                                                                                                   | Contributeur(s)      | Statut                                                                   |
| ----------------------------------------------------------------------------------------------------------------------- | -------------------- | ------------------------------------------------------------------------ |
| Ajout d'une minimap dans l'interface de jeu permettant de visualiser la carte et la position du héros                   | Alson                | Non réalisé                                                              |
| Amélioration des différentes interfaces du jeu : cohérence visuelle, lisibilité, disposition des éléments et navigation | Paulino              | Partiellement réalisé (ajout de l'affichage du temps écoulé) |
| Ajout d'un effet de transition visuelle lors du lancement d'un niveau                                                   | Barae                | Non réalisé                                                              |
| Équilibrage des niveaux, des difficultés et des critères d'obtention des étoiles                                        | Paulino              | En cours               |
| Mise à jour des diagrammes UML et de la documentation de l'architecture finale du jeu                                   | Alson                 | Terminé            |

### **Priorité basse**

| Tâche                                                                                  | Contributeur(s) | Statut      |
| -------------------------------------------------------------------------------------- | --------------- | ----------- |
| Implémentation d'un piège explosif et/ou d'un nouvel ennemi avec mécaniques existantes | Alson           | Terminé     |
| Ajout de choix de musiques et d'effets sonores                                         | Mohammed        | Non réalisé |

## **Commentaires et rétrospective**

### **1. Fonctionnalités supplémentaires développées**

Plusieurs fonctionnalités et améliorations ont été intégrées au cours de ce sprint afin de finaliser le jeu et de disposer d'une version suffisamment aboutie pour une démonstration.

**Mécaniques de jeu et progression :**

- Ajout d'un piège explosif réutilisant la mécanique des pièges existants et le système d'effets visuels.
- Mise en place d'un système de sauvegarde de la progression à l'aide du format `Properties` de Java, permettant de conserver les étoiles obtenues et les niveaux débloqués.
- Création d'un nouveau niveau jouable destiné à la démonstration du jeu.

**Améliorations techniques :**

- Migration du système de lecture des cartes vers les fichiers TMX et TSX générés par Tiled.
- Refonte du `MapReader` pour interpréter les différentes couches de la carte, les tuiles et les objets définis dans Tiled.
- Ajout de l'affichage du temps écoulé pendant une partie.
- Mise à jour des diagrammes UML pour refléter une partie de l'architecture finale.

### **2. Choix techniques et évolutions**

- **Migration vers Tiled :** Le format TXT utilisé précédemment a été remplacé par le format TMX/XML de Tiled, accompagné des fichiers TSX pour les tilesets. Cette évolution permet de concevoir les cartes visuellement et de mieux organiser les différents éléments du niveau. Elle a toutefois nécessité une refonte beaucoup plus importante du `MapReader` que ce qui avait été initialement envisagé.
- **Système de sauvegarde :** Le format `Properties` de Java a été retenu pour enregistrer simplement les informations de progression, notamment les niveaux débloqués et les étoiles obtenues, sans introduire de système de stockage plus complexe.
- **Niveaux de démonstration :** Un nouveau niveau jouable a été créé et intégré au nouveau système de lecture des cartes. Les tentatives de création de niveaux réalisées dans l'ancien format TXT n'ont finalement pas pu être réutilisées après la migration vers Tiled.

### **3. Difficultés rencontrées et retour d'expérience**

- **Estimation du temps disponible :** Une mauvaise anticipation du calendrier global du projet a constitué l'une des principales difficultés de ce sprint. Nous avions initialement envisagé de disposer d'environ deux semaines supplémentaires après le dernier sprint pour finaliser le jeu. Or, la soutenance finale étant prévue seulement neuf jours après la fin du sprint, le temps réellement disponible pour les dernières améliorations était beaucoup plus limité que prévu.
- **Complexité de la migration vers Tiled :** Le passage de l'ancien format TXT aux fichiers TMX/XML et TSX de Tiled a demandé beaucoup plus de travail que prévu initialement. La prise en charge des différentes couches, des tilesets externes, des objets et de leurs propriétés a nécessité une refonte importante du `MapReader`. Cette évolution technique, bien qu'importante pour la qualité et la maintenabilité du projet, a mobilisé une grande partie du temps disponible.
- **Priorisation des fonctionnalités :** En raison de ces contraintes, plusieurs fonctionnalités secondaires ont dû être abandonnées ou simplifiées, notamment la minimap, les améliorations graphiques plus poussées et l'intégration de nouveaux éléments sonores.
- **Intégration des contributions :** Certaines tâches attribuées n'ont finalement pas abouti à une intégration dans la version finale, ce qui a également limité le nombre de fonctionnalités pouvant être livrées.

### **4. Axes d'amélioration pour les prochains projets**

- Mieux prendre en compte le calendrier global du projet, notamment les échéances de soutenance, afin de réserver suffisamment de temps à l'intégration, aux tests et à la finalisation.
- Anticiper les risques liés aux évolutions techniques importantes et prévoir une marge de temps suffisante lorsqu'elles impliquent une refonte de composants existants.
- Définir plus tôt les formats de données et les outils qui seront utilisés afin d'éviter les changements techniques importants en fin de projet.
- Prévoir une version stable et présentable du jeu avant le dernier sprint, afin que celui-ci soit réellement consacré aux améliorations et à la correction des derniers problèmes plutôt qu'à des évolutions structurelles majeures.
