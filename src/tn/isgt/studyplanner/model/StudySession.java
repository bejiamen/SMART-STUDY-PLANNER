package tn.isgt.studyplanner.model;

import java.time.LocalDate;

/** Une séance de révision générée par le planificateur. */
public class StudySession {

    private Task tache;        
    private LocalDate date;    
    private int duree;          
    //CONSTRUCT
    public StudySession(Task tache, LocalDate date, int duree) {
        this.tache = tache;
        this.date = date;
        this.duree = duree;
    }
//GETTERS
    public Task getTache() { return tache; }
    public LocalDate getDate() { return date; }
    public int getDuree() { return duree; }

    public String toString() {
        return date + " | " + duree + "h | " + tache.getTitle()
             + " [" + tache.getSubject().getName() + "]";
    }
}