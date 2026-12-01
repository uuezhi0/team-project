package use_case.search;

import entity.Book;

import java.util.List;

public interface APIInterface {

    List<Book> getByTitle(String title, int numRecords);
    List<Book> getByTopic(String topic, int numRecords);
}
