/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.SecondaryLoop;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 *
 * @author halst863
 */
public class MouseSelection {
    /**
     * Selections smaller than this area are treated as a cancelled drag.
     */
    private static final int CANCEL_THRESHOLD = 40;

    public static int[] select(ImagePanel imagePanel) {
        if (imagePanel == null || !imagePanel.getImage().hasImage()) {
            return null;
        }

        final Cursor originalCursor = imagePanel.getCursor();
        imagePanel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        final int[] result = new int[4]; // left, top, right, bottom
        final SecondaryLoop loop = EventQueue.isDispatchThread()
                ? imagePanel.getToolkit().getSystemEventQueue().createSecondaryLoop()
                : null;

        MouseAdapter adapter = new MouseAdapter() {
            private Point start = null;
            private Point end = null;

            @Override
            public void mousePressed(MouseEvent e) {
                start = clampToImage(imagePanel, e.getPoint());
                end = start;
                imagePanel.setSelectionRectangle(toRectangle(start, end));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (start == null) {
                    return;
                }
                end = clampToImage(imagePanel, e.getPoint());
                imagePanel.setSelectionRectangle(toRectangle(start, end));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (start == null) {
                    return;
                }
                
                end = clampToImage(imagePanel, e.getPoint());
                Rectangle selection = toRectangle(start, end);

                if (selection.width <= 0 || selection.height <= 0
                        || selection.width * selection.height < CANCEL_THRESHOLD) {
                    result[0] = -1;
                    finishSelection(imagePanel, this, loop, originalCursor);
                    return;
                }

                result[0] = start.x;
                result[1] = start.y;
                result[2] = end.x;
                result[3] = end.y;

                finishSelection(imagePanel, this, loop, originalCursor);
            }
        };

        imagePanel.addMouseListener(adapter);
        imagePanel.addMouseMotionListener(adapter);
        
        if (loop != null) {
            loop.enter();
        }

        if (result[0] == -1) {
            if (loop == null) {
                imagePanel.clearSelectionRectangle();
            }
            return null;
        }

        return result;
    }

    private static void finishSelection(ImagePanel imagePanel, MouseAdapter adapter, SecondaryLoop loop, Cursor originalCursor) {
        imagePanel.removeMouseListener(adapter);
        imagePanel.removeMouseMotionListener(adapter);
        imagePanel.clearSelectionRectangle();
        imagePanel.setCursor(originalCursor);
        if (loop != null) {
            loop.exit();
        }
    }
    
    private static Point clampToImage(ImagePanel imagePanel, Point panelPoint) {
        double scale = imagePanel.getScaleFactor();
        int imageWidth = imagePanel.getImage().getCurrentImage().getWidth();
        int imageHeight = imagePanel.getImage().getCurrentImage().getHeight();
        
        int imageX = (int) Math.floor(panelPoint.x / scale);
        int imageY = (int) Math.floor(panelPoint.y / scale);
        
        imageX = Math.max(0, Math.min(imageX, imageWidth - 1));
        imageY = Math.max(0, Math.min(imageY, imageHeight - 1));
        
        return new Point(imageX, imageY);
    }
    
    private static Rectangle toRectangle(Point start, Point end) {
        int left = Math.min(start.x, end.x);
        int top = Math.min(start.y, end.y);
        int width = Math.abs(end.x - start.x);
        int height = Math.abs(end.y - start.y);
        
        return new Rectangle(left, top, width, height);
    }
}
