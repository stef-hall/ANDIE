/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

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
}
