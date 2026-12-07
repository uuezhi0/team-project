package interface_adapter.remove_book;

import use_case.remove_book.RemoveBookInputBoundary;
import use_case.remove_book.RemoveBookInputData;
import use_case.remove_book.RemoveBookOutputBoundary;

public class RemoveBookController {
    private final RemoveBookInputBoundary removeBookInteractor;

    public RemoveBookController(RemoveBookInputBoundary removeBookInteractor) {
        this.removeBookInteractor = removeBookInteractor;
    }

    public void execute(String bookId) {
        RemoveBookInputData inputData = new RemoveBookInputData(bookId);
        removeBookInteractor.execute(inputData);
    }
}
