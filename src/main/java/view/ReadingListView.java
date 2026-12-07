package view;

import entity.Book;
import interface_adapter.ViewManagerModel;
import interface_adapter.reading_list.ReadingListViewModel;
import interface_adapter.reading_list.ReadingListViewModelListener;
import interface_adapter.search.SearchViewModel;
import interface_adapter.remove_book.RemoveBookController;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ReadingListView extends JPanel implements ReadingListViewModelListener {
    private final ReadingListViewModel readingListViewModel;
    private final ViewManagerModel viewManagerModel;
    private RemoveBookController removeBookController;

    private final Font BOOK_TITLE_FONT =
            new Font("Georgia", Font.BOLD, 16);

    private final JButton backButton;
    private final JPanel readingListPanel = new JPanel();
    private final JScrollPane scrollPane;

    public ReadingListView(ReadingListViewModel readingListViewModel,
                           ViewManagerModel viewManagerModel) {
        this.readingListViewModel = readingListViewModel;
        this.viewManagerModel = viewManagerModel;

        readingListViewModel.addListener(this);

        backButton = new JButton("Back");

        // overall layout
        this.setLayout(new BorderLayout(0, 10));
        this.setBorder(new EmptyBorder(12, 12, 12, 12));
        this.setPreferredSize(new Dimension(720, 650));

        // top bar
        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );
        controls.add(new JLabel(ReadingListViewModel.TITLE_LABEL));
        controls.add(backButton);

        this.add(controls, BorderLayout.NORTH);

        // reading list section
        readingListPanel.setLayout(
                new BoxLayout(readingListPanel, BoxLayout.Y_AXIS)
        );

        // wrapper pins "cards" to the top
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(readingListPanel, BorderLayout.NORTH);

        scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(new LineBorder(new Color(0xD0D0D0)));

        this.add(scrollPane, BorderLayout.CENTER);

        // return to search view
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (event.getSource() == backButton) {
                    viewManagerModel.setState(SearchViewModel.VIEW_NAME);
                    viewManagerModel.notifyViewChanged();
                }
            }
        });

        stateChanged();
    }

    public void setRemoveBookController(RemoveBookController removeBookController) {
        this.removeBookController = removeBookController;
    }

    // TODO: create shared GUI component with David?
    private JPanel createBookCard(int number, Book book) {
        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xD0D0D0), 1, true),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel title = new JLabel(number + ". " + book.getTitle());
        title.setFont(BOOK_TITLE_FONT);

        String author = book.getAuthor() == null ? "Unknown" : book.getAuthor();
        JLabel authorLabel = new JLabel("Author: " + author);
        JLabel callNumber = new JLabel("Call Number: " + book.getCallNumber());

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(authorLabel);
        card.add(callNumber);

        JButton removeBookButton = new JButton(ReadingListViewModel.REMOVE_BUTTON_LABEL);
        removeBookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (event.getSource() == removeBookButton) {
                    removeBookController.execute(book.getId());

                    displayRemoveBookMessage();
                }
            }
        });

        card.add(Box.createVerticalStrut(4));
        card.add(removeBookButton);

        // Let the card stretch horizontally but not vertically
        card.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, card.getPreferredSize().height)
        );

        return card;
    }

    /**
     * Displays feedback from Remove Book use case.
     */
    private void displayRemoveBookMessage() {
        String errorMessage = readingListViewModel.getReadingListState().getErrorMessage();
        String successMessage = readingListViewModel.getReadingListState().getSuccessMessage();

        if (errorMessage != null) {
            JOptionPane.showMessageDialog(this, errorMessage);
        } else if (successMessage != null) {
            JOptionPane.showMessageDialog(this, successMessage);
        }
    }

    @Override
    public void stateChanged() {
        readingListPanel.removeAll();

        if (readingListViewModel.getBooks().isEmpty()) {
            readingListPanel.add(new JLabel("Reading list is empty."));
        } else {
            int counter = 1;
            for (Book book : readingListViewModel.getBooks()) {
                readingListPanel.add(createBookCard(counter, book));
                readingListPanel.add(Box.createVerticalStrut(8));
                counter++;
            }
        }

        readingListPanel.revalidate();
        readingListPanel.repaint();
    }
}
