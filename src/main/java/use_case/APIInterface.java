package use_case;

import app.APITitleState;
import app.APITopicState;
import entity.Book;

import java.util.List;

public interface APIInterface {

  List<Book> get(String title, int numRecords);

  default APIInterface changeState(boolean searchByTitle) {
    if(searchByTitle) {
      return new APITitleState();
    }
    return new APITopicState();
  }


}
