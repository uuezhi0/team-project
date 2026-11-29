package use_case.search;

import app.API;

public interface SearchInputBoundary {

    void execute(SearchInputData searchInputData);
    void setAPI(API api);
}
