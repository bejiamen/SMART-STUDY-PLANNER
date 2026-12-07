package tn.isgt.studyplanner.model;

import java.time.LocalDate;


public class Availability {

    private LocalDate date;
    private int maxHeures;         // nb hours that can be used for study on this day
    private int heuresRestantes;    
    // constructor
    public Availability(LocalDate date, int maxHeures) {  
        this.date = date;
        this.maxHeures = maxHeures;
        this.heuresRestantes = maxHeures;   
    } 
    // getters
    public LocalDate getDate() { return date; }
    public int getMaxHeures() { return maxHeures; }
    public int getHeuresRestantes() { return heuresRestantes; }

    // to do minus for the nb hours rested 
    public boolean consommerHeures(int h) {
        if (h <= 0 || h > heuresRestantes) {
            return false;
        }
        heuresRestantes -= h;
        return true;
    }

   
    public boolean aDuTemps() {
        return heuresRestantes > 0;
    }

    public void reinitialiser() {
        heuresRestantes = maxHeures;
    }

    public String toString() {
        return date + " : " + heuresRestantes + "h libres sur " + maxHeures + "h";
    }
}