package use_case.save_book;

public interface SaveBookOutputBoundary {
    void prepareSuccessView(SaveBookOutputData outputData);
    void prepareFailView(String errorMessage);
}
