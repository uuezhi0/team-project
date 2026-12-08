package data_access;

import entity.Book;
import entity.ReadingList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FileReadingListDataAccessObjectTest {
    // creates temporary directory for testing
    @TempDir
    Path tempDir;

    private Path filePath;
    private FileReadingListDataAccessObject dataAccessObject;
    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {
        filePath = tempDir.resolve("reading_list.json");
        dataAccessObject = new FileReadingListDataAccessObject(
                filePath.toString()
        );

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

    // first-launch scenario
    @Test
    void testLoadNonExistingFile() throws IOException {
        ReadingList readingList = dataAccessObject.load();

        assertTrue(readingList.getBooks().isEmpty());
        assertFalse(Files.exists(filePath));
    }

    @Test
    void testLoadInvalidFile() throws IOException {
        Files.writeString(filePath, "Invalid JSON");

        assertThrows(IOException.class, () -> dataAccessObject.load());
    }

    @Test
    void testLoadBookMissingId() throws IOException {
        // JSON syntax missing required ID attribute
        Files.writeString(filePath, "[{\"title\":\"Test Book\"}]");

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccessObject.load()
        );

        assertEquals("Invalid reading list JSON.", exception.getMessage());
    }

    @Test
    void testLoadBookBlankId() throws IOException {
        Files.writeString(filePath, "[{\"id\":\"\",\"title\":\"Test Book\"}]");

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccessObject.load()
        );

        assertEquals("Invalid Book ID in reading list.", exception.getMessage());
    }

    @Test
    void testLoadBookNullId() throws IOException {
        Files.writeString(filePath, "[{\"id\":null,\"title\":\"Test Book\"}]");

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccessObject.load()
        );

        assertEquals("Invalid reading list JSON.", exception.getMessage());
    }

    @Test
    void testSaveEmptyReadingList() throws IOException {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        dataAccessObject.save(readingList);

        ReadingList emptyReadingList = new ReadingList();
        dataAccessObject.save(emptyReadingList);

        assertTrue(dataAccessObject.load().getBooks().isEmpty());
    }

    @Test
    void testSaveLoadBook() throws IOException {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        dataAccessObject.save(readingList);

        assertTrue(Files.exists(filePath));

        ReadingList loadedReadingList = dataAccessObject.load();

        assertEquals(1, loadedReadingList.getBooks().size());

        Book loadedBook = loadedReadingList.getBooks().get(0);

        assertEquals(book1.getId(), loadedBook.getId());
        assertEquals(book1.getTitle(), loadedBook.getTitle());
        assertEquals(book1.getAuthor(), loadedBook.getAuthor());
        assertEquals(book1.getCallNumber(), loadedBook.getCallNumber());
    }

    // verify JSON array correctly stores and preserves order of books
    @Test
    void testSaveMultipleBooks() throws IOException {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        readingList.addBook(book2);
        dataAccessObject.save(readingList);
        ReadingList loadedReadingList = dataAccessObject.load();

        assertEquals(2, loadedReadingList.getBooks().size());
        assertEquals(book1.getId(), loadedReadingList.getBooks().get(0).getId());
        assertEquals(book2.getId(), loadedReadingList.getBooks().get(1).getId());
    }

    @Test
    void testSaveBookNullId() {
        Book book = new Book(
                null,
                book1.getTitle(),
                book1.getAuthor(),
                book1.getCallNumber()
        );

        ReadingList readingList = new ReadingList();
        readingList.addBook(book);

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccessObject.save(readingList)
        );

        assertEquals("Cannot save book without ID.", exception.getMessage());
        assertFalse(Files.exists(filePath));
    }

    @Test
    void testSaveBookBlankId() {
        Book book = new Book(
                "",
                book1.getTitle(),
                book1.getAuthor(),
                book1.getCallNumber()
        );

        ReadingList readingList = new ReadingList();
        readingList.addBook(book);

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccessObject.save(readingList)
        );

        assertEquals("Cannot save book without ID.", exception.getMessage());
        assertFalse(Files.exists(filePath));
    }

    @Test
    void testSaveBookNoAuthor() throws IOException {
        Book book = new Book(
                "991106172039906196",
                "3rd International Workshop on MOS-IRS and Ocean Colour",
                null,
                "GC177.6 .I58 1999"
        );

        ReadingList readingList = new ReadingList();
        readingList.addBook(book);
        dataAccessObject.save(readingList);

        ReadingList loadedReadingList = dataAccessObject.load();

        assertEquals(1, loadedReadingList.getBooks().size());

        Book loadedBook = loadedReadingList.getBooks().get(0);

        assertEquals(book.getId(), loadedBook.getId());
        assertEquals(book.getTitle(), loadedBook.getTitle());
        assertNull(loadedBook.getAuthor());
        assertEquals(book.getCallNumber(), loadedBook.getCallNumber());
    }

    // verifies compatibility with reading list files creased before missing authors
    // were explicitly stored as JSON null
    @Test
    void testSaveBookNoAuthorKey () throws IOException {
        Files.writeString(filePath,
                "[{\"id\":\"991106172039906196\","
                        + "\"title\":\"3rd International Workshop on MOS-IRS and Ocean Colour\","
                        + "\"callNumber\":\"GC177.6 .I58 1999\"}]");

        ReadingList loadedReadingList = dataAccessObject.load();

        assertEquals(1, loadedReadingList.getBooks().size());
        assertNull(loadedReadingList.getBooks().get(0).getAuthor());
    }

    @Test
    void testSaveBookMissingAttributes() throws IOException {
        Book book = new Book(
                "test-id",
                null,
                null,
                null
        );

        ReadingList readingList = new ReadingList();
        readingList.addBook(book);
        dataAccessObject.save(readingList);

        ReadingList loadedReadingList = dataAccessObject.load();

        assertEquals(1, loadedReadingList.getBooks().size());

        Book loadedBook = loadedReadingList.getBooks().get(0);

        assertEquals(book.getId(), loadedBook.getId());
        assertNull(loadedBook.getTitle());
        assertNull(loadedBook.getAuthor());
        assertNull(loadedBook.getCallNumber());
    }

    @Test
    void testSaveFailure() {
        // here we pass a directory path instead of a file path to simulate file writing failure
        FileReadingListDataAccessObject failDataAccessObject = new FileReadingListDataAccessObject(tempDir.toString());
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);

        assertThrows(IOException.class, () -> failDataAccessObject.save(readingList));
    }

    // test persistence of reading list across sessions
    @Test
    void testPersistence() throws IOException {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        dataAccessObject.save(readingList);

        FileReadingListDataAccessObject newDataAccessObject = new FileReadingListDataAccessObject(filePath.toString());
        ReadingList loadedReadingList = newDataAccessObject.load();

        assertEquals(1, loadedReadingList.getBooks().size());
        assertTrue(loadedReadingList.containsBook(book1.getId()));
    }
}
