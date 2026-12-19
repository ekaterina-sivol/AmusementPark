package amusementpark.ui;

import amusementpark.model.Attraction;
import amusementpark.model.Category;
import amusementpark.repository.AttractionRepository;
import amusementpark.repository.CategoryRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Вкладка управления аттракционами
public class AttractionPanel extends JPanel {

    private final AttractionRepository repository =
        new AttractionRepository();

    private final CategoryRepository categoryRepository =
        new CategoryRepository();

    private List<Attraction> attractions = new ArrayList<>();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public AttractionPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("Список аттракционов");

        title.setFont(
            title.getFont().deriveFont(20f)
        );

        add(title, BorderLayout.NORTH);

        String[] columns = {
            "ID",
            "Название",
            "Категория",
            "Цена, руб.",
            "Мин. возраст",
            "Мин. рост, см",
            "Доступность"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                int row, int column
            ) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(28);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0)
            .setPreferredWidth(40);

        table.getColumnModel().getColumn(1)
            .setPreferredWidth(220);

        table.getColumnModel().getColumn(2)
            .setPreferredWidth(130);

        add(
            new JScrollPane(table),
            BorderLayout.CENTER
        );

        // Кнопки управления
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        JButton addButton = new JButton("Добавить");

        JButton editButton = new JButton("Редактировать");

        JButton refreshButton = new JButton("Обновить");

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(refreshButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(
            e -> showForm(null)
        );

        editButton.addActionListener(
            e -> editSelected()
        );

        refreshButton.addActionListener(
            e -> loadAttractions()
        );

        loadAttractions();
    }

    // Загрузка данных из PostgreSQL
    public void loadAttractions() {

        try {

            attractions = repository.findAll();

            tableModel.setRowCount(0);

            for (Attraction attraction : attractions) {

                tableModel.addRow(new Object[] {
                    attraction.getId(),
                    attraction.getName(),
                    attraction.getCategory().getName(),
                    attraction.getPrice(),
                    attraction.getMinAge(),
                    attraction.getMinHeight(),
                    attraction.isAvailable() ? "Да" : "Нет"
                });
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Редактирование выбранной строки
    private void editSelected() {

        int row = table.getSelectedRow();

        if (row == -1) {

            showError("Выберите аттракцион в таблице.");
            return;
        }

        showForm(attractions.get(row));
    }

    // Форма добавления и редактирования
    private void showForm(Attraction existing) {

        try {

            List<Category> categories =
                categoryRepository.findAll();

            JTextField nameField = new JTextField();

            JComboBox<Category> categoryBox =
                new JComboBox<>(
                    categories.toArray(new Category[0])
                );

            JTextField priceField = new JTextField();

            JTextField ageField = new JTextField("0");

            JTextField heightField = new JTextField("0");

            JCheckBox availableBox =
                new JCheckBox("Доступен", true);

            // Заполнение формы при редактировании
            if (existing != null) {

                nameField.setText(existing.getName());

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

                    String name = nameField.getText().trim();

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

                    if (price <= 0 || age < 0 || height < 0) {

                        showError(
                            "Цена должна быть больше нуля. "
                            + "Возраст и рост не могут "
                            + "быть отрицательными."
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