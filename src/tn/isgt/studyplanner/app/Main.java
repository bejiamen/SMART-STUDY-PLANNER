package tn.isgt.studyplanner.app;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import tn.isgt.studyplanner.model.Availability;
import tn.isgt.studyplanner.model.DifficultyLevel;
import tn.isgt.studyplanner.model.Exam;
import tn.isgt.studyplanner.model.StudySession;
import tn.isgt.studyplanner.model.Subject;
import tn.isgt.studyplanner.model.Task;
import tn.isgt.studyplanner.model.TaskStatus;
import tn.isgt.studyplanner.model.TaskType;
import tn.isgt.studyplanner.service.DataManager;
import tn.isgt.studyplanner.service.ProgressTracker;
import tn.isgt.studyplanner.service.StudyPlanner;

/** Interface console interactive du Smart Study Planner. */
public class Main {

    private final Scanner scanner = new Scanner(System.in);
    private final DataManager dataManager = new DataManager();
    private final StudyPlanner studyPlanner = new StudyPlanner();
    private final ProgressTracker progressTracker = new ProgressTracker();
    private final List<Availability> availabilities = new ArrayList<Availability>();
    private final File dataFile = new File("data/initial_data.txt");
    private List<StudySession> planning = new ArrayList<StudySession>();
    private boolean planningGenerated;
    private boolean inputClosed;

    public static void main(String[] args) throws FileNotFoundException {
        Main application = new Main();
        application.loadData();
        application.run();
    }

    private void run() throws FileNotFoundException {
        while (!inputClosed) {
            clearConsole();
            showMainMenu();
            int choice = readInteger("Votre choix : ");
            if (inputClosed) {
                break;
            }
            switch (choice) {
                case 1:
                    subjectMenu();
                    break;
                case 2:
                    examMenu();
                    break;
                case 3:
                    taskMenu();
                    break;
                case 4:
                    availabilityMenu();
                    break;
                case 5:
                    showProgress();
                    pause();
                    break;
                case 6:
                    showDashboard();
                    pause();
                    break;
                case 7:
                    saveData();
                    pause();
                    break;
                case 0:
                    inputClosed = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
                    pause();
                    break;
            }
        }
        saveData();
        scanner.close();
        clearConsole();
        System.out.println("Au revoir.");
    }

    private void showMainMenu() {
        System.out.println("=== Smart Study Planner ===");
        System.out.println("1. Gestion des matières");
        System.out.println("2. Gestion des examens");
        System.out.println("3. Gestion des tâches");
        System.out.println("4. Disponibilités et planning");
        System.out.println("5. Suivi de progression");
        System.out.println("6. Tableau de bord (Synthèse complète)");
        System.out.println("7. Sauvegarder maintenant");
        System.out.println("0. Quitter");
    }

    private void subjectMenu() throws FileNotFoundException {
        int choice = -1;
        while (choice != 0 && !inputClosed) {
            clearConsole();
            System.out.println("--- Gestion des matières ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Modifier");
            System.out.println("3. Supprimer");
            System.out.println("4. Lister");
            System.out.println("5. Rechercher par nom");
            System.out.println("0. Retour");
            choice = readInteger("Votre choix : ");
            if (inputClosed) {
                return;
            }
            switch (choice) {
                case 1:
                    addSubject();
                    pause();
                    break;
                case 2:
                    updateSubject();
                    pause();
                    break;
                case 3:
                    removeSubject();
                    pause();
                    break;
                case 4:
                    printList(dataManager.getSubjects(), "Aucune matière enregistrée.");
                    pause();
                    break;
                case 5:
                    searchSubject();
                    pause();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Choix invalide.");
                    pause();
                    break;
            }
        }
    }

    private void addSubject() {
        String name = readRequired("Nom de la matière : ");
        double coefficient = readPositiveDouble("Coefficient (> 0) : ");
        DifficultyLevel difficulty = readDifficulty();
        if (inputClosed) {
            return;
        }
        if (dataManager.addSubject(name, coefficient, difficulty)) {
            System.out.println("Matière ajoutée.");
            invalidatePlanning();
        }
    }

    private void updateSubject() {
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Aucune matière à modifier.");
            return;
        }
        String oldName = readRequired("Nom actuel : ");
        Subject subject = dataManager.findSubject(oldName);
        if (subject == null) {
            System.out.println("Matière introuvable.");
            return;
        }
        String newName = readRequired("Nouveau nom : ");
        double coefficient = readPositiveDouble("Nouveau coefficient (> 0) : ");
        DifficultyLevel difficulty = readDifficulty();
        if (inputClosed) {
            return;
        }
        if (dataManager.updateSubject(oldName, newName, coefficient, difficulty)) {
            System.out.println("Matière modifiée.");
            invalidatePlanning();
        }
    }

    private void removeSubject() {
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Aucune matière à supprimer.");
            return;
        }
        String name = readRequired("Nom de la matière à supprimer : ");
        if (dataManager.findSubject(name) == null) {
            System.out.println("Matière introuvable.");
        } else if (dataManager.removeSubject(name)) {
            System.out.println("Matière et éléments associés supprimés.");
            invalidatePlanning();
        }
    }

    private void searchSubject() {
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Aucune matière à rechercher.");
            return;
        }
        String query = readRequired("Nom (ou partie du nom) : ").toLowerCase();
        List<Subject> matches = new ArrayList<Subject>();
        for (int i = 0; i < dataManager.getSubjects().size(); i++) {
            Subject subject = dataManager.getSubjects().get(i);
            if (subject.getName().toLowerCase().contains(query)) {
                matches.add(subject);
            }
        }
        printList(matches, "Aucune matière correspondante.");
    }

    private void examMenu() throws FileNotFoundException {
        int choice = -1;
        while (choice != 0 && !inputClosed) {
            clearConsole();
            System.out.println("--- Gestion des examens ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Modifier");
            System.out.println("3. Supprimer");
            System.out.println("4. Afficher les examens à venir");
            System.out.println("0. Retour");
            choice = readInteger("Votre choix : ");
            if (inputClosed) {
                return;
            }
            switch (choice) {
                case 1:
                    addExam();
                    pause();
                    break;
                case 2:
                    updateExam();
                    pause();
                    break;
                case 3:
                    removeExam();
                    pause();
                    break;
                case 4:
                    showUpcomingExams();
                    pause();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Choix invalide.");
                    pause();
                    break;
            }
        }
    }

    private void addExam() {
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Ajoutez d'abord une matière.");
            return;
        }
        printList(dataManager.getSubjects(), "Aucune matière enregistrée.");
        String subjectName = readExistingSubjectName("Matière de l'examen : ");
        LocalDate date = readDate("Date (AAAA-MM-JJ) : ", true);
        LocalTime time = readTime("Heure (HH:MM) : ");
        if (inputClosed) {
            return;
        }
        if (dataManager.addExam(subjectName, date, time)) {
            System.out.println("Examen ajouté.");
            invalidatePlanning();
        }
    }

    private void updateExam() {
        if (dataManager.getExams().isEmpty()) {
            System.out.println("Aucun examen à modifier.");
            return;
        }
        printList(dataManager.getExams(), "Aucun examen enregistré.");
        int id = readInteger("Identifiant de l'examen : ");
        Exam exam = dataManager.findExam(id);
        if (exam == null) {
            System.out.println("Examen introuvable.");
            return;
        }
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Aucune matière disponible.");
            return;
        }
        printList(dataManager.getSubjects(), "Aucune matière enregistrée.");
        String subjectName = readExistingSubjectName("Nouvelle matière de l'examen : ");
        LocalDate date = readDate("Nouvelle date (AAAA-MM-JJ) : ", true);
        LocalTime time = readTime("Nouvelle heure (HH:MM) : ");
        if (inputClosed) {
            return;
        }
        if (dataManager.updateExam(id, date, time)) {
            exam.setSubject(dataManager.findSubject(subjectName));
            System.out.println("Examen modifié.");
            invalidatePlanning();
        }
    }

    private void removeExam() {
        if (dataManager.getExams().isEmpty()) {
            System.out.println("Aucun examen à supprimer.");
            return;
        }
        printList(dataManager.getExams(), "Aucun examen enregistré.");
        int id = readInteger("Identifiant de l'examen à supprimer : ");
        if (dataManager.findExam(id) == null) {
            System.out.println("Examen introuvable.");
        } else if (dataManager.removeExam(id)) {
            System.out.println("Examen supprimé.");
            invalidatePlanning();
        }
    }

    private void showUpcomingExams() {
        if (dataManager.getExams().isEmpty()) {
            System.out.println("Aucun examen enregistré.");
            return;
        }
        List<Exam> exams = dataManager.getUpcomingExams();
        if (exams.isEmpty()) {
            System.out.println("Aucun examen à venir.");
            return;
        }
        for (int i = 0; i < exams.size(); i++) {
            Exam exam = exams.get(i);
            System.out.println(exam + " | jours restants : " + exam.getDaysRemaining());
        }
    }

    private void taskMenu() throws FileNotFoundException {
        int choice = -1;
        while (choice != 0 && !inputClosed) {
            clearConsole();
            System.out.println("--- Gestion des tâches ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Modifier");
            System.out.println("3. Supprimer");
            System.out.println("4. Lister");
            System.out.println("5. Rechercher par titre");
            System.out.println("6. Filtrer");
            System.out.println("0. Retour");
            choice = readInteger("Votre choix : ");
            if (inputClosed) {
                return;
            }
            switch (choice) {
                case 1:
                    addTask();
                    pause();
                    break;
                case 2:
                    updateTask();
                    pause();
                    break;
                case 3:
                    removeTask();
                    pause();
                    break;
                case 4:
                    printList(dataManager.getTasks(), "Aucune tâche enregistrée.");
                    pause();
                    break;
                case 5:
                    searchTask();
                    pause();
                    break;
                case 6:
                    if (filterTasks()) {
                        pause();
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Choix invalide.");
                    pause();
                    break;
            }
        }
    }

    private void addTask() {
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Ajoutez d'abord une matière.");
            return;
        }
        printList(dataManager.getSubjects(), "Aucune matière enregistrée.");
        String title = readRequired("Titre : ");
        String description = readRequired("Description : ");
        String subjectName = readExistingSubjectName("Matière : ");
        Subject subject = dataManager.findSubject(subjectName);
        TaskType type = readTaskType();
        LocalDate deadline = readDate("Date limite (AAAA-MM-JJ) : ", true);
        int duration = readPositiveInteger("Durée estimée en heures (> 0) : ");
        int priority = readIntegerInRange("Priorité [1..5] : ", 1, 5);
        if (inputClosed) {
            return;
        }
        if (deadlineAfterExam(subject, deadline)) {
            System.out.println("La date limite ne peut pas être après l'examen de cette matière.");
            return;
        }
        if (dataManager.addTask(title, description, subjectName, type, deadline, duration, priority)) {
            System.out.println("Tâche ajoutée avec le statut A_FAIRE.");
            invalidatePlanning();
        }
    }

    private void updateTask() {
        if (dataManager.getTasks().isEmpty()) {
            System.out.println("Aucune tâche à modifier.");
            return;
        }
        printList(dataManager.getTasks(), "Aucune tâche enregistrée.");
        int id = readInteger("Identifiant de la tâche : ");
        Task task = dataManager.findTask(id);
        if (task == null) {
            System.out.println("Tâche introuvable.");
            return;
        }
        String title = readRequired("Nouveau titre : ");
        String description = readRequired("Nouvelle description : ");
        printList(dataManager.getSubjects(), "Aucune matière enregistrée.");
        String subjectName = readExistingSubjectName("Nouvelle matière : ");
        Subject subject = dataManager.findSubject(subjectName);
        TaskType type = readTaskType();
        LocalDate deadline = readDate("Nouvelle date limite (AAAA-MM-JJ) : ", true);
        int duration = readPositiveInteger("Nouvelle durée estimée en heures (> 0) : ");
        int priority = readIntegerInRange("Nouvelle priorité [1..5] : ", 1, 5);
        TaskStatus status = readTaskStatus();
        if (inputClosed) {
            return;
        }
        if (deadlineAfterExam(subject, deadline)) {
            System.out.println("La date limite ne peut pas être après l'examen de cette matière.");
            return;
        }
        if (dataManager.updateTask(id, title, description, deadline, duration, priority, status)) {
            task.setTypeTache(type);
            task.setSubject(subject);
            System.out.println("Tâche modifiée.");
            invalidatePlanning();
        }
    }

    private void removeTask() {
        if (dataManager.getTasks().isEmpty()) {
            System.out.println("Aucune tâche à supprimer.");
            return;
        }
        printList(dataManager.getTasks(), "Aucune tâche enregistrée.");
        int id = readInteger("Identifiant de la tâche à supprimer : ");
        if (dataManager.findTask(id) == null) {
            System.out.println("Tâche introuvable.");
        } else if (dataManager.removeTask(id)) {
            System.out.println("Tâche supprimée.");
            invalidatePlanning();
        }
    }

    private void searchTask() {
        if (dataManager.getTasks().isEmpty()) {
            System.out.println("Aucune tâche à rechercher.");
            return;
        }
        String query = readRequired("Titre (ou partie du titre) : ").toLowerCase();
        List<Task> matches = new ArrayList<Task>();
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            if (task.getTitle().toLowerCase().contains(query)) {
                matches.add(task);
            }
        }
        printList(matches, "Aucune tâche correspondante.");
    }

    private boolean filterTasks() {
        if (dataManager.getTasks().isEmpty()) {
            System.out.println("Aucune tâche à filtrer.");
            return true;
        }
        clearConsole();
        System.out.println("--- Filtrer les tâches ---");
        System.out.println("1. Par matière");
        System.out.println("2. Par priorité");
        System.out.println("3. Par statut");
        System.out.println("4. Jusqu'à une date limite");
        System.out.println("0. Retour");
        int choice = readInteger("Votre choix : ");
        if (inputClosed || choice == 0) {
            return false;
        }
        List<Task> matches = new ArrayList<Task>();
        switch (choice) {
            case 1:
                if (dataManager.getSubjects().isEmpty()) {
                    System.out.println("Aucune matière enregistrée.");
                    return true;
                }
                String subjectName = readExistingSubjectName("Matière : ");
                matches = dataManager.filterBySubject(subjectName);
                break;
            case 2:
                int priority = readIntegerInRange("Priorité [1..5] : ", 1, 5);
                matches = dataManager.filterByPriority(priority);
                break;
            case 3:
                TaskStatus status = readTaskStatus();
                matches = dataManager.filterByStatus(status);
                break;
            case 4:
                LocalDate deadline = readDate("Afficher les tâches jusqu'au (AAAA-MM-JJ) : ", false);
                matches = dataManager.filterByDeadline(deadline);
                break;
            default:
                System.out.println("Choix invalide.");
                return true;
        }
        if (!inputClosed) {
            printList(matches, "Aucune tâche ne correspond à ce filtre.");
        }
        return true;
    }

    private void availabilityMenu() throws FileNotFoundException {
        int choice = -1;
        while (choice != 0 && !inputClosed) {
            clearConsole();
            System.out.println("--- Disponibilités et planning ---");
            System.out.println("1. Ajouter une disponibilité quotidienne");
            System.out.println("2. Lister les disponibilités");
            System.out.println("3. Réinitialiser les heures restantes");
            System.out.println("4. Supprimer toutes les disponibilités");
            System.out.println("5. Générer le planning");
            System.out.println("6. Consulter le planning par jour");
            System.out.println("7. Consulter le planning par semaine");
            System.out.println("8. Afficher les tâches non planifiées");
            System.out.println("0. Retour");
            choice = readInteger("Votre choix : ");
            if (inputClosed) {
                return;
            }
            switch (choice) {
                case 1:
                    addAvailability();
                    pause();
                    break;
                case 2:
                    printList(availabilities, "Aucune disponibilité enregistrée.");
                    pause();
                    break;
                case 3:
                    resetAvailabilities();
                    pause();
                    break;
                case 4:
                    clearAvailabilities();
                    pause();
                    break;
                case 5:
                    generatePlanning();
                    pause();
                    break;
                case 6:
                    showPlanningForDay();
                    pause();
                    break;
                case 7:
                    showPlanningForWeek();
                    pause();
                    break;
                case 8:
                    showUnplannedTasks();
                    pause();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Choix invalide.");
                    pause();
                    break;
            }
        }
    }

    private void addAvailability() {
        LocalDate date = readDate("Date disponible (AAAA-MM-JJ) : ", true);
        int hours = readIntegerInRange("Maximum d'heures [1..24] : ", 1, 24);
        if (inputClosed) {
            return;
        }
        for (int i = 0; i < availabilities.size(); i++) {
            if (availabilities.get(i).getDate().equals(date)) {
                System.out.println("Une disponibilité existe déjà pour cette date.");
                return;
            }
        }
        availabilities.add(new Availability(date, hours));
        System.out.println("Disponibilité ajoutée.");
        invalidatePlanning();
    }

    private void resetAvailabilities() {
        if (availabilities.isEmpty()) {
            System.out.println("Aucune disponibilité à réinitialiser.");
            return;
        }
        for (int i = 0; i < availabilities.size(); i++) {
            availabilities.get(i).reinitialiser();
        }
        invalidatePlanning();
        System.out.println("Les heures disponibles ont été réinitialisées.");
    }

    private void clearAvailabilities() {
        if (availabilities.isEmpty()) {
            System.out.println("Aucune disponibilité à supprimer.");
            return;
        }
        availabilities.clear();
        invalidatePlanning();
        System.out.println("Toutes les disponibilités ont été supprimées.");
    }

    private void generatePlanning() {
        if (dataManager.getTasks().isEmpty()) {
            System.out.println("Ajoutez d'abord des tâches.");
            return;
        }
        if (availabilities.isEmpty()) {
            System.out.println("Ajoutez d'abord des disponibilités.");
            return;
        }
        planning = studyPlanner.generateSchedule(
                dataManager.getTasks(), dataManager.getExams(), availabilities);
        planningGenerated = true;
        System.out.println("Planning généré :");
        printList(planning, "Aucune séance à planifier.");
        showUnplannedTasks();
    }

    private void showPlanningForDay() {
        if (!requirePlanning()) {
            return;
        }
        LocalDate date = readDate("Jour à consulter (AAAA-MM-JJ) : ", false);
        if (inputClosed) {
            return;
        }
        printList(studyPlanner.getSessionsForDay(planning, date),
                "Aucune séance prévue ce jour-là.");
    }

    private void showPlanningForWeek() {
        if (!requirePlanning()) {
            return;
        }
        LocalDate start = readDate("Premier jour de la semaine (AAAA-MM-JJ) : ", false);
        if (inputClosed) {
            return;
        }
        printList(studyPlanner.getSessionsForWeek(planning, start),
                "Aucune séance prévue pour cette période de 7 jours.");
    }

    private void showUnplannedTasks() {
        if (!planningGenerated) {
            System.out.println("Générez d'abord le planning.");
            return;
        }
        printList(studyPlanner.getUnplannedTasks(), "Toutes les tâches sont planifiées.");
    }

    private boolean requirePlanning() {
        if (!planningGenerated) {
            System.out.println("Générez d'abord le planning.");
            return false;
        }
        if (planning.isEmpty()) {
            System.out.println("Le planning ne contient aucune séance à consulter.");
            return false;
        }
        return true;
    }

    private void showProgress() {
        List<Task> tasks = dataManager.getTasks();
        if (tasks.isEmpty()) {
            System.out.println("Aucune tâche enregistrée.");
        }
        System.out.printf("Progression globale : %.1f %%\n",
                progressTracker.getCompletionRate(tasks));
        System.out.println("À faire : "
                + progressTracker.countByStatus(tasks, TaskStatus.A_FAIRE)
                + " | En cours : "
                + progressTracker.countByStatus(tasks, TaskStatus.EN_COURS)
                + " | Terminées : "
                + progressTracker.countByStatus(tasks, TaskStatus.TERMINEE));
        if (dataManager.getSubjects().isEmpty()) {
            System.out.println("Aucune matière pour les statistiques par matière.");
        } else {
            for (int i = 0; i < dataManager.getSubjects().size(); i++) {
                Subject subject = dataManager.getSubjects().get(i);
                System.out.printf("  %-24s : %.1f %%\n", subject.getName(),
                        progressTracker.getCompletionRateBySubject(tasks, subject));
            }
        }
        List<Task> lateTasks = progressTracker.getLateTasks(tasks);
        System.out.println("Tâches en retard : " + lateTasks.size());
        printList(lateTasks, "Aucune tâche en retard.");
    }

    private void showDashboard() {
        System.out.println("\n=== Tableau de bord : Synthèse complète ===");

        System.out.println("\n--- Prochains examens ---");
        List<Exam> upcomingExams = dataManager.getUpcomingExams();
        if (upcomingExams.isEmpty()) {
            System.out.println("Aucun examen à venir.");
        } else {
            for (int i = 0; i < upcomingExams.size(); i++) {
                System.out.println(upcomingExams.get(i));
            }
        }

        System.out.println("\n--- Tâches prioritaires ---");
        List<Task> priorityTasks = new ArrayList<Task>();
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            if (task.getStatus() != TaskStatus.TERMINEE) {
                priorityTasks.add(task);
            }
        }
        sortTasksByPriority(priorityTasks);
        if (priorityTasks.isEmpty()) {
            System.out.println("Aucune tâche en attente.");
        } else {
            for (int i = 0; i < priorityTasks.size(); i++) {
                Task task = priorityTasks.get(i);
                System.out.printf("%.2f | %s%n",
                        studyPlanner.computeScore(task, dataManager.getExams()), task);
            }
        }

        System.out.println("\n--- Planning du jour ---");
        if (!planningGenerated || planning.isEmpty()) {
            System.out.println("Aucun planning généré.");
        } else {
            LocalDate displayDate = LocalDate.now();
            boolean hasSessionsToday = false;
            List<StudySession> todaySessions =
                    studyPlanner.getSessionsForDay(planning, displayDate);
            if (!todaySessions.isEmpty()) {
                hasSessionsToday = true;
            } else {
                displayDate = planning.get(0).getDate();
                for (int i = 1; i < planning.size(); i++) {
                    if (planning.get(i).getDate().isBefore(displayDate)) {
                        displayDate = planning.get(i).getDate();
                    }
                }
                todaySessions = studyPlanner.getSessionsForDay(planning, displayDate);
            }
            System.out.println("Date : " + displayDate
                    + (hasSessionsToday ? " (aujourd'hui)" : " (première date planifiée)"));
            printList(todaySessions, "Aucune séance prévue pour cette date.");
        }

        System.out.println("\n--- Statistiques de progression ---");
        showProgress();
    }

    private void sortTasksByPriority(List<Task> tasks) {
        for (int i = 1; i < tasks.size(); i++) {
            Task current = tasks.get(i);
            double currentScore = studyPlanner.computeScore(current, dataManager.getExams());
            int position = i - 1;
            while (position >= 0
                    && studyPlanner.computeScore(tasks.get(position), dataManager.getExams())
                            < currentScore) {
                tasks.set(position + 1, tasks.get(position));
                position--;
            }
            tasks.set(position + 1, current);
        }
    }

    private void loadData() throws FileNotFoundException {
        if (!dataFile.exists()) {
            System.out.println("Fichier de données absent : " + dataFile
                    + ". L'application démarre avec des données vides.");
            return;
        }
        Scanner fileScanner = new Scanner(dataFile, "UTF-8");
        int lineNumber = 0;
        while (fileScanner.hasNextLine()) {
            String line = fileScanner.nextLine();
            lineNumber++;
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }
            if (!loadDataLine(splitEscaped(line))) {
                System.out.println("Ligne " + lineNumber + " ignorée : format ou valeur invalide.");
            }
        }
        fileScanner.close();
    }

    private boolean loadDataLine(List<String> fields) {
        if (fields.isEmpty()) {
            return false;
        }
        String recordType = fields.get(0).trim().toUpperCase();
        if (recordType.equals("SUBJECT")) {
            if (fields.size() != 4 || fields.get(1).trim().isEmpty()) {
                return false;
            }
            Double coefficient = parseDouble(fields.get(2));
            DifficultyLevel difficulty = findDifficulty(fields.get(3));
            if (coefficient == null || coefficient.doubleValue() <= 0 || difficulty == null) {
                return false;
            }
            return dataManager.addSubject(fields.get(1), coefficient.doubleValue(), difficulty);
        } else if (recordType.equals("EXAM")) {
            if (fields.size() != 4 || fields.get(1).trim().isEmpty()) {
                return false;
            }
            LocalDate date = parseDate(fields.get(2));
            LocalTime time = parseTime(fields.get(3));
            if (date == null || time == null || date.isBefore(LocalDate.now())) {
                return false;
            }
            return dataManager.addExam(fields.get(1), date, time);
        } else if (recordType.equals("TASK")) {
            if (fields.size() != 9 || fields.get(1).trim().isEmpty()
                    || fields.get(2).trim().isEmpty()) {
                return false;
            }
            LocalDate deadline = parseDate(fields.get(5));
            Integer duration = parseInteger(fields.get(6));
            Integer priority = parseInteger(fields.get(7));
            TaskType type = findTaskType(fields.get(4));
            TaskStatus status = findTaskStatus(fields.get(8));
            Subject subject = dataManager.findSubject(fields.get(3));
            if (deadline == null || duration == null || duration.intValue() <= 0
                    || priority == null || priority.intValue() < 1 || priority.intValue() > 5
                    || type == null || status == null || subject == null
                    || deadlineAfterExam(subject, deadline)) {
                return false;
            }
            Task task = new Task(fields.get(1), fields.get(2), subject, type, deadline,
                    duration.intValue(), priority.intValue());
            task.setStatus(status);
            dataManager.getTasks().add(task);
            return true;
        } else if (recordType.equals("AVAILABILITY")) {
            if (fields.size() != 3) {
                return false;
            }
            LocalDate date = parseDate(fields.get(1));
            Integer hours = parseInteger(fields.get(2));
            if (date == null || hours == null || date.isBefore(LocalDate.now())
                    || hours.intValue() < 1 || hours.intValue() > 24) {
                return false;
            }
            for (int i = 0; i < availabilities.size(); i++) {
                if (availabilities.get(i).getDate().equals(date)) {
                    return false;
                }
            }
            availabilities.add(new Availability(date, hours.intValue()));
            return true;
        }
        return false;
    }

    private void saveData() throws FileNotFoundException {
        File parent = dataFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        PrintWriter writer = new PrintWriter(dataFile);
        writer.println("# Donnees du Smart Study Planner");
        writer.println("# SUBJECT;nom;coefficient;difficulte");
        for (int i = 0; i < dataManager.getSubjects().size(); i++) {
            Subject subject = dataManager.getSubjects().get(i);
            writeRecord(writer, "SUBJECT", subject.getName(),
                    Double.toString(subject.getCoefficient()),
                    subject.getDifficultyLevel().name());
        }
        writer.println("# EXAM;nomMatiere;AAAA-MM-JJ;HH:MM");
        for (int i = 0; i < dataManager.getExams().size(); i++) {
            Exam exam = dataManager.getExams().get(i);
            writeRecord(writer, "EXAM", exam.getSubject().getName(),
                    exam.getDate().toString(), exam.getTime().toString());
        }
        writer.println("# TASK;titre;description;nomMatiere;type;AAAA-MM-JJ;duree;priorite;statut");
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            writeRecord(writer, "TASK", task.getTitle(), task.getDescription(),
                    task.getSubject().getName(), task.getTypeTache().name(),
                    task.getDeadline().toString(), Integer.toString(task.getEstimatedDuration()),
                    Integer.toString(task.getPriority()), task.getStatus().name());
        }
        writer.println("# AVAILABILITY;AAAA-MM-JJ;maxHeures");
        for (int i = 0; i < availabilities.size(); i++) {
            Availability availability = availabilities.get(i);
            writeRecord(writer, "AVAILABILITY", availability.getDate().toString(),
                    Integer.toString(availability.getMaxHeures()));
        }
        writer.flush();
        if (writer.checkError()) {
            System.out.println("Erreur lors de l'écriture du fichier de données.");
        } else {
            System.out.println("Données sauvegardées dans " + dataFile + ".");
        }
        writer.close();
    }

    private void writeRecord(PrintWriter writer, String... fields) {
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                writer.print(';');
            }
            writer.print(escapeField(fields[i]));
        }
        writer.println();
    }

    private List<String> splitEscaped(String line) {
        List<String> fields = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (escaped) {
                field.append(character);
                escaped = false;
            } else if (character == '\\') {
                escaped = true;
            } else if (character == ';') {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(character);
            }
        }
        if (escaped) {
            field.append('\\');
        }
        fields.add(field.toString());
        return fields;
    }

    private String escapeField(String value) {
        return value.replace("\\", "\\\\").replace(";", "\\;");
    }

    private Double parseDouble(String text) {
        Scanner valueScanner = new Scanner(text.trim());
        valueScanner.useLocale(Locale.US);
        if (!valueScanner.hasNextDouble()) {
            valueScanner.close();
            return null;
        }
        double value = valueScanner.nextDouble();
        boolean hasMore = valueScanner.hasNext();
        valueScanner.close();
        if (hasMore || Double.isInfinite(value) || Double.isNaN(value)) {
            return null;
        }
        return Double.valueOf(value);
    }

    private Integer parseInteger(String text) {
        Scanner valueScanner = new Scanner(text.trim());
        if (!valueScanner.hasNextInt()) {
            valueScanner.close();
            return null;
        }
        int value = valueScanner.nextInt();
        boolean hasMore = valueScanner.hasNext();
        valueScanner.close();
        if (hasMore) {
            return null;
        }
        return Integer.valueOf(value);
    }

    private LocalDate parseDate(String text) {
        if (text == null || !text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        int year = Integer.parseInt(text.substring(0, 4));
        int month = Integer.parseInt(text.substring(5, 7));
        int day = Integer.parseInt(text.substring(8, 10));
        if (month < 1 || month > 12 || day < 1 || day > 31) {
            return null;
        }
        int daysInMonth = 31;
        if (month == 4 || month == 6 || month == 9 || month == 11) {
            daysInMonth = 30;
        } else if (month == 2) {
            daysInMonth = 28;
            if (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) {
                daysInMonth = 29;
            }
        }
        if (day > daysInMonth) {
            return null;
        }
        return LocalDate.parse(text);
    }

    private LocalTime parseTime(String text) {
        if (text == null || !text.matches("\\d{2}:\\d{2}")) {
            return null;
        }
        int hour = Integer.parseInt(text.substring(0, 2));
        int minute = Integer.parseInt(text.substring(3, 5));
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            return null;
        }
        return LocalTime.parse(text);
    }

    private DifficultyLevel findDifficulty(String value) {
        for (int i = 0; i < DifficultyLevel.values().length; i++) {
            if (DifficultyLevel.values()[i].name().equalsIgnoreCase(value.trim())) {
                return DifficultyLevel.values()[i];
            }
        }
        return null;
    }

    private TaskType findTaskType(String value) {
        for (int i = 0; i < TaskType.values().length; i++) {
            if (TaskType.values()[i].name().equalsIgnoreCase(value.trim())) {
                return TaskType.values()[i];
            }
        }
        return null;
    }

    private TaskStatus findTaskStatus(String value) {
        for (int i = 0; i < TaskStatus.values().length; i++) {
            if (TaskStatus.values()[i].name().equalsIgnoreCase(value.trim())) {
                return TaskStatus.values()[i];
            }
        }
        return null;
    }

    private boolean deadlineAfterExam(Subject subject, LocalDate deadline) {
        for (int i = 0; i < dataManager.getExams().size(); i++) {
            Exam exam = dataManager.getExams().get(i);
            if (exam.getSubject() == subject && deadline.isAfter(exam.getDate())) {
                return true;
            }
        }
        return false;
    }

    private String readExistingSubjectName(String prompt) {
        String name = readRequired(prompt);
        while (!inputClosed && dataManager.findSubject(name) == null) {
            System.out.println("Cette matière n'existe pas. Choisissez une matière affichée.");
            printList(dataManager.getSubjects(), "Aucune matière enregistrée.");
            name = readRequired(prompt);
        }
        return name;
    }

    private void invalidatePlanning() {
        planningGenerated = false;
        planning = new ArrayList<StudySession>();
    }

    private void printList(List<?> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println(items.get(i));
        }
    }

    private int readInteger(String prompt) {
        while (!inputClosed) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            }
            if (!scanner.hasNextLine()) {
                inputClosed = true;
                return 0;
            }
            scanner.nextLine();
            System.out.println("Saisissez un nombre entier valide.");
        }
        return 0;
    }

    private int readPositiveInteger(String prompt) {
        int value = readInteger(prompt);
        while (!inputClosed && value <= 0) {
            System.out.println("La valeur doit être supérieure à 0.");
            value = readInteger(prompt);
        }
        return value;
    }

    private int readIntegerInRange(String prompt, int minimum, int maximum) {
        int value = readInteger(prompt);
        while (!inputClosed && (value < minimum || value > maximum)) {
            System.out.println("La valeur doit être comprise entre "
                    + minimum + " et " + maximum + ".");
            value = readInteger(prompt);
        }
        return value;
    }

    private double readPositiveDouble(String prompt) {
        while (!inputClosed) {
            System.out.print(prompt);
            scanner.useLocale(Locale.US);
            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                scanner.nextLine();
                if (value > 0 && !Double.isInfinite(value) && !Double.isNaN(value)) {
                    return value;
                }
            }
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            } else {
                inputClosed = true;
                return 0;
            }
            System.out.println("Saisissez un coefficient strictement positif.");
        }
        return 0;
    }

    private String readRequired(String prompt) {
        String value = readLine(prompt).trim();
        while (!inputClosed && value.isEmpty()) {
            System.out.println("Cette valeur ne peut pas être vide.");
            value = readLine(prompt).trim();
        }
        return value;
    }

    private LocalDate readDate(String prompt, boolean disallowPast) {
        LocalDate date = null;
        while (!inputClosed && date == null) {
            String input = readLine(prompt).trim();
            date = parseDate(input);
            if (date == null) {
                System.out.println("Format ou date invalide. Utilisez AAAA-MM-JJ.");
            } else if (disallowPast && date.isBefore(LocalDate.now())) {
                System.out.println("La date ne peut pas être antérieure à aujourd'hui.");
                date = null;
            }
        }
        if (date == null) {
            return LocalDate.now();
        }
        return date;
    }

    private LocalTime readTime(String prompt) {
        LocalTime time = null;
        while (!inputClosed && time == null) {
            String input = readLine(prompt).trim();
            time = parseTime(input);
            if (time == null) {
                System.out.println("Format ou heure invalide. Utilisez HH:MM.");
            }
        }
        if (time == null) {
            return LocalTime.MIDNIGHT;
        }
        return time;
    }

    private DifficultyLevel readDifficulty() {
        System.out.println("Choisissez la difficulté :");
        for (int i = 0; i < DifficultyLevel.values().length; i++) {
            System.out.println((i + 1) + ". " + DifficultyLevel.values()[i]);
        }
        int choice = readIntegerInRange("Votre choix : ", 1, DifficultyLevel.values().length);
        if (inputClosed) {
            return DifficultyLevel.values()[0];
        }
        return DifficultyLevel.values()[choice - 1];
    }

    private TaskType readTaskType() {
        System.out.println("Choisissez le type de tâche :");
        for (int i = 0; i < TaskType.values().length; i++) {
            System.out.println((i + 1) + ". " + TaskType.values()[i]);
        }
        int choice = readIntegerInRange("Votre choix : ", 1, TaskType.values().length);
        if (inputClosed) {
            return TaskType.values()[0];
        }
        return TaskType.values()[choice - 1];
    }

    private TaskStatus readTaskStatus() {
        System.out.println("Choisissez le statut :");
        for (int i = 0; i < TaskStatus.values().length; i++) {
            System.out.println((i + 1) + ". " + TaskStatus.values()[i]);
        }
        int choice = readIntegerInRange("Votre choix : ", 1, TaskStatus.values().length);
        if (inputClosed) {
            return TaskStatus.values()[0];
        }
        return TaskStatus.values()[choice - 1];
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            inputClosed = true;
            return "";
        }
        return scanner.nextLine();
    }

    private void clearConsole() {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }

    private void pause() {
        if (inputClosed) {
            return;
        }
        System.out.print("Appuyez sur Entrée pour continuer...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        } else {
            inputClosed = true;
        }
    }
}
