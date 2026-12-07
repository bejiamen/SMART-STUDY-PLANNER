package tn.isgt.studyplanner.model;

public class Subject {
    private String name;
    private double coefficient;
    private DifficultyLevel difficultyLevel;

    public Subject(String name, double coefficient, DifficultyLevel difficultyLevel) {
        this.name = name;
        this.coefficient = coefficient;
        this.difficultyLevel = difficultyLevel;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    public DifficultyLevel getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(DifficultyLevel d) { this.difficultyLevel = d; }

    public String toString() {
        return name + " | coef " + coefficient + " | difficulté " + difficultyLevel;
    }
}