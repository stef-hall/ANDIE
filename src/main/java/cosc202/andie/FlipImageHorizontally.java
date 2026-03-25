/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

/**
 * <p>
 *     Image operation to flip an image horizontally.
 * </p>
 * <p>
 *     A horizontal flip (or mirror) operation reverses the image left-to-right,
 *     creating a mirror image effect. This is achieved by applying an affine
 *     transformation with a negative x-scale factor.
 * </p>
 * 
 * @author Sam Tyndall
 * @version 1.0
 */
public class FlipImageHorizontally implements ImageOperation, java.io.Serializable {
    
    /**
     * <p>
     *     Construct a horizontal flip operation.
     * </p>
     * <p>
     *     This constructor creates a new flip operation that will mirror
     *     images horizontally when applied.
     * </p>
     */
    FlipImageHorizontally(){}
    
    /**
     * <p>
     *     Apply a horizontal flip transformation to an image.
     * </p>
     * 
     * <p>
     *     The flip is implemented using an {@link AffineTransform} with a scale of -1
     *     in the x-direction. This effectively mirrors the image across a vertical axis.
     *     After scaling, a translation is applied to shift the image back into the
     *     positive coordinate space. The {@link AffineTransformOp} performs the actual
     *     transformation using nearest neighbor interpolation for speed.
     * </p>
     * 
     * <p>
     *     The transformation matrix used is:
     *     [ -1  0  width ]
     *     [  0  1    0   ]
     *     [  0  0    1   ]
     *     This maps each pixel (x, y) to (width - x - 1, y).
     * </p>
     *
     * @param input The image to flip horizontally.
     * @return The resulting flipped image.
     */
    @Override
    public BufferedImage apply(BufferedImage input){
        // Create an affine transform that scales x by -1 (flipping horizontally)
        AffineTransform tx = AffineTransform.getScaleInstance(-1, 1);
        
        // Get the width of the original image for translation
        int width = input.getWidth();
        
        // Translate the image back into view after scaling
        // Without this, the flipped image would be at negative x coordinates
        tx.translate(-width, 0);
        
        // Create the transformation operation with nearest neighbor interpolation
        // TYPE_NEAREST_NEIGHBOR is used for speed as quality isn't critical for flips
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        
        // Apply the transformation to create the flipped image
        BufferedImage flippedImage = op.filter(input, null);
        
        return flippedImage;
    }
    
}