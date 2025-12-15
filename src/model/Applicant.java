
package model;

public abstract class Applicant {

    // Basic applicant fields
    public String id;
    public String name;
    public String category;

    public double marks10;
    public double marks12;
    public double entranceScore;
    public double extracurricular;

    // Final score after applying weights
    private double finalScore;

    public Applicant(String id, String name, String category,
                     double m10, double m12, double ent, double extra) {

        this.id = id;
        this.name = name;
        this.category = category;

        this.marks10 = m10;
        this.marks12 = m12;
        this.entranceScore = ent;
        this.extracurricular = extra;
    }

    // Setter for finalScore (GeneralPolicy will set this)
    public void setFinalScore(double finalScore) {
        this.finalScore = finalScore;
    }

    // Getter for finalScore (QuotaPolicy + Engine use this)
    public double getFinalScore() {
        return finalScore;
    }

    
    public String getCategory() {
        return category;
    }
}