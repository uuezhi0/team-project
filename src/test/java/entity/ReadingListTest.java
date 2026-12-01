package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

public class ReadingListTest {

    private ReadingList readingList;
    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {
        readingList = new ReadingList();

        book1 = new Book(
                "991106313108406196",
                "The catcher in the rye / J.D. Salinger.",
                "Salinger, J. D. (Jerome David), 1919-2010",
                "PS3537 .A426 C3 2001"
        );

        book2 = new Book(
                "991106739388006196",
                "The catcher in the rye / J.D. Salinger.",
                "Salinger, J. D. (Jerome David), 1919-2010, author,",
                "PS3537 .A426 C3 1951"
        );
    }

    @Test
    void testInitialEmpty() {
        assert readingList.getBooks().isEmpty();
    }

    @Test
    void testContainsExistingBook() {
        readingList.addBook(book1);

        assert readingList.containsBook(book1.getId());
    }

    @Test
    void testContainsNonExistingBook() {
        readingList.addBook(book1);

        assert !readingList.containsBook(book2.getId());
    }

    @Test
    void testAddBook() {
        readingList.addBook(book1);

        assert readingList.getBooks().size() == 1;
        assert readingList.getBooks().get(0).equals(book1);
    }

    @Test
    void testAddMultipleBooks() {
        readingList.addBook(book1);
        readingList.addBook(book2);

        assert readingList.getBooks().size() == 2;
        assert readingList.getBooks().get(0).equals(book1);
        assert readingList.getBooks().get(1).equals(book2);
    }

    @Test
    void testAddExistingBook() {
        readingList.addBook(book1);

        assert !readingList.addBook(book1);
        assert readingList.getBooks().size() == 1;
    }

    @Test
    void testAddBookWithExistingId() {
        Book duplicateBook = new Book(
                book1.getId(),
                book1.getTitle(),
                book1.getAuthor(),
                book1.getCallNumber()
        );

        readingList.addBook(book1);

        assert !readingList.addBook(duplicateBook);
        assert readingList.getBooks().size() == 1;

        // TODO: check if this test is redundant
    }

    @Test
    void testRemoveFromEmptyList() {
        assert readingList.getBooks().isEmpty();
        assert !readingList.removeBook(book1.getId());
    }

    @Test
    void testRemoveExistingBook() {
        readingList.addBook(book1);
        assert readingList.getBooks().size() == 1;

        readingList.removeBook(book1.getId());
        assert readingList.getBooks().isEmpty();
    }

    @Test
    void testRemoveNonExistingBook() {
        readingList.addBook(book1);
        assert !readingList.removeBook(book2.getId());
        assert readingList.getBooks().size() == 1;
        assert readingList.getBooks().get(0).equals(book1);
    }

    @Test
    void testRemoveBookFromMultiple() {
        readingList.addBook(book1);
        readingList.addBook(book2);

        assert readingList.getBooks().size() == 2;
        assert readingList.removeBook(book1.getId());

        assert readingList.getBooks().size() == 1;
        assert readingList.getBooks().get(0).equals(book2);
    }

    // TODO: convert to JUnit assertions
}
