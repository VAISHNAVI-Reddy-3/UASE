
package policy;

import model.Applicant;
import java.util.List;

public interface ScoringPolicy {
    void apply(List<Applicant> applicants) throws Exception;
}