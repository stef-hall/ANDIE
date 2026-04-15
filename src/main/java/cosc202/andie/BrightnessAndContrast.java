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
    
    private int brightness;
    private int contrast;
    
    /**
     * <p>
     * Create a new BrightnessAndContrast operation.
     * </p>
     */
    BrightnessAndContrast(int brightness, int contrast){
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
        return null;
    }
    
}
