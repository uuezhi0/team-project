package view;

import interface_adapter.call_number_classification.ClassificationController;
import interface_adapter.call_number_classification.ClassificationViewModel;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;

/**
 * Screen for finding classification subjects by call number or topic.
 */
public class ClassificationView extends JPanel {
    private final ClassificationViewModel viewModel;
    private final JTextField searchField = new JTextField(22);
    private final JComboBox<String> searchMode =
            new JComboBox<>(new String[]{"Call number", "Topic"});
    private final JButton findButton = new JButton("Show subjects");
    private final JLabel inputLabel = new JLabel("Call number:");
    private final JLabel exampleLabel = new JLabel("Example: QA76.73.J38 2018");
    private final JTextArea resultsArea = new JTextArea();
    private final JLabel messageLabel = new JLabel();
    private ClassificationController controller;

    public ClassificationView(ClassificationViewModel viewModel) {
        this.viewModel = viewModel;
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(720, 650));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controls.add(new JLabel("Explore by:"));
        controls.add(searchMode);
        controls.add(inputLabel);
        controls.add(searchField);
        controls.add(findButton);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(controls, BorderLayout.NORTH);
        top.add(exampleLabel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.add(messageLabel, BorderLayout.NORTH);
        content.add(new JScrollPane(resultsArea), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        searchMode.addActionListener(event -> changeMode());
        findButton.addActionListener(event -> search());
        searchField.addActionListener(event -> search());
        viewModel.addListener(this::refresh);
        refresh();
    }

    /**
     * Updates the screen when the user switches between
     * call number and topic.
     */
    private void changeMode() {
        boolean topicMode = "Topic".equals(searchMode.getSelectedItem());

        inputLabel.setText(topicMode ? "Topic:" : "Call number:");

        exampleLabel.setText(topicMode
                ? "Example: Computer science"
                : "Example: QA76.73.J38 2018");

        // Change the button text depending on the selected mode.
        findButton.setText(topicMode
                ? "Show classifications"
                : "Show subjects");

        searchField.setText(topicMode ? "Computer science" : "");

        viewModel.update(new ArrayList<>(), topicMode
                ? "Enter a topic to explore its classifications."
                : "Enter a call number to see its related subjects.");
    }


    /**
     * Sends the input to the right search method.
     */
    private void search() {
        if (controller == null) {
            return;
        }
        if ("Topic".equals(searchMode.getSelectedItem())) {
            controller.executeTopic(searchField.getText());
        } else {
            controller.execute(searchField.getText());
        }
    }

    /**
     * Displays the latest results.
     */
    private void refresh() {
        messageLabel.setText(viewModel.getMessage());
        StringBuilder text = new StringBuilder();
        for (String classification : viewModel.getClassifications()) {
            if (text.length() > 0) {
                text.append("\n\n");
            }
            text.append(classification);
        }
        resultsArea.setText(text.toString());
        resultsArea.setCaretPosition(0);
    }

    public void setController(ClassificationController controller) {
        this.controller = controller;
    }
}
