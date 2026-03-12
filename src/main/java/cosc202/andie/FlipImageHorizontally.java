/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

/**
 *
 * @author maste
 */
public class FlipImageHorizontally implements ImageOperation, java.io.Serializable {
    
    FlipImageHorizontally(){}
    
    @Override
    public BufferedImage apply(BufferedImage input){
        AffineTransform tx = AffineTransform.getScaleInstance(-1,1);
        int width = input.getWidth();
        tx.translate(-width, 0);
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        BufferedImage flippedImage = op.filter(input, null);
        return flippedImage;
    }
    
}
