package use_case.remove_book;

import data_access.InMemoryReadingListDataAccessObject;
import entity.Book;
import entity.ReadingList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class RemoveBookInteractorTest {
    private InMemoryReadingListDataAccessObject dataAccessObject;
    private Book book1;
    private Book book2;
    private boolean presenterCalled;

    @BeforeEach
    public void setup() {
        dataAccessObject = new InMemoryReadingListDataAccessObject();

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

        // start with a populated reading list
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        readingList.addBook(book2);
        dataAccessObject.save(readingList);

        presenterCalled = false;
    }

    @Test
    void testRemoveBook() {
        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                presenterCalled = true;

                assertEquals(1, outputData.getBooks().size());
                assertEquals(book2.getId(), outputData.getBooks().get(0).getId());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Expected successful removal.");
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(dataAccessObject, presenter);
        RemoveBookInputData inputData = new RemoveBookInputData(book1.getId());
        interactor.execute(inputData);

        assertTrue(presenterCalled);

        ReadingList savedReadingList = dataAccessObject.load();

        assertFalse(savedReadingList.containsBook(book1.getId()));
        assertTrue(savedReadingList.containsBook(book2.getId()));
        assertEquals(1, savedReadingList.getBooks().size());
    }

    @Test
    void testRemoveLastBook() {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        dataAccessObject.save(readingList);

        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                presenterCalled = true;
                assertTrue(outputData.getBooks().isEmpty());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Expected successful removal.");
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(dataAccessObject, presenter);
        interactor.execute(new RemoveBookInputData(book1.getId()));

        assertTrue(presenterCalled);
        assertTrue(dataAccessObject.load().getBooks().isEmpty());
    }

    @Test
    void testRemoveNonExistingBook() {
        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                fail("Expected failed removal.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;

                assertEquals("Book not found in reading list.", errorMessage);
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(dataAccessObject, presenter);
        interactor.execute(new RemoveBookInputData("non-existing-id"));

        assertTrue(presenterCalled);

        ReadingList savedReadingList = dataAccessObject.load();

        assertEquals(2, savedReadingList.getBooks().size());
        assertTrue(savedReadingList.containsBook(book1.getId()));
        assertTrue(savedReadingList.containsBook(book2.getId()));
    }

    @Test
    void testRemoveNullId()  {
        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                fail("Expected failed removal.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;
                assertEquals("No valid book selected.", errorMessage);
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(dataAccessObject, presenter);
        interactor.execute(new RemoveBookInputData(null));

        assertTrue(presenterCalled);
        assertEquals(2, dataAccessObject.load().getBooks().size());
    }

    @Test
    void testRemoveBlankId()  {
        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                fail("Expected failed removal.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;
                assertEquals("No valid book selected.", errorMessage);
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(dataAccessObject, presenter);
        interactor.execute(new RemoveBookInputData(""));

        assertTrue(presenterCalled);
        assertEquals(2, dataAccessObject.load().getBooks().size());
    }

    @Test
    void testLoadFailure()  {
        RemoveBookDataAccessInterface failDataAccessObject = new RemoveBookDataAccessInterface() {
            @Override
            public ReadingList load() throws IOException {
                // simulates unreadable reading list file
                throw new IOException("Simulated load failure.");
            }

            @Override
            public void save(ReadingList readingList) {
                fail("Save should not be called when load fails.");
            }
        };

        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                fail("Expected failed loading.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;
                assertEquals("Unable to access reading list.", errorMessage);
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(failDataAccessObject, presenter);
        interactor.execute(new RemoveBookInputData(book1.getId()));

        assertTrue(presenterCalled);
    }

    @Test
    void testSaveFailure()  {
        RemoveBookDataAccessInterface failDataAccessObject = new RemoveBookDataAccessInterface() {
            @Override
            public ReadingList load() {
                // loads copy of current reading list
                return dataAccessObject.load();
            }

            @Override
            public void save(ReadingList readingList) throws IOException {
                // simulate failure
                throw new IOException("Simulated save failure.");
            }
        };

        RemoveBookOutputBoundary presenter = new RemoveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(RemoveBookOutputData outputData) {
                fail("Expected failed saving.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;
                assertEquals("Unable to access reading list.", errorMessage);
            }
        };

        RemoveBookInputBoundary interactor = new RemoveBookInteractor(failDataAccessObject, presenter);
        interactor.execute(new RemoveBookInputData(book1.getId()));

        assertTrue(presenterCalled);

        ReadingList savedReadingList = dataAccessObject.load();

        assertEquals(2, savedReadingList.getBooks().size());
        assertTrue(savedReadingList.containsBook(book1.getId()));
        assertTrue(savedReadingList.containsBook(book2.getId()));
    }
}
