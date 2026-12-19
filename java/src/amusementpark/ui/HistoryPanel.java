package amusementpark.ui;

import amusementpark.model.Sale;
import amusementpark.repository.SaleRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Вкладка истории продаж
public class HistoryPanel extends JPanel {

    // Цветовая палитра приложения
    private static final Color GREEN =
        new Color(36, 65, 53);

    private static final Color CREAM =
        new Color(247, 241, 229);

    private static final Color PAPER =
        new Color(253, 251, 245);

    private static final Color BEIGE =
        new Color(238, 226, 204);

    private static final Color MUTED =
        new Color(117, 105, 88);

    private static final Color LINE =
        new Color(218, 210, 192);

    private static final Color RED =
        new Color(180, 83, 61);

    private static final Color SUCCESS =
        new Color(72, 118, 83);

    private final SaleRepository repository =
        new SaleRepository();

    private final DefaultTableModel tableModel;

    // Информационные показатели
    private final JLabel salesValue =
        new JLabel("0");

    private final JLabel ticketsValue =
        new JLabel("0");

    private final JLabel revenueValue =
        new JLabel("0 ₽");

    private final DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern(
            "dd.MM.yyyy HH:mm:ss"
        );

    public HistoryPanel() {

        setLayout(new BorderLayout(15, 15));

        setBackground(CREAM);

        setBorder(
            BorderFactory.createEmptyBorder(
                20, 25, 20, 25
            )
        );

        // Верхняя область
        JPanel top = new JPanel(
            new BorderLayout(15, 15)
        );

        top.setOpaque(false);

        JPanel heading = new JPanel(
            new BorderLayout()
        );

        heading.setOpaque(false);

        JPanel headingText = new JPanel();

        headingText.setOpaque(false);

        headingText.setLayout(
            new BoxLayout(
                headingText,
                BoxLayout.Y_AXIS
            )
        );

        JLabel title =
            new JLabel("История продаж");

        title.setFont(
            new Font("Georgia", Font.BOLD, 24)
        );

        title.setForeground(GREEN);

        JLabel subtitle = new JLabel(
            "Журнал зарегистрированных операций"
        );

        subtitle.setForeground(MUTED);

        headingText.add(title);

        headingText.add(
            Box.createVerticalStrut(5)
        );

        headingText.add(subtitle);

        heading.add(
            headingText,
            BorderLayout.CENTER
        );

        JButton refreshButton =
            new JButton("Обновить");

        refreshButton.setBackground(PAPER);
        refreshButton.setForeground(GREEN);

        refreshButton.setPreferredSize(
            new Dimension(110, 40)
        );

        refreshButton.addActionListener(
            e -> loadSales()
        );

        heading.add(
            refreshButton,
            BorderLayout.EAST
        );

        top.add(
            heading,
            BorderLayout.NORTH
        );

        // Карточки показателей
        JPanel summary = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        summary.setOpaque(false);

        summary.add(
            createSummaryCard(
                "Всего продаж",
                salesValue,
                BEIGE,
                GREEN
            )
        );

        summary.add(
            createSummaryCard(
                "Продано билетов",
                ticketsValue,
                new Color(220, 231, 215),
                SUCCESS
            )
        );

        summary.add(
            createSummaryCard(
                "Общая выручка",
                revenueValue,
                new Color(241, 215, 203),
                RED
            )
        );

        top.add(
            summary,
            BorderLayout.CENTER
        );

        add(top, BorderLayout.NORTH);

        // Столбцы таблицы
        String[] columns = {
            "ID",
            "Аттракцион",
            "Кол-во билетов",
            "Цена, руб.",
            "Стоимость, руб.",
            "Способ оплаты",
            "Дата и время"
        };

        tableModel = new DefaultTableModel(
            columns, 0
        ) {

            @Override
            public boolean isCellEditable(
                int row, int column
            ) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);

        table.setRowHeight(36);

        table.setBackground(PAPER);
        table.setForeground(GREEN);

        table.setSelectionBackground(
            new Color(233, 189, 120)
        );

        table.setSelectionForeground(GREEN);

        table.setGridColor(LINE);

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setFillsViewportHeight(true);

        table.getTableHeader()
            .setReorderingAllowed(false);

        table.getTableHeader()
            .setBackground(BEIGE);

        table.getTableHeader()
            .setForeground(GREEN);

        table.getTableHeader().setFont(
            new Font(
                "Segoe UI",
                Font.BOLD,
                12
            )
        );

        table.getTableHeader()
            .setPreferredSize(
                new Dimension(0, 40)
            );

        // Размеры столбцов
        int[] widths = {
            45, 230, 120, 100,
            130, 120, 175
        };

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);

            table.getColumnModel()
                .getColumn(i)
                .setMinWidth(widths[i]);
        }

        table.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        // Оформление строк таблицы
        DefaultTableCellRenderer renderer =
            new DefaultTableCellRenderer() {

                @Override
                public Component
                    getTableCellRendererComponent(
                        JTable table,
                        Object value,
                        boolean isSelected,
                        boolean hasFocus,
                        int row,
                        int column
                    ) {

                    super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                    );

                    setBorder(
                        BorderFactory.createEmptyBorder(
                            0, 10, 0, 10
                        )
                    );

                    if (!isSelected) {

                        setBackground(
                            row % 2 == 0
                                ? PAPER
                                : new Color(
                                    245, 240, 229
                                )
                        );

                        setForeground(GREEN);
                    }

                    // Выравнивание числовых значений
                    if (column == 0
                            || column == 2
                            || column == 3
                            || column == 4) {

                        setHorizontalAlignment(
                            SwingConstants.CENTER
                        );

                    } else {

                        setHorizontalAlignment(
                            SwingConstants.LEFT
                        );
                    }

                    return this;
                }
            };

        table.setDefaultRenderer(
            Object.class,
            renderer
        );

        JScrollPane scroll =
            new JScrollPane(table);

        scroll.setBorder(
            BorderFactory.createLineBorder(LINE)
        );

        scroll.getViewport()
            .setBackground(PAPER);

        scroll.getVerticalScrollBar()
            .setUnitIncrement(16);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        add(scroll, BorderLayout.CENTER);

        // Нижняя информационная строка
        JLabel footer = new JLabel(
            "Журнал операций билетной кассы"
        );

        footer.setForeground(MUTED);

        footer.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        add(footer, BorderLayout.SOUTH);

        loadSales();
    }

    // Создание карточки показателя
    private JPanel createSummaryCard(
        String title,
        JLabel value,
        Color background,
        Color foreground
    ) {

        JPanel card = new JPanel();

        card.setBackground(background);

        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBorder(
            BorderFactory.createEmptyBorder(
                14, 18, 14, 18
            )
        );

        JLabel caption = new JLabel(title);

        caption.setForeground(foreground);

        value.setForeground(foreground);

        value.setFont(
            new Font("Georgia", Font.BOLD, 28)
        );

        card.add(caption);

        card.add(
            Box.createVerticalStrut(8)
        );

        card.add(value);

        return card;
    }

    // Получение истории продаж из PostgreSQL
    public void loadSales() {

        try {

            List<Sale> sales =
                repository.findAll();

            tableModel.setRowCount(0);

            long totalTickets = 0;
            long totalRevenue = 0;

            for (Sale sale : sales) {

                tableModel.addRow(new Object[] {
                    sale.getId(),
                    sale.getAttraction().getName(),
                    sale.getQuantity(),
                    sale.getUnitPrice(),
                    sale.getTotalPrice(),
                    sale.getPaymentType(),
                    sale.getSaleDate().format(formatter)
                });

                totalTickets += sale.getQuantity();

                totalRevenue += sale.getTotalPrice();
            }

            salesValue.setText(
                String.valueOf(sales.size())
            );

            ticketsValue.setText(
                String.valueOf(totalTickets)
            );

            revenueValue.setText(
                totalRevenue + " ₽"
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}