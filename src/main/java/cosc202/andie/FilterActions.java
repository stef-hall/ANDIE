package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.awt.BorderLayout;
import java.awt.image.Kernel;
import java.util.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * <p>
 * Actions provided by the Filter menu.
 * </p>
 *
 * <p>
 * The Filter menu contains actions that update each pixel in an image based on
 * some small local neighbourhood. This includes a mean filter (a simple blur)
 * in the sample code, but more operations will need to be added.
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
public class FilterActions {
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    /**
     * A list of actions for the Filter menu.
     */
    protected ArrayList<Action> actions;
    protected ArrayList<Action> embossDirectionActions;
    protected ArrayList<Action> sobelEdgeDetectionActions;

    /**
     * <p>
     * Create a set of Filter menu actions.
     * </p>
     */
    public FilterActions() {
        actions = new ArrayList<>();
        actions.add(new MeanFilterAction(bundle.getString("filter.mean"), null, bundle.getString("filter.mean.desc"), KeyEvent.VK_M));
        actions.add(new SharpenFilterAction(bundle.getString("filter.sharpen"), null, bundle.getString("filter.sharpen.desc"), KeyEvent.VK_S));
        actions.add(new GaussianBlurFilterAction(bundle.getString("filter.gaussian"), null, bundle.getString("filter.gaussian.desc"), KeyEvent.VK_G));
        actions.add(new MedianFilterAction(bundle.getString("filter.median"), null, bundle.getString("filter.median.desc"), KeyEvent.VK_D));
        actions.add(new RandomScatteringAction(bundle.getString("filter.randomScattering"), null, bundle.getString("filter.randomScattering.desc"), KeyEvent.VK_D));
        actions.add(new PixelationFilterAction(bundle.getString("filter.pixelation"), null, "filter.pixelation.desc", KeyEvent.VK_P));
        
        embossDirectionActions = new ArrayList<>();
        embossDirectionActions.add(new EmbossFilterAction("N",  null, "Emboss - North",      null, "N"));
        embossDirectionActions.add(new EmbossFilterAction("NE", null, "Emboss - North-East", null, "NE"));
        embossDirectionActions.add(new EmbossFilterAction("E",  null, "Emboss - East",       null, "E"));
        embossDirectionActions.add(new EmbossFilterAction("SE", null, "Emboss - South-East", null, "SE"));
        embossDirectionActions.add(new EmbossFilterAction("S",  null, "Emboss - South",      null, "S"));
        embossDirectionActions.add(new EmbossFilterAction("SW", null, "Emboss - South-West", null, "SW"));
        embossDirectionActions.add(new EmbossFilterAction("W",  null, "Emboss - West",       null, "W"));
        embossDirectionActions.add(new EmbossFilterAction("NW", null, "Emboss - North-West", null, "NW"));

        sobelEdgeDetectionActions = new ArrayList<>();
        sobelEdgeDetectionActions.add(new SobelEdgeFilterAction("H",  null, "Sombel - Horizontal",null, "H"));
        sobelEdgeDetectionActions.add(new SobelEdgeFilterAction("V",  null, "Sombel - Vertical",  null, "V"));
        sobelEdgeDetectionActions.add(new SobelEdgeFilterAction("C", null, "Sombel - Combined", null, "C"));
    }

    /**
     * <p>
     * Create a menu containing the list of Filter actions.
     * </p>
     *
     * @return The filter menu UI element.
     */
    public JMenu createMenu() {

        JMenu embossDirectionMenu = new JMenu(bundle.getString("menu.filter.emboss"));
        for(Action action: embossDirectionActions) {
            embossDirectionMenu.add(new JMenuItem(action));
        }
        embossDirectionMenu.setMnemonic(KeyEvent.VK_E);

        JMenu sombelEdgeDetectionMenu = new JMenu(bundle.getString("menu.filter.sombel"));
        for(Action action: sobelEdgeDetectionActions) {
            sombelEdgeDetectionMenu.add(new JMenuItem(action));
        }
        sombelEdgeDetectionMenu.setMnemonic(KeyEvent.VK_H);
        JMenu fileMenu = new JMenu(bundle.getString("menu.filter"));
        for (Action action : actions) {
            fileMenu.add(new JMenuItem(action));
        }
        fileMenu.add(embossDirectionMenu);
        fileMenu.add(sombelEdgeDetectionMenu);
        fileMenu.setMnemonic(KeyEvent.VK_I);
        return fileMenu;
    }

    /**
     * <p>
     * Action to blur an image with a mean filter.
     * </p>
     *
     * @see MeanFilter
     */
    public class MeanFilterAction extends ImageAction {

        /**
         * <p>
         * Create a new mean-filter action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        MeanFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the mean filter action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the MeanFilterAction is triggered. It
         * prompts the user for a filter radius, then applies an appropriately
         * sized {@link MeanFilter}.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {

            // Determine the radius - ask the user.
            int radius = 1;

            // Pop-up dialog box to ask for the radius value.
            JLabel label = new JLabel(bundle.getString("filter.radius"));
            double min = 1;
            double max = 10;
            SpinnerNumberModel radiusModel = new SpinnerNumberModel(1, min, max, 1);
            JSpinnerValid radiusSpinner = new JSpinnerValid(radiusModel);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(label, BorderLayout.NORTH);
            panel.add(radiusSpinner, BorderLayout.CENTER);
            
            while (true){
                int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("filter.mean"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    radius = radiusModel.getNumber().intValue();
                    if ( min > radius || radius > max ) {
                        radiusSpinner.OORerror(min, max);
                    } else {break;}
                }
            }
            // Create and apply the filter
            target.getImage().apply(new MeanFilter(radius));
            target.repaint();
            target.getParent().revalidate();
        }

    }

    /**
     * <p>
     * Action to sharpen an image with a sharpening filter.
     * </p>
     *
     * @see SharpenFilter
     */
    public class SharpenFilterAction extends ImageAction {

        /**
         * <p>
         * Create a new sharpen-filter action.
         * </p>
         *
         * @param name     The name of the action (ignored if null).
         * @param icon     An icon to use to represent the action (ignored if null).
         * @param desc     A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         *                 null).
         */
        SharpenFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the sharpen filter is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the SharpenFilterAction is triggered. It applies a {@link SharpenFilter}.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            // Create and apply the filter
            target.getImage().apply(new SharpenFilter());
            target.repaint();
            target.getParent().revalidate();
        }
    }
    public class GaussianBlurFilterAction extends ImageAction {

        /**
         * <p>
         * Create a new Gaussian-Blur-filter action.
         * </p>
         *
         * @param name     The name of the action (ignored if null).
         * @param icon     An icon to use to represent the action (ignored if null).
         * @param desc     A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         *                 null).
         */
        public GaussianBlurFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the gaussian blur filter action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the GaussianBlurFilterAction is triggered. It prompts
         * the user for a raidus then applies an appropriatly sized {@link GaussianBlurFilter}.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e){
            int radius = 1; // Default

            // Pop-up dialog box to ask for the radius value.
            JLabel label = new JLabel(bundle.getString("filter.radius"));
            double min = 1;
            double max = 10;
            SpinnerNumberModel radiusModel = new SpinnerNumberModel(1, min, max, 1);
            JSpinnerValid radiusSpinner = new JSpinnerValid(radiusModel);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(label, BorderLayout.NORTH);
            panel.add(radiusSpinner, BorderLayout.CENTER);
            
            while (true){
                int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("filter.gaussian"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    radius = radiusModel.getNumber().intValue();
                    if ( min > radius || radius > max ) {
                        radiusSpinner.OORerror(min, max);
                    } else {break;}
                }
            }

            target.getImage().apply(new GaussianBlurFilter(radius));
            target.repaint();
            target.getParent().revalidate();
        }
    }

    public class MedianFilterAction extends ImageAction {
        /**
         * <p>
         * Create a new Median-filter action.
         * </p>
         *
         * @param name     The name of the action (ignored if null).
         * @param icon     An icon to use to represent the action (ignored if null).
         * @param desc     A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         *                 null).
         */
        public MedianFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic){
            super(name, icon, desc, mnemonic);
        }
        /**
         * <p>
         * Callback for when the median filter action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the MedianFilterAction is triggered. It prompts
         * the user for a raidus then applies an appropriatly sized {@link MedianFilter}.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e){
            int radius = 1; // Default
            // Pop-up dialog box to ask for the radius value.
            JLabel label = new JLabel(bundle.getString("filter.radius"));
            double min = 1;
            double max = 10;
            SpinnerNumberModel radiusModel = new SpinnerNumberModel(1, min, max, 1);
            JSpinnerValid radiusSpinner = new JSpinnerValid(radiusModel);
            
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(label, BorderLayout.NORTH);
            panel.add(radiusSpinner, BorderLayout.CENTER);
            
            while (true){
                int option = JOptionPane.showOptionDialog(null, panel, bundle.getString("filter.median"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);

                // Check the return value from the dialog box.
                if (option == JOptionPane.CANCEL_OPTION) {
                    return;
                } else if (option == JOptionPane.OK_OPTION) {
                    radius = radiusModel.getNumber().intValue();
                    if ( min > radius || radius > max ) {
                        radiusSpinner.OORerror(min, max);
                    } else {break;}
                }
            }

            target.getImage().apply(new MedianFilter(radius));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    public class EmbossFilterAction extends ImageAction {
        private String embossDirection;
        /**
         * <p>
         * Create a new emboss-filter action.
         * </p>
         *
         * @param name     The name of the action (ignored if null).
         * @param icon     An icon to use to represent the action (ignored if null).
         * @param desc     A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         *                 null).
         * @param embossDirection The direction of the emboss effect.
         */
        public EmbossFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic, String embossDirection){
            super(name, icon, desc, mnemonic);
            this.embossDirection = embossDirection;
        }
        /**
         * <p>
         * Callback for when the emboss filter action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the EmbossFilterAction is triggered.
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e){
            target.getImage().apply(new EmbossFilter(embossDirection));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    public class SobelEdgeFilterAction extends ImageAction {
        private String type;
        /**
         * <p>
         * Create a new sobel-edge-filter action.
         * </p>
         *
         * @param name     The name of the action (ignored if null).
         * @param icon     An icon to use to represent the action (ignored if null).
         * @param desc     A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         *                 null).
         * @param type The type of Sombel-edge detection.
         */
        public SobelEdgeFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic, String type){
            super(name, icon, desc, mnemonic);
            this.type = type;
        }
        /**
         * <p>
         * Callback for when the sombel-edge filter action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the SobelEdgeFilterAction is triggered.
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e){
            target.getImage().apply(new SobelEdgeFilter(type));
            target.repaint();
            target.getParent().revalidate();
        }
    }
    
    public class RandomScatteringAction extends ImageAction {

        /**
         * <p>
         * Create a new random scattering action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        public RandomScatteringAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the random scattering filter action is triggered.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            int radius = 5; // Default radius

            // Create slider for radius selection
            JSlider blockSizeSlider = new JSlider(JSlider.HORIZONTAL, 1, 20, 5);
            blockSizeSlider.setMajorTickSpacing(5);
            blockSizeSlider.setMinorTickSpacing(1);
            blockSizeSlider.setPaintTicks(true);
            blockSizeSlider.setPaintLabels(true);

            // Create a label to show current value
            JLabel valueLabel = new JLabel("Radius: 5");

            // Add change listener to update the label
            blockSizeSlider.addChangeListener(event -> {
                int currentRadius = blockSizeSlider.getValue();
                valueLabel.setText("Radius: " + currentRadius);
            });

            // Create panel with slider
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.add(new JLabel("Scattering Radius (1-20):"), BorderLayout.NORTH);
            panel.add(blockSizeSlider, BorderLayout.CENTER);
            panel.add(valueLabel, BorderLayout.SOUTH);

            int option = JOptionPane.showOptionDialog(null, panel,
                    "Random Scattering",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, null, null);

            if (option == JOptionPane.OK_OPTION) {
                radius = blockSizeSlider.getValue();
                target.getImage().apply(new RandomScattering(radius));
                target.repaint();
                target.getParent().revalidate();
            }
        }
    }
    public class PixelationFilterAction extends ImageAction {

        /**
         * <p>
         * Create a new pixelation-filter action.
         * </p>
         *
         * @param name The name of the action (ignored if null).
         * @param icon An icon to use to represent the action (ignored if null).
         * @param desc A brief description of the action (ignored if null).
         * @param mnemonic A mnemonic key to use as a shortcut (ignored if
         * null).
         */
        PixelationFilterAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        /**
         * <p>
         * Callback for when the pixelation filter action is triggered.
         * </p>
         *
         * <p>
         * This method is called whenever the PixelationFilterAction is triggered. It
         * prompts the user for a block size, then applies an appropriately
         * sized {@link PixelationFilter}.
         * </p>
         *
         * @param e The event triggering this callback.
         */
        @Override
        public void actionPerformed(ActionEvent e) {
            int blockSize = 5; // Default blockSize

            // Create slider for block size selection
            JSlider blockSizeSlider = new JSlider(JSlider.HORIZONTAL, 2, 20, 5);
            blockSizeSlider.setMajorTickSpacing(5);
            blockSizeSlider.setMinorTickSpacing(1);
            blockSizeSlider.setPaintTicks(true);
            blockSizeSlider.setPaintLabels(true);

            // Create a label to show current value
            JLabel valueLabel = new JLabel("Block Size: 5");

            // Add change listener to update the label
            blockSizeSlider.addChangeListener(event -> {
                int currentRadius = blockSizeSlider.getValue();
                valueLabel.setText("Block Size: " + currentRadius);
            });

            // Create panel with slider
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.add(new JLabel("Block Size (2-20):"), BorderLayout.NORTH);
            panel.add(blockSizeSlider, BorderLayout.CENTER);
            panel.add(valueLabel, BorderLayout.SOUTH);

            int option = JOptionPane.showOptionDialog(null, panel,
                    "Random Scattering",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, null, null);

            if (option == JOptionPane.OK_OPTION) {
                blockSize = blockSizeSlider.getValue();
                target.getImage().apply(new PixelationFilter(blockSize));
                target.repaint();
                target.getParent().revalidate();
            }
        }
    }

}
