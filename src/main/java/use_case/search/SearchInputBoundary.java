package use_case.search;

import use_case.APIInterface;

public interface SearchInputBoundary {

  void execute(SearchInputData searchInputData);

  void setTopicAPI(APIInterface api);

  void setTitleAPI(APIInterface api);
}
