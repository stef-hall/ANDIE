/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.awt.image.BufferedImage;

/**
 *<p>
 *     Image operation to apply a threshold to an image
 * </p>
 * <p>
 *     Image thresholding converts greyscale images to a binary image in which 
 *     all pixels with an intensity value below the threshold are turned black 
 *     and the pixels above the threshold are turned white.
 * </p>
 * @author Seannah
 */
public class ImageThresholding implements ImageOperation, java.io.Serializable {
    
    private int threshold;
    
    /**
     * <p>
     * Create a new ImageThresholding operation.
     * </p>
     */
    ImageThresholding(int threshold) {
        this.threshold = threshold;
    }
    
    
    /**
     * <p>
     * Apply image thresholding technique to an image.
     * </p>
     *
     * <p>
     * Each pixel is converted to greyscale and then evaluated against the 
     * threshold value. If it is above, the pixel is set to white, and if it is 
     * below, the pixel is set to black. The new pixel is then put back in the 
     * image.
     * </p>
     *
     * @param input The image to apply thresholding to
     * @return The resulting image after thresholding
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
                int bw = (grey < threshold) ? 0x00 : 0xFF; 

                // rebuild pixel with original alpha 
                int newPixel = (a << 24) | (bw << 16) | (bw << 8) | bw; 

                //inserts new pixel into the image
                input.setRGB(x, y, newPixel); 
            }
        }
        return input;
    }
}
