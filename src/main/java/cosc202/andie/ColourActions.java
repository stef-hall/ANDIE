package cosc202.andie;

import java.util.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * <p>
 * Actions provided by the Colour menu.
 * </p>
 *
 * <p>
 * The Colour menu contains actions that affect the colour of each pixel
 * directly without reference to the rest of the image. This includes conversion
 * to greyscale in the sample code, but more operations will need to be added.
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
public class ColourActions {

    /**
     * A list of actions for the Colour menu.
     */
    protected ArrayList<Action> actions;
    protected ArrayList<Action> channelSwapActions;

    /**
     * <p>
     * Create a set of Colour menu actions.
     * </p>
     */
    public ColourActions() {
        
        // Primary list of actions
        actions = new ArrayList<>();
        actions.add(new ConvertToGreyAction("Greyscale", null, "Convert to greyscale", KeyEvent.VK_G));
        actions.add(new ImageInversionAction("Invert Colour", null, "Invert Images RGB", KeyEvent.VK_I));
        actions.add(new ImageResizeAction("resize", null, "resize", KeyEvent.VK_R, 0.3));

        // List of actions in the channel swap category
        channelSwapActions = new ArrayList<>();
        channelSwapActions.add(new ColourChannelSwapAction("RBG", null, "Swap colour channel (RBG)", KeyEvent.VK_C, "RBG"));
        channelSwapActions.add(new ColourChannelSwapAction("BRG", null, "Swap colour channel (BRG)", KeyEvent.VK_C, "BRG"));
        channelSwapActions.add(new ColourChannelSwapAction("BGR", null, "Swap colour channel (BGR)", KeyEvent.VK_C, "BGR"));
        channelSwapActions.add(new ColourChannelSwapAction("GRB", null, "Swap colour channel (GRB)", KeyEvent.VK_C, "GRB"));
        channelSwapActions.add(new ColourChannelSwapAction("GBR", null, "Swap colour channel (GBR)", KeyEvent.VK_C, "GBR"));
    }

    /**
     * <p>
     * Create a menu containing the list of Colour actions.
     * </p>
     *
     * @return The colour menu UI element.
     */
    public JMenu createMenu() {
        
        // create and add colour channel actions to colour channel swap submenu
        JMenu channelSwapMenu = new JMenu("Colour Channel Swap");
        
        for(Action action: channelSwapActions) {
            channelSwapMenu.add(new JMenuItem(action));
        }
        
        // create and add primary actions to colour menu
        JMenu fileMenu = new JMenu("Colour");
        
        for (Action action : actions) {
            fileMenu.add(new JMenuItem(action));
        }
        
        fileMenu.add(channelSwapMenu);

        return fileMenu;
    }

    /**
     * <p>
     * Action to convert an image to greyscale.
     * </p>
     *
     * @see ConvertToGrey
     */
    public class ConvertToGreyAction extends ImageAction {

        /**
         * <p>
         * Create a new convert-to-grey action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ConvertToGreyAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the convert-to-grey action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ConvertToGreyAction is triggered.
         * It changes the image to greyscale.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new ConvertToGrey());
            target.repaint();
            target.getParent().revalidate();
        }

    }
    
    /**
     * <p>
     * Action to swap colour channels.
     * </p>
     *
     * @see ColourChannelSwap
     */
    public class ColourChannelSwapAction extends ImageAction {
        
        private String channel;

        /**
         * <p>
         * Create a new swap-colour-channel action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ColourChannelSwapAction(String name, ImageIcon icon, String desc, Integer mnemonic, String channel) {
            super(name, icon, desc, mnemonic);
            this.channel = channel;
        }

        /**
         * <p>
         * Callback for when the colour channel swap action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ColourChannelSwap is triggered.
         * It swaps the colour channels of the image (RGB).
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new ColourChannelSwap(channel));
            target.repaint();
            target.getParent().revalidate();
        }

    }
    
    /**
     * <p>
     * Action to invert images colour.
     * </p>
     *
     * @see ImageInversion
     */
    public class ImageInversionAction extends ImageAction {

        /**
         * <p>
         * Create a new image-inversion action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ImageInversionAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the image-inversion action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ImageIversion is triggered.
         * It inverts the colour of the image (RGB).
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new ImageInversion());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    public class ImageResizeAction extends ImageAction {
        
        private double scale;

        /**
         * <p>
         * Create a new image-inversion action.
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
            this.scale = scale;
        }

        /**
         * <p>
         * Callback for when the image-inversion action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ImageIversion is triggered.
         * It inverts the colour of the image (RGB).
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            target.getImage().apply(new ImageResize(0.5));
            target.repaint();
            target.getParent().revalidate();
        }

    }

}
