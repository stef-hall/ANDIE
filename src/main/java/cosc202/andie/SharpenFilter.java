package cosc202.andie;

import cosc202.andie.util.ImageConvolution;

import java.awt.image.*;
import java.util.*;


/**
 * <p>
 *     Image operation to apply a Sharpen Filter
 * </p>
 * <p>
 *     A Sharpen Filter sharpens an image by increasing the center pixel in a 3x3 kernel
 *     by 3 and making all touching pixels -1/2, and is implemented using convolution
 * </p>
 */
public class SharpenFilter implements ImageOperation, java.io.Serializable {

    // Default constructor no need for another one
    SharpenFilter(){}

    /**
     * <p>
     * Apply a Sharpen filter to an image.
     * </p>
     *
     * <p>
     * As with many filters, the Sharpen filter is implemented via convolution. The
     * size of the convolution kernel is hardcoded to 3x3.
     * </p>
     *
     * @param input The image to apply the Sharpen filter to.
     * @return The resulting (sharpened) image.
     */

    @Override
    public BufferedImage apply(BufferedImage input){
        // Hardcoded size for height and width
        int size = 3;

        // Array filled with values that correspond with the given formula
        float[] array = {0f , -1/2f, 0f, -1/2f, 3f, -1/2f, 0f, -1/2f, 0f};

        Kernel kernel = new Kernel(size, size, array);
        ImageConvolution convOp = new ImageConvolution(kernel, false);
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
        convOp.filter(input, output);

        return output;
    }

}
