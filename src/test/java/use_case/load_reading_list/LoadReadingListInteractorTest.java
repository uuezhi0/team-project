package use_case.load_reading_list;

import data_access.InMemoryReadingListDataAccessObject;
import entity.Book;
import entity.ReadingList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class LoadReadingListInteractorTest {
    private InMemoryReadingListDataAccessObject dataAccessObject;
    private Book book1;
    private Book book2;
    private boolean presenterCalled;

    @BeforeEach
    void setUp() {
        dataAccessObject = new InMemoryReadingListDataAccessObject();
        presenterCalled = false;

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

    // first launch scenario
    @Test
    void testLoadEmptyReadingList() {
        LoadReadingListOutputBoundary presenter = new LoadReadingListOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadReadingListOutputData outputData) {
                presenterCalled = true;

                assertTrue(outputData.getBooks().isEmpty());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Expected successful loading.");
            };
        };

        LoadReadingListInputBoundary interactor =
                new LoadReadingListInteractor(dataAccessObject, presenter);

        interactor.execute();

        assertTrue(presenterCalled);
    }

    @Test
    void testLoadExistingReadingList() {
        ReadingList readingList = new ReadingList();
        readingList.addBook(book1);
        readingList.addBook(book2);
        dataAccessObject.save(readingList);

        LoadReadingListOutputBoundary presenter = new LoadReadingListOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadReadingListOutputData outputData) {
                presenterCalled = true;

                assertEquals(2, outputData.getBooks().size());
                assertEquals(book1.getId(), outputData.getBooks().get(0).getId());
                assertEquals(book2.getId(), outputData.getBooks().get(1).getId());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Expected successful loading.");
            }
        };

        LoadReadingListInputBoundary interactor =
                new LoadReadingListInteractor(dataAccessObject, presenter);

        interactor.execute();

        assertTrue(presenterCalled);
    }

    @Test
    void testLoadFailure() {
        // simulate DAO that cannot access saved reading list
        LoadReadingListDataAccessInterface failDataAccessObject = new LoadReadingListDataAccessInterface() {
            @Override
            public ReadingList load() throws IOException {
                throw new IOException("Unable to read file.");
            }
        };

        LoadReadingListOutputBoundary presenter = new LoadReadingListOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadReadingListOutputData outputData) {
                fail("Expected loading failure.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                presenterCalled = true;

                assertEquals("Unable to load reading list.", errorMessage);
            }
        };

        LoadReadingListInputBoundary interactor =
                new LoadReadingListInteractor(failDataAccessObject, presenter);

        interactor.execute();

        assertTrue(presenterCalled);
    }
}
