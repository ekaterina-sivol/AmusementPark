package amusementpark.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JLabel;

// Главное окно приложения
public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("Парк развлечений — учёт продажи билетов");

        setSize(1100, 650);
        setMinimumSize(new java.awt.Dimension(850, 500));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
            "Аттракционы",
            createPlaceholder("Список аттракционов")
        );

        tabs.addTab(
            "Продажа билетов",
            createPlaceholder("Регистрация продажи")
        );

        tabs.addTab(
            "История продаж",
            createPlaceholder("История продаж")
        );

        tabs.addTab(
            "Статистика",
            createPlaceholder("Статистика продаж")
        );

        add(tabs);
    }

    // Временное содержимое вкладок
    private JPanel createPlaceholder(String text) {

        JPanel panel = new JPanel();

        panel.add(new JLabel(text));

        return panel;
    }
}