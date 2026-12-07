package use_case.remove_book;

import entity.ReadingList;

import java.io.IOException;

public interface RemoveBookDataAccessInterface {
    ReadingList load() throws IOException;

    void save(ReadingList readingList) throws IOException;
}
