package amusementpark.ui;

import amusementpark.service.PythonService;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Вкладка статистики продаж
public class StatisticsPanel extends JPanel {

    private final PythonService pythonService =
        new PythonService();

    private final JTextField startDateField =
        new JTextField(10);

    private final JTextField endDateField =
        new JTextField(10);

    private final JTextArea resultArea =
        new JTextArea();

    public StatisticsPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JPanel top = new JPanel(
            new BorderLayout(10, 10)
        );

        JLabel title = new JLabel("Статистика продаж");

        title.setFont(
            title.getFont().deriveFont(20f)
        );

        top.add(title, BorderLayout.NORTH);

        // Выбор периода
        JPanel filters = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        LocalDate today = LocalDate.now();

        startDateField.setText(
            today.withDayOfMonth(1).toString()
        );

        endDateField.setText(today.toString());

        JButton calculateButton =
            new JButton("Сформировать статистику");

        filters.add(new JLabel("Дата начала:"));
        filters.add(startDateField);

        filters.add(new JLabel("Дата окончания:"));
        filters.add(endDateField);

        filters.add(calculateButton);

        top.add(filters, BorderLayout.CENTER);

        JLabel hint = new JLabel(
            "Формат даты: ГГГГ-ММ-ДД"
        );

        top.add(hint, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // Область отображения статистики
        resultArea.setEditable(false);

        resultArea.setFont(
            new Font("SansSerif", Font.PLAIN, 16)
        );

        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        resultArea.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        resultArea.setText(
            "Выберите период и сформируйте статистику."
        );

        add(
            new JScrollPane(resultArea),
            BorderLayout.CENTER
        );

        calculateButton.addActionListener(
            e -> loadStatistics()
        );
    }

    // Получение статистики через Python
    public void loadStatistics() {

        try {

            LocalDate startDate = LocalDate.parse(
                startDateField.getText().trim()
            );

            LocalDate endDate = LocalDate.parse(
                endDateField.getText().trim()
            );

            if (startDate.isAfter(endDate)) {

                throw new IllegalArgumentException(
                    "Дата начала не может быть "
                    + "позже даты окончания."
                );
            }

            String statistics =
                pythonService.getStatistics(
                    startDate,
                    endDate
                );

            resultArea.setText(statistics);
            resultArea.setCaretPosition(0);

        } catch (DateTimeParseException e) {

            showError(
                "Введите корректную дату "
                + "в формате ГГГГ-ММ-ДД."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError("Получение статистики прервано.");

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Отображение сообщения об ошибке
    private void showError(String message) {

        resultArea.setText(
            "Не удалось сформировать статистику."
        );

        JOptionPane.showMessageDialog(
            this,
            message,
            "Ошибка",
            JOptionPane.ERROR_MESSAGE
        );
    }
}