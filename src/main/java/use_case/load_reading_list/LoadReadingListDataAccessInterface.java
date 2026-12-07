package use_case.load_reading_list;

import entity.ReadingList;

import java.io.IOException;

public interface LoadReadingListDataAccessInterface {
    ReadingList load() throws IOException;
}
