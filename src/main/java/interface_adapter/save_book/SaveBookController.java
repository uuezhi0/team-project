package interface_adapter.save_book;

import entity.Book;
import use_case.save_book.SaveBookInputBoundary;
import use_case.save_book.SaveBookInputData;

public class SaveBookController {
    private final SaveBookInputBoundary saveBookInteractor;

    public SaveBookController(SaveBookInputBoundary saveBookInteractor) {
        this.saveBookInteractor = saveBookInteractor;
    }

    public void execute(Book book) {
        SaveBookInputData inputData = new SaveBookInputData(book);
        saveBookInteractor.execute(inputData);
    }
}
