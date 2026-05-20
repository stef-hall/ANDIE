package cosc202.andie;

import java.awt.*;
import cosc202.andie.util.LanguageUtil;
import java.util.ResourceBundle;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLaf;

/**
 * <p>
 * UI display element for {@link EditableImage}s.
 * </p>
 *
 * <p>
 * This class extends {@link JPanel} to allow for rendering of an image, as well
 * as zooming in and out.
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
public class ImagePanel extends JPanel {
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    /**
     * The image to display in the ImagePanel.
     */
    private EditableImage image;
    
    /**
     * The current selection preview shown while the user is dragging.
     */
    private Rectangle selectionRectangle;
    
    /**
     * True while a valid file drag is hovering over this panel.
     */
    private boolean isDropHover;

    /**
     * <p>
     * The zoom-level of the current view. A scale of 1.0 represents actual
     * size; 0.5 is zoomed out to half size; 1.5 is zoomed in to one-and-a-half
     * size; and so forth.
     * </p>
     *
     * <p>
     * Note that the scale is internally represented as a multiplier, but
     * externally as a percentage.
     * </p>
     */
    private double scale;

    /**
     * <p>
     * Create a new ImagePanel.
     * </p>
     *
     * <p>
     * Newly created ImagePanels have a default zoom level of 100%
     * </p>
     */
    public ImagePanel() {
        image = new EditableImage();
        scale = 1.0;
        isDropHover = false;
        setDropTarget(new DropTarget(this, DnDConstants.ACTION_COPY, new ImageDropTargetListener(), true));
    }
    
    
    public boolean checkSaved(){
        if (image.hasImage()){
            return image.checkSaved();
        } else {
            return true;
        }
    }
    

    /**
     * <p>
     * Get the currently displayed image
     * </p>
     *
     * @return the image currently displayed.
     */
    @SuppressWarnings("NonPublicExported")
    public EditableImage getImage() {
        return image;
    }

    /**
     * <p>
     * Get the current zoom level as a percentage.
     * </p>
     *
     * <p>
     * The percentage zoom is used for the external interface, where 100% is the
     * original size, 50% is half-size, etc.
     * </p>
     *
     * @return The current zoom level as a percentage.
     */
    public double getZoom() {
        return 100 * scale;
    }

    /**
     * <p>
     * Set the current zoom level as a percentage.
     * </p>
     *
     * <p>
     * The percentage zoom is used for the external interface, where 100% is the
     * original size, 50% is half-size, etc. The zoom level is restricted to the
     * range [50, 200].
     * </p>
     *
     * @param zoomPercent The new zoom level as a percentage.
     */
    public void setZoom(double zoomPercent) {
        if (zoomPercent < 50) {
            zoomPercent = 50;
        }
        if (zoomPercent > 200) {
            zoomPercent = 200;
        }
        scale = zoomPercent / 100;
    }
    
    /**
     * Get the scale multiplier currently being used to draw the image.
     *
     * @return The image scale multiplier.
     */
    public double getScaleFactor() {
        return scale;
    }
    
    /**
     * Convert a point from panel coordinates into image coordinates, accounting
     * for fit scaling and centering offsets.
     *
     * @param panelPoint Point in panel-space.
     * @return Corresponding clamped point in image-space.
     */
    public Point panelToImage(Point panelPoint) {
        if (!image.hasImage()) {
            return new Point(0, 0);
        }

        int imageWidth = image.getCurrentImage().getWidth();
        int imageHeight = image.getCurrentImage().getHeight();
        double fitScale = Math.min(1.0,
                Math.min((double) getWidth() / imageWidth, (double) getHeight() / imageHeight));
        double drawScale = Math.max(0.0001, scale * fitScale);

        int drawWidth = (int) Math.round(imageWidth * drawScale);
        int drawHeight = (int) Math.round(imageHeight * drawScale);
        int offsetX = (getWidth() - drawWidth) / 2;
        int offsetY = (getHeight() - drawHeight) / 2;

        int imageX = (int) Math.floor((panelPoint.x - offsetX) / drawScale);
        int imageY = (int) Math.floor((panelPoint.y - offsetY) / drawScale);

        imageX = Math.max(0, Math.min(imageX, imageWidth - 1));
        imageY = Math.max(0, Math.min(imageY, imageHeight - 1));
        return new Point(imageX, imageY);
    }
    
    /**
     * Update the current selection preview rectangle.
     *
     * @param selectionRectangle The selection rectangle to display.
     */
    public void setSelectionRectangle(Rectangle selectionRectangle) {
        this.selectionRectangle = selectionRectangle;
        repaint();
    }
    
    /**
     * Clear any selection preview rectangle.
     */
    public void clearSelectionRectangle() {
        this.selectionRectangle = null;
        repaint();
    }

    /**
     * <p>
     * Gets the preferred size of this component for UI layout.
     * </p>
     *
     * <p>
     * The preferred size is the size of the image (scaled by zoom level), or a
     * default size if no image is present.
     * </p>
     *
     * @return The preferred size of this component.
     */
    @Override
    public Dimension getPreferredSize() {
        if (image.hasImage()) {
            int imageWidth = image.getCurrentImage().getWidth();
            int imageHeight = image.getCurrentImage().getHeight();

            int availableWidth = getWidth() > 0 ? getWidth() : 450;
            int availableHeight = getHeight() > 0 ? getHeight() : 450;
            if (getParent() != null) {
                if (getParent().getWidth() > 0) {
                    availableWidth = getParent().getWidth();
                }
                if (getParent().getHeight() > 0) {
                    availableHeight = getParent().getHeight();
                }
            }

            double fitScale = Math.min(1.0,
                    Math.min((double) availableWidth / imageWidth, (double) availableHeight / imageHeight));
            double drawScale = scale * fitScale;

            return new Dimension((int) Math.round(imageWidth * drawScale),
                    (int) Math.round(imageHeight * drawScale));
        } else {
            return new Dimension(450, 450);
        }
    }

    /**
     * <p>
     * (Re)draw the component in the GUI.
     * </p>
     *
     * @param g The Graphics component to draw the image on.
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        if (image.hasImage()) {
            // Automatically Scaling Image to application size.
            // Won't expand the image past its inherit pixel size
            int imageWidth = image.getCurrentImage().getWidth();
            int imageHeight = image.getCurrentImage().getHeight();
            double fitScale = Math.min(1.0,
                    Math.min((double) getWidth() / imageWidth, (double) getHeight() / imageHeight));
            double drawScale = Math.max(0.0001, scale * fitScale);
            int drawWidth = (int) Math.round(imageWidth * drawScale);
            int drawHeight = (int) Math.round(imageHeight * drawScale);
            int offsetX = (getWidth() - drawWidth) / 2;
            int offsetY = (getHeight() - drawHeight) / 2;

            // Transparent Checker Pattern drawn behind, to differentiate png image
            int tile = 12; // checker size
            Color c1 = new Color(210, 210, 210, 80);
            Color c2 = new Color(170, 170, 170, 80);
            for (int y = offsetY; y < offsetY + drawHeight; y += tile) {
                for (int x = offsetX; x < offsetX + drawWidth; x += tile) {
                    boolean alt = (((x - offsetX) / tile) + ((y - offsetY) / tile)) % 2 == 0;
                    g2.setColor(alt ? c1 : c2);
                    int w = Math.min(tile, offsetX + drawWidth - x);
                    int h = Math.min(tile, offsetY + drawHeight - y);
                    g2.fillRect(x, y, w, h);
                }
            }
            
            // Draw Image
            g2.translate(offsetX, offsetY);
            g2.scale(drawScale, drawScale);
            g2.drawImage(image.getCurrentImage(), null, 0, 0);
            
            // Selection Rectangle drawings
            if (selectionRectangle != null) {
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fill(selectionRectangle);
                g2.setColor(new Color(122, 184, 245));
                g2.setStroke(new BasicStroke((float) (1.2 / drawScale)));
                g2.draw(selectionRectangle);
            }
        } else {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Drag and Drop dotted Border
            int margin = 15;
            int width = Math.max(120, getWidth() - margin * 2);
            int height = Math.max(120, getHeight() - margin * 2);
            boolean isDark = FlatLaf.isLafDark();
            Color borderColor = isDropHover ? new Color(51, 67, 245) : new Color(100, 100, 100);
            Color textColor = isDropHover ? new Color(51, 67, 245) : new Color(50, 50, 50);
            if (isDark) {
                borderColor = isDropHover ? new Color(150, 195, 245) : new Color(150, 150, 150);
                textColor = isDropHover ? new Color(150, 195, 245) : new Color(150, 150, 150);
            }
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 6f, new float[]{8f, 8f}, 0f));
            g2.drawRoundRect(margin, margin, width, height, 16, 16);

            // Drag and Drop center Text
            String line1 = bundle.getString("drag.and.drop.title");
            String line2 = bundle.getString("drag.and.drop.subtitle");
            Font base = g2.getFont();
            Font titleFont = base.deriveFont(Font.PLAIN, 18f);
            Font subFont = base.deriveFont(Font.PLAIN, 12f);
            FontMetrics fm1 = g2.getFontMetrics(titleFont);
            FontMetrics fm2 = g2.getFontMetrics(subFont);
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            g2.setColor(textColor);
            g2.setFont(titleFont);
            g2.drawString(line1, centerX - fm1.stringWidth(line1) / 2, centerY - 6);
            g2.setFont(subFont);
            g2.drawString(line2, centerX - fm2.stringWidth(line2) / 2, centerY + 18);
        }
        g2.dispose();
    }

    /**
     * Handles dragging and dropping files onto the image panel.
     */
    private void setDropHover(boolean dropHover) {
        if (this.isDropHover != dropHover) {
            this.isDropHover = dropHover;
            repaint();
        }
    }

    private class ImageDropTargetListener extends DropTargetAdapter {

        /**
         * Check whether the transfer includes a file list.
         *
         * @param support The transfer support object.
         * @return True when file-drop data is available.
         */
        @Override
        public void dragEnter(DropTargetDragEvent dtde) {
            if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                dtde.acceptDrag(DnDConstants.ACTION_COPY);
                setDropHover(true);
            } else {
                dtde.rejectDrag();
                setDropHover(false);
            }
        }

        /**
         * Import the first dropped file as the image to open.
         *
         * @param support The transfer support object.
         * @return True if an image was opened successfully.
         */
        @Override
        public void dragOver(DropTargetDragEvent dtde) {
            if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                dtde.acceptDrag(DnDConstants.ACTION_COPY);
                setDropHover(true);
            } else {
                dtde.rejectDrag();
                setDropHover(false);
            }
        }

        @Override
        public void dragExit(DropTargetEvent dte) {
            setDropHover(false);
        }

        @Override
        public void drop(DropTargetDropEvent dtde) {
            setDropHover(false);
            if (!dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                dtde.rejectDrop();
                return;
            }

            dtde.acceptDrop(DnDConstants.ACTION_COPY);
            try {
                Transferable transferable = dtde.getTransferable();
                @SuppressWarnings("unchecked")
                List<File> droppedFiles = (List<File>) transferable
                        .getTransferData(DataFlavor.javaFileListFlavor);
                if (droppedFiles.isEmpty()) {
                    dtde.dropComplete(false);
                    return;
                }

                File droppedFile = droppedFiles.get(0);
                getImage().open(droppedFile.getCanonicalPath());
                repaint();
                revalidate();
                if (getParent() != null) {
                    getParent().revalidate();
                }
                dtde.dropComplete(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ImagePanel.this, "Please choose a PNG or JPG", "Error",
                        JOptionPane.ERROR_MESSAGE);
                dtde.dropComplete(false);
            }
        }
    }
}
