package amusementpark.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// Фирменное изображение колеса обозрения
public class FerrisWheelIcon implements Icon {

    private final int size;

    public FerrisWheelIcon(int size) {
        this.size = size;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(
        Component component,
        Graphics graphics,
        int x,
        int y
    ) {

        Graphics2D g =
            (Graphics2D) graphics.create();

        g.translate(x, y);

        g.scale(size / 100.0, size / 100.0);

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(AppTheme.GOLD);
        g.setStroke(new BasicStroke(2));

        int centerX = 50;
        int centerY = 38;
        int radius = 30;

        // Внешний круг
        g.drawOval(
            centerX - radius,
            centerY - radius,
            radius * 2,
            radius * 2
        );

        // Спицы и кабинки
        for (int i = 0; i < 8; i++) {

            double angle = i * Math.PI / 4;

            int cabinX = centerX
                + (int) (radius * Math.cos(angle));

            int cabinY = centerY
                + (int) (radius * Math.sin(angle));

            g.drawLine(
                centerX, centerY,
                cabinX, cabinY
            );

            g.fillRoundRect(
                cabinX - 5,
                cabinY - 5,
                10, 10, 3, 3
            );
        }

        // Опоры колеса
        g.drawLine(50, 38, 27, 88);
        g.drawLine(50, 38, 73, 88);
        g.drawLine(27, 88, 73, 88);

        // Центральная ось
        g.fillOval(45, 33, 10, 10);

        g.dispose();
    }
}