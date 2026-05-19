package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.awt.BorderLayout;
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
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    /**
     * A list of actions for the Colour menu.
     */
    protected ArrayList<Action> actions;
    protected ArrayList<Action> channelSwapActions;
    protected ArrayList<Action> contrastMaskActions;

    /**
     * <p>
     * Create a set of Colour menu actions.
     * </p>
     */
    public ColourActions() {
        
        // Primary list of actions
        actions = new ArrayList<>();

        actions.add(new ConvertToGreyAction(bundle.getString("colour.greyscale"), null, bundle.getString("colour.greyscale.desc"), KeyEvent.VK_G));
        actions.add(new ImageInversionAction(bundle.getString("colour.invert"), null, bundle.getString("colour.invert.desc"), KeyEvent.VK_I));
        actions.add(new ImageThresholdingAction(bundle.getString("colour.threshold"), null, bundle.getString("colour.threshold.desc"), KeyEvent.VK_T));
        actions.add(new BrightnessAction(bundle.getString("colour.brightness"), null, bundle.getString("colour.brightness.desc"), KeyEvent.VK_T));
        actions.add(new ContrastAction(bundle.getString("colour.contrast"), null, bundle.getString("colour.contrast.desc"), KeyEvent.VK_T));


        // List of actions in the channel swap category
        channelSwapActions = new ArrayList<>();
        channelSwapActions.add(new ColourChannelSwapAction("RBG", null, bundle.getString("colour.swap.rbg.desc"), KeyEvent.VK_C, "RBG"));
        channelSwapActions.add(new ColourChannelSwapAction("BRG", null, bundle.getString("colour.swap.brg.desc"), KeyEvent.VK_C, "BRG"));
        channelSwapActions.add(new ColourChannelSwapAction("BGR", null, bundle.getString("colour.swap.bgr.desc"), KeyEvent.VK_C, "BGR"));
        channelSwapActions.add(new ColourChannelSwapAction("GRB", null, bundle.getString("colour.swap.grb.desc"), KeyEvent.VK_C, "GRB"));
        channelSwapActions.add(new ColourChannelSwapAction("GBR", null, bundle.getString("colour.swap.gbr.desc"), KeyEvent.VK_C, "GBR"));
        
        //List of actions in the contrst mask category
        contrastMaskActions = new ArrayList<>();
        contrastMaskActions.add(new ContrastMaskAction("Illusions.hu", null, bundle.getString("colour.mask.illusions.desc"), KeyEvent.VK_C, "Illusions.hu"));
        contrastMaskActions.add(new ContrastMaskAction("Pegtop", null, bundle.getString("colour.mask.pegtop.desc"), KeyEvent.VK_C, "Pegtop"));
        contrastMaskActions.add(new ContrastMaskAction("Photoshop", null, bundle.getString("colour.mask.photoshop.desc"), KeyEvent.VK_C, "Photoshop"));
        contrastMaskActions.add(new ContrastMaskAction("W3C", null, bundle.getString("colour.mask.w3c.desc"), KeyEvent.VK_C, "W3C"));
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
        JMenu channelSwapMenu = new JMenu(bundle.getString("menu.colour.channelswap"));
        
        for(Action action: channelSwapActions) {
            channelSwapMenu.add(new JMenuItem(action));
        }
        
        //create and add contrast mask actions to contrast mask submenu
        JMenu contrastMaskMenu = new JMenu(bundle.getString("menu.colour.contrastmask"));
        
        for(Action action: contrastMaskActions) {
            contrastMaskMenu.add(new JMenuItem(action));
        }
        
        // create and add primary actions to colour menu
        JMenu fileMenu = new JMenu(bundle.getString("menu.colour"));
        
        for (Action action : actions) {
            fileMenu.add(new JMenuItem(action));
        }
        
        fileMenu.add(channelSwapMenu);
        fileMenu.add(contrastMaskMenu);
        fileMenu.setMnemonic(KeyEvent.VK_C);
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
    
    /**
     * <p>
     * Action to apply image thresholding.
     * </p>
     *
     * @see ImageThresholding
     */
    public class ImageThresholdingAction extends ImageAction{
        
        /**
         * <p>
         * Create a new ImageThresholding action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ImageThresholdingAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        /**
         * <p>
         * Callback for when the image thresholding action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ImageThresholdngAction is triggered.
         * It applies an image threshold technique to the image
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            // Determine the threshold - ask the user.
            int threshold = 1;

            // Pop-up dialog box to ask for the threshold value.
            JLabel label = new JLabel(bundle.getString("colour.threshold.prompt"));
            double min = 0;
            double max = 255;
            SpinnerNumberModel thresholdModel = new SpinnerNumberModel(1, min, max, 1);
            JSpinnerValid thresholdSpinner = new JSpinnerValid(thresholdModel);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(label, BorderLayout.NORTH);
            panel.add(thresholdSpinner, BorderLayout.CENTER);
            
            while (true) {
                int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("colour.threshold"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    threshold = thresholdModel.getNumber().intValue();
                    if ( min > threshold || threshold > max ) {
                        thresholdSpinner.OORerror(min, max);
                    } else {break;}
                }
            }
            // Create and apply the filter
            target.getImage().apply(new ImageThresholding(threshold));
            target.repaint();
            target.getParent().revalidate();

        }
    }
    
    /**
     * <p>
     * Action to apply brightness adjustment to an image.
     * </p>
     *
     * @see BrightnessAndContrast
     */
    public class BrightnessAction extends ImageAction{
        
        /**
         * <p>
         * Create a new brightness action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        BrightnessAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        /**
         * <p>
         * Callback for when the Brightness action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the BrightnessAction is triggered.
         * It adjusts the brightness of an image according to user input.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            //intial value
            double brightness = 0;
            
            //pop-up dialog box to ask user for input
            double min = -100;
            double max = 100;
            JLabel desc = new JLabel(bundle.getString("colour.brightness.prompt"));
            SpinnerNumberModel brightnessModel = new SpinnerNumberModel(0, min, max, 1);
            JSpinnerValid brightnessSpinner = new JSpinnerValid(brightnessModel);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(desc, BorderLayout.NORTH);
            panel.add(brightnessSpinner, BorderLayout.CENTER);
            
            while (true) {
                int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("colour.brightness"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    brightness = brightnessModel.getNumber().doubleValue();
                    if ( min > brightness || brightness > max ) {
                        brightnessSpinner.OORerror(min, max);
                    } else {break;}
                }
            }
            
            // Create and apply the filter
            target.getImage().apply(new BrightnessAndContrast(brightness, 0));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    /**
     * <p>
     * Action to contrast adjustment to an image.
     * </p>
     *
     * @see BrightnessAndContrast
     */
    public class ContrastAction extends ImageAction{
        
        /**
         * <p>
         * Create a new Contrast action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ContrastAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        
        /**
         * <p>
         * Callback for when the Contrast action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ContrastAction is triggered.
         * It adjusts the contrast of the image according to user input.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            //intial values
            double contrast = 0;
            
            //pop-up dialog box to ask user for input
            double min = -100;
            double max = 100;
            JLabel desc = new JLabel(bundle.getString("colour.contrast.prompt"));
            SpinnerNumberModel contrastModel = new SpinnerNumberModel(0, min, max, 1);
            JSpinnerValid contrastSpinner = new JSpinnerValid(contrastModel);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(desc, BorderLayout.NORTH);
            panel.add(contrastSpinner, BorderLayout.CENTER);
            
            while (true) {
                int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("colour.contrast"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    contrast = contrastModel.getNumber().doubleValue();
                    if ( min > contrast || contrast > max ) {
                        contrastSpinner.OORerror(min, max);
                    } else {break;}
                }
            }
            
            // Create and apply the filter
            target.getImage().apply(new BrightnessAndContrast(0, contrast));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
   /**
     * <p>
     * Action to apply a contrast mask to an image.
     * </p>
     *
     * @see ContrastMask
     */
    public class ContrastMaskAction extends ImageAction {
        
        private String blend;
        
        /**
         * <p>
         * Create a new contrast mask action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        ContrastMaskAction(String name, ImageIcon icon, String desc, Integer mnemonic, String blend) {
            super(name, icon, desc, mnemonic);
            this.blend = blend;
        }

        /**
         * <p>
         * Callback for when the contrast mask action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the ContrastMaskAction is triggered.
         * It applies a contrast mask.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            //default values
            int radius = 1;
            int strength = 0;
            
            //pop-up dialog box to ask user for input
            double minR = 1;
            double maxR = 10;
            JLabel radiusLabel = new JLabel(bundle.getString("colour.mask.radiusprompt"));
            SpinnerNumberModel radiusModel = new SpinnerNumberModel(1, minR, maxR, 1);
            JSpinnerValid radiusSpinner = new JSpinnerValid(radiusModel);
            
            double minS = 1;
            double maxS = 100;
            JLabel strengthLabel = new JLabel(bundle.getString("colour.mask.strengthprompt"));
            SpinnerNumberModel strengthModel = new SpinnerNumberModel(100, minS, maxS, 1);
            JSpinnerValid strengthSpinner = new JSpinnerValid(strengthModel);
            
            JPanel radiusPanel = new JPanel(new BorderLayout());
            radiusPanel.add(radiusLabel, BorderLayout.NORTH);
            radiusPanel.add(radiusSpinner, BorderLayout.CENTER);
            
            JPanel strengthPanel = new JPanel(new BorderLayout());
            strengthPanel.add(strengthLabel, BorderLayout.NORTH);
            strengthPanel.add(strengthSpinner, BorderLayout.CENTER);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.add(radiusPanel, BorderLayout.NORTH);
            mainPanel.add(strengthPanel, BorderLayout.CENTER);
            
            while (true) {
                int option = JOptionPane.showOptionDialog(null, mainPanel, bundle.getString("menu.colour.contrastmask"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    radius = radiusModel.getNumber().intValue();
                    strength = strengthModel.getNumber().intValue();
                    
                    boolean valid = true;
                    
                    if ( minR > radius || radius > maxR ) {
                        radiusSpinner.OORerror(minR, maxR);
                        valid = false;
                    }
                    if ( minS > strength || strength > maxS ) {
                        strengthSpinner.OORerror(minS, maxS );
                        valid = false;
                    }
                    if(valid){break;}

                }
            }
            
            
            
            target.getImage().apply(new ContrastMask(radius, strength, blend));
            target.repaint();
            target.getParent().revalidate();
        }

    } 
}
