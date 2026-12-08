package view;

import interface_adapter.ViewManagerModel;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

/** A row of buttons across the top of the window, one for each screen. */
public class NavigationBar extends JPanel {
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates an empty navigation bar. Add buttons to it with {@link #addLink}.
   *
   * @param viewManagerModel switches which view is on screen when a button is clicked
   */
  public NavigationBar(ViewManagerModel viewManagerModel) {
    this.viewManagerModel = viewManagerModel;
    this.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
  }

  /**
   * Adds a button that switches to a view.
   *
   * @param label the button text
   * @param viewName the name the view was added to the card panel with
   */
  public void addLink(String label, String viewName) {
    final JButton button = new JButton(label);
    button.addActionListener(
        evt -> {
          viewManagerModel.setState(viewName);
          viewManagerModel.notifyViewChanged();
        });
    this.add(button);
  }
}
