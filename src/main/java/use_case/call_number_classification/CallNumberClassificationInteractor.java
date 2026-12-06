package use_case.call_number_classification;

import entity.Classification;
import java.util.ArrayList;
import java.util.List;

public class CallNumberClassificationInteractor {
    private final List<Classification> classifications;

    public CallNumberClassificationInteractor(List<Classification> classifications) {
        this.classifications = classifications;
    }

    public List<Classification> findMatches(String prefix, double number){
        List<Classification> matches = new ArrayList<>();

        for (Classification classification : classifications){
            if (classification.matches(prefix, number)){
                matches.add(classification);
            }
        }
        return matches;
    }

}
