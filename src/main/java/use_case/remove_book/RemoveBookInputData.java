package use_case.remove_book;

public class RemoveBookInputData {
    private final String bookId;

    public RemoveBookInputData(String bookId) {
        this.bookId = bookId;
    }

    public String getBookId() {
        return bookId;
    }
}
