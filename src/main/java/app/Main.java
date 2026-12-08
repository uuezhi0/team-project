package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args){
        AppBuilder appBuilder = new AppBuilder();

        // Initialize reading list view first so SearchView
        // can use same ReadingListViewModel instance.
        JFrame application = appBuilder
                .addReadingListView()
                .addSearchView()
                .addSearchUseCase()
                .addSaveBookUseCase()
                .addRemoveBookUseCase()
                .addLoadReadingListUseCase()
                .addClassificationView()
                .addClassificationUseCase()
                .addFindFloorView()
                .addFindFloorUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
