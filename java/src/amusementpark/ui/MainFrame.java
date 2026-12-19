package amusementpark.ui;

import javax.swing.*;
import java.awt.*;

// Главное окно приложения
public class MainFrame extends JFrame {

    private final CardLayout cardLayout =
        new CardLayout();

    private final JPanel content =
        new JPanel(cardLayout);

    private final JButton[] menuButtons =
        new JButton[4];

    public MainFrame() {

        setTitle("Amusement Park — билетная касса");

        setSize(1150, 780);
        setMinimumSize(new Dimension(1150, 650));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Верхняя часть приложения
        JPanel top = new JPanel(
            new BorderLayout()
        );

        JPanel header = new JPanel(
            new BorderLayout(20, 0)
        );

        header.setBackground(AppTheme.NAVY);

        header.setBorder(
            BorderFactory.createEmptyBorder(
                20, 30, 20, 30
            )
        );

        JPanel brand = new JPanel();

        brand.setOpaque(false);

        brand.setLayout(
            new BoxLayout(brand, BoxLayout.Y_AXIS)
        );

        JLabel caption = new JLabel(
            "БИЛЕТНАЯ КАССА"
        );

        caption.setForeground(AppTheme.GOLD);

        caption.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        JLabel title = new JLabel("Amusement Park");

        title.setFont(
            new Font("Georgia", Font.BOLD, 32)
        );

        title.setForeground(AppTheme.WHITE);

        JLabel subtitle = new JLabel(
            "Информационная система парка развлечений"
        );

        subtitle.setForeground(
            new Color(192, 207, 189)
        );

        brand.add(caption);
        brand.add(Box.createVerticalStrut(8));
        brand.add(title);
        brand.add(Box.createVerticalStrut(6));
        brand.add(subtitle);

        header.add(brand, BorderLayout.CENTER);

        // Собственный графический элемент
        JLabel logo = new JLabel(
            new FerrisWheelIcon(100)
        );

        header.add(logo, BorderLayout.EAST);

        top.add(header, BorderLayout.NORTH);

        // Разделы приложения
        AttractionPanel attractionPanel =
            new AttractionPanel();

        SalePanel salePanel =
            new SalePanel();

        HistoryPanel historyPanel =
            new HistoryPanel();

        StatisticsPanel statisticsPanel =
            new StatisticsPanel();

        content.add(attractionPanel, "attractions");
        content.add(salePanel, "sales");
        content.add(historyPanel, "history");
        content.add(statisticsPanel, "statistics");

        // Панель навигации
        JPanel navigation = new JPanel(
            new GridLayout(1, 4, 1, 0)
        );

        navigation.setBackground(AppTheme.BORDER);

        String[] names = {
            "Аттракционы",
            "Продажа билетов",
            "История продаж",
            "Статистика"
        };

        String[] cards = {
            "attractions",
            "sales",
            "history",
            "statistics"
        };

        for (int i = 0; i < names.length; i++) {

            final int index = i;

            JButton button = new JButton(names[i]);

            button.setPreferredSize(
                new Dimension(180, 48)
            );

            button.setBorder(
                BorderFactory.createEmptyBorder(
                    12, 10, 12, 10
                )
            );

            button.setFocusPainted(false);

            button.setCursor(
                Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
                )
            );

            menuButtons[i] = button;

            button.addActionListener(e -> {

                cardLayout.show(content, cards[index]);

                selectMenu(index);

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

            navigation.add(button);
        }

        top.add(navigation, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        // Нижняя информационная панель
        JPanel footer = new JPanel(
            new BorderLayout()
        );

        footer.setBackground(AppTheme.SOFT_ACCENT);

        footer.setBorder(
            BorderFactory.createEmptyBorder(
                8, 20, 8, 20
            )
        );

        JLabel footerText = new JLabel(
            "AMUSEMENT PARK  /  Билетная касса"
        );

        footerText.setForeground(AppTheme.MUTED);

        footerText.setFont(
            new Font("Segoe UI", Font.PLAIN, 11)
        );

        footer.add(footerText, BorderLayout.WEST);

        add(footer, BorderLayout.SOUTH);

        selectMenu(0);
    }

    // Выделение активного раздела
    private void selectMenu(int selected) {

        for (int i = 0; i < menuButtons.length; i++) {

            JButton button = menuButtons[i];

            if (i == selected) {

                button.setBackground(AppTheme.GOLD);
                button.setForeground(AppTheme.NAVY);

                button.setFont(
                    button.getFont().deriveFont(Font.BOLD)
                );

            } else {

                button.setBackground(
                    AppTheme.SOFT_ACCENT
                );

                button.setForeground(AppTheme.TEXT);

                button.setFont(
                    button.getFont().deriveFont(Font.PLAIN)
                );
            }
        }
    }
}