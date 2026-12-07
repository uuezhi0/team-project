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

    private final JTextField searchTextField = new JTextField(10);
    private final JTextField numRecordsTextField = new JTextField("10", 4);
    private final JButton searchButton;
    private final JCheckBox searchByTitleCheckBox = new JCheckBox();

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
        controls.add(new JLabel(SearchViewModel.SEARCH_BY_TITLE_LABEL));
        controls.add(searchByTitleCheckBox);
        controls.add(new JLabel(SearchViewModel.NUM_RECORDS_LABEL));
        controls.add(numRecordsTextField);
        controls.add(searchButton);
        this.add(controls, BorderLayout.NORTH);

        // ---- Results area ----
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        // Wrapper pins the cards to the top instead of stretching them to fill the space
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(resultsPanel, BorderLayout.NORTH);
        wrapper.setBackground(Color.WHITE);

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
                            boolean searchByTitle = searchByTitleCheckBox.isSelected();

                            searchController.execute(topic, numRecords, searchByTitle);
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

/*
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SearchView extends JPanel implements ActionListener, SearchViewModelListener {

  // ---- Palette (tweak these to re-theme the whole app) ----
  private static final Color NAVY = new Color(0x1E2A4A);
  private static final Color NAVY_LIGHT = new Color(0x34478A);
  private static final Color GOLD = new Color(0xF4B942);
  private static final Color PAGE_BG = new Color(0xF3F5F9);
  private static final Color CARD_BORDER = new Color(0xDDE1EA);
  private static final Color TEXT_MUTED = new Color(0x6B7280);
  private static final Color PILL_BG = new Color(0xEAEEFB);

  private static final Font BASE_FONT = UIManager.getFont("Label.font");
  private static final Font TITLE_FONT = new Font("Georgia", Font.BOLD, 28);
  private static final Font BOOK_TITLE_FONT = new Font("Georgia", Font.BOLD, 16);

  private final SearchViewModel searchViewModel;

  private final JTextField searchTextField =
      new PlaceholderTextField("e.g. machine learning, Victorian poetry...");
  private final JTextField numRecordsTextField = new JTextField("10", 3);
  private final JButton searchButton;
  private final JLabel statusLabel = new JLabel(" ");

  // Results live in their own panel inside a scroll pane
  private final JPanel resultsPanel = new JPanel();
  private final JScrollPane scrollPane;

  private SearchController searchController = null;

  public SearchView(SearchViewModel searchViewModel) {
    this.searchViewModel = searchViewModel;
    searchViewModel.addListener(this);

    searchButton = new AccentButton(SearchViewModel.SEARCH_BUTTON_LABEL);

    this.setLayout(new BorderLayout());
    this.setBackground(PAGE_BG);
    this.setPreferredSize(new Dimension(720, 650));

    // ---------- Header: title + search controls ----------
    JPanel header = new HeaderPanel();
    header.setLayout(new BorderLayout(0, 16));
    header.setBorder(new EmptyBorder(22, 24, 22, 24));

    JLabel appTitle = new JLabel("Shelf Finder");
    appTitle.setFont(TITLE_FONT);
    appTitle.setForeground(Color.WHITE);

    JLabel tagline = new JLabel("Search by topic and get the call number to find it on the shelf.");
    tagline.setFont(BASE_FONT.deriveFont(13f));
    tagline.setForeground(new Color(0xC9D1F0));

    JPanel titleBlock = new JPanel();
    titleBlock.setOpaque(false);
    titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
    appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
    tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
    titleBlock.add(appTitle);
    titleBlock.add(Box.createVerticalStrut(4));
    titleBlock.add(tagline);
    header.add(titleBlock, BorderLayout.NORTH);

    styleField(searchTextField);
    styleField(numRecordsTextField);
    numRecordsTextField.setHorizontalAlignment(JTextField.CENTER);

    JLabel searchLabel = new JLabel(SearchViewModel.SEARCH_LABEL);
    JLabel numLabel = new JLabel(SearchViewModel.NUM_RECORDS_LABEL);
    for (JLabel l : new JLabel[] {searchLabel, numLabel}) {
      l.setFont(BASE_FONT.deriveFont(Font.BOLD, 13f));
      l.setForeground(Color.WHITE);
    }

    // Search label + stretchy field on the left, records + button on the right
    JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    rightControls.setOpaque(false);
    rightControls.add(numLabel);
    rightControls.add(numRecordsTextField);
    rightControls.add(searchButton);

    JPanel controls = new JPanel(new BorderLayout(10, 0));
    controls.setOpaque(false);
    controls.add(searchLabel, BorderLayout.WEST);
    controls.add(searchTextField, BorderLayout.CENTER);
    controls.add(rightControls, BorderLayout.EAST);
    header.add(controls, BorderLayout.CENTER);

    this.add(header, BorderLayout.NORTH);

    // ---------- Body: status line + scrolling results ----------
    statusLabel.setFont(BASE_FONT.deriveFont(Font.BOLD, 13f));
    statusLabel.setForeground(TEXT_MUTED);
    statusLabel.setBorder(new EmptyBorder(0, 2, 10, 0));

    resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
    resultsPanel.setOpaque(false);

    // Wrapper pins the cards to the top and tracks the viewport width (no sideways scrolling)
    ResultsContainer wrapper = new ResultsContainer();
    wrapper.setLayout(new BorderLayout());
    wrapper.setBackground(PAGE_BG);
    wrapper.add(resultsPanel, BorderLayout.NORTH);

    scrollPane = new JScrollPane(wrapper);
    scrollPane.setBorder(null);
    scrollPane.getViewport().setBackground(PAGE_BG);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);

    JPanel body = new JPanel(new BorderLayout());
    body.setBackground(PAGE_BG);
    body.setBorder(new EmptyBorder(16, 24, 16, 24));
    body.add(statusLabel, BorderLayout.NORTH);
    body.add(scrollPane, BorderLayout.CENTER);
    this.add(body, BorderLayout.CENTER);

    showMessage("Search for a topic to see books here.");

    // ---------- Actions ----------
    ActionListener doSearch =
        new ActionListener() {
          public void actionPerformed(ActionEvent evt) {
            String topic = searchTextField.getText();
            String numRecords = numRecordsTextField.getText();

            searchController.execute(topic, numRecords);
          }
        };
    searchButton.addActionListener(doSearch);
    searchTextField.addActionListener(doSearch); // press Enter to search
    numRecordsTextField.addActionListener(doSearch);
  }

  @Override
  public void actionPerformed(ActionEvent e) {}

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
      resultsPanel.add(new BookCard(counter, book));
      resultsPanel.add(Box.createVerticalStrut(10));
      counter++;
    }
    int total = counter - 1;

    if (total == 0) {
      showMessage("No books found. Try a different topic.");
      statusLabel.setText(" ");
      return;
    }

    String topic = searchTextField.getText().trim();
    statusLabel.setText(
        total
            + (total == 1 ? " result" : " results")
            + (topic.isEmpty() ? "" : " for \u201C" + topic + "\u201D"));

    resultsPanel.revalidate();
    resultsPanel.repaint();

    // Jump back to the first result after each search
    SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
  }

  public void setSearchController(SearchController searchController) {
    this.searchController = searchController;
  }

  // ------------------------------------------------------------------
  // Helpers
  // ------------------------------------------------------------------

  private void showMessage(String text) {
    resultsPanel.removeAll();
    JLabel msg = new JLabel(text, SwingConstants.CENTER);
    msg.setFont(BASE_FONT.deriveFont(14f));
    msg.setForeground(TEXT_MUTED);
    msg.setAlignmentX(Component.CENTER_ALIGNMENT);
    msg.setBorder(new EmptyBorder(100, 0, 0, 0));
    resultsPanel.add(msg);
    resultsPanel.revalidate();
    resultsPanel.repaint();
  }

  private static void styleField(JTextField field) {
    field.setFont(BASE_FONT.deriveFont(14f));
    field.setBackground(Color.WHITE);
    field.setForeground(new Color(0x1F2937));
    field.setBorder(
        new CompoundBorder(new LineBorder(Color.WHITE, 1), new EmptyBorder(7, 10, 7, 10)));
  }

  private static void enableAntialiasing(Graphics2D g2) {
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  }

  // ------------------------------------------------------------------
  // Custom components
  // ------------------------------------------------------------------

  /** One search result: number badge, title/author, call number pill. */
/*
  private static class BookCard extends JPanel {
    private boolean hover = false;

    BookCard(int number, Book book) {
      setOpaque(false);
      setLayout(new BorderLayout(16, 0));
      setAlignmentX(Component.LEFT_ALIGNMENT);
      setBorder(new EmptyBorder(14, 16, 14, 16));

      // Left: numbered badge, pinned to the top
      JPanel badgeHolder = new JPanel(new BorderLayout());
      badgeHolder.setOpaque(false);
      badgeHolder.add(new NumberBadge(number), BorderLayout.NORTH);
      add(badgeHolder, BorderLayout.WEST);

      // Center: title + author
      JLabel title = new JLabel(book.getTitle());
      title.setFont(BOOK_TITLE_FONT);
      title.setForeground(new Color(0x111827));

      String author = book.getAuthor() == null ? "Unknown author" : book.getAuthor();
      JLabel authorLabel = new JLabel("by " + author);
      authorLabel.setFont(BASE_FONT.deriveFont(13f));
      authorLabel.setForeground(TEXT_MUTED);

      JPanel text = new JPanel();
      text.setOpaque(false);
      text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
      title.setAlignmentX(Component.LEFT_ALIGNMENT);
      authorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
      text.add(title);
      text.add(Box.createVerticalStrut(4));
      text.add(authorLabel);
      add(text, BorderLayout.CENTER);

      // Right: call number
      JLabel caption = new JLabel("CALL NUMBER");
      caption.setFont(BASE_FONT.deriveFont(Font.BOLD, 10f));
      caption.setForeground(TEXT_MUTED);
      caption.setAlignmentX(Component.CENTER_ALIGNMENT);

      Pill pill = new Pill(String.valueOf(book.getCallNumber()));
      pill.setAlignmentX(Component.CENTER_ALIGNMENT);

      JPanel call = new JPanel();
      call.setOpaque(false);
      call.setLayout(new BoxLayout(call, BoxLayout.Y_AXIS));
      call.add(caption);
      call.add(Box.createVerticalStrut(4));
      call.add(pill);

      JPanel callHolder = new JPanel(new GridBagLayout()); // vertically centers the pill
      callHolder.setOpaque(false);
      callHolder.add(call);
      add(callHolder, BorderLayout.EAST);

      // Stretch horizontally, but never vertically
      setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));

      addMouseListener(
          new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
              hover = true;
              repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
              hover = false;
              repaint();
            }
          });
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      enableAntialiasing(g2);
      int w = getWidth() - 1, h = getHeight() - 1;
      g2.setColor(Color.WHITE);
      g2.fillRoundRect(0, 0, w, h, 14, 14);
      g2.setColor(hover ? NAVY_LIGHT : CARD_BORDER);
      g2.drawRoundRect(0, 0, w, h, 14, 14);
      g2.dispose();
      super.paintComponent(g);
    }
  }

  /** Circle with the result number in it. */
/*
  private static class NumberBadge extends JComponent {
    private final String text;

    NumberBadge(int number) {
      this.text = String.valueOf(number);
      setPreferredSize(new Dimension(34, 34));
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      enableAntialiasing(g2);
      g2.setColor(NAVY);
      g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
      g2.setColor(Color.WHITE);
      g2.setFont(BASE_FONT.deriveFont(Font.BOLD, 13f));
      FontMetrics fm = g2.getFontMetrics();
      int x = (getWidth() - fm.stringWidth(text)) / 2;
      int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
      g2.drawString(text, x, y);
      g2.dispose();
    }
  }

  /** Rounded "tag" label used for the call number. */
/*
  private static class Pill extends JLabel {
    Pill(String text) {
      super(text);
      setOpaque(false);
      setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
      setForeground(NAVY_LIGHT);
      setBorder(new EmptyBorder(5, 12, 5, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      enableAntialiasing(g2);
      g2.setColor(PILL_BG);
      g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
      g2.dispose();
      super.paintComponent(g);
    }
  }

  /** Navy gradient banner. */
/*
  private static class HeaderPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(), NAVY_LIGHT));
      g2.fillRect(0, 0, getWidth(), getHeight());
      g2.dispose();
    }
  }

  /**
   * Self-painted button. The native macOS look ignores custom colors, so we draw it ourselves to
   * get the same result on every platform.
   */
/*
  private static class AccentButton extends JButton {
    private boolean hover = false;

    AccentButton(String text) {
      super(text);
      setContentAreaFilled(false);
      setBorderPainted(false);
      setFocusPainted(false);
      setOpaque(false);
      setFont(BASE_FONT.deriveFont(Font.BOLD, 14f));
      setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      addMouseListener(
          new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
              hover = true;
              repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
              hover = false;
              repaint();
            }
          });
    }

    @Override
    public Dimension getPreferredSize() {
      FontMetrics fm = getFontMetrics(getFont());
      return new Dimension(fm.stringWidth(getText()) + 40, fm.getHeight() + 18);
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      enableAntialiasing(g2);
      Color fill = getModel().isPressed() ? GOLD.darker() : hover ? GOLD.brighter() : GOLD;
      g2.setColor(fill);
      g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
      g2.setColor(NAVY);
      g2.setFont(getFont());
      FontMetrics fm = g2.getFontMetrics();
      int x = (getWidth() - fm.stringWidth(getText())) / 2;
      int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
      g2.drawString(getText(), x, y);
      g2.dispose();
    }
  }

  /** JTextField with greyed-out hint text while empty. */
/*
  private static class PlaceholderTextField extends JTextField {
    private final String placeholder;

    PlaceholderTextField(String placeholder) {
      super(20);
      this.placeholder = placeholder;
    }

    @Override
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      if (getText().isEmpty()) {
        Graphics2D g2 = (Graphics2D) g.create();
        enableAntialiasing(g2);
        g2.setColor(new Color(0x9CA3AF));
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        Insets in = getInsets();
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(placeholder, in.left, y);
        g2.dispose();
      }
    }
  }

  /**
   * Scroll view that always matches the viewport width, so long titles truncate instead of forcing
   * a horizontal scrollbar.
   */
/*
  private static class ResultsContainer extends JPanel implements Scrollable {
    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) {
      return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
      return Math.max(r.height - 32, 16);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }
  }
}
*/