package use_case.load_reading_list;

import entity.ReadingList;

import java.io.IOException;

public class LoadReadingListInteractor
        implements LoadReadingListInputBoundary {
    private final LoadReadingListDataAccessInterface dataAccessObject;
    private final LoadReadingListOutputBoundary presenter;

    public LoadReadingListInteractor(
            LoadReadingListDataAccessInterface dataAccessObject,
            LoadReadingListOutputBoundary presenter
    ) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        try {
            // DAO returns empty list if no saved file exists
            // e.g. on first launch
            ReadingList readingList = dataAccessObject.load();

            LoadReadingListOutputData outputData =
                    new LoadReadingListOutputData(readingList.getBooks());

            presenter.prepareSuccessView(outputData);
        } catch (IOException e) {
            presenter.prepareFailView("Unable to load reading list.");
        }
    }
}
