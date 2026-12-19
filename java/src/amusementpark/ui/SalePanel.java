package amusementpark.ui;

import amusementpark.model.Attraction;
import amusementpark.model.Visitor;
import amusementpark.model.Sale;

import amusementpark.repository.AttractionRepository;
import amusementpark.repository.SaleRepository;
import amusementpark.service.PythonService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Вкладка продажи билетов
public class SalePanel extends JPanel {

    private final AttractionRepository attractionRepository =
        new AttractionRepository();

    private final SaleRepository saleRepository =
        new SaleRepository();

    private final PythonService pythonService =
        new PythonService();

    private final JComboBox<Attraction> attractionBox =
        new JComboBox<>();

    private final JSpinner quantitySpinner =
        new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

    private final JComboBox<String> paymentBox =
        new JComboBox<>(new String[] {
            "Наличные", "Карта"
        });

    private final JLabel priceLabel = new JLabel("-");
    private final JLabel restrictionsLabel = new JLabel("-");
    private final JLabel availabilityLabel = new JLabel("-");
    private final JLabel totalLabel = new JLabel("-");

    private final DefaultTableModel visitorModel;
    private final JTable visitorTable;

    public SalePanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Верхняя часть вкладки
        JPanel top = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Продажа билетов");

        title.setFont(
            title.getFont().deriveFont(20f)
        );

        top.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(
            new GridLayout(0, 2, 10, 10)
        );

        fields.add(new JLabel("Аттракцион:"));
        fields.add(attractionBox);

        fields.add(new JLabel("Цена билета:"));
        fields.add(priceLabel);

        fields.add(new JLabel("Ограничения:"));
        fields.add(restrictionsLabel);

        fields.add(new JLabel("Доступность:"));
        fields.add(availabilityLabel);

        fields.add(new JLabel("Количество билетов:"));
        fields.add(quantitySpinner);

        fields.add(new JLabel("Способ оплаты:"));
        fields.add(paymentBox);

        top.add(fields, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // Таблица посетителей
        visitorModel = new DefaultTableModel(
            new String[] {
                "Посетитель",
                "Возраст, лет",
                "Рост, см"
            },
            0
        ) {

            @Override
            public boolean isCellEditable(
                int row, int column
            ) {
                return column != 0;
            }
        };

        visitorTable = new JTable(visitorModel);

        visitorTable.setRowHeight(28);

        visitorTable.getTableHeader()
            .setReorderingAllowed(false);

        JPanel visitorPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        visitorPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Данные посетителей"
            )
        );

        visitorPanel.add(
            new JScrollPane(visitorTable),
            BorderLayout.CENTER
        );

        add(visitorPanel, BorderLayout.CENTER);

        // Нижняя часть вкладки
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        JButton refreshButton =
            new JButton("Обновить аттракционы");

        JButton calculateButton =
            new JButton("Проверить и рассчитать");

        JButton saleButton =
            new JButton("Зарегистрировать продажу");

        totalLabel.setFont(
            totalLabel.getFont().deriveFont(20f)
        );

        bottom.add(refreshButton);
        bottom.add(calculateButton);
        bottom.add(saleButton);
        bottom.add(new JLabel("Итого:"));
        bottom.add(totalLabel);

        add(bottom, BorderLayout.SOUTH);

        // Обработка действий пользователя
        attractionBox.addActionListener(
            e -> updateAttractionInfo()
        );

        quantitySpinner.addChangeListener(
            e -> updateVisitorRows()
        );

        visitorModel.addTableModelListener(
            e -> totalLabel.setText("-")
        );

        refreshButton.addActionListener(
            e -> loadAttractions()
        );

        calculateButton.addActionListener(
            e -> calculateSale()
        );

        saleButton.addActionListener(
            e -> registerSale()
        );

        updateVisitorRows();
        loadAttractions();
    }

    // Получение списка аттракционов
    public void loadAttractions() {

        try {

            List<Attraction> attractions =
                attractionRepository.findAll();

            Attraction previous =
                (Attraction) attractionBox.getSelectedItem();

            attractionBox.removeAllItems();

            for (Attraction attraction : attractions) {

                attractionBox.addItem(attraction);

                if (previous != null
                        && attraction.getId() == previous.getId()) {

                    attractionBox.setSelectedItem(attraction);
                }
            }

            updateAttractionInfo();

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Отображение информации об аттракционе
    private void updateAttractionInfo() {

        Attraction attraction =
            (Attraction) attractionBox.getSelectedItem();

        totalLabel.setText("-");

        if (attraction == null) {

            priceLabel.setText("-");
            restrictionsLabel.setText("-");
            availabilityLabel.setText("-");

            return;
        }

        priceLabel.setText(
            attraction.getPrice() + " руб."
        );

        restrictionsLabel.setText(
            "Возраст от " + attraction.getMinAge()
            + " лет, рост от "
            + attraction.getMinHeight() + " см"
        );

        availabilityLabel.setText(
            attraction.isAvailable()
                ? "Доступен"
                : "Недоступен"
        );
    }

    // Изменение количества строк посетителей
    private void updateVisitorRows() {

        if (visitorTable.isEditing()) {
            visitorTable.getCellEditor().stopCellEditing();
        }

        int quantity =
            (Integer) quantitySpinner.getValue();

        while (visitorModel.getRowCount() > quantity) {

            visitorModel.removeRow(
                visitorModel.getRowCount() - 1
            );
        }

        while (visitorModel.getRowCount() < quantity) {

            visitorModel.addRow(new Object[] {
                visitorModel.getRowCount() + 1,
                "",
                ""
            });
        }

        totalLabel.setText("-");
    }

    // Получение данных посетителей из таблицы
    private List<Visitor> readVisitors() {

        if (visitorTable.isEditing()) {
            visitorTable.getCellEditor().stopCellEditing();
        }

        List<Visitor> visitors = new ArrayList<>();

        for (int i = 0; i < visitorModel.getRowCount(); i++) {

            try {

                int age = Integer.parseInt(
                    String.valueOf(
                        visitorModel.getValueAt(i, 1)
                    ).trim()
                );

                int height = Integer.parseInt(
                    String.valueOf(
                        visitorModel.getValueAt(i, 2)
                    ).trim()
                );

                visitors.add(new Visitor(age, height));

            } catch (NumberFormatException e) {

                throw new IllegalArgumentException(
                    "Укажите возраст и рост посетителя №"
                    + (i + 1) + " целыми числами."
                );
            }
        }

        return visitors;
    }

    // Вызов алгоритмов Python
    private int checkAndCalculate(
        Attraction attraction,
        List<Visitor> visitors
    ) throws Exception {

        List<String> result =
            pythonService.checkSale(attraction, visitors);

        if (result.size() < 2) {

            throw new IllegalStateException(
                "Некорректный ответ Python."
            );
        }

        if (result.get(0).equals("DENIED")) {

            throw new IllegalArgumentException(
                result.get(1)
            );
        }

        if (!result.get(0).equals("OK")) {

            throw new IllegalStateException(
                "Ошибка проверки продажи."
            );
        }

        return Integer.parseInt(result.get(1));
    }

    // Проверка ограничений и расчёт стоимости
    private void calculateSale() {

        totalLabel.setText("-");

        try {

            Attraction attraction =
                (Attraction) attractionBox.getSelectedItem();

            if (attraction == null) {

                throw new IllegalArgumentException(
                    "Выберите аттракцион."
                );
            }

            List<Visitor> visitors = readVisitors();

            int total = checkAndCalculate(
                attraction, visitors
            );

            totalLabel.setText(total + " руб.");

            JOptionPane.showMessageDialog(
                this,
                "Все ограничения соблюдены.\n"
                + "Стоимость: " + total + " руб."
            );

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Регистрация продажи в PostgreSQL
    private void registerSale() {

        totalLabel.setText("-");

        try {

            Attraction attraction =
                (Attraction) attractionBox.getSelectedItem();

            if (attraction == null) {

                throw new IllegalArgumentException(
                    "Выберите аттракцион."
                );
            }

            List<Visitor> visitors = readVisitors();

            // Повторная проверка перед сохранением
            int total = checkAndCalculate(
                attraction, visitors
            );

            totalLabel.setText(total + " руб.");

            String payment =
                (String) paymentBox.getSelectedItem();

            int confirmation =
                JOptionPane.showConfirmDialog(
                    this,
                    "Аттракцион: " + attraction.getName()
                    + "\nКоличество билетов: " + visitors.size()
                    + "\nСтоимость: " + total + " руб."
                    + "\nСпособ оплаты: " + payment
                    + "\n\nПодтвердить получение оплаты?",
                    "Подтверждение продажи",
                    JOptionPane.YES_NO_OPTION
                );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            Sale sale = new Sale(
                0,
                attraction,
                visitors.size(),
                attraction.getPrice(),
                total,
                payment,
                LocalDateTime.now()
            );

            saleRepository.add(sale);

            JOptionPane.showMessageDialog(
                this,
                "Продажа успешно зарегистрирована."
            );

            // Очистка формы после продажи
            quantitySpinner.setValue(1);

            visitorModel.setRowCount(0);

            updateVisitorRows();

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Отображение ошибок
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Ошибка",
            JOptionPane.ERROR_MESSAGE
        );
    }
}