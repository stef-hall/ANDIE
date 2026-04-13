package cosc202.andie.util;

import java.awt.image.BufferedImage;
import java.awt.image.Kernel;

public class ImageConvolution {
    private Kernel kernel;
    private boolean applyOffset;
    /**
     * Applies a convolution filter to an image using a given kernel.
     * Optionally adds an offset (used for effects like embossing).
     * @param kernel The kernel to use for convolution.
     * @param applyOffset Whether to apply an offset to the result.
     */
    public ImageConvolution(Kernel kernel, boolean applyOffset) {
        this.kernel = kernel;
        this.applyOffset = applyOffset;
    }

    /**
     * Applies the kernel to the input image and stores the result in the output image.
     * @param inputImage The input image to apply the kernel to.
     * @param outputImage The output image where the result will be stored.
     */
    public final BufferedImage filter(BufferedImage inputImage, BufferedImage outputImage) {
        int radius = kernel.getWidth() / 2;
        int diameter = 2 * radius + 1;
        float[][] data = new float[diameter][diameter];
        int index = 0;
        for (float ea : kernel.getKernelData(null)) {
            int row = index / diameter;
            int col = index % diameter;
            data[row][col] = ea;
            index++;
        }

        int height = inputImage.getHeight(), width = inputImage.getWidth();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = inputImage.getRGB(x, y);
                int aChannel = (pixel >> 24) & 0xff;
                int kernelX = 0;
                float rSum = 0, gSum = 0, bSum = 0;
                for (int i = x - radius; i <= x + radius; i++) {
                    int kernelY = 0;
                    for (int j = y - radius; j <= y + radius; j++) {
                        int indexX = i, indexY = j;
                        if (i < 0) {
                            indexX = 0;
                        } else if (i >= width) {
                            indexX = width - 1;
                        }
                        if (j < 0) {
                            indexY = 0;
                        } else if (j >= height) {
                            indexY = height - 1;
                        }

                        int pixelValue = inputImage.getRGB(indexX, indexY);
                        int r = (pixelValue >> 16) & 0xff;
                        int g = (pixelValue >> 8) & 0xff;
                        int b = pixelValue & 0xff;
                        rSum += r * data[kernelY][kernelX];
                        gSum += g * data[kernelY][kernelX];
                        bSum += b * data[kernelY][kernelX];

                        kernelY++;
                    }
                    kernelX++;
                }
                if (applyOffset) {
                    rSum += 128;
                    gSum += 128;
                    bSum += 128;
                }

                rSum = Math.clamp(rSum, 0, 255);
                gSum = Math.clamp(gSum, 0, 255);
                bSum = Math.clamp(bSum, 0, 255);
                outputImage.setRGB(x, y, aChannel << 24 | ((int) (rSum) << 16) | ((int) (gSum) << 8) | (int) (bSum));
            }
        }
        return outputImage;
    }
}
