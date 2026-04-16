package cosc202.andie;

import java.awt.*;
import java.awt.image.BufferedImage;

public class DrawRectangle implements ImageOperation, java.io.Serializable {

    private int x1, y1, x2, y2;
    private Color colour;

    public DrawRectangle(int x1, int y1, int x2, int y2, Color colour) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.colour = colour;
    }


    @Override
    public BufferedImage apply(BufferedImage input) {

        BufferedImage output = new BufferedImage(
                input.getWidth(),
                input.getHeight(),
                input.getType()
        );

        Graphics2D g2d = output.createGraphics();
        g2d.drawImage(input, 0, 0, null);

        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        g2d.setColor(colour);

        g2d.drawRect(x, y, width ,height);

        g2d.dispose();
        return output;
    }
}
