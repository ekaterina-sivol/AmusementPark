package amusementpark.ui;

import amusementpark.model.Attraction;
import amusementpark.model.Visitor;
import amusementpark.model.Sale;

import amusementpark.repository.AttractionRepository;
import amusementpark.repository.SaleRepository;
import amusementpark.service.PythonService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Вкладка продажи билетов
public class SalePanel extends JPanel {

    // Цветовая палитра приложения
    private static final Color GREEN = new Color(36, 65, 53);
    private static final Color CREAM = new Color(247, 241, 229);
    private static final Color PAPER = new Color(253, 251, 245);
    private static final Color BEIGE = new Color(238, 226, 204);
    private static final Color GOLD = new Color(233, 189, 120);
    private static final Color RED = new Color(180, 83, 61);
    private static final Color MUTED = new Color(117, 105, 88);
    private static final Color LINE = new Color(218, 210, 192);
    private static final Color SUCCESS = new Color(72, 118, 83);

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

    private final JLabel ticketName = new JLabel("-");
    private final JLabel ticketPrice = new JLabel("-");
    private final JLabel ticketQuantity = new JLabel("1");
    private final JLabel totalLabel = new JLabel("-");
    private final JLabel statusLabel =
        new JLabel("Ожидает проверки");

    private final DefaultTableModel visitorModel;
    private final JTable visitorTable;

    public SalePanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(CREAM);

        setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // Заголовок страницы
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(
            new BoxLayout(heading, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Продажа билетов");

        title.setFont(
            new Font("Georgia", Font.BOLD, 24)
        );

        title.setForeground(GREEN);

        JLabel subtitle = new JLabel(
            "Оформление заказа и проверка ограничений"
        );

        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        add(heading, BorderLayout.NORTH);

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

        visitorTable.setRowHeight(32);
        visitorTable.setBackground(PAPER);
        visitorTable.setForeground(GREEN);
        visitorTable.setGridColor(LINE);

        visitorTable.getTableHeader()
            .setReorderingAllowed(false);

        visitorTable.getTableHeader()
            .setBackground(BEIGE);

        visitorTable.getTableHeader()
            .setForeground(GREEN);

        visitorTable.putClientProperty(
            "terminateEditOnFocusLost", true
        );

                // Основные области вкладки
        JPanel content = new JPanel(
            new BorderLayout(18, 0)
        );

        content.setOpaque(false);

        JPanel orderPanel = createOrderPanel();

        JScrollPane orderScroll =
            new JScrollPane(orderPanel);

        orderScroll.setBorder(null);

        orderScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        orderScroll.getVerticalScrollBar()
            .setUnitIncrement(16);

        content.add(
            orderScroll,
            BorderLayout.CENTER
        );

        content.add(
            createTicketPanel(),
            BorderLayout.EAST
        );

        add(content, BorderLayout.CENTER);
        // Обработка действий пользователя
        attractionBox.addActionListener(
            e -> updateAttractionInfo()
        );

        quantitySpinner.addChangeListener(
            e -> updateVisitorRows()
        );

        visitorModel.addTableModelListener(
            e -> resetCalculation()
        );

        updateVisitorRows();
        loadAttractions();
    }

    // Левая область оформления заказа
    private JPanel createOrderPanel() {

        JPanel panel = new JPanel(
            new BorderLayout(12, 12)
        );

        panel.setBackground(PAPER);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(
                    15, 18, 15, 18
                )
            )
        );

        JPanel top = new JPanel(
            new BorderLayout(10, 10)
        );

        top.setOpaque(false);

        top.add(
            sectionTitle("01 / ПАРАМЕТРЫ ЗАКАЗА"),
            BorderLayout.NORTH
        );

        JPanel fields = new JPanel(
            new GridBagLayout()
        );

        fields.setOpaque(false);

        addField(fields, 0, "Аттракцион", attractionBox);
        addField(fields, 1, "Цена билета", priceLabel);
        addField(fields, 2, "Ограничения", restrictionsLabel);
        addField(fields, 3, "Доступность", availabilityLabel);
        addField(fields, 4, "Количество билетов", quantitySpinner);

        top.add(fields, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);

        // Данные посетителей
        JPanel visitors = new JPanel(
            new BorderLayout(8, 8)
        );

        visitors.setOpaque(false);

        JPanel visitorHeading = new JPanel();
        visitorHeading.setOpaque(false);

        visitorHeading.setLayout(
            new BoxLayout(
                visitorHeading,
                BoxLayout.Y_AXIS
            )
        );

        visitorHeading.add(
            sectionTitle("02 / ДАННЫЕ ПОСЕТИТЕЛЕЙ")
        );

        visitorHeading.add(
            Box.createVerticalStrut(5)
        );

        JLabel hint = new JLabel(
            "Укажите возраст и рост каждого посетителя."
        );

        hint.setForeground(MUTED);

        visitorHeading.add(hint);

        visitors.add(
            visitorHeading,
            BorderLayout.NORTH
        );

        JScrollPane tableScroll =
            new JScrollPane(visitorTable);
	tableScroll.setPreferredSize(
    		new Dimension(400, 180)
	);

	tableScroll.setMinimumSize(
    		new Dimension(200, 150)
	);

        tableScroll.setBorder(
            BorderFactory.createLineBorder(LINE)
        );

        tableScroll.getViewport()
            .setBackground(PAPER);

        visitors.add(
            tableScroll,
            BorderLayout.CENTER
        );

        panel.add(visitors, BorderLayout.CENTER);

        // Кнопки проверки и обновления
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        buttons.setOpaque(false);

        JButton refreshButton =
            new JButton("Обновить аттракционы");

        JButton calculateButton =
            new JButton("Проверить и рассчитать");

        calculateButton.setBackground(BEIGE);
        calculateButton.setForeground(GREEN);

        refreshButton.addActionListener(
            e -> loadAttractions()
        );

        calculateButton.addActionListener(
            e -> calculateSale()
        );

        buttons.add(refreshButton);
        buttons.add(calculateButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // Правая область в виде билета
    private JPanel createTicketPanel() {

        JPanel ticket = new JPanel(
            new BorderLayout()
        );

        ticket.setBackground(PAPER);

        ticket.setPreferredSize(
            new Dimension(320, 0)
        );

        ticket.setBorder(
            BorderFactory.createLineBorder(LINE)
        );

        // Верхняя часть билета
        JPanel header = new JPanel();

        header.setBackground(GREEN);

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBorder(
            BorderFactory.createEmptyBorder(
                15, 20, 15, 20
            )
        );

        JLabel brand = new JLabel("AMUSEMENT PARK");

        brand.setForeground(GOLD);

        brand.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        JLabel title = new JLabel("Ваш заказ");

        title.setFont(
            new Font("Georgia", Font.BOLD, 23)
        );

        title.setForeground(PAPER);

        header.add(brand);
        header.add(Box.createVerticalStrut(5));
        header.add(title);

        ticket.add(header, BorderLayout.NORTH);

        // Содержимое билета
        JPanel body = new JPanel();

        body.setBackground(PAPER);

        body.setLayout(
            new BoxLayout(body, BoxLayout.Y_AXIS)
        );

        body.setBorder(
            BorderFactory.createEmptyBorder(
                18, 20, 18, 20
            )
        );

        JLabel ticketCaption =
            sectionTitle("БИЛЕТ НА АТТРАКЦИОН");

        body.add(ticketCaption);
        body.add(Box.createVerticalStrut(10));

        ticketName.setFont(
            new Font("Georgia", Font.BOLD, 19)
        );

        ticketName.setForeground(GREEN);

        ticketName.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        body.add(ticketName);

        body.add(Box.createVerticalStrut(15));

        body.add(
            createSummaryRow(
                "Цена билета", ticketPrice
            )
        );

        body.add(Box.createVerticalStrut(8));

        body.add(
            createSummaryRow(
                "Количество", ticketQuantity
            )
        );

        body.add(Box.createVerticalStrut(15));

        // Пунктирная линия билета
        JPanel separator = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 =
                    (Graphics2D) g.create();

                g2.setColor(LINE);

                g2.setStroke(
                    new BasicStroke(
                        1.5f,
                        BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_MITER,
                        10f,
                        new float[] {5f, 4f},
                        0f
                    )
                );

                g2.drawLine(
                    0, 3, getWidth(), 3
                );

                g2.dispose();
            }
        };

        separator.setOpaque(false);

        separator.setPreferredSize(
            new Dimension(200, 8)
        );

        separator.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 8)
        );

        separator.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        body.add(separator);
        body.add(Box.createVerticalStrut(12));

        JLabel totalCaption =
            new JLabel("ИТОГО К ОПЛАТЕ");

        totalCaption.setForeground(MUTED);

        body.add(totalCaption);

        totalLabel.setFont(
            new Font("Georgia", Font.BOLD, 30)
        );

        totalLabel.setForeground(GREEN);

        body.add(totalLabel);
        body.add(Box.createVerticalStrut(12));

        // Статус проверки
        statusLabel.setOpaque(true);

        statusLabel.setBackground(BEIGE);
        statusLabel.setForeground(MUTED);

        statusLabel.setBorder(
            BorderFactory.createEmptyBorder(
                10, 10, 10, 10
            )
        );

        statusLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        statusLabel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 55)
        );

        body.add(statusLabel);
        body.add(Box.createVerticalStrut(15));

        JLabel paymentCaption =
            new JLabel("Способ оплаты");

        paymentCaption.setForeground(MUTED);

        body.add(paymentCaption);
        body.add(Box.createVerticalStrut(5));

        paymentBox.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        paymentBox.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 36)
        );

        body.add(paymentBox);

        body.add(Box.createVerticalGlue());

        body.add(Box.createVerticalStrut(15));

        JButton saleButton =
            new JButton("Оформить продажу");

        saleButton.setBackground(RED);
        saleButton.setForeground(Color.WHITE);

        saleButton.setFont(
            new Font("Segoe UI", Font.BOLD, 14)
        );

        saleButton.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        saleButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        saleButton.addActionListener(
            e -> registerSale()
        );

        body.add(saleButton);

        JScrollPane scroll = new JScrollPane(body);

        scroll.setBorder(null);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar()
            .setUnitIncrement(16);

        ticket.add(scroll, BorderLayout.CENTER);

        return ticket;
    }

    // Заголовок раздела
    private JLabel sectionTitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        label.setForeground(RED);

        label.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        return label;
    }

    // Добавление поля формы
    private void addField(
        JPanel panel,
        int row,
        String title,
        JComponent component
    ) {

        GridBagConstraints c =
            new GridBagConstraints();

        c.gridy = row;

        c.insets = new Insets(5, 0, 5, 10);

        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0;

        JLabel label = new JLabel(title);

        label.setForeground(MUTED);

        panel.add(label, c);

        c.gridx = 1;
        c.weightx = 1;

        c.fill = GridBagConstraints.HORIZONTAL;

        component.setForeground(GREEN);

        panel.add(component, c);
    }

    // Строка итоговой информации
    private JPanel createSummaryRow(
        String title,
        JLabel value
    ) {

        JPanel row = new JPanel(
            new BorderLayout(5, 0)
        );

        row.setOpaque(false);

        JLabel label = new JLabel(title);

        label.setForeground(MUTED);

        value.setForeground(GREEN);

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);

        row.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        row.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 25)
        );

        return row;
    }

    // Сброс результата при изменении заказа
    private void resetCalculation() {

        totalLabel.setText("-");

        statusLabel.setText("Ожидает проверки");

        statusLabel.setBackground(BEIGE);
        statusLabel.setForeground(MUTED);
    }

    // Отображение успешной проверки
    private void showCalculation(int total) {

        totalLabel.setText(total + " ₽");

        statusLabel.setText(
            "Ограничения соблюдены"
        );

        statusLabel.setBackground(
            new Color(220, 231, 215)
        );

        statusLabel.setForeground(SUCCESS);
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

        resetCalculation();

        if (attraction == null) {

            priceLabel.setText("-");
            restrictionsLabel.setText("-");
            availabilityLabel.setText("-");

            ticketName.setText("-");
            ticketPrice.setText("-");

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

        availabilityLabel.setForeground(
            attraction.isAvailable()
                ? SUCCESS
                : RED
        );

        String name = attraction.getName()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;");

        ticketName.setText(
            "<html>" + name + "</html>"
        );

        ticketPrice.setText(
            attraction.getPrice() + " ₽"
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

        ticketQuantity.setText(
            String.valueOf(quantity)
        );

        resetCalculation();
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

        resetCalculation();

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

            showCalculation(total);

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Регистрация продажи в PostgreSQL
    private void registerSale() {

        resetCalculation();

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

            showCalculation(total);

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

        totalLabel.setText("-");

        statusLabel.setText("Проверка не пройдена");

        statusLabel.setBackground(
            new Color(241, 215, 203)
        );

        statusLabel.setForeground(RED);

        JOptionPane.showMessageDialog(
            this,
            message,
            "Ошибка",
            JOptionPane.ERROR_MESSAGE
        );
    }
}