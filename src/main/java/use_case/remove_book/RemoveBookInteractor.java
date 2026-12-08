package use_case.remove_book;

import entity.ReadingList;

import java.io.IOException;

public class RemoveBookInteractor implements RemoveBookInputBoundary {
    private final RemoveBookDataAccessInterface dataAccessObject;
    private final RemoveBookOutputBoundary presenter;

    public RemoveBookInteractor(
            RemoveBookDataAccessInterface dataAccessObject,
            RemoveBookOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(RemoveBookInputData inputData) {
        String bookId = inputData.getBookId();

        if (bookId == null || bookId.isBlank()) {
            presenter.prepareFailView("No valid book selected.");
            return;
        }

        try {ReadingList readingList = dataAccessObject.load();

            if (!readingList.removeBook(bookId)) {
                presenter.prepareFailView("Book not found in reading list.");
                return;
            }

            dataAccessObject.save(readingList);
            RemoveBookOutputData outputData = new RemoveBookOutputData(readingList.getBooks());
            presenter.prepareSuccessView(outputData);
        } catch (IOException e) {
            presenter.prepareFailView("Unable to access reading list.");
        }
    }
}
