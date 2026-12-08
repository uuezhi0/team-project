package use_case.save_book;

import entity.Book;

import  java.util.ArrayList;
import java.util.List;

public class SaveBookOutputData {
    private final Book book;
    private final List<Book> books;

    public SaveBookOutputData(Book book, List<Book> books) {
        this.book = book;
        this.books = new ArrayList<>(books);
    }

    public Book getSavedBook() {
        return book;
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }
}
