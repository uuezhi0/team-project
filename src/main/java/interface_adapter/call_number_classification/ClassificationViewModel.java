package interface_adapter.call_number_classification;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the text displayed on the classification screen.
 */
public class ClassificationViewModel {
    public static final String VIEW_NAME = "Explain Call Number";

    private String message = "Enter a call number to find its subjects.";
    private List<String> classifications = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public String getMessage() {
        return message;
    }

    public List<String> getClassifications() {
        return new ArrayList<>(classifications);
    }

    /**
     * Changes the displayed results and tells the view to refresh.
     */
    public void update(List<String> classifications, String message) {
        this.classifications = new ArrayList<>(classifications);
        this.message = message;
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
