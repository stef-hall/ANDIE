/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;
import java.awt.image.BufferedImage;
import java.io.Serializable;

/**
 *
 * @author halst863
 */
public class CropAction implements ImageOperation, Serializable {
    private final int left;
    private final int top;
    private final int right;
    private final int bottom;
    
    CropAction (int left, int top, int right, int bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }
    
    @Override
    public BufferedImage apply(BufferedImage input) {
        int clampedLeft = Math.max(0, Math.min(left, input.getWidth() - 1));
        int clampedTop = Math.max(0, Math.min(top, input.getHeight() - 1));
        int clampedRight = Math.max(clampedLeft + 1, Math.min(right, input.getWidth()));
        int clampedBottom = Math.max(clampedTop + 1, Math.min(bottom, input.getHeight()));
        
        return input.getSubimage(
                clampedLeft,
                clampedTop,
                clampedRight - clampedLeft,
                clampedBottom - clampedTop
        );
    }
    
}
