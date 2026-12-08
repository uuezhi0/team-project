package use_case.search;

import entity.Book;
import use_case.APIInterface;

import java.util.List;

public class SearchInteractor implements SearchInputBoundary {
  private SearchOutputBoundary searchPresenter;
  private APIInterface topicAPI;
  private APIInterface titleAPI;

  public SearchInteractor(
      SearchOutputBoundary searchPresenter, APIInterface topicApi, APIInterface titleApi) {

    this.searchPresenter = searchPresenter;
    this.topicAPI = topicApi;
    this.titleAPI = titleApi;
  }

  public void execute(SearchInputData searchInputData) {
    if (searchInputData.getTopic().isEmpty()) {
      searchPresenter.prepareFailView("Enter a topic to search!");
    } else {
      try {
        int numRecords = Integer.parseInt(searchInputData.getNumRecords());
        if (numRecords <= 0) {
          searchPresenter.prepareFailView("Number of records must be at least one.");
          return;
        }
        if (numRecords > 10) {
          searchPresenter.prepareFailView("Number of records must be at most 10.");
          return;
        }
        APIInterface api = searchInputData.getSearchByTitle() ? titleAPI : topicAPI;

        List<Book> books = api.get((searchInputData.getTopic()), numRecords);
        if (books == null) {
          searchPresenter.prepareFailView("Unable to retrieve books. Try again.");
          return;
        }
        if (books.isEmpty()) {
          searchPresenter.prepareFailView("No books found in Robarts. Try another topic.");
          return;
        }

        final SearchOutputData searchOutputData = new SearchOutputData(books);
        searchPresenter.prepareSuccessView(searchOutputData);
      } catch (NumberFormatException e) {
        searchPresenter.prepareFailView("Number of records must be an integer.");
      }
    }
  }

  public void setTopicAPI(APIInterface api) {
    this.topicAPI = api;
  }

  public void setTitleAPI(APIInterface api) {
    this.titleAPI = api;
  }
}
