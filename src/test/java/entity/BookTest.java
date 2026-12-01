package entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BookTest {
    Book b = new Book("1", "title", "author", "callNumber");

    @Test
    void getIdTest() {
        assertEquals("1", b.getId());
    }
    @Test
    void getTitleTest() {
        assertEquals("title", b.getTitle());
    }
    @Test
    void getAuthorTest() {
        assertEquals("author", b.getAuthor());
    }
    @Test
    void getCallNumberTest() {
        assertEquals("callNumber", b.getCallNumber());
    }
}
