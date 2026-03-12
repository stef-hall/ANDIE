package cosc202.andie;

import java.awt.image.*;

/**
 *
 * @author Seannah Nuttall
 */
public class ImageThresholding implements ImageOperation, java.io.Serializable {

    private int threshold;

    //constructor
    ImageThresholding(int threshold) {
        this.threshold = threshold;
    }

    /**
     * Apply a binary threshold to an image
     *
     * @param input
     * @return
     */
    @Override
    public BufferedImage apply(BufferedImage input) {

        for (int y = 0; y < input.getHeight(); y++) { 
            for (int x = 0; x < input.getWidth(); x++) { 

                int argb = input.getRGB(x, y); 

                /* >> sets shifted-in bits to match the sign (high order) bit 
                * >>> sets shifted-in bits to zero always 
                 */ 
                int a = (argb & 0xFF000000) >>> 24; 
                int r = (argb & 0x00FF0000) >> 16; 
                int g = (argb & 0x0000FF00) >> 8; 
                int b = (argb & 0x000000FF); 
 
                int grey = (int) Math.round(0.3 * r + 0.6 * g + 0.1 * b); 

                // threshold 
                int bw = (grey < threshold) ? 0x000000 : 0xFFffff; 

                // rebuild pixel with original alpha 
                int newPixel = (a << 24) | (bw << 16) | (bw << 8) | bw; 
                 
                input.setRGB(x, y, newPixel); 

            } 

        } 

        return input;
    }

}
