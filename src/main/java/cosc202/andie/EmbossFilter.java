package cosc202.andie;

import cosc202.andie.util.ImageConvolution;

import java.awt.image.BufferedImage;
import java.awt.image.Kernel;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * Applies an Emboss filter to an image.
 * </p>
 *
 * <p>
 * This filter creates an emboss effect by highlighting edges and adding light and shadow,
 * making the image look raised or 3D.
 * </p>
 **/
public class EmbossFilter implements ImageOperation, java.io.Serializable {
    private String directionOfEmboss;
    private static final Map<String, float[]> embossKernels = new HashMap<>();

    // Initialize the embossed kernels
    static {
        embossKernels.put("W", new float[]{0, 0, 0, 1, 0, -1, 0, 0, 0});
        embossKernels.put("NW", new float[]{1, 0, 0, 0, 0, 0, 0, 0, -1});
        embossKernels.put("N", new float[]{0, 1, 0, 0, 0, 0, 0, -1, 0});
        embossKernels.put("NE", new float[]{0, 0, 1, 0, 0, 0, -1, 0, 0});
        embossKernels.put("E", new float[]{0, 0, 0, -1, 0, 1, 0, 0, 0});
        embossKernels.put("SE", new float[]{-1, 0, 0, 0, 0, 0, 0, 0, 1});
        embossKernels.put("S", new float[]{0, -1, 0, 0, 0, 0, 0, 1, 0});
        embossKernels.put("SW", new float[]{0, 0, -1, 0, 0, 0, 1, 0, 0});
    }

    /**
     * Constructs an Emboss filter with a specified type.
     *
     * @param directionOfEmboss The direction of embossing:
     */
    public EmbossFilter(String directionOfEmboss) {
        this.directionOfEmboss = directionOfEmboss;
    }

    /**
     * <p>
     * Applies the Emboss filter to the input image.
     * </p>
     *
     * <p>
     * Returns a new BufferedImage containing the embossed image
     * based on the direction of embossing.
     * </p>
     *
     * @param input The image to apply the Edge filter to.
     * @return The image containing the detected edges.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        // Hardcoded size for height and width
        float[] array = embossKernels.get(directionOfEmboss);
        Kernel kernel = new Kernel(3, 3, array);
        ImageConvolution convOp = new ImageConvolution(kernel, true);
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
        convOp.filter(input, output);
        return output;
    }
}
