package cosc202.andie;

import cosc202.andie.util.ImageConvolution;

import java.awt.image.BufferedImage;
import java.awt.image.Kernel;

public class SombelEdgeFilter implements ImageOperation, java.io.Serializable {
    private final String type;
    private final Kernel verticalKernel = new Kernel(3, 3, new float[]{-1 / 2f, -1, -1 / 2f, 0, 0, 0, 1 / 2f, 1f, 1 / 2f});
    private final Kernel horizontalKernel = new Kernel(3, 3, new float[]{-1 / 2f, 0, 1 / 2f, -1, 0, 1, -1 / 2f, 0, 1 / 2f});

    public SombelEdgeFilter(String type) {
        this.type = type;
    }

    @Override
    public BufferedImage apply(BufferedImage input) {
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
        if (type.equals("V")) {
            return new ImageConvolution(verticalKernel, true).filter(input, output);
        } else if (type.equals("H")) {
            return new ImageConvolution(horizontalKernel, true).filter(input, output);
        } else {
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
