package use_case.search;

public class SearchInputData {
  private String topic;
  private String numRecords;
  private boolean searchByTitle;

  public SearchInputData(String topic, String numRecords, boolean searchByTitle) {

    this.topic = topic;
    this.numRecords = numRecords;
    this.searchByTitle = searchByTitle;
  }

  public String getTopic() {
    return topic;
  }

  public String getNumRecords() {
    return numRecords;
  }

  public boolean getSearchByTitle() {
    return searchByTitle;
  }
}
