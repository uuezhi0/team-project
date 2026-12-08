package use_case.save_book;

import data_access.InMemoryReadingListDataAccessObject;
import entity.Book;
import entity.ReadingList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

public class SaveBookInteractorTest {
    private InMemoryReadingListDataAccessObject dataAccessObject;
    private Book book1;
    private Book book2;
    private boolean presenterCalled;

    @BeforeEach
    void setUp() {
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

        presenterCalled = false;
    }

    @Test
    void testSaveBook() {
        SaveBookInputData inputData = new SaveBookInputData(book1);

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                presenterCalled = true;

                assertEquals(book1, outputData.getSavedBook());
                assertEquals(1, outputData.getBooks().size());
                assertEquals(book1, outputData.getBooks().get(0));
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Unexpected use case failure.");
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(dataAccessObject, presenter);
        interactor.execute(inputData);

        assertTrue(presenterCalled);
        assertTrue(dataAccessObject.load().containsBook(book1.getId()));
    }

    @Test
    void testSaveAnotherBook() {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        dataAccessObject.save(readingList);

        SaveBookInputData inputData = new SaveBookInputData(book2);

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                presenterCalled = true;

                assertEquals(book2, outputData.getSavedBook());
                assertEquals(2, outputData.getBooks().size());
                assertEquals(book1, outputData.getBooks().get(0));
                assertEquals(book2, outputData.getBooks().get(1));
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Unexpected use case failure.");
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(dataAccessObject, presenter);
        interactor.execute(inputData);

        assertTrue(presenterCalled);
        assertEquals(2, dataAccessObject.load().getBooks().size());
        assertTrue(dataAccessObject.load().containsBook(book1.getId()));
        assertTrue(dataAccessObject.load().containsBook(book2.getId()));
    }

    @Test
    void testSaveDuplicateBook() {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        dataAccessObject.save(readingList);

        SaveBookInputData inputData = new SaveBookInputData(book1);

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                fail("Unexpected use case success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;

                assertEquals("This book is already saved.", errorMessage);
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(dataAccessObject, presenter);
        interactor.execute(inputData);

        assertTrue(presenterCalled);
        assertEquals(1, dataAccessObject.load().getBooks().size());
    }

    @Test
    void testNoBookSelected() {
        SaveBookInputData inputData = new SaveBookInputData(null);

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {

                fail("Unexpected use case success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;

                assertEquals("Please select a book.", errorMessage);
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(dataAccessObject, presenter);
        interactor.execute(inputData);

        assertTrue(presenterCalled);
        assertTrue(dataAccessObject.load().getBooks().isEmpty());
    }

    @Test
    void testSaveBookNullId() {
        Book book = new Book(
                null,
                book1.getTitle(),
                book1.getAuthor(),
                book1.getCallNumber()
        );

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                fail("Unexpected use case success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;
                assertEquals("Cannot save book without ID.", errorMessage);
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(dataAccessObject, presenter);
        interactor.execute(new SaveBookInputData(book));

        assertTrue(presenterCalled);
        assertTrue(dataAccessObject.load().getBooks().isEmpty());
    }

    @Test
    void testSaveBookBlankId() {
        Book book = new Book(
                "",
                book1.getTitle(),
                book1.getAuthor(),
                book1.getCallNumber()
        );

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                fail("Unexpected use case success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;
                assertEquals("Cannot save book without ID.", errorMessage);
            }
        };

        SaveBookInputBoundary interactor =
                new SaveBookInteractor(dataAccessObject, presenter);

        interactor.execute(new SaveBookInputData(book));

        assertTrue(presenterCalled);
        assertTrue(dataAccessObject.load().getBooks().isEmpty());
    }

    @Test
    void testLoadFailure() {
        SaveBookDataAccessInterface failDataAccessObject = new SaveBookDataAccessInterface() {
            @Override
            public ReadingList load() throws IOException {
                throw new IOException("Unable to load.");
            }

            @Override
            public void save(ReadingList readingList) {
                fail("Save should not be called.");
            }
        };

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                fail("Unexpected use case success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;

                assertEquals("Unable to access reading list.", errorMessage);
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(failDataAccessObject, presenter);
        interactor.execute(new SaveBookInputData(book1));

        assertTrue(presenterCalled);
    }

    @Test
    void testSaveFailure() {
        SaveBookDataAccessInterface failDataAccessObject = new SaveBookDataAccessInterface() {
            @Override
            public ReadingList load() {
                return dataAccessObject.load();
            }

            @Override
            public void save(ReadingList readingList) throws IOException {
                throw new IOException("Unable to save.");
            }
        };

        SaveBookOutputBoundary presenter = new SaveBookOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveBookOutputData outputData) {
                fail("Unexpected use case success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;

                assertEquals("Unable to access reading list.", errorMessage);
            }
        };

        SaveBookInputBoundary interactor = new SaveBookInteractor(failDataAccessObject, presenter);
        interactor.execute(new SaveBookInputData(book1));

        assertTrue(presenterCalled);
        assertTrue(dataAccessObject.load().getBooks().isEmpty());
    }
}
