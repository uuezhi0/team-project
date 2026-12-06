package data_access;

import entity.Book;
import entity.ReadingList;
import use_case.save_book.SaveBookDataAccessInterface;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FileReadingListDataAccessObject
        implements SaveBookDataAccessInterface {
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

                Book book = new Book(
                        bookJson.getString("id"),
                        bookJson.getString("title"),
                        bookJson.getString("author"),
                        bookJson.getString("callNumber")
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

            bookJson.put("id", book.getId());
            bookJson.put("title", book.getTitle());
            bookJson.put("author", book.getAuthor());
            bookJson.put("callNumber", book.getCallNumber());

            booksJson.put(bookJson);
        }

        Files.writeString(file.toPath(), booksJson.toString(4));
    }
}
