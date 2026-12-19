package amusementpark;

import amusementpark.ui.MainFrame;
import amusementpark.ui.AppTheme;

import javax.swing.SwingUtilities;

// Запуск приложения
public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            AppTheme.apply();

            MainFrame frame = new MainFrame();

            frame.setVisible(true);
        });
    }
}