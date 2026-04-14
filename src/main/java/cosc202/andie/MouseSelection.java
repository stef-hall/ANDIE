/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 *
 * @author halst863
 */
public class MouseSelection {

    public static int[] select(ImagePanel imagePanel) {
        final int[] result = new int[4]; // x, y, width, height
        final Object lock = new Object();

        MouseAdapter adapter = new MouseAdapter() {
            Point start = null;
            Point end = null;

            @Override
            public void mousePressed(MouseEvent e) {
                start = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                end = e.getPoint();
                imagePanel.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                end = e.getPoint();

                int x = Math.min(start.x, end.x);
                int y = Math.min(start.y, end.y);
                int w = Math.abs(start.x - end.x);
                int h = Math.abs(start.y - end.y);

                result[0] = x;
                result[1] = y;
                result[2] = w;
                result[3] = h;

                imagePanel.removeMouseListener(this);
                imagePanel.removeMouseMotionListener(this);

                synchronized (lock) {
                    lock.notify();
                }
            }
        };

        imagePanel.addMouseListener(adapter);
        imagePanel.addMouseMotionListener(adapter);

        synchronized (lock) {
            try {
                lock.wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        return result;
    }
}