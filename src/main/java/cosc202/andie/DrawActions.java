package cosc202.andie;

import cosc202.andie.util.LanguageUtil;

import java.awt.*;
import java.util.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * <p>
 * Actions provided by the draw menu.
 * </p>
 *
 * @author Hunter Lynch
 * @version 1.0
 */
public class DrawActions {

    private static final ResourceBundle bundle = LanguageUtil.getBundle();
    private static final String[] FILL_OPTIONS = {bundle.getString("draw.fill.filled"), bundle.getString("draw.fill.outlined"), bundle.getString("draw.fill.both")};

    private Color selectedColour = Color.BLACK;
    private int selectedThickness = 1;
    private String selectedFillOption = FILL_OPTIONS[0];
    private SelectDrawColourAction selectDrawColourAction;
    private SelectThicknessAction selectThicknessAction;
    private SelectFillOptionAction selectFillOptionAction;

    /**
     * A list of actions for the Draw menu.
     */
    protected ArrayList<Action> actions;

    /**
     * <p>
     * Create a set of Draw menu actions.
     * </p>
     */
    public DrawActions() {
        actions = new ArrayList<>();
        selectDrawColourAction = new SelectDrawColourAction();
        selectThicknessAction = new SelectThicknessAction();
        selectFillOptionAction = new SelectFillOptionAction();
        actions.add(new DrawLineAction(bundle.getString("draw.line"), null, bundle.getString("draw.line.desc"), null));
        actions.add(new DrawRectangleAction(bundle.getString("draw.rectangle"), null, bundle.getString("draw.rectangle.desc"), null));
        actions.add(new DrawEllipseAction(bundle.getString("draw.ellipse"), null, bundle.getString("draw.ellipse.desc"), null));
    }

    /**
     * <p>
     * Create a menu containing the list of draw actions.
     * </p>
     *
     * @return The draw menu UI element.
     */
    public JMenu createMenu() {
        JMenu drawMenu = new JMenu(bundle.getString("draw.menu"));

        drawMenu.add(new JMenuItem(selectDrawColourAction));
        drawMenu.add(new JMenuItem(selectThicknessAction));
        drawMenu.add(new JMenuItem(selectFillOptionAction));
        drawMenu.addSeparator();

        for (Action action : actions) {
            drawMenu.add(new JMenuItem(action));
        }
        drawMenu.setMnemonic(KeyEvent.VK_D);
        return drawMenu;
    }

    private boolean isFilled() {
        return selectedFillOption.equals(bundle.getString("draw.fill.filled")) || selectedFillOption.equals(bundle.getString("draw.fill.both"));
    }

    private boolean isOutlined() {
        return selectedFillOption.equals(bundle.getString("draw.fill.outlined")) || selectedFillOption.equals(bundle.getString("draw.fill.both"));
    }

    private String colourLabelText() {
        String hex = String.format("#%02X%02X%02X", selectedColour.getRed(), selectedColour.getGreen(), selectedColour.getBlue());
        return "<html>"+ bundle.getString("draw.colour") + "<span style='color:" + hex + ";'>&#9632;</span></html>";
    }

    public class SelectDrawColourAction extends ImageAction {
        public SelectDrawColourAction() {
            super(bundle.getString("draw.colour"), null, bundle.getString("draw.colour.desc"), null);
            putValue(Action.NAME, colourLabelText());
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            Color chosenColour = JColorChooser.showDialog(target, bundle.getString("draw.colour.choose"), selectedColour);
            if (chosenColour == null) {
                return;
            }
            selectedColour = chosenColour;
            putValue(Action.NAME, colourLabelText());
        }
    }
    
    public class SelectThicknessAction extends ImageAction {
        public SelectThicknessAction() {
            super(bundle.getString("draw.thickness"), null, bundle.getString("draw.thickness.desc"), null);
            putValue(Action.NAME, bundle.getString("draw.thickness") + selectedThickness);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            while (true) {
                
                int sliderStart = Math.max(1, Math.min(10, selectedThickness));
                JSlider thicknessSlider = new JSlider(1, 10, sliderStart);
                thicknessSlider.setMajorTickSpacing(1);
                thicknessSlider.setPaintTicks(true);
                thicknessSlider.setPaintLabels(true);

                JTextField thicknessInput = new JTextField(String.valueOf(selectedThickness), 8);
                thicknessSlider.addChangeListener(changeEvent ->
                        thicknessInput.setText(String.valueOf(thicknessSlider.getValue()))
                );

                JPanel panel = new JPanel();
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.add(thicknessSlider);
                panel.add(Box.createVerticalStrut(8));
                panel.add(new JLabel(bundle.getString("draw.thickness")));
                panel.add(thicknessInput);

                int option = JOptionPane.showConfirmDialog(
                        target,
                        panel,
                        bundle.getString("draw.thickness.choose"),
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (option != JOptionPane.OK_OPTION) {
                    return;
                }

                String input = thicknessInput.getText().trim();
                try {
                    int chosenThickness = Integer.parseInt(input);
                    if (chosenThickness < 0) {
                        JOptionPane.showMessageDialog(
                                target,
                                bundle.getString("draw.thickness.negative"),
                                bundle.getString("draw.thickness.invalidnumber"),
                                JOptionPane.ERROR_MESSAGE
                        );
                        continue;
                    }
                    selectedThickness = chosenThickness;
                    putValue(Action.NAME, bundle.getString("draw.thickness") + selectedThickness);
                    return;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                            target,
                            bundle.getString("draw.thickness.invalidnumber"),
                            bundle.getString("draw.thickness.invalid"),
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }
    }

    public class SelectFillOptionAction extends ImageAction {
        public SelectFillOptionAction() {
            super(bundle.getString("draw.fill") + selectedFillOption, null, bundle.getString("draw.fill.desc"), null);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String choice = (String) JOptionPane.showInputDialog(
                    target,
                    bundle.getString("draw.fill.choose"),
                    bundle.getString("draw.fill.title"),
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    FILL_OPTIONS,
                    selectedFillOption
            );

            if (choice == null) {
                return;
            }

            selectedFillOption = choice;
            putValue(Action.NAME, bundle.getString("draw.fill") + selectedFillOption);
        }
    }

    public class DrawLineAction extends ImageAction {

        public DrawLineAction(String name, ImageIcon icon , String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {

            int[] coords = MouseSelection.select(target);

            if(coords == null) {
                return;
            }

            DrawLine drawLine = new DrawLine(coords[0], coords[1], coords[2], coords[3], selectedColour, selectedThickness);

            target.getImage().apply(drawLine);
            target.repaint();
        }
    }

    public class DrawRectangleAction extends ImageAction {

        public DrawRectangleAction(String name, ImageIcon icon , String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {

            int[] coords = MouseSelection.select(target);

            if(coords == null) {
                return;
            }

            DrawRectangle drawRectangle = new DrawRectangle(
                    coords[0], coords[1], coords[2], coords[3], selectedColour, isFilled(), isOutlined(), selectedThickness
            );
            
            
            target.getImage().apply(drawRectangle);
            target.repaint();
        }
    }

    public class DrawEllipseAction extends ImageAction {

        public DrawEllipseAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {

            int[] coords = MouseSelection.select(target);

            if(coords == null) {
                return;
            }

            DrawEllipse drawEllipse = new DrawEllipse(
                    coords[0], coords[1], coords[2], coords[3], selectedColour, isFilled(), isOutlined(), selectedThickness
            );

            target.getImage().apply(drawEllipse);
            target.repaint();
        }
    }
}
