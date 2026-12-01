package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReadingListTest {

    private ReadingList readingList;
    private Book book;

    @BeforeEach
    void setUp() {
        readingList = new ReadingList();

        book = new Book(
                "",
                "",
                "",
                ""
        );
    }

    @Test
    void testInitialEmpty() {
        assert readingList.getBooks().isEmpty();
    }

    @Test
    void testAddBook() {
        readingList.addBook(book);
        assert readingList.getBooks().size() == 1;
    }

    // TODO: add more tests later!
}
