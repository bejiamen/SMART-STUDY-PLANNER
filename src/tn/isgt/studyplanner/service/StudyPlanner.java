package tn.isgt.studyplanner.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.studyplanner.model.*;

/** Génère le planning de révision à partir des tâches, examens et disponibilités. */
public class StudyPlanner {

    private List<Task> unplannedTasks = new ArrayList<>();   // étape 6 : tâches impossibles à planifier

    public List<Task> getUnplannedTasks() { return unplannedTasks; }

    // =====================================================
    //            MÉTHODE PRINCIPALE : LES 6 ÉTAPES
    // =====================================================

    public List<StudySession> generateSchedule(List<Task> tasks, List<Exam> exams,
                                              List<Availability> availabilities) {
        unplannedTasks.clear();                                  // on repart de zéro
        for (Availability a : availabilities) a.reinitialiser();

        List<Task> pending = filterPendingTasks(tasks);          // 1. tâches non terminées
        sortByScore(pending, exams);                             // 2 + 3. score puis tri décroissant
        return assign(pending, availabilities);                  // 4 + 5 + 6. affectation
    }

    // =====================================================
    //            ÉTAPE 1 : FILTRER
    // =====================================================

    private List<Task> filterPendingTasks(List<Task> tasks) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.isDone()) result.add(t);
        }
        return result;
    }

    // =====================================================
    //            ÉTAPE 2 : SCORE DE PRIORITÉ
    // =====================================================

    /** Plus le score est grand, plus la tâche doit être planifiée tôt. */
    public double computeScore(Task t, List<Exam> exams) {
        // date de référence = la plus proche entre la date limite et l'examen de la matière
        LocalDate ref = t.getDeadline();
        LocalDate exam = findNearestExamDate(t.getSubject(), exams);
        if (exam != null && exam.isBefore(ref)) ref = exam;

        long days = ChronoUnit.DAYS.between(LocalDate.now(), ref);
        if (days < 1) days = 1;                                  // évite la division par 0

        double urgency    = 100.0 / days;                        // proche = fort
        double difficulty = t.getSubject().getDifficultyLevel().getWeight();  // 1 à 3
        double coef       = t.getSubject().getCoefficient();
        double priority   = t.getPriority();                     // 1 à 5

        return 4 * urgency + 2 * difficulty + 1.5 * coef + priority;
    }

    /** Date du prochain examen de cette matière, ou null s'il n'y en a pas. */
    private LocalDate findNearestExamDate(Subject s, List<Exam> exams) {
        LocalDate nearest = null;
        for (Exam e : exams) {
            if (e.getSubject() == s && e.isUpcoming()) {
                if (nearest == null || e.getDate().isBefore(nearest)) nearest = e.getDate();
            }
        }
        return nearest;
    }

    // =====================================================
    //            ÉTAPE 3 : TRI DÉCROISSANT
    // =====================================================

    private void sortByScore(List<Task> tasks, List<Exam> exams) {
        // comme qsort : b avant a => ordre décroissant
        tasks.sort((a, b) -> Double.compare(computeScore(b, exams), computeScore(a, exams)));
    }

    // =====================================================
    //            ÉTAPES 4, 5, 6 : AFFECTATION
    // =====================================================

    private List<StudySession> assign(List<Task> tasks, List<Availability> availabilities) {
        List<StudySession> sessions = new ArrayList<>();
        availabilities.sort((a, b) -> a.getDate().compareTo(b.getDate()));   // du plus tôt au plus tard

        for (Task t : tasks) {
            // étape 5 : vérifier AVANT de placer qu'il reste assez de temps avant la date limite
            if (freeHoursBefore(t.getDeadline(), availabilities) < t.getEstimatedDuration()) {
                unplannedTasks.add(t);                           // étape 6 : on ne gaspille pas d'heures
                continue;
            }

            int remaining = t.getEstimatedDuration();            // heures encore à placer

            for (Availability a : availabilities) {
                if (remaining == 0) break;                       // tâche entièrement placée
                if (a.getDate().isAfter(t.getDeadline())) break; // trop tard pour cette tâche
                if (a.getDate().isBefore(LocalDate.now())) continue; // jour déjà passé
                if (!a.aDuTemps()) continue;                     // jour plein

                int h = Math.min(remaining, a.getHeuresRestantes());
                a.consommerHeures(h);                            // étape 5 : jamais au-delà de la limite
                sessions.add(new StudySession(t, a.getDate(), h));
                remaining -= h;
            }

            if (remaining > 0) unplannedTasks.add(t);            // étape 6
        }
        return sessions;
    }

    /** Total des heures encore libres entre aujourd'hui et la date limite. */
    private int freeHoursBefore(LocalDate deadline, List<Availability> availabilities) {
        int total = 0;
        for (Availability a : availabilities) {
            if (!a.getDate().isBefore(LocalDate.now()) && !a.getDate().isAfter(deadline)) {
                total += a.getHeuresRestantes();
            }
        }
        return total;
    }

    // =====================================================
    //            AFFICHAGE PAR JOUR / SEMAINE
    // =====================================================

    public List<StudySession> getSessionsForDay(List<StudySession> sessions, LocalDate day) {
        List<StudySession> result = new ArrayList<>();
        for (StudySession s : sessions) {
            if (s.getDate().equals(day)) result.add(s);
        }
        return result;
    }

    /** Séances du jour "start" jusqu'à start + 6 jours. */
    public List<StudySession> getSessionsForWeek(List<StudySession> sessions, LocalDate start) {
        LocalDate end = start.plusDays(6);
        List<StudySession> result = new ArrayList<>();
        for (StudySession s : sessions) {
            if (!s.getDate().isBefore(start) && !s.getDate().isAfter(end)) result.add(s);
        }
        return result;
    }
}