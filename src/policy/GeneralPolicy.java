package policy;

import model.Applicant;
import java.util.*;

public class GeneralPolicy implements ScoringPolicy {

    private Map<String, Double> weights;

    public GeneralPolicy(Map<String, Double> weights) {
        this.weights = weights;
    }

    @Override
    public void apply(List<Applicant> applicants) {

        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        // Step 1: Find global min and max among all applicant scores
        for (Applicant a : applicants) {

            double localMin = Math.min(Math.min(a.marks10, a.marks12),
                                       Math.min(a.entranceScore, a.extracurricular));

            double localMax = Math.max(Math.max(a.marks10, a.marks12),
                                       Math.max(a.entranceScore, a.extracurricular));

            min = Math.min(min, localMin);
            max = Math.max(max, localMax);
        }

        double range = max - min;
        if (range == 0) range = 1; // avoid divide-by-zero

        // Step 2: Normalize and compute weighted score
        for (Applicant a : applicants) {

            double n10  = (a.marks10        - min) / range;
            double n12  = (a.marks12        - min) / range;
            double nent = (a.entranceScore  - min) / range;
            double next = (a.extracurricular- min) / range;

            // Load weights
            Double w1 = weights.get("score1");
            Double w2 = weights.get("score2");
            Double w3 = weights.get("score3");
            Double w4 = weights.get("score4");

            // Validation
            if (w1 == null || w2 == null || w3 == null || w4 == null) {
                throw new RuntimeException(
                    "Missing weights in weights.cfg! Required keys:\n" +
                    "score1=value\nscore2=value\nscore3=value\nscore4=value"
                );
            }

            // Compute final weighted score
            double finalScore =
                    (n10  * w1) +
                    (n12  * w2) +
                    (nent * w3) +
                    (next * w4);

            // Store inside Applicant
            a.setFinalScore(finalScore);
        }
    }
}