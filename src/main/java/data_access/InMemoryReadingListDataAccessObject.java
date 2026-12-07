package data_access;

import entity.Book;
import entity.ReadingList;
import use_case.save_book.SaveBookDataAccessInterface;
import use_case.remove_book.RemoveBookDataAccessInterface;
import use_case.load_reading_list.LoadReadingListDataAccessInterface;

public class InMemoryReadingListDataAccessObject
        implements SaveBookDataAccessInterface,
                   RemoveBookDataAccessInterface,
                   LoadReadingListDataAccessInterface {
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
