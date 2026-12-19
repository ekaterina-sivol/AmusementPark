package amusementpark.ui;

import amusementpark.model.Attraction;
import amusementpark.model.Category;
import amusementpark.repository.AttractionRepository;
import amusementpark.repository.CategoryRepository;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Каталог аттракционов в виде билетов
public class AttractionPanel extends JPanel {

    private final AttractionRepository repository =
        new AttractionRepository();

    private final CategoryRepository categoryRepository =
        new CategoryRepository();

    private List<Attraction> attractions =
        new ArrayList<>();

    private final JPanel cardsPanel = new JPanel();

    private final JLabel totalLabel = new JLabel("0");
    private final JLabel availableLabel = new JLabel("0");
    private final JLabel unavailableLabel = new JLabel("0");

    public AttractionPanel() {

        setLayout(new BorderLayout(15, 15));

        setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // Верхняя часть каталога
        JPanel top = new JPanel(
            new BorderLayout(10, 15)
        );

        JPanel heading = new JPanel(
            new BorderLayout()
        );

        JPanel titles = new JPanel();

        titles.setLayout(
            new BoxLayout(titles, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Каталог аттракционов");

        title.setFont(
            new Font("Georgia", Font.BOLD, 24)
        );

        JLabel subtitle = new JLabel(
            "Управление аттракционами и их доступностью"
        );

        subtitle.setForeground(AppTheme.MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(5));
        titles.add(subtitle);

        heading.add(titles, BorderLayout.CENTER);

        // Кнопки управления
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        JButton addButton =
            new JButton("+ Добавить");

        AppTheme.primaryButton(addButton);

        JButton refreshButton =
            new JButton("Обновить");

        addButton.addActionListener(
            e -> showForm(null)
        );

        refreshButton.addActionListener(
            e -> loadAttractions()
        );

        buttons.add(refreshButton);
        buttons.add(addButton);

        heading.add(buttons, BorderLayout.EAST);

        top.add(heading, BorderLayout.NORTH);

        // Счётчики аттракционов
        JPanel counters = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        counters.add(
            createCounter(
                "Всего аттракционов",
                totalLabel,
                AppTheme.SOFT_ACCENT,
                AppTheme.TEXT
            )
        );

        counters.add(
            createCounter(
                "Доступно",
                availableLabel,
                AppTheme.SOFT_GREEN,
                AppTheme.SUCCESS
            )
        );

        counters.add(
            createCounter(
                "Недоступно",
                unavailableLabel,
                AppTheme.SOFT_RED,
                AppTheme.ERROR
            )
        );

        top.add(counters, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // Область карточек
        cardsPanel.setLayout(
            new GridLayout(0, 3, 15, 15)
        );

        cardsPanel.setBackground(
            AppTheme.BACKGROUND
        );

        JPanel cardsContainer = new JPanel(
            new BorderLayout()
        );

        cardsContainer.add(
            cardsPanel,
            BorderLayout.NORTH
        );

        JScrollPane scrollPane =
            new JScrollPane(cardsContainer);

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scrollPane.getVerticalScrollBar()
            .setUnitIncrement(16);

        scrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        add(scrollPane, BorderLayout.CENTER);
	loadAttractions();
	SwingUtilities.invokeLater(() ->
    		scrollPane.getVerticalScrollBar().setValue(0)
	);

        loadAttractions();
    }

    // Создание карточки счётчика
    private JPanel createCounter(
        String title,
        JLabel value,
        Color background,
        Color foreground
    ) {

        JPanel panel = new JPanel();

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(background);

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                12, 18, 12, 18
            )
        );

        JLabel label = new JLabel(title);

        label.setForeground(foreground);

        value.setFont(
            new Font("Georgia", Font.BOLD, 28)
        );

        value.setForeground(foreground);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(value);

        return panel;
    }

    // Загрузка данных из PostgreSQL
    public void loadAttractions() {

        try {

            attractions = repository.findAll();

            cardsPanel.removeAll();

            int available = 0;

            for (Attraction attraction : attractions) {

                if (attraction.isAvailable()) {
                    available++;
                }

                cardsPanel.add(
                    createTicket(attraction)
                );
            }

            // Сохраняем три столбца в последнем ряду
            int remainder = attractions.size() % 3;

            if (remainder != 0) {

                for (int i = remainder; i < 3; i++) {

                    JPanel empty = new JPanel();
                    empty.setOpaque(false);

                    cardsPanel.add(empty);
                }
            }

            totalLabel.setText(
                String.valueOf(attractions.size())
            );

            availableLabel.setText(
                String.valueOf(available)
            );

            unavailableLabel.setText(
                String.valueOf(
                    attractions.size() - available
                )
            );

            cardsPanel.revalidate();
            cardsPanel.repaint();

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Карточка отдельного аттракциона
    private JPanel createTicket(
        Attraction attraction
    ) {

        JPanel ticket = new JPanel(
            new BorderLayout()
        );

        ticket.setBackground(AppTheme.WHITE);

        ticket.setBorder(
            BorderFactory.createLineBorder(
                AppTheme.BORDER
            )
        );

        // Верхняя полоска билета
        JPanel ticketHeader = new JPanel(
            new BorderLayout()
        );

        ticketHeader.setBackground(
            attraction.isAvailable()
                ? AppTheme.SOFT_GREEN
                : AppTheme.SOFT_RED
        );

        ticketHeader.setBorder(
            BorderFactory.createEmptyBorder(
                8, 12, 8, 12
            )
        );

        JLabel number = new JLabel(
            String.format(
                "БИЛЕТ № %03d",
                attraction.getId()
            )
        );

        number.setFont(
            number.getFont().deriveFont(
                Font.BOLD, 11f
            )
        );

        JLabel status = new JLabel(
            attraction.isAvailable()
                ? "Открыт"
                : "Закрыт"
        );

        status.setForeground(
            attraction.isAvailable()
                ? AppTheme.SUCCESS
                : AppTheme.ERROR
        );

        status.setFont(
            status.getFont().deriveFont(Font.BOLD)
        );

        ticketHeader.add(
            number, BorderLayout.WEST
        );

        ticketHeader.add(
            status, BorderLayout.EAST
        );

        ticket.add(
            ticketHeader, BorderLayout.NORTH
        );

        // Основная информация
        JPanel body = new JPanel();

        body.setLayout(
            new BoxLayout(body, BoxLayout.Y_AXIS)
        );

        body.setBackground(AppTheme.WHITE);

        body.setBorder(
            BorderFactory.createEmptyBorder(
                14, 15, 12, 15
            )
        );

        JLabel category = new JLabel(
            attraction.getCategory().getName()
        );

        category.setForeground(AppTheme.ACCENT);

        category.setFont(
            category.getFont().deriveFont(
                Font.BOLD, 12f
            )
        );

        JLabel name = new JLabel(
    		"<html>" + attraction.getName()
        		.replace("&", "&amp;")
       			.replace("<", "&lt;")
        		.replace(">", "&gt;") + "</html>"
	);

	name.setFont(
    	new Font("Georgia", Font.BOLD, 18)
	);

	name.setForeground(AppTheme.TEXT);

	name.setAlignmentX(Component.LEFT_ALIGNMENT);

	name.setPreferredSize(new Dimension(200, 45));

        JLabel age = new JLabel(
            "Возраст: от "
            + attraction.getMinAge()
            + " лет"
        );

        JLabel height = new JLabel(
            "Рост: от "
            + attraction.getMinHeight()
            + " см"
        );

        age.setForeground(AppTheme.MUTED);
        height.setForeground(AppTheme.MUTED);

        body.add(category);
        body.add(Box.createVerticalStrut(8));
        body.add(name);
        body.add(Box.createVerticalStrut(8));
        body.add(age);
        body.add(Box.createVerticalStrut(4));
        body.add(height);

        ticket.add(body, BorderLayout.CENTER);

        // Нижняя отрывная часть билета
        JPanel bottom = new JPanel(
            new BorderLayout()
        );

        bottom.setBackground(AppTheme.WHITE);

        JPanel dashedLine = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 =
                    (Graphics2D) g.create();

                g2.setColor(AppTheme.BORDER);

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

        dashedLine.setBackground(AppTheme.WHITE);

        dashedLine.setPreferredSize(
            new Dimension(0, 7)
        );

        bottom.add(
            dashedLine, BorderLayout.NORTH
        );

        JPanel pricePanel = new JPanel(
            new BorderLayout(8, 0)
        );

        pricePanel.setBackground(AppTheme.WHITE);

        pricePanel.setBorder(
            BorderFactory.createEmptyBorder(
                10, 15, 12, 15
            )
        );

        JPanel priceInfo = new JPanel();

        priceInfo.setOpaque(false);

        priceInfo.setLayout(
            new BoxLayout(priceInfo, BoxLayout.Y_AXIS)
        );

        JLabel priceCaption =
            new JLabel("Стоимость билета");

        priceCaption.setForeground(AppTheme.MUTED);

        priceCaption.setFont(
            priceCaption.getFont().deriveFont(11f)
        );

        JLabel price = new JLabel(
            attraction.getPrice() + " ₽"
        );

        price.setFont(
            new Font("Georgia", Font.BOLD, 23)
        );

        price.setForeground(AppTheme.TEXT);

        priceInfo.add(priceCaption);
        priceInfo.add(price);

        JButton editButton =
            new JButton("Изменить");

        editButton.addActionListener(
            e -> showForm(attraction)
        );

        editButton.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        pricePanel.add(
            priceInfo, BorderLayout.CENTER
        );

        pricePanel.add(
            editButton, BorderLayout.EAST
        );

        bottom.add(
            pricePanel, BorderLayout.CENTER
        );

        ticket.add(
            bottom, BorderLayout.SOUTH
        );

        return ticket;
    }

    // Форма добавления и редактирования
    private void showForm(Attraction existing) {

        try {

            List<Category> categories =
                categoryRepository.findAll();

            JTextField nameField =
                new JTextField();

            JComboBox<Category> categoryBox =
                new JComboBox<>(
                    categories.toArray(new Category[0])
                );

            JTextField priceField =
                new JTextField();

            JTextField ageField =
                new JTextField("0");

            JTextField heightField =
                new JTextField("0");

            JCheckBox availableBox =
                new JCheckBox("Доступен", true);

            // Заполнение формы при редактировании
            if (existing != null) {

                nameField.setText(
                    existing.getName()
                );

                priceField.setText(
                    String.valueOf(existing.getPrice())
                );

                ageField.setText(
                    String.valueOf(existing.getMinAge())
                );

                heightField.setText(
                    String.valueOf(existing.getMinHeight())
                );

                availableBox.setSelected(
                    existing.isAvailable()
                );

                for (int i = 0; i < categories.size(); i++) {

                    if (categories.get(i).getId()
                            == existing.getCategory().getId()) {

                        categoryBox.setSelectedIndex(i);
                        break;
                    }
                }
            }

            JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 10)
            );

            form.add(new JLabel("Название:"));
            form.add(nameField);

            form.add(new JLabel("Категория:"));
            form.add(categoryBox);

            form.add(new JLabel("Цена, руб.:"));
            form.add(priceField);

            form.add(new JLabel("Минимальный возраст:"));
            form.add(ageField);

            form.add(new JLabel("Минимальный рост, см:"));
            form.add(heightField);

            form.add(new JLabel("Доступность:"));
            form.add(availableBox);

            while (true) {

                int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    existing == null
                        ? "Добавление аттракциона"
                        : "Редактирование аттракциона",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                try {

                    String name =
                        nameField.getText().trim();

                    Category category =
                        (Category) categoryBox.getSelectedItem();

                    int price = Integer.parseInt(
                        priceField.getText().trim()
                    );

                    int age = Integer.parseInt(
                        ageField.getText().trim()
                    );

                    int height = Integer.parseInt(
                        heightField.getText().trim()
                    );

                    if (name.isEmpty() || category == null) {

                        showError(
                            "Укажите название и категорию."
                        );

                        continue;
                    }

                     if (price <= 0) {

                        showError(
                            "Цена должна быть больше нуля."
                        );

                        continue;
                    }

                    if (age < 0 || age > 120) {

                        showError(
                            "Минимальный возраст должен быть "
                            + "от 0 до 120 лет."
                        );

                        continue;
                    }

                    if (height < 0 || height > 230) {

                        showError(
                            "Минимальный рост должен быть "
                            + "от 0 до 230 см."
                        );

                        continue;
                    }

                    Attraction attraction = new Attraction(
                        existing == null ? 0 : existing.getId(),
                        name,
                        category,
                        price,
                        age,
                        height,
                        availableBox.isSelected()
                    );

                    if (existing == null) {

                        repository.add(attraction);

                    } else {

                        repository.update(attraction);
                    }

                    loadAttractions();

                    JOptionPane.showMessageDialog(
                        this,
                        "Данные успешно сохранены."
                    );

                    return;

                } catch (NumberFormatException e) {

                    showError(
                        "Цена, возраст и рост должны "
                        + "быть целыми числами."
                    );

                } catch (SQLException e) {

                    if ("23505".equals(e.getSQLState())) {

                        showError(
                            "Аттракцион с таким названием "
                            + "уже существует."
                        );

                    } else {

                        showError(e.getMessage());
                    }
                }
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Отображение сообщения об ошибке
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Ошибка",
            JOptionPane.ERROR_MESSAGE
        );
    }
}