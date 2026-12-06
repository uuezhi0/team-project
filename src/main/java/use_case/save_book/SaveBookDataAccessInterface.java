package use_case.save_book;

import entity.ReadingList;

import java.io.IOException;

public interface SaveBookDataAccessInterface {
    ReadingList load() throws IOException;
    void save(ReadingList readingList) throws IOException;
}
