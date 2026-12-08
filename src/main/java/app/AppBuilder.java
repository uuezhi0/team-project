package app;

import data_access.ClassificationCsvReader;
import data_access.FileReadingListDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.reading_list.ReadingListViewModel;
import interface_adapter.load_reading_list.LoadReadingListController;
import interface_adapter.load_reading_list.LoadReadingListPresenter;
import interface_adapter.save_book.SaveBookController;
import interface_adapter.save_book.SaveBookPresenter;
import interface_adapter.call_number_classification.ClassificationController;
import interface_adapter.call_number_classification.ClassificationPresenter;
import interface_adapter.call_number_classification.ClassificationViewModel;
import interface_adapter.search.SearchController;
import interface_adapter.search.SearchPresenter;
import interface_adapter.search.SearchViewModel;
import interface_adapter.remove_book.RemoveBookController;
import interface_adapter.remove_book.RemoveBookPresenter;

import use_case.APIInterface;
import use_case.load_reading_list.LoadReadingListDataAccessInterface;
import use_case.load_reading_list.LoadReadingListInputBoundary;
import use_case.load_reading_list.LoadReadingListInteractor;
import use_case.load_reading_list.LoadReadingListOutputBoundary;
import use_case.call_number_classification.CallNumberClassificationInteractor;
import use_case.call_number_classification.ClassificationInputBoundary;
import use_case.call_number_classification.ClassificationOutputBoundary;
import use_case.call_number_classification.ClassificationUseCase;
import use_case.search.SearchInputBoundary;
import use_case.search.SearchInteractor;
import use_case.search.SearchOutputBoundary;
import use_case.save_book.SaveBookDataAccessInterface;
import use_case.save_book.SaveBookInputBoundary;
import use_case.save_book.SaveBookInteractor;
import use_case.save_book.SaveBookOutputBoundary;
import use_case.remove_book.RemoveBookDataAccessInterface;
import use_case.remove_book.RemoveBookInputBoundary;
import use_case.remove_book.RemoveBookInteractor;
import use_case.remove_book.RemoveBookOutputBoundary;
import view.ClassificationView;
import view.SearchView;
import view.ViewManager;
import view.ReadingListView;

import data_access.CsvFloorDataAccessObject;
import interface_adapter.find_floor.FindFloorController;
import interface_adapter.find_floor.FindFloorPresenter;
import interface_adapter.find_floor.FindFloorViewModel;
import use_case.call_number_classification.ClassificationDataAccessInterface;
import use_case.find_floor.FindFloorDataAccessInterface;
import use_case.find_floor.FindFloorInputBoundary;
import use_case.find_floor.FindFloorInteractor;
import use_case.find_floor.FindFloorOutputBoundary;
import view.FindFloorView;
import view.NavigationBar;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
    private final NavigationBar navigationBar = new NavigationBar(viewManagerModel);

    private SearchView searchView;
    private SearchViewModel searchViewModel;
    private ReadingListView readingListView;
    private ReadingListViewModel readingListViewModel;

    // Shared between reading list use cases to access same persistent JSON file.
    private final FileReadingListDataAccessObject readingListDataAccessObject =
            new FileReadingListDataAccessObject("reading_list.json");

    private FindFloorView findFloorView;
    private FindFloorViewModel findFloorViewModel;

    private ClassificationView classificationView;
    private ClassificationViewModel classificationViewModel;

    // Read classifications.csv once and share it between Classification Explorer and Find in Robarts
    private ClassificationCsvReader classificationReader;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    /**
     * Creates reading list view and registers it with
     * existing CardLayout nav system.
     *
     * Required to be called before addSearchView() as both
     * views share same ReadingListViewModel.
     */
    public AppBuilder addReadingListView() {
        readingListViewModel = new ReadingListViewModel();

        readingListView = new ReadingListView(
                readingListViewModel,
                viewManagerModel
        );

        cardPanel.add(readingListView, ReadingListViewModel.VIEW_NAME);

        return this;
    }


    public AppBuilder addSearchView() {
        searchViewModel = new SearchViewModel();

        // Share ReadingListViewModel with Search View to
        // display feedback when books are saved from search results.
        searchView = new SearchView(
                searchViewModel,
                readingListViewModel,
                viewManagerModel);

        cardPanel.add(searchView, SearchViewModel.VIEW_NAME);
        navigationBar.addLink(SearchViewModel.VIEW_NAME, SearchViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Connects components of Save Book use case and adds its
     * controller into SearchView.
     */
    public AppBuilder addSaveBookUseCase() {
        // Reuse shared reading list DAO.
        final SaveBookDataAccessInterface dataAccessObject = readingListDataAccessObject;

        final SaveBookOutputBoundary saveBookOutputBoundary =
                new SaveBookPresenter(readingListViewModel);
        final SaveBookInputBoundary saveBookInteractor =
                new SaveBookInteractor(
                        dataAccessObject,
                        saveBookOutputBoundary
                );

        SaveBookController saveBookController = new SaveBookController(saveBookInteractor);
        searchView.setSaveBookController(saveBookController);

        return this;
    }

    /**
     * Connect components of Remove Book use case and adds its
     * controller into ReadingListView.
     */
    public AppBuilder addRemoveBookUseCase() {
        final RemoveBookDataAccessInterface dataAccessObject = readingListDataAccessObject;

        final RemoveBookOutputBoundary removeBookOutputBoundary =
                new RemoveBookPresenter(readingListViewModel);
        final RemoveBookInputBoundary removeBookInteractor =
                new RemoveBookInteractor(
                        dataAccessObject,
                        removeBookOutputBoundary
                );

        RemoveBookController removeBookController = new RemoveBookController(removeBookInteractor);
        readingListView.setRemoveBookController(removeBookController);

        return this;
    }

    public AppBuilder addLoadReadingListUseCase() {
        final LoadReadingListDataAccessInterface dataAccessObject = readingListDataAccessObject;

        final LoadReadingListOutputBoundary loadReadingListOutputBoundary =
                new LoadReadingListPresenter(readingListViewModel);
        final LoadReadingListInputBoundary loadReadingListInteractor =
                new LoadReadingListInteractor(
                        dataAccessObject,
                        loadReadingListOutputBoundary
                );

        LoadReadingListController loadReadingListController =
                new LoadReadingListController(loadReadingListInteractor);

        // Restore saved books before app is displayed
        loadReadingListController.execute();

        return this;
    }

    public AppBuilder addSearchUseCase() {
        final SearchOutputBoundary searchOutputBoundary = new SearchPresenter(viewManagerModel, searchViewModel);
        final APIInterface topicApi = new APITopicState();
        final APIInterface titleApi = new APITitleState();
        final SearchInputBoundary searchInteractor = new SearchInteractor(searchOutputBoundary, topicApi, titleApi);

        SearchController searchController = new SearchController(searchInteractor);
        searchView.setSearchController(searchController);
        return this;
    }

    public AppBuilder addClassificationView() {
        classificationViewModel = new ClassificationViewModel();
        classificationView = new ClassificationView(classificationViewModel);

        cardPanel.add(classificationView, ClassificationViewModel.VIEW_NAME);
        navigationBar.addLink(ClassificationViewModel.VIEW_NAME, ClassificationViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addClassificationUseCase() {
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(getClassificationReader());
        ClassificationOutputBoundary presenter = new ClassificationPresenter(classificationViewModel);
        ClassificationInputBoundary useCase = new ClassificationUseCase(interactor, presenter);
        classificationView.setController(new ClassificationController(useCase));
        return this;
    }

    public AppBuilder addFindFloorView() {
        findFloorViewModel = new FindFloorViewModel();
        findFloorView = new FindFloorView(findFloorViewModel);
        cardPanel.add(findFloorView, FindFloorViewModel.VIEW_NAME);
        navigationBar.addLink(FindFloorViewModel.VIEW_NAME, FindFloorViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addFindFloorUseCase() {
        final FindFloorOutputBoundary findFloorOutputBoundary =
                new FindFloorPresenter(viewManagerModel, findFloorViewModel);
        final FindFloorDataAccessInterface floorDataAccess = new CsvFloorDataAccessObject();

        // The Library of Congress classes, so made-up classes like DY aren't placed on a floor
        final ClassificationDataAccessInterface classifications = getClassificationReader();

        final FindFloorInputBoundary findFloorInteractor =
                new FindFloorInteractor(floorDataAccess, classifications, findFloorOutputBoundary);

        final FindFloorController findFloorController = new FindFloorController(findFloorInteractor);
        findFloorView.setFindFloorController(findFloorController);
        return this;
    }

    /**
     * Returns the classifications reader, loading classifications.csv the first time it's needed.
     */
    private ClassificationCsvReader getClassificationReader() {
        if (classificationReader == null) {
            try {
                classificationReader = new ClassificationCsvReader();
            } catch (IOException e) {
                throw new IllegalStateException("Could not load classifications.csv", e);
            }
        }
        return classificationReader;
    }


    public JFrame build() {
        final JFrame application = new JFrame("Shelf Finder");

        application.setDefaultCloseOperation(
                WindowConstants.EXIT_ON_CLOSE
        );

        application.add(navigationBar, BorderLayout.NORTH);
        application.add(cardPanel, BorderLayout.CENTER);

        viewManagerModel.setState(SearchViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        // Inform user if saved reading list could not be restored
        String errorMessage =
                readingListViewModel.getReadingListState().getErrorMessage();

        if (errorMessage != null) {
            JOptionPane.showMessageDialog(application, errorMessage);
        }

        return application;
    }




}
