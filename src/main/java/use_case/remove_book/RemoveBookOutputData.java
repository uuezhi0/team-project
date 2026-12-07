package use_case.remove_book;

import entity.Book;

import java.util.ArrayList;
import java.util.List;

public class RemoveBookOutputData {
    private final List<Book> books;

    public RemoveBookOutputData(List<Book> books) {
        this.books = new ArrayList<>(books);
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }
}
