package data_access;

import entity.Book;
import entity.ReadingList;
import use_case.save_book.SaveBookDataAccessInterface;
import use_case.remove_book.RemoveBookDataAccessInterface;
import use_case.load_reading_list.LoadReadingListDataAccessInterface;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FileReadingListDataAccessObject
        implements SaveBookDataAccessInterface,
                   RemoveBookDataAccessInterface,
                   LoadReadingListDataAccessInterface {
    private final File file;

    public FileReadingListDataAccessObject(String fileName) {
        this.file = new File(fileName);
    }

    @Override
    public ReadingList load() throws IOException {
        ReadingList readingList = new ReadingList();

        if (!file.exists()) {
            return readingList;
        }

        String content = Files.readString(file.toPath());

        try  {
            JSONArray booksJson = new JSONArray(content);

            for (int i = 0; i < booksJson.length(); i++) {
                JSONObject bookJson = booksJson.getJSONObject(i);

                String id = bookJson.getString("id");
                if (id.isBlank()) {
                    throw new IOException("Invalid Book ID in reading list.");
                }

                Book book = new Book(
                        bookJson.getString("id"),
                        bookJson.optString("title", null),
                        bookJson.optString("author", null),
                        bookJson.optString("callNumber", null)
                );
                readingList.addBook(book);
            }
        } catch (JSONException e) {
            throw new IOException("Invalid reading list JSON.", e);
        }
        return readingList;
    }

    @Override
    public void save(ReadingList readingList) throws IOException {
        JSONArray booksJson = new JSONArray();

        for (Book book : readingList.getBooks()) {
            JSONObject bookJson = new JSONObject();

            // requires valid ID to identify saved book
            if (book.getId() == null || book.getId().isBlank()) {
                throw new IOException("Cannot save book without ID.");
            }

            bookJson.put("id", book.getId());
            bookJson.put("title", book.getTitle() == null ? JSONObject.NULL : book.getTitle());
            bookJson.put("author", book.getAuthor() == null ? JSONObject.NULL : book.getAuthor());
            bookJson.put("callNumber", book.getCallNumber() == null ? JSONObject.NULL : book.getCallNumber());

            booksJson.put(bookJson);
        }

        Files.writeString(file.toPath(), booksJson.toString(4));
    }
}
