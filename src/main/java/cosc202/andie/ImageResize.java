package cosc202.andie;

import java.awt.*;
import java.awt.image.*;

/**
 * <p>
 * ImageOperation to resize an image.
 * <p>
 *
 * @author hunterlynch
 * @version 1.0
 */
public class ImageResize implements ImageOperation, java.io.Serializable {
    
    private int scale;
    
    /**
     * <p>
     * create a new ImageResize operation.
     * <p>
     */
    ImageResize(int scale) {
        this.scale = scale;
    }
    
    /**
     * <p>
     * Apply a resizing to an image
     * <p>
     * @param input the image to be resized
     * @return the image with its new size.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        
        // get new x and y by scaling original
        int newWidth = input.getWidth() * scale;
        int newHeight = input.getHeight() * scale;
        
        // create new image
        BufferedImage output = new BufferedImage(newWidth, newHeight, input.getType());
        
        // create instance of Graphics2d
        Graphics2D g2d = output.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                
        return input;
    }
}

