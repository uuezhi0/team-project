package data_access;

import entity.Book;
import entity.ReadingList;
import use_case.save_book.SaveBookDataAccessInterface;

public class InMemoryReadingListDataAccessObject
        implements SaveBookDataAccessInterface {
    private ReadingList readingList = new ReadingList();

    @Override
    public ReadingList load() {
        ReadingList copy = new ReadingList();
        for (Book book : readingList.getBooks()) {
            copy.addBook(book);
        }
        return copy;
    }

    @Override
    public void save(ReadingList readingList) {
        this.readingList = new ReadingList();
        for (Book book : readingList.getBooks()) {
            this.readingList.addBook(book);
        }
    }
}
