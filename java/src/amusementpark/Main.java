package amusementpark;

import amusementpark.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Запуск приложения
public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.out.println(
                    "Используется стандартное оформление."
                );
            }

            MainFrame frame = new MainFrame();

            frame.setVisible(true);
        });
    }
}