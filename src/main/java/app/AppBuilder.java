package app;

import data_access.FileReadingListDataAccessObject;

import interface_adapter.ViewManagerModel;
import interface_adapter.reading_list.ReadingListViewModel;
import interface_adapter.load_reading_list.LoadReadingListController;
import interface_adapter.load_reading_list.LoadReadingListPresenter;
import interface_adapter.save_book.SaveBookController;
import interface_adapter.save_book.SaveBookPresenter;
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

import view.ReadingListView;
import view.SearchView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    private SearchView searchView;
    private SearchViewModel searchViewModel;
    private ReadingListView readingListView;
    private ReadingListViewModel readingListViewModel;

    // Shared between reading list use cases to access same persistent JSON file.
    private final FileReadingListDataAccessObject readingListDataAccessObject =
            new FileReadingListDataAccessObject("reading_list.json");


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
        final APIInterface api = new API();
        final SearchInputBoundary searchInteractor = new SearchInteractor(searchOutputBoundary, api);

        SearchController searchController = new SearchController(searchInteractor);
        searchView.setSearchController(searchController);
        return this;

    }


    public JFrame build() {
        final JFrame application = new JFrame("Shelf Finder");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setSize(2000, 1500);
        application.revalidate();

        application.add(cardPanel);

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
