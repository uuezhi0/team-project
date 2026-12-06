package use_case.save_book;

import java.io.IOException;

public interface SaveBookInputBoundary {
    void execute(SaveBookInputData inputData);
}
