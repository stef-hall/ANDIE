package cosc202.andie;

import java.awt.image.*;

/**
 * <p>
 * Image Operation to swap between colour channels.
 * <p>
 *
 * @author hunterlynch
 * @version 1.0
 */
public class ColourChannelSwap implements ImageOperation, java.io.Serializable {
    
    private String channel;
    
    /**
     * <p>
     * create a new ColourChannelSwap operation.
     * <p>
     * 
     * 6 permutations: RGB, RBG, GRB, GBR, BRG, BGR
     */
    ColourChannelSwap(String channel) {
        this.channel = channel;
    }
    
    /**
     * <p>
     * Apply a colour channel swap to an image
     * <p>
     * @param input the image to be colour channel swapped
     * @return the image in a new colourway.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        
        int rIndex = 0;
        int gIndex = 1;
        int bIndex = 2;
        
        // set up order in which to switch
        switch (channel) {
            case("RGB"):
                break;
            case("RBG"):
                rIndex = 0; gIndex = 2; bIndex = 1;
                break;
            case("GRB"):
                rIndex = 1; gIndex = 0; bIndex = 2;
                break;
            case("GBR"):
                rIndex = 1; gIndex = 2; bIndex = 0;
                break;
            case("BRG"):
                rIndex = 2; gIndex = 0; bIndex = 1;
                break;
            case("BGR"):
                rIndex = 2; gIndex = 1; bIndex = 0;
                break;
        }
        int[] order = {rIndex, gIndex, bIndex};
                
        for(int y = 0; y < input.getHeight(); y++) {
            for(int x = 0; x < input.getWidth(); x++) {
                
                // extract rgb
                int argb = input.getRGB(x, y);
                int a = (argb & 0xFF000000) >>> 24;
                int r = (argb & 0x00FF0000) >> 16;
                int g = (argb & 0x0000FF00) >> 8;
                int b = (argb & 0x000000FF);
                
                int rgb[] = {r, g, b};
                
                // set new order
                int newR = rgb[order[0]];
                int newG = rgb[order[1]];
                int newB = rgb[order[2]];
                
                argb = (a << 24) | (newR << 16) | (newG << 8) | newB;
                input.setRGB(x, y, argb);
            }
        }
                
        
        return input;
    }
}
