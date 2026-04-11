package cosc202.andie;

import java.awt.image.*;
import java.util.*;

public class MedianFilter implements ImageOperation, java.io.Serializable{
    /**
     * The size of filter to apply. A radius of 1 is a 3x3 filter, a radius of 2
     * a 5x5 filter, and so forth.
     */
    private int radius;
    /**
     * <p>
     * Construct a Median filter with the given size.
     * </p>
     *
     * <p>
     * The size of the filter is the 'radius' of the neighborhood used to take the median from. A
     * size of 1 is a 3x3 filter, 2 is 5x5, and so on. Larger filters give a
     * stronger smoothing effect.
     * </p>
     *
     * @param radius The radius of the newly constructed MedianFilter
     */
    MedianFilter(int radius){
        this.radius = radius;
    }
    /**
     * <p>
     * Construct a Median filter with the default size.
     * </p
     * >
     * <p>
     * By default, a Median filter has radius 1.
     * </p>
     *
     * @see MedianFilter(int)
     */
    @SuppressWarnings("unused")
    MedianFilter(){
        this.radius = 1;
    }
    @Override
    public BufferedImage apply(BufferedImage image) {
        // Creates the new output image which is a direct copy of input
        BufferedImage output = new BufferedImage(image.getColorModel(), image.copyData(null), image.isAlphaPremultiplied(), null);

        // Sets the size of the neighborhood
        int size = (2 * radius + 1) * (2 * radius + 1);

        // Create an array of every pixel in the input photo
        int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        // Creates an array of each colour channel
        int[] aValues = new int[size];
        int[] rValues = new int[size];
        int[] gValues = new int[size];
        int[] bValues = new int[size];

        int index = 0;
        // Loops through every pixel in the array
        for(int x = 0; x < image.getWidth() - radius; x++){
            for(int y = 0; y < image.getHeight() - radius; y++){

                index = 0;
                // Loops through the local neighborhood
                for(int i = x - radius; i <= x + radius; i++){
                    for(int j = y - radius; j <= y + radius; j++){
                        int tempX = i, tempY = j;
                        if (i < 0){
                            tempX = 0;
                        } else if (i > image.getHeight()){
                            tempX = image.getWidth();
                        }
                        if(j < 0){
                            tempY = 0;
                        } else if(j > image.getHeight()){
                            tempY = image.getHeight();
                        }
                        // Extracts the colour channels from the pixel
                        int argb = pixels[tempY * image.getWidth() + tempX];
                        int a = (argb & 0xFF000000) >>> 24;
                        int r = (argb & 0x00FF0000) >> 16;
                        int g = (argb & 0x0000FF00) >> 8;
                        int b = (argb & 0x000000FF);
                        aValues[index] = a;
                        rValues[index] = r;
                        gValues[index] = g;
                        bValues[index] = b;
                        index++;
                    }
                }
                // Sorts the array and gets the median value
                Arrays.sort(aValues);
                Arrays.sort(rValues);
                Arrays.sort(gValues);
                Arrays.sort(bValues);
                int aMedian = aValues[size / 2];
                int rMedian = rValues[size / 2];
                int gMedian = gValues[size / 2];
                int bMedian = bValues[size / 2];
                int argb = (aMedian << 24) | (rMedian << 16) | (gMedian << 8) | bMedian;
                // Inserts the median value into the output image
                output.setRGB(x, y, argb);
            }
        }

        return output;
    }
}
