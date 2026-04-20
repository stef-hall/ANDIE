package cosc202.andie;

import java.awt.image.BufferedImage;

/**
 * <p>
 * ImageOperation to apply a Pixelation filter.
 * </p>
 *
 * <p>
 * A Pixelation filter takes blocks of pixels and averages their RGB values to create a
 * new pixel which is then placed in the same block for all pixels in the block.
 * </p>
 */
public class PixelationFilter implements ImageOperation, java.io.Serializable {
    // The size of the block to average
    private int blockSize;

    /**
     * <p>
     * Construct a Pixelation filter with the given size.
     * </p>
     *
     * <p>
     * The size of the filter is the blockSize squared. A
     * size of 2 is a 2x2 filter and so on. Larger filters give a bigger pixelation block effect.
     * </p>
     *
     * @param blockSize The radius of the newly constructed MeanFilter
     */
    public PixelationFilter(int blockSize) {
        this.blockSize = blockSize;
    }

    /**
     * <p>
     * Apply a Pixelation filter to an image.
     * </p>
     *
     * @param input The image to apply the Mean filter to.
     * @return The resulting pixelated image.
     */
    @Override
    public BufferedImage apply(BufferedImage input) {
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
        int height = input.getHeight();
        int width = input.getWidth();
        for (int y = 0; y < height; y += blockSize) {
            for (int x = 0; x < width; x += blockSize) {
                int alphaChannel = input.getRGB(x, y) & 0xFF000000 >> 24;
                int rSum = 0, gSum = 0, bSum = 0;
                for (int i = 0; i < blockSize; i++) {
                    for (int j = 0; j < blockSize; j++) {
                        int fixedHeight = y + i, fixedWidth = x + j;
                        if (y + i >= height) {
                            fixedHeight = height - 1;
                        }
                        if (x + j >= width) {
                            fixedWidth = width - 1;
                        }
                        int pixel = input.getRGB(fixedWidth, fixedHeight);
                        rSum += (pixel & 0x00FF0000) >> 16;
                        gSum += (pixel & 0x0000FF00) >> 8;
                        bSum += (pixel & 0x000000FF);
                    }
                }
                int avgR = rSum / (blockSize * blockSize);
                int avgG = gSum / (blockSize * blockSize);
                int avgB = bSum / (blockSize * blockSize);
                int newPixel = (alphaChannel << 24) | (avgR << 16) | (avgG << 8) | avgB;

                for (int i = 0; i < blockSize; i++) {
                    for (int j = 0; j < blockSize; j++) {
                        int fixedHeight = y + i, fixedWidth = x + j;
                        if (fixedHeight >= height) {
                            fixedHeight = height - 1;
                        }
                        if (fixedWidth >= width) {
                            fixedWidth = width - 1;
                        }
                        output.setRGB(fixedWidth, fixedHeight, newPixel);
                    }
                }
            }
        }
        return output;
    }
}
