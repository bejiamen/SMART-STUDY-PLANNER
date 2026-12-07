package tn.isgt.studyplanner.model;

import java.time.LocalDate;

/** Représente une tâche académique. Hérite de AcademicItem (id + matière). */
public class Task extends AcademicItem {

    private String title;
    private String description;
    private TaskType typeTache;
    private LocalDate deadline;
    private int estimatedDuration;
    private int priority;
    private TaskStatus status;

    public Task(String title, String description, Subject subject, TaskType typeTache,
                LocalDate deadline, int estimatedDuration, int priority) {
        super(subject);                      // toujours en première ligne
        this.title = title;
        this.description = description;
        this.typeTache = typeTache;
        this.deadline = deadline;
        this.estimatedDuration = estimatedDuration;
        this.priority = priority;
        this.status = TaskStatus.A_FAIRE;    // toute nouvelle tâche commence "à faire"
    }

    /** Redéfinition de la méthode abstraite : la date qui compte est la date limite. */
    public LocalDate getDate() { return deadline; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskType getTypeTache() { return typeTache; }
    public void setTypeTache(TaskType typeTache) { this.typeTache = typeTache; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public int getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(int h) { this.estimatedDuration = h; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public boolean isDone() {
        return status == TaskStatus.TERMINEE;
    }

    public String toString() {
        return "#" + getId() + " " + title
             + " [" + getSubject().getName() + "]"
             + " | " + typeTache
             + " | avant le " + deadline
             + " | " + estimatedDuration + "h"
             + " | priorité " + priority
             + " | " + status;
    }
}