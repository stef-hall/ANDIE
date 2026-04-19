package cosc202.andie;

import java.awt.image.BufferedImage;

/**
 *<p>
 *     Image operation to alter the brightness and contrast
 * </p>
 * <p>
 *     The brightness and contrast is adjusted to meet user inputs
 * </p>
 * @author nutse123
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
     * 
     * </p>
     *
     * @param input The image to apply changes to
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
                
                r = calculateValue(r);
                g = calculateValue(g);
                b = calculateValue(b);
                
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
        int newValue = (int)((1+(contrast/100))*(oldValue-127.5)+127.5*(1+(brightness/100)));
        if(newValue < 0){
           newValue = 0; 
        }
        if(newValue > 255){
           newValue = 255; 
        }
        return newValue;
    }
    
}
