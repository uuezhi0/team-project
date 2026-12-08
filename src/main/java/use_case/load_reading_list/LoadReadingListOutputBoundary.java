package use_case.load_reading_list;

public interface LoadReadingListOutputBoundary {
    void prepareSuccessView(LoadReadingListOutputData outputData);
    void prepareFailView(String errorMessage);
}
