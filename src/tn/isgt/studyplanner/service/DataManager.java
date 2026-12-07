package tn.isgt.studyplanner.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.studyplanner.model.*;   


public class DataManager {

    private List<Subject> subjects = new ArrayList<>();
    private List<Exam> exams = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();
// GETTERS FOR THE MODELS
    public List<Subject> getSubjects() { return subjects; }
    public List<Exam> getExams() { return exams; }
    public List<Task> getTasks() { return tasks; }

    // =====================================================
    //                     SUBJECTS(RELATED_FUNCTIONS)
    // =====================================================

    public Subject findSubject(String name) {
        for (Subject s : subjects) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }
  


    public boolean addSubject(String name, double coef, DifficultyLevel diff) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Erreur : le nom est obligatoire.");
            return false;
        }
        if (coef <= 0) {
            System.out.println("Erreur : le coefficient doit être positif.");
            return false;
        }
        if (findSubject(name) != null) {
            System.out.println("Erreur : la matière " + name + " existe déjà.");
            return false;
        }
        subjects.add(new Subject(name, coef, diff));
        return true;
    }

    public boolean updateSubject(String oldName, String newName, double coef, DifficultyLevel diff) {
        Subject s = findSubject(oldName);
        if (s == null) {
            System.out.println("Erreur : matière introuvable.");
            return false;
        }
        // nouveau nom déjà pris par une AUTRE matière ?
        Subject other = findSubject(newName);
        if (other != null && other != s) {
            System.out.println("Erreur : le nom " + newName + " est déjà utilisé.");
            return false;
        }
        if (coef <= 0) {
            System.out.println("Erreur : le coefficient doit être positif.");
            return false;
        }
        s.setName(newName);
        s.setCoefficient(coef);
        s.setDifficultyLevel(diff);
        return true;
    }

    public boolean removeSubject(String name) {
        Subject s = findSubject(name);
        if (s == null) return false;
        // on supprime aussi ses examens et tâches, sinon ils pointeraient vers une matière disparue
        exams.removeIf(e -> e.getSubject() == s);
        tasks.removeIf(t -> t.getSubject() == s);
        return subjects.remove(s);
    }

    // =====================================================
    //                     EXAMENS
    // =====================================================

    public Exam findExam(int id) {
        for (Exam e : exams) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    public boolean addExam(String subjectName, LocalDate date, LocalTime time) {
        Subject s = findSubject(subjectName);
        if (s == null) {
            System.out.println("Erreur : matière " + subjectName + " introuvable.");
            return false;
        }
        if (date == null || date.isBefore(LocalDate.now())) {
            System.out.println("Erreur : date d'examen invalide ou passée.");
            return false;
        }
        if (time == null) {
            System.out.println("Erreur : l'heure est obligatoire.");
            return false;
        }
        exams.add(new Exam(s, date, time));
        return true;
    }

    public boolean updateExam(int id, LocalDate date, LocalTime time) {
        Exam e = findExam(id);
        if (e == null) {
            System.out.println("Erreur : examen introuvable.");
            return false;
        }
        if (date == null || date.isBefore(LocalDate.now())) {
            System.out.println("Erreur : date invalide ou passée.");
            return false;
        }
        e.setDate(date);
        e.setTime(time);
        return true;
    }

    public boolean removeExam(int id) {
        return exams.removeIf(e -> e.getId() == id);
    }

    /** TRIE LES EXAMS PAR DATES */
    public List<Exam> getUpcomingExams() {
        List<Exam> result = new ArrayList<>();
        for (Exam e : exams) {
            if (e.isUpcoming()) result.add(e);
        }
        result.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return result;
    }

    // =====================================================
    //                     TÂCHES
    // =====================================================

    public Task findTask(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) return t;
        }
        return null;
    }

    public boolean addTask(String title, String description, String subjectName,
                           TaskType type, LocalDate deadline, int duration, int priority) {
        if (!checkTask(title, deadline, duration, priority)) return false;
        Subject s = findSubject(subjectName);
        if (s == null) {
            System.out.println("Erreur : matière " + subjectName + " introuvable.");
            return false;
        }
        tasks.add(new Task(title, description, s, type, deadline, duration, priority));
        return true;
    }

    public boolean updateTask(int id, String title, String description,
                              LocalDate deadline, int duration, int priority, TaskStatus status) {
        Task t = findTask(id);
        if (t == null) {
            System.out.println("Erreur : tâche introuvable.");
            return false;
        }
        if (!checkTask(title, deadline, duration, priority)) return false;
        t.setTitle(title);
        t.setDescription(description);
        t.setDeadline(deadline);
        t.setEstimatedDuration(duration);
        t.setPriority(priority);
        t.setStatus(status);
        return true;
    }

    public boolean removeTask(int id) {
        return tasks.removeIf(t -> t.getId() == id);
    }

    /** Contrôle de saisie commun à l'ajout et à la modification (évite de répéter le code). */
    private boolean checkTask(String title, LocalDate deadline, int duration, int priority) {
        if (title == null || title.trim().isEmpty()) {
            System.out.println("Erreur : le titre est obligatoire.");
            return false;
        }
        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            System.out.println("Erreur : date limite invalide ou passée.");
            return false;
        }
        if (duration <= 0) {
            System.out.println("Erreur : la durée doit être positive.");
            return false;
        }
        if (priority < 1 || priority > 5) {
            System.out.println("Erreur : la priorité doit être entre 1 et 5.");
            return false;
        }
        return true;
    }

    // ----- Filtres -----

    public List<Task> filterBySubject(String subjectName) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getSubject().getName().equalsIgnoreCase(subjectName)) result.add(t);
        }
        return result;
    }

    public List<Task> filterByPriority(int priority) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getPriority() == priority) result.add(t);
        }
        return result;
    }

    public List<Task> filterByStatus(TaskStatus status) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getStatus() == status) result.add(t);
        }
        return result;
    }

    public List<Task> filterByDeadline(LocalDate limit) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.getDeadline().isAfter(limit)) result.add(t);
        }
        return result;
    }
}