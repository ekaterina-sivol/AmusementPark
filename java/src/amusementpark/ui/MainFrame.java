package amusementpark.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JLabel;

import java.awt.Dimension;

// Главное окно приложения
public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("Парк развлечений — учёт продажи билетов");

        setSize(1100, 650);
        setMinimumSize(new Dimension(850, 500));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        AttractionPanel attractionPanel =
            new AttractionPanel();

        SalePanel salePanel =
            new SalePanel();

        HistoryPanel historyPanel =
            new HistoryPanel();

        tabs.addTab(
            "Аттракционы",
            attractionPanel
        );

        tabs.addTab(
            "Продажа билетов",
            salePanel
        );

        tabs.addTab(
            "История продаж",
            historyPanel
        );

        tabs.addTab(
            "Статистика",
            createPlaceholder("Статистика продаж")
        );

        // Автоматическое обновление при смене вкладки
        tabs.addChangeListener(e -> {

            int index = tabs.getSelectedIndex();

            if (index == 0) {

                attractionPanel.loadAttractions();

            } else if (index == 1) {

                salePanel.loadAttractions();

            } else if (index == 2) {

                historyPanel.loadSales();
            }
        });

        add(tabs);
    }

    // Временное содержимое вкладки статистики
    private JPanel createPlaceholder(String text) {

        JPanel panel = new JPanel();

        panel.add(new JLabel(text));

        return panel;
    }
}