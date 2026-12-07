package tn.isgt.studyplanner.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Classe mère abstraite commune à Exam et Task : id automatique, matière, jours restants. */
public abstract class AcademicItem {

    private static int counter = 1;   // compteur partagé : 1, 2, 3...

    private int id;
    private Subject subject;          // relation vers la matière

    public AcademicItem(Subject subject) {
        this.id = counter++;
        this.subject = subject;
    }

    public int getId() { return id; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    /** Chaque fille indique la date qui compte (date d'examen ou date limite). */
    public abstract LocalDate getDate();

    /** Nombre de jours entre aujourd'hui et getDate(). Écrit une seule fois pour Exam et Task. */
    public long getDaysRemaining() {
        return ChronoUnit.DAYS.between(LocalDate.now(), getDate());
    }
}