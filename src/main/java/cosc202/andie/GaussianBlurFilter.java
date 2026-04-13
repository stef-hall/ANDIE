package cosc202.andie;

import cosc202.andie.util.ImageConvolution;

import java.awt.image.*;
import java.util.*;

/**
 * <p>
 *     Image operation to apply a Gaussian Blur Filter
 * </p>
 * <p>
 *     A Gaussian Blur Filter blurs an image by replacing each pixel by a specific value
 *     from a 2D Gaussian distribution, and is implemented using convolution
 * </p>
 */
public class GaussianBlurFilter implements ImageOperation, java.io.Serializable{
    /**
     * Size of the filter to apply. A radius of 1 is a 3x3 filter, a radius of 2
     * is a 5x5 filter and so on.
     */
    private int radius;

    /**
     * <p>
     * Construct a Gaussian Blur filter with the given size.
     * </p>
     *
     * <p>
     * The size of the filter is the 'radius' of the convolution kernel used. A
     * size of 1 is a 3x3 filter, 2 is 5x5, and so on. Larger filters give a
     * stronger blurring effect.
     * </p>
     *
     * @param radius The radius of the newly constructed MeanFilter
     */
    GaussianBlurFilter(int radius){
        this.radius = radius;
    }
    /**
     * <p>
     * Construct a Gaussian Blur filter with the default size.
     * </p
     * >
     * <p>
     * By default, a Gaussian Blur filter has radius 1.
     * </p>
     *
     * @see GaussianBlurFilter(int)
     */
    @SuppressWarnings("unused")
    GaussianBlurFilter(){
        this.radius = 1;
    }


    /**
     * <p>
     * Apply a Gaussian Blur filter to an image.
     * </p>
     *
     * <p>
     * As with many filters, the Gaussian Blur filter is implemented via convolution. The
     * radius specifies the size of the convolution kernel. Larger radii lead to stronger blurring.
     * </p>
     *
     * @param input The image to apply the Gaussian Blur filter to.
     * @return The resulting (blurred) image.
     */
    @Override
    public BufferedImage apply(BufferedImage input){
        int diameter = 2 * radius + 1;
        int size = diameter * diameter;
        float[] array = new float[size];

        // Sum of the all values from Gaussian Formula
        float sum = 0;

        int index = 0;
        // Filling the array with values given by the gaussianFormula
        // First loop is for x values
        for (int i = 0; i < diameter; i++){
            //The second loop is for y values
            for(int j = 0; j < diameter; j++){
                // Location from the center of the convolutional matrix
                int x = i - radius;
                int y = j - radius;
                float value = gaussianFormula(x, y);
                sum += value;
                array[index++] = value;
            }
        }

        // Dividing each value in the array but the sum of the Gaussian operations
        for(int i = 0; i < size; i++){
            array[i] /= sum;
        }

        Kernel kernel = new Kernel(diameter, diameter, array);
        ImageConvolution convOp = new ImageConvolution(kernel, false);
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
        convOp.filter(input, output);
        return output;
    }


    /**
     *  Calculates the value of the Gaussian formula at a given location
     *  in the convolutional matrix.
     *
     * @param x the x location from the center of the convolutional matrix
     * @param y the y location from the center of the convolutional matrix
     * @return the value that the Gaussian formula gives
     */
    private float gaussianFormula(int x, int y) {
        float standardDeviation = radius / 3.0f;
        float standardDeviationSquared = standardDeviation * standardDeviation;
        float exponent = -((x * x + y * y) / (2.0f * standardDeviationSquared));
        return (float) ((1.0 / (2.0 * Math.PI * standardDeviationSquared)) * Math.exp(exponent));
    }
}
