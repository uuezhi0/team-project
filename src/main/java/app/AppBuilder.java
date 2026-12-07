package app;

import data_access.ClassificationCsvReader;
import interface_adapter.ViewManagerModel;
import interface_adapter.call_number_classification.ClassificationController;
import interface_adapter.call_number_classification.ClassificationPresenter;
import interface_adapter.call_number_classification.ClassificationViewModel;
import interface_adapter.search.SearchController;
import interface_adapter.search.SearchPresenter;
import interface_adapter.search.SearchViewModel;
import use_case.APIInterface;
import use_case.call_number_classification.CallNumberClassificationInteractor;
import use_case.call_number_classification.ClassificationInputBoundary;
import use_case.call_number_classification.ClassificationOutputBoundary;
import use_case.call_number_classification.ClassificationUseCase;
import use_case.search.SearchInputBoundary;
import use_case.search.SearchInteractor;
import use_case.search.SearchOutputBoundary;
import view.ClassificationView;
import view.SearchView;
import view.ViewManager;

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

    private FindFloorView findFloorView;
    private FindFloorViewModel findFloorViewModel;

    private ClassificationView classificationView;
    private ClassificationViewModel classificationViewModel;

    // Read classifications.csv once and share it between Classification Explorer and Find in Robarts
    private ClassificationCsvReader classificationReader;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSearchView() {
        searchViewModel = new SearchViewModel();
        searchView = new SearchView(searchViewModel);
        cardPanel.add(searchView, SearchViewModel.VIEW_NAME);
        navigationBar.addLink(SearchViewModel.VIEW_NAME, SearchViewModel.VIEW_NAME);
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

        return application;
    }

}
