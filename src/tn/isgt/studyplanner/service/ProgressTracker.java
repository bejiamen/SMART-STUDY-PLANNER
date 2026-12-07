package tn.isgt.studyplanner.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tn.isgt.studyplanner.model.*;

/** Statistiques de progression : taux de complétion, comptage par état, retards. */
public class ProgressTracker {

    /** Pourcentage de tâches terminées sur toutes les tâches (0 à 100). */
    public double getCompletionRate(List<Task> tasks) {
        if (tasks.isEmpty()) return 0;                       // évite la division par 0
        int done = countByStatus(tasks, TaskStatus.TERMINEE);
        return 100.0 * done / tasks.size();
    }

    /** Pourcentage de tâches terminées pour une seule matière. */
    public double getCompletionRateBySubject(List<Task> tasks, Subject s) {
        int total = 0;
        int done = 0;
        for (Task t : tasks) {
            if (t.getSubject() == s) {
                total++;
                if (t.isDone()) done++;
            }
        }
        if (total == 0) return 0;
        return 100.0 * done / total;
    }

    /** Nombre de tâches dans un état donné (A_FAIRE, EN_COURS, TERMINEE). */
    public int countByStatus(List<Task> tasks, TaskStatus status) {
        int count = 0;
        for (Task t : tasks) {
            if (t.getStatus() == status) count++;
        }
        return count;
    }

    /** Tâches dont la date limite est dépassée et qui ne sont pas terminées. */
    public List<Task> getLateTasks(List<Task> tasks) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (!t.isDone() && t.getDeadline().isBefore(LocalDate.now())) result.add(t);
        }
        return result;
    }
}