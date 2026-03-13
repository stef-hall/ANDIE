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

/**
 *
 * @author maste
 */
public class TransformActions {
    
    protected ArrayList<Action> actions;
    
    public TransformActions(){
        actions = new ArrayList<>();
        actions.add(new FlipHorizontallyAction("Flip Horizontally", null, "Flip Horizontally", KeyEvent.VK_U));
        actions.add(new FlipVerticallyAction("Flip Vertically", null, "Flip Vertically", KeyEvent.VK_R));
        actions.add(new ImageResizeAction("Resize Image", null, "Resize Image", KeyEvent.VK_R, 0));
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
        
        private double scale;
        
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
        ImageResizeAction(String name, ImageIcon icon, String desc, Integer mnemonic, double scale) {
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
            target.getImage().apply(new ImageResize(scale));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    
}
