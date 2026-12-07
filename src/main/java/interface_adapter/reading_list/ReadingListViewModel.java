package interface_adapter.reading_list;

import entity.Book;

import java.util.ArrayList;
import java.util.List;

public class ReadingListViewModel {
    private List<Book> books;

    public static final String VIEW_NAME = "Reading List";
    public static final String TITLE_LABEL = "Reading List";
    public static final String SAVE_BUTTON_LABEL = "Save Book";
    public static final String REMOVE_BUTTON_LABEL = "Remove Book";

    private final List<ReadingListViewModelListener> listeners = new ArrayList<>();

    private ReadingListState readingListState =  new ReadingListState();

    public ReadingListViewModel() {
        this.books = new ArrayList<>();
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }

    public List<Book> getBooks() {
        return this.books;
    }

    public ReadingListState getReadingListState() {
        return readingListState;
    }

    public void addListener(ReadingListViewModelListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(ReadingListViewModelListener listener) {
        this.listeners.remove(listener);
    }

    public void notifyStateChanged() {
        for (ReadingListViewModelListener listener : this.listeners) {
            listener.stateChanged();
        }
    }
}
