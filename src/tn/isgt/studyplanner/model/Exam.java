package tn.isgt.studyplanner.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** Représente un examen d'une matière. Hérite de AcademicItem (id + matière). */
public class Exam extends AcademicItem {

    private LocalDate date;
    private LocalTime time;

    public Exam(Subject subject, LocalDate date, LocalTime time) {
        super(subject);               // la mère gère l'id et la matière
        this.date = date;
        this.time = time;
    }

    /** Redéfinition de la méthode abstraite : la date qui compte est celle de l'examen. */
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    /** true si l'examen n'est pas encore passé. */
    public boolean isUpcoming() {
        return !date.isBefore(LocalDate.now());
    }

    public String toString() {
        return "#" + getId() + " " + getSubject().getName()
             + " le " + date + " à " + time
             + " (J-" + getDaysRemaining() + ")";
    }
}