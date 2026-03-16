package cosc202.andie;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

/**
 * <p>
 * ImageOperation to rotate an image by 180 degrees.
 * </p>
 * 
 * <p>
 * A 180-degree rotation transforms an image by turning it upside down,
 * effectively swapping both the x and y coordinates. This operation preserves
 * the original image dimensions.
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
public class RotateImage180 implements ImageOperation, java.io.Serializable {
    
    /**
     * <p>
     * Construct a RotateImage180 operation.
     * </p>
     * 
     * <p>
     * This constructor creates a new rotation operation that will rotate an
     * image by 180 degrees when applied.
     * </p>
     */
    RotateImage180() {}
    
    /**
     * <p>
     * Apply a 180-degree rotation to an image.
     * </p>
     * 
     * <p>
     * The rotation is performed using an AffineTransform that translates the
     * image to the center, rotates it by 180 degrees (PI radians), and then
     * translates it back. This preserves the original image dimensions.
     * </p>
     * 
     * @param input The image to apply the 180-degree rotation to.
     * @return The resulting rotated image.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        
        AffineTransform transform = new AffineTransform();
        
        transform.translate(width / 2.0, height / 2.0);
        transform.rotate(Math.PI); // 180 degrees in radians
        transform.translate(-width / 2.0, -height / 2.0);
        
        AffineTransformOp op = new AffineTransformOp(transform, AffineTransformOp.TYPE_BILINEAR);
        
        BufferedImage rotatedImage = new BufferedImage(width, height, input.getType());
        
        return op.filter(input, rotatedImage);
    }
}