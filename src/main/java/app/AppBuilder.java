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

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    private SearchView searchView;
    private SearchViewModel searchViewModel;

    private ClassificationView classificationView;
    private ClassificationViewModel classificationViewModel;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }


    public AppBuilder addSearchView() {
        searchViewModel = new SearchViewModel();
        searchView = new SearchView(searchViewModel);
        cardPanel.add(searchView, SearchViewModel.VIEW_NAME);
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

        return this;
    }

    public AppBuilder addClassificationUseCase() {
        try {
            ClassificationCsvReader reader = new ClassificationCsvReader();
            CallNumberClassificationInteractor interactor =
                    new CallNumberClassificationInteractor(reader);
            ClassificationOutputBoundary presenter =
                    new ClassificationPresenter(classificationViewModel);
            ClassificationInputBoundary useCase =
                    new ClassificationUseCase(interactor, presenter);
            classificationView.setController(new ClassificationController(useCase));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load classifications.csv", exception);
        }
        return this;
    }

    private void showView(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }


    public JFrame build() {
        final JFrame application = new JFrame("Shelf Finder");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton searchButton = new JButton("Search books");
        JButton classificationButton = new JButton("Classification Explorer");

        searchButton.addActionListener(
                event -> showView(SearchViewModel.VIEW_NAME)
        );

        classificationButton.addActionListener(
                event -> showView(ClassificationViewModel.VIEW_NAME)
        );

        navigation.add(searchButton);
        navigation.add(classificationButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(navigation, BorderLayout.NORTH);
        mainPanel.add(cardPanel, BorderLayout.CENTER);

        application.add(mainPanel);

        showView(SearchViewModel.VIEW_NAME);

        return application;
    }





}
