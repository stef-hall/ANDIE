package cosc202.andie;

import cosc202.andie.util.ImageConvolution;
import java.awt.image.BufferedImage;
import java.awt.image.Kernel;
import java.util.HashMap;
import java.util.Map;

public class EmbossFilter implements ImageOperation, java.io.Serializable{
    private String directionOfEmboss;
    private static final Map<String, float[]> embossKernels = new HashMap<>();

    static{
        embossKernels.put("W",  new float[]{0,0,0, 1,0,-1, 0,0,0});
        embossKernels.put("NW", new float[]{1,0,0, 0,0,0, 0,0,-1});
        embossKernels.put("N",  new float[]{0,1,0, 0,0,0, 0,-1,0});
        embossKernels.put("NE", new float[]{0,0,1, 0,0,0, -1,0,0});
        embossKernels.put("E",  new float[]{0,0,0, -1,0,1, 0,0,0});
        embossKernels.put("SE", new float[]{-1,0,0, 0,0,0, 0,0,1});
        embossKernels.put("S",  new float[]{0,-1,0, 0,0,0, 0,1,0});
        embossKernels.put("SW", new float[]{0,0,-1, 0,0,0, 1,0,0});
    }

    public EmbossFilter(){}

    public EmbossFilter(String directionOfEmboss){
        this.directionOfEmboss = directionOfEmboss;
    }

    @Override
    public BufferedImage apply(BufferedImage input){
        // Hardcoded size for height and width
        float[] array = embossKernels.get(directionOfEmboss);
        Kernel kernel = new Kernel(3, 3, array);
        ImageConvolution convOp = new ImageConvolution(kernel, true);
        BufferedImage output = new BufferedImage(input.getColorModel(), input.copyData(null), input.isAlphaPremultiplied(), null);
        convOp.filter(input, output);
        return output;
    }
}
