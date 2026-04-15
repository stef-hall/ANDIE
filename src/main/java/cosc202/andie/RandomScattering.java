/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * <p>
 * Image operation to apply random scattering effect.
 * </p>
 * 
 * <p>
 * Random scattering replaces each pixel in the output image with a random pixel
 * from within a specified radius of the original location.
 * </p>
 * 
 * @author Sam
 * @version 1.0
 */
public class RandomScattering implements ImageOperation, java.io.Serializable {
    
    private int radius;
    private transient Random random;
    
    /**
     * <p>
     * Create a new RandomScattering operation with the given radius.
     * </p>
     * 
     * @param radius The radius of the scattering effect (how far pixels can scatter)
     */
    public RandomScattering(int radius) {
        this.radius = radius;
        this.random = new Random();
    }
    
    /**
     * <p>
     * Apply random scattering to an image.
     * </p>
     * 
     * <p>
     * For each pixel in the output image, a random pixel is selected from the
     * source image within a square of size (2*radius+1) centered at the original
     * position.
     * </p>
     * 
     * @param input The image to apply the scattering to
     * @return The resulting scattered image
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        
        // Re-initialize random if it's null (due to serialization)
        if (random == null) {
            random = new Random();
        }
        
        // Create output image with ARGB type to preserve alpha channel (similar to RotateImage180)
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        
        // For each pixel in the output image
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Generate random offsets within the radius
                int dx = random.nextInt(2 * radius + 1) - radius;
                int dy = random.nextInt(2 * radius + 1) - radius;
                
                // Calculate the source pixel coordinates
                int srcX = Math.min(Math.max(x + dx, 0), width - 1);
                int srcY = Math.min(Math.max(y + dy, 0), height - 1);
                
                // Get the pixel from the source image at the random location
                // getRGB preserves ARGB values including alpha
                int argb = input.getRGB(srcX, srcY);
                
                // Set the output pixel (preserves alpha automatically with TYPE_INT_ARGB)
                output.setRGB(x, y, argb);
            }
        }
        
        return output;
    }
}