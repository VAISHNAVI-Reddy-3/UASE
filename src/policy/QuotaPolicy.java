
package policy;

import model.Applicant;
import java.util.*;
import java.util.stream.Collectors;

public class QuotaPolicy implements ScoringPolicy {

    private Map<String, Integer> quotas;

    public QuotaPolicy(Map<String, Integer> quotas) {
        this.quotas = quotas;
    }

    @Override
    public void apply(List<Applicant> applicants) {

        // Group applicants by category
        Map<String, List<Applicant>> grouped =
                applicants.stream().collect(Collectors.groupingBy(a -> a.category));

        // Clear the original list so filtered applicants can be added back
        applicants.clear();

        // For each category, apply quota
        for (String cat : grouped.keySet()) {

            List<Applicant> list = grouped.get(cat);

            int allowed = quotas.getOrDefault(cat, Integer.MAX_VALUE);

            // Sort applicants by finalScore (highest first) and limit to quota
            List<Applicant> selected = list.stream()
                    .sorted((a, b) -> Double.compare(b.getFinalScore(), a.getFinalScore()))
                    .limit(allowed)
                    .collect(Collectors.toList());

            // Add selected applicants back to main list
            applicants.addAll(selected);
        }
    }
}