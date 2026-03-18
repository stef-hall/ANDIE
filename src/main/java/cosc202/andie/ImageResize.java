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
    
    private double scale;
    
    /**
     * <p>
     * create a new ImageResize operation.
     * <p>
     */
    ImageResize(double scale) {
        this.scale = scale;
    }
    
    /**
     * <p>
     * create a new ImageResize operation with the default scale.
     * </p
     * >
     * <p>
     * By default, the image resize operation has a scale of 1 which does nothing.
     * </p>
     **/
    @SuppressWarnings("unused")
    ImageResize(){
        this.scale = 1;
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
        double newWidth = input.getWidth() * scale;
        double newHeight = input.getHeight() * scale;
        
        // create new image
        BufferedImage output = new BufferedImage((int)newWidth, (int)newHeight, BufferedImage.TYPE_INT_ARGB);
        
        // create instance of Graphics2d
        Graphics2D g2d = output.createGraphics();
        
        // draw image
        g2d.drawImage(input, 0, 0, (int)newWidth, (int)newHeight, null);
        
        // free memory
        g2d.dispose();
                
        return output;
    }
}

