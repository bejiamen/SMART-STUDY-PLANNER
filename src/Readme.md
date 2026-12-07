# Smart Study Planner

Application de bureau en **Java SE** qui aide un étudiant à organiser ses révisions. Il enregistre ses matières, ses examens, ses tâches et ses heures libres, puis l'application **génère automatiquement un planning** selon l'urgence et l'importance de chaque tâche.

Deux interfaces au choix, qui partagent les mêmes classes métier :
- une **interface graphique** (Swing), avec un tableau de bord et des onglets ;
- une **interface console**, avec des menus.

Projet de Programmation Orientée Objet, ISG Tunis, Licence Business Computing, 2026-2027.

---

## Lancer l'application

**Prérequis :** Java 8 ou plus récent (testé avec Java 21).

### Avec Eclipse

Le projet contient déjà ses fichiers Eclipse (`.project`, `.classpath`). Faire *File → Import → Existing Projects into Workspace*, choisir le dossier, puis lancer :
- `MainGui.java` pour l'**interface graphique** ;
- `Main.java` pour l'**interface console**.

> Le dossier de travail doit être la **racine du projet**, sinon le fichier `data/initial_data.txt` n'est pas trouvé. C'est le réglage par défaut d'Eclipse.

### En ligne de commande

Depuis la racine du projet :
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java" ! -name module-info.java)

java -cp out tn.isgt.studyplanner.app.MainGui   # interface graphique
java -cp out tn.isgt.studyplanner.app.Main      # interface console
```

> Sous Windows, si les accents s'affichent mal dans la console, taper `chcp 65001` avant de lancer `Main`.

---

## Fonctionnalités

| Domaine | Ce que l'utilisateur peut faire |
|---|---|
| **Matières** | ajouter, modifier, supprimer, lister, rechercher par nom ; le nom est unique |
| **Examens** | ajouter, modifier, supprimer, afficher les examens à venir triés par date avec les jours restants |
| **Tâches** | ajouter, modifier, supprimer, changer l'état (`A_FAIRE`, `EN_COURS`, `TERMINEE`), rechercher, filtrer par matière, priorité, état ou date limite |
| **Disponibilités** | ajouter des jours avec un nombre d'heures maximum, lister, réinitialiser les heures, tout supprimer |
| **Planning** | génération automatique, consultation complète, par jour ou par semaine, liste des tâches impossibles à planifier |
| **Progression** | taux de réalisation global et par matière, nombre de tâches par état, tâches en retard |
| **Tableau de bord** | synthèse : indicateurs, prochains examens, tâches prioritaires, planning du jour |
| **Sauvegarde** | chargement au démarrage et sauvegarde dans un fichier texte |

**Contrôle de saisie :** les valeurs invalides (champ vide, nombre hors limites, date inexistante ou passée, doublon, date limite après l'examen de la matière) sont refusées avec un message d'erreur, dans la console ou dans une boîte de dialogue.

### Interface graphique (`MainGui`)

Une fenêtre Swing organisée en **5 onglets** :

1. **Vue d'ensemble** : indicateurs (réalisation globale, à faire, en cours, terminées, en retard), synthèse par matière, prochains examens, tâches prioritaires, planning du jour ;
2. **Matières** ;
3. **Examens** ;
4. **Tâches** : tableau, formulaire, filtres et changement rapide d'état ;
5. **Disponibilités & Planning**.

Un bouton **« Sauvegarder maintenant »** est disponible en haut. À la fermeture, l'application demande s'il faut sauvegarder.

### Interface console (`Main`)

Menu principal :
```
1. Gestion des matières
2. Gestion des examens
3. Gestion des tâches
4. Disponibilités et planning
5. Suivi de progression
6. Tableau de bord (Synthèse complète)
7. Sauvegarder maintenant
0. Quitter          → sauvegarde automatique avant de quitter
```

---

## Données et sauvegarde

Les données sont manipulées **en mémoire** (listes `ArrayList`) pendant l'exécution, et **enregistrées dans `data/initial_data.txt`**. Il n'y a pas de base de données.

Format du fichier : une ligne par élément, champs séparés par `;`, lignes de commentaire commençant par `#` :
```
SUBJECT;nom;coefficient;difficulte
EXAM;nomMatiere;AAAA-MM-JJ;HH:MM
TASK;titre;description;nomMatiere;type;AAAA-MM-JJ;duree;priorite;statut
AVAILABILITY;AAAA-MM-JJ;maxHeures
```

Le fichier fourni contient un jeu de test réaliste : **7 matières, 7 examens (décembre 2026), 16 tâches et des disponibilités quotidiennes**.

> Les identifiants des examens et des tâches ne sont pas enregistrés : ils sont recalculés à chaque chargement. Le planning n'est pas enregistré non plus : on le régénère.

---

## Structure du projet

```
SMART-STUDY-PLANNER/
├── data/
│   └── initial_data.txt       → Données chargées au démarrage et sauvegardées
└── src/tn/isgt/studyplanner/
    ├── app/
    │   ├── MainGui.java       → Interface graphique Swing (onglets, tableaux, formulaires)
    │   └── Main.java          → Interface console (menus, saisie contrôlée)
    ├── model/                 → Les données
    │   ├── AcademicItem.java  → Classe mère abstraite : id automatique, matière, jours restants
    │   ├── Exam.java          → Examen : date, heure (hérite de AcademicItem)
    │   ├── Task.java          → Tâche : titre, type, date limite, durée, priorité, état (hérite de AcademicItem)
    │   ├── Subject.java       → Matière : nom, coefficient, difficulté
    │   ├── Availability.java  → Jour disponible : heures max, heures restantes
    │   ├── StudySession.java  → Séance générée : tâche, date, durée
    │   ├── TaskStatus.java    → Enum : A_FAIRE, EN_COURS, TERMINEE
    │   ├── TaskType.java      → Enum : réviser, exercice, exposé, devoir, préparer examen
    │   └── DifficultyLevel.java → Enum : FAIBLE (1), MOYENNE (2), ELEVEE (3)
    └── service/               → La logique
        ├── DataManager.java   → Listes en mémoire + ajouter / modifier / supprimer / rechercher / filtrer
        ├── StudyPlanner.java  → Algorithme de planification
        └── ProgressTracker.java → Statistiques de progression
```

`model` = **ce que sont** les données, `service` = **ce qu'on fait** avec, `app` = **comment l'utilisateur interagit**. Les deux interfaces utilisent exactement les mêmes classes `model` et `service`.

---

## Algorithme de planification

`StudyPlanner.generateSchedule()` suit 6 étapes :

1. **Filtrer** : garder les tâches non terminées.
2. **Calculer un score de priorité** pour chaque tâche :
   ```
   score = 4 × (100 / jours restants) + 2 × difficulté + 1,5 × coefficient + priorité
   ```
   Les jours restants sont comptés jusqu'à la date la plus proche entre la date limite de la tâche et l'examen de sa matière (minimum 1). L'urgence a le poids le plus fort, car manquer une échéance est irréversible ; elle augmente fortement à l'approche de l'examen.
3. **Trier** les tâches par score décroissant.
4. **Affecter** les heures : chaque tâche est placée sur les jours libres, du plus tôt au plus tard, sans dépasser sa date limite. Une tâche longue peut être découpée en plusieurs séances.
5. **Vérifier** : un jour ne dépasse jamais son nombre d'heures disponibles (`consommerHeures`), et on vérifie avant de placer une tâche qu'il reste assez de temps libre avant sa date limite.
6. **Signaler** les tâches impossibles à planifier faute de temps, sans qu'elles consomment d'heures.

**Exemple avec les données fournies** (calcul au 5 décembre 2026) : *Collections Java ArrayList et HashSet*, date limite le 9 décembre (4 jours), matière de coefficient 3 et de difficulté élevée, priorité 5 :
```
score = 4 × (100 / 4) + 2 × 3 + 1,5 × 3 + 5 = 115,5
```

**Limite connue :** une séance a une date et une durée, mais pas d'heure de début. Le programme ne détecte donc pas les chevauchements à l'intérieur d'une même journée.

---

## Choix de conception

- **Encapsulation** : les attributs sont `private`, avec des getters et setters. `Availability` n'a pas de setter sur ses heures : seul `consommerHeures()` peut les modifier, et il refuse de dépasser la limite.
- **Héritage et polymorphisme** : `Exam` et `Task` partagent un identifiant, une matière et le calcul des jours restants. Ce code est factorisé dans la classe abstraite `AcademicItem`. Chaque fille redéfinit `getDate()` (date de l'examen ou date limite), ce qui permet à `getDaysRemaining()` de fonctionner pour les deux.
- **Enums** : l'état, le type de tâche et la difficulté sont des enums, ce qui évite les fautes de frappe. `DifficultyLevel` porte un poids utilisé dans le score.
- **Séparation des responsabilités** : les interfaces lisent, affichent et sauvegardent ; la logique métier reste dans les classes `service`. On a pu ajouter l'interface graphique sans modifier l'algorithme.

---

## Diagrammes UML

| Fichier | Contenu |
|---|---|
| `Analyse_SmartStudyPlanner.puml` | Diagramme de classes d'analyse (interface / contrôle / entité) |
| `SmartStudyPlanner_Final.puml` | Diagramme de classes de conception (classes Java) |
| `Sequence_SmartStudyPlanner.puml` | Diagramme de séquence : ajout d'une tâche et génération du planning |

Pour les afficher : coller le contenu sur [plantuml.com](https://www.plantuml.com/plantuml) ou utiliser l'extension PlantUML de l'IDE. Ces diagrammes décrivent l'interface console ; `MainGui` utilise les mêmes services.

---

## Améliorations possibles

- Ajouter une heure de début aux séances pour détecter les chevauchements dans une journée.
- Spécialiser `Task` en sous-classes par type d'activité (révision, exercice, exposé...), chacune calculant sa propre durée ou date limite.
- Exporter le planning (PDF ou calendrier `.ics`) et ajouter des rappels d'échéance.
- Remplacer le fichier texte par une base de données.