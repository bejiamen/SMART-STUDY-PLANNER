package tn.isgt.studyplanner.model;

/** Niveau de difficulté d'une matière, 
 * encoding les  difficulte avec un poids . */
public enum DifficultyLevel {
    FAIBLE(1),
    MOYENNE(2),
    ELEVEE(3);

    private final int weight;          // poids lezmou ykoun fix il faut pas modifier d ou final

    DifficultyLevel(int weight) {     //constructeur
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}