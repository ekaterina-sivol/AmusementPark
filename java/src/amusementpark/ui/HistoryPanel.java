package amusementpark.ui;

import amusementpark.model.Sale;
import amusementpark.repository.SaleRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Вкладка истории продаж
public class HistoryPanel extends JPanel {

    private final SaleRepository repository =
        new SaleRepository();

    private final DefaultTableModel tableModel;

    private final JLabel countLabel =
        new JLabel("Количество продаж: 0");

    private final DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public HistoryPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("История продаж");

        title.setFont(
            title.getFont().deriveFont(20f)
        );

        add(title, BorderLayout.NORTH);

        // Столбцы таблицы
        String[] columns = {
            "ID",
            "Аттракцион",
            "Количество билетов",
            "Цена билета, руб.",
            "Стоимость, руб.",
            "Способ оплаты",
            "Дата и время"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                int row, int column
            ) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);

        table.setRowHeight(28);

        table.getTableHeader()
            .setReorderingAllowed(false);

        table.getColumnModel().getColumn(0)
            .setPreferredWidth(40);

        table.getColumnModel().getColumn(1)
            .setPreferredWidth(220);

        table.getColumnModel().getColumn(6)
            .setPreferredWidth(170);

        add(
            new JScrollPane(table),
            BorderLayout.CENTER
        );

        // Нижняя панель
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        JButton refreshButton =
            new JButton("Обновить");

        bottom.add(refreshButton);
        bottom.add(countLabel);

        add(bottom, BorderLayout.SOUTH);

        refreshButton.addActionListener(
            e -> loadSales()
        );

        loadSales();
    }

    // Получение истории продаж из PostgreSQL
    public void loadSales() {

        try {

            List<Sale> sales = repository.findAll();

            tableModel.setRowCount(0);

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
            }

            countLabel.setText(
                "Количество продаж: " + sales.size()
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