/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import static cosc202.andie.ImageAction.target;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author maste
 */
public class TransformActions {
    
    protected ArrayList<Action> actions;
    
    public TransformActions(){
        actions = new ArrayList<>();
        actions.add(new Rotate90LeftAction("Rotate 90° Left", null, "Rotate 90° Left", KeyEvent.VK_U));
        actions.add(new Rotate90RightAction("Rotate 90° Right", null, "Rotate 90° Right", KeyEvent.VK_U));
        actions.add(new Rotate180Action("Rotate 180°", null, "Rotate 180° Right", KeyEvent.VK_U));
        actions.add(new FlipHorizontallyAction("Flip Horizontally", null, "Flip Horizontally", KeyEvent.VK_U));
        actions.add(new FlipVerticallyAction("Flip Vertically", null, "Flip Vertically", KeyEvent.VK_R));
        actions.add(new ImageResizeAction("Resize Image", null, "Resize Image", KeyEvent.VK_R));
    }
    
    public JMenu createMenu() {
        JMenu transformMenu = new JMenu("Transform");

        for (Action action : actions) {
            transformMenu.add(new JMenuItem(action));
        }

        return transformMenu;
    }
    public class FlipHorizontallyAction extends ImageAction {        
        FlipHorizontallyAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new FlipImageHorizontally());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    public class FlipVerticallyAction extends ImageAction {
        
        FlipVerticallyAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new FlipImageVertically());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    /**
     * <p>
     * Action to Resize image.
     * </p>
     *
     * @see ImageInversion
     */
    public class ImageResizeAction extends ImageAction {
        
        /**
         * <p>
         * Create a new image-resize action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ImageResizeAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the image-resize action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ImageResize is triggered.
         * it resizes the image by the provided scale factor
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            
            double scale = 1; // Default

            // Pop-up dialog box to ask for the scale value.
            SpinnerNumberModel scaleModel = new SpinnerNumberModel(1, 0.05, 10, 0.05);
            JSpinner scaleSpinner = new JSpinner(scaleModel);
            int option = JOptionPane.showOptionDialog(null, scaleSpinner, "Scale resize", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

            // Check the return value from the dialog box.
            if (option == JOptionPane.CANCEL_OPTION) {
                return;
            } else if (option == JOptionPane.OK_OPTION) {
                scale = scaleModel.getNumber().doubleValue();
            }
            
            target.getImage().apply(new ImageResize(scale));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    public class Rotate90LeftAction extends ImageAction{
        Rotate90LeftAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new RotateImage90Left());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    public class Rotate90RightAction extends ImageAction{
        Rotate90RightAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new RotateImage90Right());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    public class Rotate180Action extends ImageAction{
        Rotate180Action(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new RotateImage180());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
}
