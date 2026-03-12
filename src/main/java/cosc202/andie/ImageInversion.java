package cosc202.andie;

import java.awt.image.*;

/**
 * <p>
 * Image Operation invert colour.
 * <p>
 *
 * @author hunterlynch
 * @version 1.0
 */
public class ImageInversion implements ImageOperation, java.io.Serializable {
    
    /**
     * <p>
     * create a new ImageInversion operation.
     * <p>
     */
    ImageInversion() {
    
    }
    
    /**
     * <p>
     * Apply a colour inversion to an image
     * <p>
     * @param input the image to be inverted
     * @return the image with its RGB values inverted.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
                
        for(int y = 0; y < input.getHeight(); y++) {
            for(int x = 0; x < input.getWidth(); x++) {
                
                // extract rgb
                int argb = input.getRGB(x, y);
                int a = (argb & 0xFF000000) >>> 24;
                int r = (argb & 0x00FF0000) >> 16;
                int g = (argb & 0x0000FF00) >> 8;
                int b = (argb & 0x000000FF);
                
                // invert each new value before assigning them to the pixel
                int newR = 255 - r;
                int newG = 255 - g;
                int newB = 255 - b;
                
                argb = (a << 24) | (newR << 16) | (newG << 8) | newB;
                input.setRGB(x, y, argb);
            }
        }
                
        
        return input;
    }
}
