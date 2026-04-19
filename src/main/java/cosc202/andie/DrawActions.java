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
        actions.add(new DrawLineAction("Line", null, "Draw Line", null));
        actions.add(new DrawRectangleAction("Rectangle", null, "Draw Rectangle", null));
        actions.add(new DrawEllipseAction("Ellipse", null, "Draw Ellipse", null));
    }

    /**
     * <p>
     * Create a menu containing the list of draw actions.
     * </p>
     *
     * @return The draw menu UI element.
     */
    public JMenu createMenu() {
        JMenu drawMenu = new JMenu("Draw");

        for (Action action : actions) {
            drawMenu.add(new JMenuItem(action));
        }
        drawMenu.setMnemonic(KeyEvent.VK_D);
        return drawMenu;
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

            Color colour = JColorChooser.showDialog(target, "Choose Colour", Color.BLACK);
            if(colour == null) {
                return;
            }

            DrawLine drawLine = new DrawLine(coords[0], coords[1], coords[2], coords[3], colour);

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

            Color colour = JColorChooser.showDialog(target, "Choose Colour", Color.BLACK);
            if(colour == null) {
                return;
            }

            String[] options = {"Filled", "Outlined", "Both"};
            String choice = (String) JOptionPane.showInputDialog(
                    null,
                    "Choose rectangle style",
                    "Rectangle style",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            boolean filled = choice.equals("Filled") || choice.equals("Both");
            boolean outlined = choice.equals("Outlined") || choice.equals("Both");

            DrawRectangle drawRectangle = new DrawRectangle(coords[0], coords[1], coords[2], coords[3], colour, filled, outlined);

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

            Color colour = JColorChooser.showDialog(target, "Choose Colour", Color.BLACK);
            if(colour == null) {
                return;
            }

            String[] options = {"Filled", "Outlined", "Both"};
            String choice = (String) JOptionPane.showInputDialog(
                    null,
                    "Choose ellipse style",
                    "Ellipse style",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            boolean filled = choice.equals("Filled") || choice.equals("Both");
            boolean outlined = choice.equals("Outlined") || choice.equals("Both");

            DrawEllipse drawEllipse = new DrawEllipse(coords[0], coords[1], coords[2], coords[3], colour, filled, outlined);

            target.getImage().apply(drawEllipse);
            target.repaint();
        }
    }
}
