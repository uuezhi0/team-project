package use_case.save_book;

import entity.Book;
import entity.ReadingList;

import java.io.IOException;

public class SaveBookInteractor implements SaveBookInputBoundary {
    private final SaveBookDataAccessInterface dataAccessObject;
    private final SaveBookOutputBoundary presenter;

    public SaveBookInteractor(SaveBookDataAccessInterface dataAccessObject, SaveBookOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(SaveBookInputData inputData) {

        // check if book is selected
        Book book = inputData.getBook();
        if (book == null) {
            presenter.prepareFailView("Please select a book.");
            return;
        }

        // valid ID required for duplicate detection/removal
        if (book.getId() == null || book.getId().isBlank()) {
            presenter.prepareFailView("Cannot save a book without an ID.");
            return;
        }

        try {
            // retrieve reading list
            ReadingList readingList = dataAccessObject.load();

            // attempt to add book
            if (!readingList.addBook(book)) {
                presenter.prepareFailView("This book is already saved.");
                return;
            }

            // persist updated reading list
            dataAccessObject.save(readingList);

            // prepare success view after save
            SaveBookOutputData outputData = new SaveBookOutputData(book, readingList.getBooks());
            presenter.prepareSuccessView(outputData);
        }  catch (IOException e) {
            presenter.prepareFailView("Unable to access reading list.");
        }
    }
}
