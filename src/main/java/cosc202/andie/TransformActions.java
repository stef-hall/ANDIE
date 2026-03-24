/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import static cosc202.andie.ImageAction.target;
import cosc202.andie.util.LanguageUtil;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author maste
 */
public class TransformActions {
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();
    
    protected ArrayList<Action> actions;
    
    public TransformActions(){
        actions = new ArrayList<>();
        actions.add(new Rotate90LeftAction(bundle.getString("transform.rotate90left"), null, bundle.getString("transform.rotate90left.desc"), KeyEvent.VK_U));
        actions.add(new Rotate90RightAction(bundle.getString("transform.rotate90right"), null, bundle.getString("transform.rotate90right.desc"), KeyEvent.VK_U));
        actions.add(new Rotate180Action(bundle.getString("transform.rotate180"), null, bundle.getString("transform.rotate180.desc"), KeyEvent.VK_U));
        actions.add(new FlipHorizontallyAction(bundle.getString("transform.fliph"), null, bundle.getString("transform.fliph.desc"), KeyEvent.VK_U));
        actions.add(new FlipVerticallyAction(bundle.getString("transform.flipv"), null, bundle.getString("transform.flipv.desc"), KeyEvent.VK_R));
        actions.add(new ImageResizeAction(bundle.getString("transform.resize"), null, bundle.getString("transform.resize.desc"), KeyEvent.VK_R));
    }
    
    public JMenu createMenu() {
        JMenu transformMenu = new JMenu(bundle.getString("menu.transform"));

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
            JLabel label = new JLabel(bundle.getString("transform.resize.prompt"));
            SpinnerNumberModel scaleModel = new SpinnerNumberModel(1, 0.05, 10, 0.05);
            JSpinnerValid scaleSpinner = new JSpinnerValid(scaleModel);
            JFormattedTextField tf = ((JSpinner.DefaultEditor)scaleSpinner.getEditor()).getTextField();
            tf.addKeyListener(new KeyAdapter() {
                public void keyTyped(KeyEvent e) {
                    char c = e.getKeyChar();
                    if (!Character.isDigit(c) && c != '.' && c != '-') e.consume();
                }
            });

            JPanel panel = new JPanel(new BorderLayout());
            
            panel.add(label, BorderLayout.NORTH);
            panel.add(scaleSpinner, BorderLayout.CENTER);
                    
            int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("transform.scale"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

            // Check the return value from the dialog box.
            if (option == JOptionPane.CANCEL_OPTION) {
                return;
            } else if (option == JOptionPane.OK_OPTION) {
                try {
                    scaleSpinner.commitEdit();
                    //scale = scaleModel.getNumber().doubleValue();
                } catch (ParseException ex) {
                    System.out.println("Caught invalid input");
                } 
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
