package view;

import interface_adapter.find_floor.FindFloorController;
import interface_adapter.find_floor.FindFloorState;
import interface_adapter.find_floor.FindFloorViewModel;
import interface_adapter.find_floor.FindFloorViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * The Find it in Robarts screen: the student enters a call number and sees the floor, section
 * colour and call number range where it is shelved.
 */
public class FindFloorView extends JPanel implements FindFloorViewModelListener {
  private static final Font TITLE_FONT = new Font("Georgia", Font.BOLD, 20);
  private static final Font FLOOR_FONT = new Font("Georgia", Font.BOLD, 28);
  private static final Color BORDER_COLOUR = new Color(0xD0D0D0);
  private static final Color ERROR_COLOUR = new Color(0xB00020);

  private final FindFloorViewModel findFloorViewModel;

  private final JTextField callNumberField = new JTextField(24);
  private final JButton findButton = new JButton(FindFloorViewModel.FIND_BUTTON_LABEL);

  private final JPanel resultCard = new JPanel();
  private final JLabel floorLabel = new JLabel();
  private final JLabel sectionLabel = new JLabel();
  private final JLabel rangeLabel = new JLabel();
  private final JTextArea errorText = new JTextArea();

  private final FloorMapPanel floorMap = new FloorMapPanel();

  private FindFloorController findFloorController = null;

  /**
   * Builds the Find it in Robarts screen and registers it to hear Find Floor state changes.
   *
   * @param findFloorViewModel the view model this view displays and listens to
   */
  public FindFloorView(FindFloorViewModel findFloorViewModel) {
    this.findFloorViewModel = findFloorViewModel;
    findFloorViewModel.addListener(this);

    this.setLayout(new BorderLayout(0, 10));
    this.setBorder(new EmptyBorder(12, 12, 12, 12));
    this.setPreferredSize(new Dimension(720, 650));

    // ---- Top: title and the call number entry on one row ----
    final JLabel title = new JLabel(FindFloorViewModel.TITLE_LABEL, SwingConstants.CENTER);
    title.setFont(TITLE_FONT);

    final JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
    controls.add(new JLabel(FindFloorViewModel.CALL_NUMBER_LABEL));
    controls.add(callNumberField);
    controls.add(findButton);

    final JPanel top = new JPanel(new BorderLayout(0, 8));
    top.add(title, BorderLayout.NORTH);
    top.add(controls, BorderLayout.CENTER);
    this.add(top, BorderLayout.NORTH);

    // ---- Middle: the result card, pinned to the top ----
    resultCard.setLayout(new BoxLayout(resultCard, BoxLayout.Y_AXIS));
    resultCard.setBorder(
        new CompoundBorder(
            new LineBorder(BORDER_COLOUR, 1, true), new EmptyBorder(12, 16, 12, 16)));
    floorLabel.setFont(FLOOR_FONT);
    // A read-only text area that looks like a label, so long errors wrap
    errorText.setLineWrap(true);
    errorText.setWrapStyleWord(true);
    errorText.setEditable(false);
    errorText.setFocusable(false);
    errorText.setOpaque(false);
    errorText.setBorder(null);
    errorText.setFont(UIManager.getFont("Label.font"));
    errorText.setForeground(ERROR_COLOUR);
    errorText.setAlignmentX(Component.LEFT_ALIGNMENT);
    // A text area works out its height from its current width, so lay the
    // card out again when the width changes, or wrapped lines get cut off
    errorText.addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentResized(ComponentEvent e) {
            resultCard.revalidate();
          }
        });
    resultCard.add(floorLabel);
    resultCard.add(Box.createVerticalStrut(6));
    resultCard.add(sectionLabel);
    resultCard.add(Box.createVerticalStrut(10));
    resultCard.add(floorMap);
    resultCard.add(rangeLabel);
    resultCard.add(errorText);
    resultCard.setVisible(false);

    final JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(resultCard, BorderLayout.NORTH);
    this.add(wrapper, BorderLayout.CENTER);

    // Clicking Find and pressing Enter in the field both run the lookup
    findButton.addActionListener(evt -> find());
    callNumberField.addActionListener(evt -> find());
  }

  private void find() {
    if (findFloorController != null) {
      findFloorController.execute(callNumberField.getText());
    }
  }

  @Override
  public void stateChanged() {
    final FindFloorState state = findFloorViewModel.getFindFloorState();

    // Show the cleaned-up call number, or the one passed in from another view
    if (state.getCallNumber() != null && !state.getCallNumber().isEmpty()) {
      callNumberField.setText(state.getCallNumber());
    }

    final boolean found = state.getErrorMessage() == null && state.getFloor() != null;
    floorMap.setVisible(found);
    floorLabel.setVisible(found);
    sectionLabel.setVisible(found);
    rangeLabel.setVisible(found);
    errorText.setVisible(!found);
    floorMap.setSection(state.getColour());

    if (found) {
      floorLabel.setText("Floor " + state.getFloor());
      sectionLabel.setIcon(new ColourSwatch(swatchColour(state.getColour())));
      sectionLabel.setText(state.getColour() + " section");
      rangeLabel.setText("Shelves " + state.getRangeStart() + " to " + state.getRangeEnd());
    } else {
      errorText.setText(state.getErrorMessage());
    }

    resultCard.setVisible(true);
    resultCard.revalidate();
    resultCard.repaint();
  }

  public void setFindFloorController(FindFloorController findFloorController) {
    this.findFloorController = findFloorController;
  }

  static Color swatchColour(String colour) {
    if (colour == null) {
      return Color.LIGHT_GRAY;
    }
    switch (colour.trim().toLowerCase()) {
      case "blue":
        return new Color(0x1F5FBF);
      case "red":
        return new Color(0xC62828);
      case "yellow":
        return new Color(0xF2C200);
      default:
        return Color.LIGHT_GRAY;
    }
  }

  /** A small filled square in the section's colour, shown next to its name. */
  private static class ColourSwatch implements Icon {
    private static final int SIZE = 14;
    private final Color colour;

    ColourSwatch(Color colour) {
      this.colour = colour;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
      g.setColor(colour);
      g.fillRect(x, y, SIZE, SIZE);
      g.setColor(Color.DARK_GRAY);
      g.drawRect(x, y, SIZE - 1, SIZE - 1);
    }

    @Override
    public int getIconWidth() {
      return SIZE;
    }

    @Override
    public int getIconHeight() {
      return SIZE;
    }
  }
}
