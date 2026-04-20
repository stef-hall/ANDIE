package cosc202.andie;

import java.awt.image.BufferedImage;

/**
 *<p>
 *     Image operation to alter the brightness and contrast
 * </p>
 * <p>
 *     The brightness and contrast is adjusted by percentages given by the user
 * </p>
 * @author Seannah
 */
public class BrightnessAndContrast implements ImageOperation, java.io.Serializable{
    
    private double brightness;
    private double contrast;
    
    /**
     * <p>
     * Create a new BrightnessAndContrast operation.
     * </p>
     */
    BrightnessAndContrast(double brightness, double contrast){
        this.brightness = brightness;
        this.contrast = contrast;
    }
    
    /**
     * <p>
     * Apply changes of brightness and contrast to an image.
     * </p>
     *
     * <p>
     * For each pixel of the image, the colour channels are separated and given 
     * an updated value by calling the calculateValue method. The pixel is rebuilt
     * using the new values and the original alpha value.
     * 
     * </p>
     *
     * @param input The original image to apply changes to
     * @return The resulting image after changes
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        
        for (int y = 0; y < input.getHeight(); y++) { 
            for (int x = 0; x < input.getWidth(); x++) { 
                
                //gets values of each channel
                int argb = input.getRGB(x, y); 
                int a = (argb & 0xFF000000) >>> 24; 
                int r = (argb & 0x00FF0000) >> 16; 
                int g = (argb & 0x0000FF00) >> 8; 
                int b = (argb & 0x000000FF);
                
                //updates value according to user input
                r = calculateValue(r);
                g = calculateValue(g);
                b = calculateValue(b);
                
                //rebuild pixel values
                argb = (a << 24) | (r << 16) | (g << 8) | b;
                
                //inserts new pixel into the image
                input.setRGB(x, y, argb);              
            }
        }
        
        return input;
    }
    
    /**
     * Calculates the new value of a pixel with changes to contrast and brightness
     * 
     * @param oldValue original value of the pixel
     * @return new value of the pixel
     */
    public int calculateValue(int oldValue){
        
        //calculates the new value using the user inputs for brightness and contrast
        int newValue = (int)((1+(contrast/100))*(oldValue-127.5)+127.5*(1+(brightness/100)));
        
        //keeps value within the correct rgb range
        if(newValue < 0){
           newValue = 0; 
        }
        if(newValue > 255){
           newValue = 255; 
        }
        return newValue;
    }
    
}
