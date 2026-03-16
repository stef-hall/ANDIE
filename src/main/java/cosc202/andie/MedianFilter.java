package cosc202.andie;

import java.awt.image.*;
import java.util.*;

public class MedianFilter implements ImageOperation, java.io.Serializable{
    private int radius;

    MedianFilter(int radius){
        this.radius = radius;
    }
    @SuppressWarnings("unused")
    MedianFilter(){
        this.radius = 1;
    }
    @Override
    public BufferedImage apply(BufferedImage image) {
        BufferedImage output = new BufferedImage(image.getColorModel(), image.copyData(null), image.isAlphaPremultiplied(), null);

        int size = (2 * radius + 1) * (2 * radius + 1);

        int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        int[] aValues = new int[size];
        int[] rValues = new int[size];
        int[] gValues = new int[size];
        int[] bValues = new int[size];

        int index = 0;
        for(int x = radius; x < image.getWidth() - radius; x++){
            for(int y = radius; y < image.getHeight() - radius; y++){

                index = 0;

                for(int i = x - radius; i <= x + radius; i++){
                    for(int j = y - radius; j <= y + radius; j++){
                        int argb = pixels[j * image.getWidth() + i];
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
                Arrays.sort(aValues);
                Arrays.sort(rValues);
                Arrays.sort(gValues);
                Arrays.sort(bValues);
                int aMedian = aValues[size / 2];
                int rMedian = rValues[size / 2];
                int gMedian = gValues[size / 2];
                int bMedian = bValues[size / 2];
                int argb = (aMedian << 24) | (rMedian << 16) | (gMedian << 8) | bMedian;
                output.setRGB(x, y, argb);
            }
        }

        return output;
    }
}
