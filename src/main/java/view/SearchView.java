package view;

import entity.Book;
import interface_adapter.search.SearchController;
import interface_adapter.search.SearchViewModel;
import interface_adapter.search.SearchViewModelListener;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SearchView extends JPanel implements ActionListener, SearchViewModelListener {

    private final SearchViewModel searchViewModel;

    private final Font BOOK_TITLE_FONT = new Font("Georgia", Font.BOLD, 16);

    private final JTextField searchTextField = new JTextField(20);
    private final JTextField numRecordsTextField = new JTextField("10", 4);
    private final JButton searchButton;

    // Results live in their own panel inside a scroll pane
    private final JPanel resultsPanel = new JPanel();
    private final JScrollPane scrollPane;

    private SearchController searchController = null;

    public SearchView(SearchViewModel searchViewModel) {
        this.searchViewModel = searchViewModel;
        searchViewModel.addListener(this);

        searchButton = new JButton(SearchViewModel.SEARCH_BUTTON_LABEL);

        // Overall layout: controls on top, scrolling results in the middle
        this.setLayout(new BorderLayout(0, 10));
        this.setBorder(new EmptyBorder(12, 12, 12, 12));
        this.setPreferredSize(new Dimension(720, 650));

        // ---- Top bar: everything on ONE row ----
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controls.add(new JLabel(SearchViewModel.SEARCH_LABEL));
        controls.add(searchTextField);
        controls.add(new JLabel(SearchViewModel.NUM_RECORDS_LABEL));
        controls.add(numRecordsTextField);
        controls.add(searchButton);
        this.add(controls, BorderLayout.NORTH);

        // ---- Results area ----
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        // Wrapper pins the cards to the top instead of stretching them to fill the space
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(resultsPanel, BorderLayout.NORTH);

        scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(new LineBorder(new Color(0xD0D0D0)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        this.add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(
                // This creates an anonymous subclass of ActionListener and instantiates it.
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(searchButton)) {
                            String topic = searchTextField.getText();
                            String numRecords = numRecordsTextField.getText();

                            searchController.execute(topic, numRecords);
                        }
                    }
                }
        );
    }

    @Override
    public void actionPerformed(ActionEvent e) {
    }

    @Override
    public void stateChanged() {
        String error = searchViewModel.getSearchState().getErrorMessage();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error);
            return;
        }
        resultsPanel.removeAll();

        int counter = 1;
        for (Book book : searchViewModel.getBooks()) {
            resultsPanel.add(createBookCard(counter, book));
            resultsPanel.add(Box.createVerticalStrut(8));
            counter++;
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();

        // Jump back to the first result after each search
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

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

        // Let the card stretch horizontally but not vertically
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    public void setSearchController(SearchController searchController) {
        this.searchController = searchController;
    }
}
