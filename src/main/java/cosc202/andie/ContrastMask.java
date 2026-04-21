package cosc202.andie;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;

/**
 *<p>
 *     Image operation to apply a contrast mask to an image
 * </p>
 * <p>
 *     
 * </p>
 */
public class ContrastMask implements ImageOperation, java.io.Serializable{
    
    private int radius;
    private int strength;
    
    /**
     * <p>
     * Create a new ContrastMask operation.
     * </p>
     */
    ContrastMask(int radius, int strength){
        this.radius = radius;
        this.strength = strength;
    }
    
    /**
     * <p>
     * Applies a contrast mask to an image.
     * </p>
     *
     * <p>
     * 
     * 
     * </p>
     *
     * @param input The original image to apply changes to
     * @return The resulting image after changes
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        //makes a deep copy of the image
        //see EditableImage deepCopy method
        ColorModel cm = input.getColorModel();
        boolean isAlphaPremultiplied = cm.isAlphaPremultiplied();
        WritableRaster raster = input.copyData(input.getRaster().createCompatibleWritableRaster());
        BufferedImage deepCopy = new BufferedImage(cm, raster, isAlphaPremultiplied, null);
        
        //convert to image to greyscale
        ConvertToGrey ctg = new ConvertToGrey();
        deepCopy = ctg.apply(deepCopy);
        
        //invert
        ImageInversion invert = new ImageInversion();
        deepCopy = invert.apply(deepCopy);
        
        //gaussian blur
        GaussianBlurFilter gb = new GaussianBlurFilter(radius);
        deepCopy = gb.apply(deepCopy);
        
        //changes transparency (uses strength datafield)
        
        //blend
        for (int y = 0; y < input.getHeight(); y++) { 
            for (int x = 0; x < input.getWidth(); x++) { 
                
                //gets values of each channel
                int argb = input.getRGB(x, y); 
                int a = (argb & 0xFF000000) >>> 24; 
                int r = (argb & 0x00FF0000) >> 16; 
                int g = (argb & 0x0000FF00) >> 8; 
                int b = (argb & 0x000000FF);

                //gets values of each channel
                int maskARGB = deepCopy.getRGB(x, y); 
                int maskA = ((maskARGB & 0xFF000000) >>> 24)*(strength/10); 
                int maskR = (maskARGB & 0x00FF0000) >> 16; 
                int maskG = (maskARGB & 0x0000FF00) >> 8; 
                int maskB = (maskARGB & 0x000000FF);               
                
                int newR = blend(r/255, maskR/255, maskA);
                int newG = blend(g/255, maskG/255, maskA);
                int newB = blend(b/255, maskB/255, maskA);
                
                //rebuild pixel values
                argb = (a << 24) | (newR << 16) | (newG << 8) | newB;
                
                //inserts new pixel into the image
                input.setRGB(x, y, argb);              
            }
        }
        
        return input;
    }
    
    /**
     * <p>
     * Blends the mask value with the original image value
     * <p>
     * <p>
     * Uses soft light
     * <p>
     * @param baseValue value of the channel from the original image
     * @param maskValue value of the channel from the mask
     * @param maskAlpha opacity of the mask
     * @return blended value of the channel
     */
    public int blend(int baseValue, int maskValue, int maskAlpha){
        int blendedValue = (1 - 2*maskValue)*((int)Math.pow(baseValue, 2))+2*maskValue*baseValue;
        int weight = maskAlpha/255;
        int weightedValue = blendedValue * weight + baseValue * (1 - weight);
        return weightedValue;
    }
    
}
