package cosc202.andie;

import java.awt.image.*;

/**
 *<p>
 *     Image operation to apply a thresholding technique to an image
 * </p>
 * <p>
 *     Thresholding an image is a technique that converts a greyscale image 
 *     into a binary image in which the pixels with intensity values above the 
 *     threshold are turned white, while those below are turned black.
 * </p>
 * @author Seannah Nuttall
 */
public class ImageThresholding implements ImageOperation, java.io.Serializable {

    private int threshold;

    //constructor
    ImageThresholding(int threshold) {
        this.threshold = threshold;
    }

    /**
     * <p>
     * Apply thresholding to an image.
     * </p>
     *
     * <p>
     * The method checks the intensity value of a pixel by converting it to grey
     * from its rgb value. If the intensity is above the given threshold the 
     * pixel is made white and if it's below it is made black.
     * </p>
     *
     * @param input the image to apply the threshold technique to 
     * @return the image with the threshold applied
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
                
                //intensity value
                int grey = (int) Math.round(0.3 * r + 0.6 * g + 0.1 * b); 

                // check pixel with threshold 
                int bw = (grey < threshold) ? 0x000000 : 0xFFFFFF; 

                // rebuild pixel with original alpha 
                int newPixel = (a << 24) | (bw << 16) | (bw << 8) | bw; 
                
                //writes new pixel to image
                input.setRGB(x, y, newPixel); 

            } 

        } 

        return input;
    }

}
