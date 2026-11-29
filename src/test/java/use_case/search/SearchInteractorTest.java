package use_case.search;

import app.API;
import entity.Book;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SearchInteractorTest {

    private static class OutputRecorder implements SearchOutputBoundary {
        SearchOutputData success;
        String fail;


        @Override
        public void prepareFailView(String errorMessage) {
            fail = errorMessage;
        }

        @Override
        public void prepareSuccessView(SearchOutputData searchOutputData) {
            success = searchOutputData;
        }
    }




    @Test
    void SuccessTest() {
        SearchInputData inputData = new SearchInputData("english", "10");
        OutputRecorder recorder = new OutputRecorder();


        SearchInputBoundary interactor = new SearchInteractor(recorder);
        class FakeAPI extends API {
            @Override
            public List<Book> getByTopic(String topic, int numRecords) {
                return new ArrayList<>(List.of(new Book("1","title", "author", "callNumber")));
            }
        }

        interactor.setAPI(new FakeAPI());

        interactor.execute(inputData);

        /*
        Things to check
        1. Output data is a List
        2. The length of the output data is between 1-10
         */
        assertInstanceOf(List.class, recorder.success.getBooks());
        assertTrue(recorder.success.getBooks().size() >= 1);
        assertTrue(recorder.success.getBooks().size() <= 1);

    }

    @Test
    void NumRecordTooLowFailTest() {
        SearchInputData inputData = new SearchInputData("english", "0");
        OutputRecorder recorder = new OutputRecorder();


        SearchInputBoundary interactor = new SearchInteractor(recorder);
        interactor.execute(inputData);

        assertEquals("Number of records must be at least one.", recorder.fail);
    }

    @Test
    void NumRecordTooHighFailTest() {
        SearchInputData inputData = new SearchInputData("english", "11");
        OutputRecorder recorder = new OutputRecorder();


        SearchInputBoundary interactor = new SearchInteractor(recorder);
        interactor.execute(inputData);

        assertEquals("Number of records must be at most 10.", recorder.fail);
    }

    @Test
    void APIFailTest() {
        SearchInputData inputData = new SearchInputData("english", "1");
        OutputRecorder recorder = new OutputRecorder();


        SearchInputBoundary interactor = new SearchInteractor(recorder);
        class FakeAPI extends API {
            @Override
            public List<Book> getByTopic(String topic, int numRecords) {
                return null;
            }
        }

        interactor.setAPI(new FakeAPI());
        interactor.execute(inputData);

        assertEquals("Unable to retrieve books. Try again.", recorder.fail);
    }

    @Test
    void NoBooksFoundFailTest() {
        SearchInputData inputData = new SearchInputData("english", "1");
        OutputRecorder recorder = new OutputRecorder();


        SearchInputBoundary interactor = new SearchInteractor(recorder);
        class FakeAPI extends API {
            @Override
            public List<Book> getByTopic(String topic, int numRecords) {
                return new ArrayList<>();
            }
        }

        interactor.setAPI(new FakeAPI());
        interactor.execute(inputData);

        assertEquals("No books found in Robarts. Try another topic.", recorder.fail);
    }

    @Test
    void NumRecordsIsStringFailTest() {
        SearchInputData inputData = new SearchInputData("english", "a");
        OutputRecorder recorder = new OutputRecorder();


        SearchInputBoundary interactor = new SearchInteractor(recorder);
        interactor.execute(inputData);

        assertEquals("Number of records must be an integer.", recorder.fail);
    }


}
