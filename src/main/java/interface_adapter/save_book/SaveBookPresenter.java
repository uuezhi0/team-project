package interface_adapter.save_book;

import interface_adapter.reading_list.ReadingListViewModel;
import use_case.save_book.SaveBookOutputBoundary;
import use_case.save_book.SaveBookOutputData;

public class SaveBookPresenter implements SaveBookOutputBoundary {
    private final ReadingListViewModel readingListViewModel;

    public SaveBookPresenter(ReadingListViewModel readingListViewModel) {
        this.readingListViewModel = readingListViewModel;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        this.readingListViewModel.getReadingListState().setErrorMessage(errorMessage);
        this.readingListViewModel.getReadingListState().setSuccessMessage(null);
        this.readingListViewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(SaveBookOutputData saveBookOutputData) {
        this.readingListViewModel.getReadingListState().setErrorMessage(null);
        this.readingListViewModel.getReadingListState().setSuccessMessage("Book saved successfully!");
        this.readingListViewModel.setBooks(saveBookOutputData.getBooks());
        this.readingListViewModel.notifyStateChanged();
    }
}
