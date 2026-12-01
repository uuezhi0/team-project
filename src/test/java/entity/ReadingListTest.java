package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
        assertTrue(readingList.getBooks().isEmpty());
    }

    @Test
    void testContainsExistingBook() {
        readingList.addBook(book1);

        assertTrue(readingList.containsBook(book1.getId()));
    }

    @Test
    void testContainsNonExistingBook() {
        readingList.addBook(book1);

        assertFalse(readingList.containsBook(book2.getId()));
    }

    @Test
    void testAddBook() {
        assertTrue(readingList.addBook(book1));

        assertEquals(1, readingList.getBooks().size());
        assertEquals(book1, readingList.getBooks().get(0));
    }

    @Test
    void testAddMultipleBooks() {
        assertTrue(readingList.addBook(book1));
        assertTrue(readingList.addBook(book2));

        assertEquals(2,readingList.getBooks().size());
        assertEquals(book1, readingList.getBooks().get(0));
        assertEquals(book2, readingList.getBooks().get(1));
    }

    @Test
    void testAddExistingBook() {
        readingList.addBook(book1);

        assertFalse(readingList.addBook(book1));
        assertEquals(1, readingList.getBooks().size());
    }

    @Test
    void testAddBookWithExistingId() {
        Book duplicateBook = new Book(
                book1.getId(),
                "The catcher in the rye / J.D. Salinger.",
                book1.getAuthor(),
                book1.getCallNumber()
        );

        readingList.addBook(book1);

        assertFalse(readingList.addBook(duplicateBook));
        assertEquals(1, readingList.getBooks().size());

        // TODO: check if this test is redundant
    }

    @Test
    void testRemoveFromEmptyList() {
        assertTrue(readingList.getBooks().isEmpty());
        assertFalse(readingList.removeBook(book1.getId()));
    }

    @Test
    void testRemoveExistingBook() {
        readingList.addBook(book1);
        assertEquals(1, readingList.getBooks().size());

        assertTrue(readingList.removeBook(book1.getId()));
        assertTrue(readingList.getBooks().isEmpty());
    }

    @Test
    void testRemoveNonExistingBook() {
        readingList.addBook(book1);
        assertFalse(readingList.removeBook(book2.getId()));
        assertEquals(1, readingList.getBooks().size());
        assertEquals(book1, readingList.getBooks().get(0));
    }

    @Test
    void testRemoveBookFromMultiple() {
        readingList.addBook(book1);
        readingList.addBook(book2);

        assertEquals(2, readingList.getBooks().size());
        assertTrue(readingList.removeBook(book1.getId()));

        assertEquals(1, readingList.getBooks().size());
        assertEquals(book2, readingList.getBooks().get(0));
    }

    @Test
    void testGetBooksReturnsCopy() {
        // ensures when classes call getBooks method that reading list is not modified.
        readingList.addBook(book1);
        readingList.getBooks().clear();

        assertEquals(1, readingList.getBooks().size());
        assertEquals(book1, readingList.getBooks().get(0));
    }
}
