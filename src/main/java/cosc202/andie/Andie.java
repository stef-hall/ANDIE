package cosc202.andie;

import java.awt.*;
import java.util.Objects;
import javax.swing.*;
import javax.imageio.*;

/**
 * <p>
 * otago
 * Hello
 * Main class for A Non-Destructive Image Editor (ANDIE).
 * </p>
 *
 * <p>
 * This class is the entry point for the program. It creates a Graphical User
 * Interface (GUI) that provides access to various image editing and processing
 * operations.
 * </p>
 *
 * <p>
 * <a href="https://creativecommons.org/licenses/by-nc-sa/4.0/">CC BY-NC-SA
 * 4.0</a>
 * </p>
 * Team C is the best
 * Hello!
 * I C the Light !
 * @author Steven Mills
 * @version 1.0
 */
public class Andie {

    /**
     * <p>
     * Launches the main GUI for the ANDIE program.
     * </p>
     *  
     * <p>
     * This method sets up an interface consisting of an active image (an
     * {@code ImagePanel}) and various menus which can be used to trigger
     * operations to load, save, edit, etc. These operations are implemented
     * {@link ImageOperation}s and triggered via {@code ImageAction}s grouped by
     * their general purpose into menus.
     * </p>
     *
     * @see ImagePanel
     * @see ImageAction
     * @see ImageOperation
     * @see FileActions
     * @see EditActions
     * @see ViewActions
     * @see FilterActions
     * @see ColourActions
     *
     * @throws Exception if something goes wrong.
     */
    private static void createAndShowGUI() throws Exception {
        // Set up the main GUI frame
        JFrame frame = new JFrame("ANDIE");
        frame.setPreferredSize(new Dimension(1024, 1024));
        Image image = ImageIO.read(Andie.class.getClassLoader().getResource("icon.png"));
        frame.setIconImage(image);
        
        // The main content area is an ImagePanel
        ImagePanel imagePanel = new ImagePanel();
        ImageAction.setTarget(imagePanel);
        JScrollPane scrollPane = new JScrollPane(imagePanel);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Add in menus for various types of action the user may perform.
        JMenuBar menuBar = new JMenuBar();

        // File menus are pretty standard, so things that usually go in File menus go here.
        FileActions fileActions = new FileActions();
        menuBar.add(fileActions.createMenu());

        // Likewise Edit menus are very common, so should be clear what might go here.
        EditActions editActions = new EditActions();
        menuBar.add(editActions.createMenu());

        // View actions control how the image is displayed, but do not alter its actual content
        ViewActions viewActions = new ViewActions();
        menuBar.add(viewActions.createMenu());

        // Filters apply a per-pixel operation to the image, generally based on a local window
        FilterActions filterActions = new FilterActions();
        menuBar.add(filterActions.createMenu());

        // Actions that affect the representation of colour in the image
        ColourActions colourActions = new ColourActions();
        menuBar.add(colourActions.createMenu());
        
        // Actions that affect the rotation of position of the image
        TransformActions transformActions = new TransformActions();
        menuBar.add(transformActions.createMenu());
        
        
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                
                if (!imagePanel.checkSaved()) {
                    int result = javax.swing.JOptionPane.showConfirmDialog(
                        frame,
                        "You have unsaved changes. Exit anyway?",
                        "Confirm Exit",
                        javax.swing.JOptionPane.YES_NO_OPTION
                    );

                    if (result == javax.swing.JOptionPane.YES_OPTION) {
                        frame.dispose();
                    }
                } else {
                    frame.dispose();
                }
                
            }
        });

        JToolBar toolBar = new JToolBar();

        JButton openBtn = toolBar.add(fileActions.actions.getFirst());
        openBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("openFile.png"))));
        openBtn.setHideActionText(true);

        JButton saveBtn = toolBar.add(fileActions.actions.get(1));
        saveBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("saveFile.png"))));
        saveBtn.setHideActionText(true);

        JButton saveAsBtn = toolBar.add(fileActions.actions.get(2));
        saveAsBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("saveFileAs.png"))));
        saveAsBtn.setHideActionText(true);

        JButton undoBtn = toolBar.add(editActions.actions.getFirst());
        undoBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("undo.png"))));
        undoBtn.setHideActionText(true);

        JButton redoBtn = toolBar.add(editActions.actions.get(1));
        redoBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("redo.png"))));
        redoBtn.setHideActionText(true);

        JButton zoomInBtn = toolBar.add(viewActions.actions.getFirst());
        zoomInBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("zoomIn.png"))));
        zoomInBtn.setHideActionText(true);

        JButton zoomOutBtn = toolBar.add(viewActions.actions.get(1));
        zoomOutBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("zoomOut.png"))));
        zoomOutBtn.setHideActionText(true);

        // Draw actions allow the user to create lines and shapes using their mouse
        DrawActions drawActions = new DrawActions();
        menuBar.add(drawActions.createMenu());

                    if (result == javax.swing.JOptionPane.YES_OPTION) {
                        frame.dispose();
                    }
                } else {
                    frame.dispose();
                }
                
            }
        });

        JToolBar toolBar = new JToolBar();

        JButton openBtn = toolBar.add(fileActions.actions.getFirst());
        openBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("openFile.png"))));
        openBtn.setHideActionText(true);

        JButton saveBtn = toolBar.add(fileActions.actions.get(1));
        saveBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("saveFile.png"))));
        saveBtn.setHideActionText(true);

        JButton saveAsBtn = toolBar.add(fileActions.actions.get(2));
        saveAsBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("saveFileAs.png"))));
        saveAsBtn.setHideActionText(true);

        JButton undoBtn = toolBar.add(editActions.actions.getFirst());
        undoBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("undo.png"))));
        undoBtn.setHideActionText(true);

        JButton redoBtn = toolBar.add(editActions.actions.get(1));
        redoBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("redo.png"))));
        redoBtn.setHideActionText(true);

        JButton zoomInBtn = toolBar.add(viewActions.actions.getFirst());
        zoomInBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("zoomIn.png"))));
        zoomInBtn.setHideActionText(true);

        JButton zoomOutBtn = toolBar.add(viewActions.actions.get(1));
        zoomOutBtn.setIcon(new ImageIcon(Objects.requireNonNull(Andie.class.getClassLoader().getResource("zoomOut.png"))));
        zoomOutBtn.setHideActionText(true);

        // Draw actions allow the user to create lines and shapes using their mouse
        DrawActions drawActions = new DrawActions();
        menuBar.add(drawActions.createMenu());

        //Actions that record and apply a macro
        MacroActions macroActions = new MacroActions();
        menuBar.add(macroActions.createMenu());
        
        frame.setJMenuBar(menuBar);
        frame.add(toolBar, BorderLayout.NORTH);

        frame.pack();
        frame.setVisible(true);
    }

    /**
     * <p>
     * Main entry point to the ANDIE program.
     * </p>
     *
     * <p>
     * Creates and launches the main GUI in a separate thread. As a result, this
     * is essentially a wrapper around {@code createAndShowGUI()}.
     * </p>
     *
     * @param args Command line arguments, not currently used
     * @throws Exception If something goes awry
     * @see #createAndShowGUI()
     */
    public static void main(String[] args) throws Exception {
        
        StartupPopup.chooseOptionsOnStartup();
        
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                createAndShowGUI();
            } catch (Exception ex) {
                ex.printStackTrace();
                System.exit(1);
            }
        });
    }
}
