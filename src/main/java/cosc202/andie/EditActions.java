package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.util.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * <p>
 * Actions provided by the Edit menu.
 * </p>
 *
 * <p>
 * The Edit menu is very common across a wide range of applications. There are a
 * lot of operations that a user might expect to see here. In the sample code
 * there are Undo and Redo actions, but more may need to be added.
 * </p>
 *
 * <p>
 * <a href="https://creativecommons.org/licenses/by-nc-sa/4.0/">CC BY-NC-SA
 * 4.0</a>
 * </p>
 *
 * @author Steven Mills
 * @version 1.0
 */
public class EditActions {
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    /**
     * A list of actions for the Edit menu.
     */
    protected ArrayList<Action> actions;

    /**
     * <p>
     * Create a set of Edit menu actions.
     * </p>
     */
    public EditActions() {
        actions = new ArrayList<>();
        actions.add(new UndoAction(bundle.getString("edit.undo"), null, bundle.getString("edit.undo"), KeyEvent.VK_Z, KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK)));
        actions.add(new RedoAction(bundle.getString("edit.redo"), null, bundle.getString("edit.redo"), KeyEvent.VK_Y, KeyStroke.getKeyStroke(KeyEvent.VK_Y, KeyEvent.CTRL_DOWN_MASK)));
    }

    /**
     * <p>
     * Create a menu containing the list of Edit actions.
     * </p>
     *
     * @return The edit menu UI element.
     */
    public JMenu createMenu() {
        JMenu editMenu = new JMenu(bundle.getString("menu.edit"));

        for (Action action : actions) {
            editMenu.add(new JMenuItem(action));
        }
        editMenu.setMnemonic(KeyEvent.VK_E);
        return editMenu;
    }

    /**
     * <p>
     * Action to undo an {@link ImageOperation}.
     * </p>
     *
     * @see EditableImage#undo()
     */
    public class UndoAction extends ImageAction {

        /**
         * <p>
         * Create a new undo action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        UndoAction(String name, ImageIcon icon, String desc, Integer mnemonic, KeyStroke keyStroke) {
            super(name, icon, desc, mnemonic);
            if(keyStroke != null) {
                putValue(ACCELERATOR_KEY, keyStroke);
            }
        }

        /**
         * <p>
         * Callback for when the undo action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the UndoAction is triggered. It undoes
         * the most recently applied operation.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                target.getImage().undo();
            } catch (Exception ex) {
                JPanel panel = new JPanel();
                JOptionPane.showMessageDialog(panel, bundle.getString("edit.undo.errormessage"), bundle.getString("edit.error"), JOptionPane.ERROR_MESSAGE);
            }
            target.repaint();
            target.getParent().revalidate();
        }
    }

    /**
     * <p>
     * Action to redo an {@link ImageOperation}.
     * </p>
     *
     * @see EditableImage#redo()
     */
    public class RedoAction extends ImageAction {

        /**
         * <p>
         * Create a new redo action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        RedoAction(String name, ImageIcon icon, String desc, Integer mnemonic, KeyStroke keyStroke) {
            super(name, icon, desc, mnemonic);
            if(keyStroke != null) {
                putValue(ACCELERATOR_KEY, keyStroke);
            }
        }

        /**
         * <p>
         * Callback for when the redo action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the RedoAction is triggered. It redoes
         * the most recently undone operation.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                target.getImage().redo();
            } catch (Exception ex) {
                JPanel panel = new JPanel();
                JOptionPane.showMessageDialog(panel, bundle.getString("edit.redo.errormessage"), bundle.getString("edit.error"), JOptionPane.ERROR_MESSAGE);
            }
            target.repaint();
            target.getParent().revalidate();
        }
    }
}
