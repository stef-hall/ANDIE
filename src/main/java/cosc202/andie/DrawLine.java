package cosc202.andie;

import java.awt.*;
import java.awt.image.BufferedImage;

public class DrawLine implements ImageOperation, java.io.Serializable {

    private int x1, y1, x2, y2, Thickness;
    private Color colour;

    public DrawLine(int x1, int y1, int x2, int y2, Color colour, int Thickness) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.colour = colour;
        this.Thickness = Thickness;
    }


    @Override
    public BufferedImage apply(BufferedImage input) {

        BufferedImage output = new BufferedImage(
                input.getWidth(),
                input.getHeight(),
                input.TYPE_INT_ARGB
        );

        Graphics2D g2d = output.createGraphics();
        g2d.drawImage(input, 0, 0, null);
        g2d.setStroke(new BasicStroke(Thickness)); 
        g2d.setColor(colour);

        g2d.drawLine(x1, y1, x2, y2);

        g2d.dispose();
        return output;
    }
}
