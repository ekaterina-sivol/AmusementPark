package amusementpark.ui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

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

        StatisticsPanel statisticsPanel =
            new StatisticsPanel();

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
            statisticsPanel
        );

        // Обновление данных при смене вкладки
        tabs.addChangeListener(e -> {

            int index = tabs.getSelectedIndex();

            if (index == 0) {

                attractionPanel.loadAttractions();

            } else if (index == 1) {

                salePanel.loadAttractions();

            } else if (index == 2) {

                historyPanel.loadSales();

            } else if (index == 3) {

                statisticsPanel.loadStatistics();
            }
        });

        add(tabs);
    }
}