package use_case.remove_book;

public interface RemoveBookOutputBoundary {
    void prepareSuccessView(RemoveBookOutputData outputData);
    void prepareFailView(String errorMessage);
}
