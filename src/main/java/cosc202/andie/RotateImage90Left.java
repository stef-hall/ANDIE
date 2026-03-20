package cosc202.andie;

import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

/**
 * <p>
 * ImageOperation to rotate an image by 90 degrees counter-clockwise (to the left).
 * </p>
 * 
 * <p>
 * A 90-degree counter-clockwise rotation transforms an image by turning it on its side
 * in the opposite direction, swapping the width and height dimensions. This operation
 * provides the opposite orientation to the clockwise rotation.
 * </p>
 * 
 * <p>
 * <a href="https://creativecommons.org/licenses/by-nc-sa/4.0/">CC BY-NC-SA
 * 4.0</a>
 * </p>
 * 
 * @see java.awt.geom.AffineTransform
 * @see java.awt.image.AffineTransformOp
 * @author Your Name (replace with actual author)
 * @version 1.0
 */
public class RotateImage90Left implements ImageOperation, java.io.Serializable {
    
    /**
     * <p>
     * Construct a RotateImage90Left operation.
     * </p>
     * 
     * <p>
     * This constructor creates a new rotation operation that will rotate an
     * image by 90 degrees counter-clockwise when applied.
     * </p>
     */
    RotateImage90Left() {}
    
    /**
     * <p>
     * Apply a 90-degree counter-clockwise rotation to an image.
     * </p>
     * 
     * <p>
     * The rotation is performed using a quadrant rotation transform that rotates
     * the image by 90 degrees counter-clockwise (using a negative quadrant value).
     * This operation swaps the width and height of the resulting image to accommodate
     * the new orientation.
     * </p>
     * 
     * @param input The image to apply the 90-degree counter-clockwise rotation to.
     * @return The resulting rotated image with swapped dimensions.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        
        BufferedImage rotatedImage = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
        
        AffineTransform transform = new AffineTransform();
        
        transform.translate(height / 2.0, width / 2.0);
        transform.rotate(Math.toRadians(-90));
        transform.translate(-width / 2.0, -height / 2.0);
        
        AffineTransformOp op = new AffineTransformOp(transform, AffineTransformOp.TYPE_BILINEAR);
        return op.filter(input, rotatedImage);
    }
}