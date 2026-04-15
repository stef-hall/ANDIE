package cosc202.andie;

import java.awt.Color;
import java.awt.Graphics2D;
import cosc202.andie.util.LanguageUtil;

import java.awt.image.Kernel;
import java.util.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * <p>
 * Actions provided by the File menu.
 * </p>
 *
 * <p>
 * The File menu is very common across applications, and there are several items
 * that the user will expect to find here. Opening and saving files is an
 * obvious one, but also exiting the program.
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
public class FileActions {
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    /**
     * A list of actions for the File menu.
     */
    protected ArrayList<Action> actions;
    protected ArrayList<Action> exportOptions;

    /**
     * <p>
     * Create a set of File menu actions.
     * </p>
     */
    public FileActions() {
        actions = new ArrayList<>();
        actions.add(new FileOpenAction(bundle.getString("file.open"), null, bundle.getString("file.open.desc"), KeyEvent.VK_O, KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK)));
        actions.add(new FileSaveAction(bundle.getString("file.save"), new ImageIcon("src/main/resources/saveIcon.png"), bundle.getString("file.save.desc"), KeyEvent.VK_S, KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK)));
        actions.add(new FileSaveAsAction(bundle.getString("file.saveas"), null, bundle.getString("file.saveas.desc"), KeyEvent.VK_A));
        actions.add(new FileExitAction(bundle.getString("file.exit"), null, bundle.getString("file.exit.desc"), 0, KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK)));
        
        exportOptions = new ArrayList<>();
        exportOptions.add(new FileExport(".PNG", null, ".PNG", 0));
        exportOptions.add(new FileExport(".JPEG", null, ".JPEG", 0));

    }

    /**
     * <p>
     * Create a menu containing the list of File actions.
     * </p>
     *
     * @return The File menu UI element.
     */
    public JMenu createMenu() {
        
        JMenu exportAsMenu = new JMenu(bundle.getString("file.exportas"));
        for(Action action: exportOptions) {
            exportAsMenu.add(new JMenuItem(action));
        }
        exportAsMenu.setMnemonic(KeyEvent.VK_E);
        JMenu fileMenu = new JMenu(bundle.getString("menu.file"));

        for (Action action : actions) {
            fileMenu.add(new JMenuItem(action));
        }
        fileMenu.add(exportAsMenu);
        fileMenu.setMnemonic(KeyEvent.VK_F);
        return fileMenu;
    }

    /**
     * <p>
     * Action to open an image from file.
     * </p>
     *
     * @see EditableImage#open(String)
     */
    public class FileOpenAction extends ImageAction {

        /**
         * <p>
         * Create a new file-open action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        FileOpenAction(String name, ImageIcon icon, String desc, Integer mnemonic, KeyStroke keystroke) {
            super(name, icon, desc, mnemonic);
            if(keystroke != null) {
                putValue(ACCELERATOR_KEY, keystroke);
            }
        }

        /**
         * <p>
         * Callback for when the file-open action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the FileOpenAction is triggered. It
         * prompts the user to select a file and opens it as an image.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(target);

            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    String imageFilepath = fileChooser.getSelectedFile().getCanonicalPath();
                    target.getImage().open(imageFilepath);
                } catch (Exception ex) {
                    JPanel panel = new JPanel();
                    JOptionPane.showMessageDialog(panel, "Please choose a PNG or JPG", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

            target.repaint();
            target.getParent().revalidate();
        }

    }

    /**
     * <p>
     * Action to save an image to its current file location.
     * </p>
     *
     * @see EditableImage#save()
     */
    public class FileSaveAction extends ImageAction {

        /**
         * <p>
         * Create a new file-save action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        FileSaveAction(String name, ImageIcon icon, String desc, Integer mnemonic, KeyStroke keyStroke) {
            super(name, icon, desc, mnemonic);
            if(keyStroke != null) {
                putValue(ACCELERATOR_KEY, keyStroke);
            }
        }

        /**
         * <p>
         * Callback for when the file-save action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the FileSaveAction is triggered. It
         * saves the image to its original filepath.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                target.getImage().save();
            } catch (Exception ex) {
                System.exit(1);
            }
        }

    }

    /**
     * <p>
     * Action to save an image to a new file location.
     * </p>
     *
     * @see EditableImage#saveAs(String)
     */
    public class FileSaveAsAction extends ImageAction {

        /**
         * <p>
         * Create a new file-save-as action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        FileSaveAsAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the file-save-as action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the FileSaveAsAction is triggered. It
         * prompts the user to select a file and saves the image to it.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showSaveDialog(target);

            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    String imageFilepath = fileChooser.getSelectedFile().getCanonicalPath();
                    target.getImage().saveAs(imageFilepath);
                } catch (Exception ex) {
                    System.exit(1);
                }
            }
        }

    }
    

    /**
     * <p>
     * Action to quit the ANDIE application.
     * </p>
     */
    public class FileExitAction extends AbstractAction {

        /**
         * <p>
         * Create a new file-exit action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        FileExitAction(String name, ImageIcon icon, String desc, Integer mnemonic, KeyStroke keyStroke) {
            super(name, icon);
            putValue(SHORT_DESCRIPTION, desc);
            if(keyStroke != null){
                putValue(ACCELERATOR_KEY, keyStroke);
            }
        }

        /**
         * <p>
         * Callback for when the file-exit action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the FileExitAction is triggered. It
         * quits the program.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            System.exit(0);
        }

    }
    
    
    public class FileExport extends ImageAction {
        /**
         * <p>
         * Export file as an Image.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        FileExport(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        @Override
           public void actionPerformed(ActionEvent e) {
               //System.exit(0);
               String format;
               String typeselected = getValue(NAME).toString();
               EditableImage toSave = target.getImage();
               FileNameExtensionFilter filter;
               if (typeselected.equals(".PNG")) {
                  filter = new FileNameExtensionFilter("PNG Image", "png");
                  format = ".png";
                } else {
                  filter = new FileNameExtensionFilter("JPEG Image","jpeg");
                  format = ".jpeg";
                  if (target.getImage().getCurrentImage().getColorModel().hasAlpha()) {
                    // Have to Convert .PNG (rgba) to .JPEG (rgb)
                    toSave = target.getImage().Flatten();
                  }
               }
               
               JFileChooser fileChooser = new JFileChooser();
               fileChooser.setFileFilter(filter);
               int result = fileChooser.showSaveDialog(target);
               if (result == JFileChooser.APPROVE_OPTION) {
                 try {
                     String imageFilepath = fileChooser.getSelectedFile().getCanonicalPath() + format; 
                     toSave.export(imageFilepath);
                 }catch (Exception ex) {
                     System.out.println(ex);
                 }
               }
           }

    }
    

}
