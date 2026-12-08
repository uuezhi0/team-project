package use_case.search;

import app.APIState;
import app.APITitleState;
import app.APITopicState;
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
    SearchInputData inputData = new SearchInputData("english", "10", false);
    OutputRecorder recorder = new OutputRecorder();

    class FakeAPIState extends APITopicState {
      @Override
      public List<Book> get(String topic, int numRecords) {
        return new ArrayList<>(List.of(new Book("1", "title", "author", "callNumber")));
      }
    }
    SearchInputBoundary interactor =
        new SearchInteractor(recorder, new FakeAPIState(), new APITitleState());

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
    SearchInputData inputData = new SearchInputData("english", "0", false);
    OutputRecorder recorder = new OutputRecorder();

    SearchInputBoundary interactor =
        new SearchInteractor(recorder, new APITopicState(), new APITitleState());
    interactor.execute(inputData);

    assertEquals("Number of records must be at least one.", recorder.fail);
  }

  @Test
  void NumRecordTooHighFailTest() {
    SearchInputData inputData = new SearchInputData("english", "11", false);
    OutputRecorder recorder = new OutputRecorder();

    SearchInputBoundary interactor =
        new SearchInteractor(recorder, new APITopicState(), new APITitleState());
    interactor.execute(inputData);

    assertEquals("Number of records must be at most 10.", recorder.fail);
  }

  @Test
  void APIFailTest() {
    SearchInputData inputData = new SearchInputData("english", "1", false);
    OutputRecorder recorder = new OutputRecorder();

    class FakeAPIState extends APITopicState {
      @Override
      public List<Book> get(String topic, int numRecords) {
        return null;
      }
    }

    SearchInputBoundary interactor =
        new SearchInteractor(recorder, new FakeAPIState(), new APITitleState());
    interactor.execute(inputData);

    assertEquals("Unable to retrieve books. Try again.", recorder.fail);
  }

  @Test
  void NoBooksFoundFailTest() {
    SearchInputData inputData = new SearchInputData("english", "1", false);
    OutputRecorder recorder = new OutputRecorder();

    class FakeAPIState extends APITopicState {
      @Override
      public List<Book> get(String topic, int numRecords) {
        return new ArrayList<>();
      }
    }

    SearchInputBoundary interactor =
        new SearchInteractor(recorder, new FakeAPIState(), new APITitleState());
    interactor.execute(inputData);

    assertEquals("No books found in Robarts. Try another topic.", recorder.fail);
  }

  @Test
  void NumRecordsIsStringFailTest() {
    SearchInputData inputData = new SearchInputData("english", "a", false);
    OutputRecorder recorder = new OutputRecorder();

    SearchInputBoundary interactor =
        new SearchInteractor(recorder, new APITopicState(), new APITitleState());
    interactor.execute(inputData);

    assertEquals("Number of records must be an integer.", recorder.fail);
  }
  @Test
  void TestSetters() {
    SearchInputData inputData = new SearchInputData("english", "10", false);
    OutputRecorder recorder = new OutputRecorder();

    class FakeAPIState extends APITopicState {
      @Override
      public List<Book> get(String topic, int numRecords) {
        return new ArrayList<>(List.of(new Book("1", "title", "author", "callNumber")));
      }
    }
    SearchInputBoundary interactor =
            new SearchInteractor(recorder, null, null);

    interactor.setTopicAPI(new FakeAPIState());
    interactor.setTitleAPI(new APITitleState());
    interactor.execute(inputData);

    assertInstanceOf(List.class, recorder.success.getBooks());
    assertTrue(recorder.success.getBooks().size() >= 1);
    assertTrue(recorder.success.getBooks().size() <= 1);
  }
}
