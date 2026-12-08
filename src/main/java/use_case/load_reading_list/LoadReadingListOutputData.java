package use_case.load_reading_list;

import entity.Book;

import java.util.ArrayList;
import java.util.List;

public class LoadReadingListOutputData {
    private final List<Book> books;

    public LoadReadingListOutputData(List<Book> books) {
        this.books = new ArrayList<>(books);
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }
}
