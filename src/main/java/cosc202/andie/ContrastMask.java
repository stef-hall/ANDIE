package cosc202.andie;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;

/**
 *<p>
 *     Image operation to apply a contrast mask to an image
 * </p>
 * <p>
 *     A contrast mask is a technique that reduces the contrast of an image by 
 *     bringing out hard to see details in both the dark and light areas of an image.
 * </p>
 */
public class ContrastMask implements ImageOperation, java.io.Serializable{
    
    private int radius;
    private int strength;
    private String blend;
    
    /**
     * <p>
     * Create a new ContrastMask operation.
     * </p>
     */
    ContrastMask(int radius, int strength, String blend){
        this.radius = radius;
        this.strength = strength;
        this.blend = blend;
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
        
        //invert channels so now we have a black and white negative
        ImageInversion invert = new ImageInversion();
        deepCopy = invert.apply(deepCopy);
        
        //blur the mask
        GaussianBlurFilter gb = new GaussianBlurFilter(radius);
        deepCopy = gb.apply(deepCopy);
        
        //blend
        for (int y = 0; y < input.getHeight(); y++) { 
            for (int x = 0; x < input.getWidth(); x++) { 
                
                //gets values of each channel from original
                int argb = input.getRGB(x, y); 
                int a = (argb & 0xFF000000) >>> 24; 
                double r = ((argb & 0x00FF0000) >> 16)/255.0; 
                double g = ((argb & 0x0000FF00) >> 8)/255.0; 
                double b = ((argb & 0x000000FF))/255.0;

                //gets values of each channel from mask
                int maskARGB = deepCopy.getRGB(x, y); 
                double maskA = ((maskARGB & 0xFF000000) >>> 24)*(strength/100.0);//changes tranparency of the mask according to user input
                double maskR = ((maskARGB & 0x00FF0000) >> 16)/255.0; 
                double maskG = ((maskARGB & 0x0000FF00) >> 8)/255.0; 
                double maskB = (maskARGB & 0x000000FF)/255.0;               
                
                //final blended value of colour channels
                int newR = blend(r, maskR, maskA);
                int newG = blend(g, maskG, maskA);
                int newB = blend(b, maskB, maskA);
                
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
     * Uses soft light blend formula to return the blended value of one colour
     * channel from one pixel between the original image and the mask.
     * <p>
     * @param baseValue value of the channel from the original image
     * @param maskValue value of the channel from the mask
     * @param maskAlpha opacity of the mask
     * @return blended value of the channel
     */
    public int blend(double baseValue, double maskValue, double maskAlpha){
        double blendedValue = 0;
        switch (blend) {
            case("Pegtop")://soft light pegtop
                blendedValue = (1 - 2*maskValue)*(Math.pow(baseValue, 2))+2*maskValue*baseValue;
                break;
            case("Photoshop")://2012 Photoshop
                if(maskValue < 0.5){
                    blendedValue = (2*(baseValue*maskValue))+(Math.pow(baseValue, 2)*(1 - (2*maskValue)));
                }else{
                    blendedValue = (2*(baseValue*(1-maskValue))+(Math.sqrt(baseValue)*(2*maskValue-1)));
                }
                break;
            case("Illusions.hu")://soft light illusions.hu
                blendedValue = Math.pow(baseValue, Math.pow(2,(2*(0.5 - maskValue))));
                break;
            case("W3C")://soft light w32
                if(maskValue <= 0.5){
                    blendedValue = baseValue - (1 - (2*maskValue)) * baseValue * (1 - baseValue);
                }else{
                    double g;
                    if(baseValue <= 0.25){
                        g = ((16*baseValue - 12)*baseValue + 4)*baseValue;
                    }else{
                        g = Math.sqrt(baseValue);
                    }
                    blendedValue = baseValue + (2*maskValue - 1)*(g - baseValue);
                }
                break;
        }
        double weight = maskAlpha/255.0;
        double weightedValue = (blendedValue * weight + baseValue * (1 - weight))*255;
        return (int)weightedValue;
    }
    
}
