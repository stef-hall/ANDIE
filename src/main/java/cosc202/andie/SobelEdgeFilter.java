package cosc202.andie;

import cosc202.andie.util.ImageConvolution;
import java.awt.image.BufferedImage;
import java.awt.image.Kernel;

/**
 * <p>
 * Applies a Sobel edge detection filter to an image.
 * </p>
 *
 * <p>
 * This filter detects edges by computing intensity gradients using two
 * convolution kernels: one for horizontal changes and one for vertical changes.
 * Depending on the selected type, the filter can return horizontal edges,
 * vertical edges, or the combined gradient magnitude.
 * </p>
 *
 * <p>
 * The Sobel operator highlights regions of rapid intensity change, which
 * typically correspond to edges in the image.
 * </p>
 */
public class SobelEdgeFilter implements ImageOperation, java.io.Serializable {
    private final String type;
    private final Kernel verticalKernel = new Kernel(3, 3, new float[]{-1 / 2f, -1, -1 / 2f, 0, 0, 0, 1 / 2f, 1f, 1 / 2f});
    private final Kernel horizontalKernel = new Kernel(3, 3, new float[]{-1 / 2f, 0, 1 / 2f, -1, 0, 1, -1 / 2f, 0, 1 / 2f});

    /**
     * Constructs a Sobel-Edge filter with a specified type.
     *
     * @param type The type of edge detection:
     *  "H" for horizontal, "V" for vertical, or "C" for combined edges.
     */
    public SobelEdgeFilter(String type) {
        this.type = type;
    }

    /**
     * <p>
     * Applies the Sobel edge filter to the input image.
     * </p>
     *
     * <p>
     * If the type is "H", only horizontal edges are returned.
     * If the type is "V", only vertical edges are returned.
     * If the type is "C", the combined edges are returned.
     * </p>
     *
     * @param input The image to apply the Sobel filter to.
     * @return The image containing the detected edges.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);

        if (type.equals("V")) {
            return new ImageConvolution(verticalKernel, true).filter(input, output);

        } else if (type.equals("H")) {
            return new ImageConvolution(horizontalKernel, true).filter(input, output);

        } else if (type.equals("C")){
            BufferedImage horizontal = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
            BufferedImage vertical = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);

            horizontal = new ImageConvolution(horizontalKernel, true).filter(input, horizontal);
            vertical = new ImageConvolution(verticalKernel, true).filter(input, vertical);

            for (int y = 0; y < output.getHeight(); y++) {
                for (int x = 0; x < output.getWidth(); x++) {
                    output.setRGB(x, y, getMagnitudeRGB(horizontal.getRGB(x, y), vertical.getRGB(x, y)));
                }
            }
        }
        return output;
    }

    /**
     * <p>
     * Computes the magnitude of a pixel using horizontal and vertical Sobel results.
     * </p>
     *
     * @param horizontalPixel The pixel value from the horizontal convolution.
     * @param verticalPixel   The pixel value from the vertical convolution.
     * @return The combined RGB value.
     */
    private int getMagnitudeRGB(int horizontalPixel, int verticalPixel) {

        int alphaChannel = (horizontalPixel & 0xFF000000) >>> 24;

        int hR = (horizontalPixel & 0x00FF0000) >> 16;
        int hG = (horizontalPixel & 0x0000FF00) >> 8;
        int hB = (horizontalPixel & 0x000000FF);

        int vR = (verticalPixel & 0x00FF0000) >> 16;
        int vG = (verticalPixel & 0x0000FF00) >> 8;
        int vB = (verticalPixel & 0x000000FF);

        int offset = 128;

        int r = (int) Math.sqrt((hR - offset) * (hR - offset) + (vR - offset) * (vR - offset));
        int g = (int) Math.sqrt((hG - offset) * (hG - offset) + (vG - offset) * (vG - offset));
        int b = (int) Math.sqrt((hB - offset) * (hB - offset) + (vB - offset) * (vB - offset));

        r = Math.clamp(r, 0, 255);
        g = Math.clamp(g, 0, 255);
        b = Math.clamp(b, 0, 255);

        return (alphaChannel << 24) | (r << 16) | (g << 8) | b;
    }
}