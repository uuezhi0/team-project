package use_case.save_book;

import entity.Book;

public class SaveBookInputData {
    private final Book book;

    public SaveBookInputData(Book book) {
        this.book = book;
    }

    public Book getBook() {
        return book;
    }
}
