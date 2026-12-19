
package amusementpark.ui;

import amusementpark.service.PythonService;

import javax.swing.*;
import java.awt.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import java.util.LinkedHashMap;
import java.util.Map;

// Вкладка статистики продаж
public class StatisticsPanel extends JPanel {

    private final PythonService pythonService =
        new PythonService();

    private final JTextField startDateField =
        new JTextField(10);

    private final JTextField endDateField =
        new JTextField(10);

    private final JLabel salesValue = new JLabel("0");
    private final JLabel ticketsValue = new JLabel("0");
    private final JLabel revenueValue = new JLabel("0 ₽");

    private final JLabel popularValue =
        new JLabel("Нет продаж");

    private final JLabel popularCount =
        new JLabel("Нет данных за выбранный период");

    private final JPanel chartPanel = new JPanel();

    private final Color GREEN =
        new Color(72, 118, 83);

    private final Color SOFT_GREEN =
        new Color(218, 229, 212);

    private final Color TERRACOTTA =
        new Color(175, 83, 61);

    private final Color SOFT_RED =
        new Color(239, 214, 202);

    private final Color CREAM =
        new Color(252, 250, 244);

    public StatisticsPanel() {

        setLayout(new BorderLayout());

        setBorder(
            BorderFactory.createEmptyBorder(
                12, 20, 12, 20
            )
        );

        JPanel body = new JPanel();

        body.setOpaque(false);

        body.setLayout(
            new BoxLayout(body, BoxLayout.Y_AXIS)
        );

        // Заголовок раздела
        JLabel title = new JLabel("Статистика продаж");

        title.setFont(
            new Font("Georgia", Font.BOLD, 25)
        );

        title.setForeground(AppTheme.NAVY);

        JLabel subtitle = new JLabel(
            "Анализ работы билетной кассы "
            + "за выбранный период"
        );

        subtitle.setForeground(AppTheme.MUTED);

        body.add(title);
        body.add(Box.createVerticalStrut(5));
        body.add(subtitle);
        body.add(Box.createVerticalStrut(8));

        // Выбор периода
        LocalDate today = LocalDate.now();

        startDateField.setText(
            today.withDayOfMonth(1).toString()
        );

        endDateField.setText(today.toString());

        JPanel filterPanel = new JPanel(
            new BorderLayout(10, 5)
        );

        filterPanel.setBackground(CREAM);

        filterPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    AppTheme.BORDER
                ),
                BorderFactory.createEmptyBorder(
                    6, 15, 6, 15
                )
            )
        );

        JLabel filterTitle = new JLabel(
            "ПЕРИОД АНАЛИЗА"
        );

        filterTitle.setForeground(TERRACOTTA);

        filterTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        JPanel filters = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        filters.setOpaque(false);

        JButton calculateButton =
            new JButton("Сформировать статистику");

        calculateButton.setBackground(TERRACOTTA);
        calculateButton.setForeground(Color.WHITE);

        calculateButton.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        filters.add(new JLabel("Дата начала:"));
        filters.add(startDateField);

        filters.add(new JLabel("Дата окончания:"));
        filters.add(endDateField);

        filters.add(calculateButton);

        JLabel hint = new JLabel(
            "Формат даты: ГГГГ-ММ-ДД"
        );

        hint.setForeground(AppTheme.MUTED);

        filterPanel.add(filterTitle, BorderLayout.NORTH);
        filterPanel.add(filters, BorderLayout.CENTER);
        filterPanel.add(hint, BorderLayout.SOUTH);

        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        filterPanel.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 130)
        );

        body.add(filterPanel);
        body.add(Box.createVerticalStrut(15));

        // Основные показатели
        JPanel metrics = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        metrics.setOpaque(false);

        metrics.add(createMetric(
            "Всего продаж",
            salesValue,
            AppTheme.SOFT_ACCENT,
            AppTheme.NAVY
        ));

        metrics.add(createMetric(
            "Продано билетов",
            ticketsValue,
            SOFT_GREEN,
            GREEN
        ));

        metrics.add(createMetric(
            "Выручка",
            revenueValue,
            SOFT_RED,
            TERRACOTTA
        ));

        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);

        metrics.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 100)
        );

        body.add(metrics);
        body.add(Box.createVerticalStrut(15));

        // Самый популярный аттракцион
        JPanel leader = new JPanel();

        leader.setLayout(
            new BoxLayout(leader, BoxLayout.Y_AXIS)
        );

        leader.setBackground(AppTheme.NAVY);

        leader.setBorder(
            BorderFactory.createEmptyBorder(
                8, 20, 8, 20
            )
        );

        JLabel leaderTitle = new JLabel(
            "ЛИДЕР ПОПУЛЯРНОСТИ"
        );

        leaderTitle.setForeground(AppTheme.GOLD);

        leaderTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        popularValue.setForeground(Color.WHITE);

        popularValue.setFont(
            new Font("Georgia", Font.BOLD, 23)
        );

        popularCount.setForeground(
            new Color(213, 224, 209)
        );

        leader.add(leaderTitle);
        leader.add(Box.createVerticalStrut(7));
        leader.add(popularValue);
        leader.add(Box.createVerticalStrut(5));
        leader.add(popularCount);

        leader.setAlignmentX(Component.LEFT_ALIGNMENT);

        leader.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 120)
        );

        body.add(leader);
        body.add(Box.createVerticalStrut(15));

        // Диаграмма популярности
        JPanel chartContainer = new JPanel(
            new BorderLayout(10, 10)
        );

        chartContainer.setBackground(CREAM);

        chartContainer.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    AppTheme.BORDER
                ),
                BorderFactory.createEmptyBorder(
                    15, 20, 15, 20
                )
            )
        );

        JLabel chartTitle = new JLabel(
            "Популярность аттракционов"
        );

        chartTitle.setFont(
            new Font("Georgia", Font.BOLD, 20)
        );

        chartTitle.setForeground(AppTheme.NAVY);

        chartPanel.setOpaque(false);

        chartPanel.setLayout(
            new BoxLayout(chartPanel, BoxLayout.Y_AXIS)
        );

        JLabel chartHint = new JLabel(
            "Количество проданных билетов"
        );

        chartHint.setForeground(AppTheme.MUTED);

        chartContainer.add(chartTitle, BorderLayout.NORTH);
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.add(chartHint, BorderLayout.SOUTH);

        chartContainer.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        body.add(chartContainer);
        body.add(Box.createVerticalGlue());

        // Прокрутка при уменьшении окна
        JScrollPane scroll = new JScrollPane(body);

        scroll.setBorder(null);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar()
            .setUnitIncrement(16);

        scroll.getViewport().setBackground(
            getBackground()
        );

        add(scroll, BorderLayout.CENTER);

        calculateButton.addActionListener(
            e -> loadStatistics()
        );

        drawChart(new LinkedHashMap<>());
    }

    // Создание карточки показателя
    private JPanel createMetric(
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
                8, 18, 8, 18
            )
        );

        JLabel label = new JLabel(title);

        label.setForeground(foreground);

        value.setForeground(foreground);

        value.setFont(
            new Font("Georgia", Font.BOLD, 28)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        panel.add(value);

        return panel;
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

            displayStatistics(statistics);

        } catch (DateTimeParseException e) {

            showError(
                "Введите корректную дату "
                + "в формате ГГГГ-ММ-ДД."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError(
                "Получение статистики прервано."
            );

        } catch (Exception e) {

            showError(e.getMessage());
        }
    }

    // Отображение результатов, полученных от Python
    private void displayStatistics(String statistics) {

        String sales = null;
        String tickets = null;
        String revenue = null;
        String popular = null;

        Map<String, Integer> popularity =
            new LinkedHashMap<>();

        boolean readingPopularity = false;

        for (String line : statistics.split("\\R")) {

            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            if (line.startsWith("Количество продаж:")) {

                sales = getValue(line);

            } else if (
                line.startsWith("Количество билетов:")
            ) {

                tickets = getValue(line);

            } else if (line.startsWith("Выручка:")) {

                revenue = getValue(line)
                    .replace("руб.", "")
                    .trim();

            } else if (
                line.startsWith(
                    "Самый популярный аттракцион:"
                )
            ) {

                popular = getValue(line);

            } else if (
                line.startsWith(
                    "Популярность аттракционов:"
                )
            ) {

                readingPopularity = true;

            } else if (readingPopularity) {

                int separator = line.lastIndexOf(':');

                if (separator >= 0) {

                    String name = line.substring(
                        0, separator
                    ).trim();

                    String countText = line.substring(
                        separator + 1
                    ).trim();

                    int count = Integer.parseInt(
                        countText.split("\\s+")[0]
                    );

                    popularity.put(name, count);
                }
            }
        }

        if (sales == null || tickets == null
                || revenue == null || popular == null) {

            throw new IllegalArgumentException(
                "Получен некорректный результат Python."
            );
        }

        salesValue.setText(sales);
        ticketsValue.setText(tickets);
        revenueValue.setText(revenue + " ₽");

        popularValue.setText(popular);

        if (popularity.containsKey(popular)) {

            popularCount.setText(
                "Продано билетов: "
                + popularity.get(popular)
            );

        } else {

            popularCount.setText(
                "Нет данных за выбранный период"
            );
        }

        drawChart(popularity);
    }

    private String getValue(String line) {

        return line.substring(
            line.indexOf(':') + 1
        ).trim();
    }

    // Построение горизонтальной диаграммы
    private void drawChart(
        Map<String, Integer> popularity
    ) {

        chartPanel.removeAll();

        if (popularity.isEmpty()) {

            JLabel empty = new JLabel(
                "За выбранный период продаж нет."
            );

            empty.setForeground(AppTheme.MUTED);

            chartPanel.add(empty);

        } else {

            int max = 1;

            for (int count : popularity.values()) {

                if (count > max) {
                    max = count;
                }
            }

            for (
                Map.Entry<String, Integer> entry
                    : popularity.entrySet()
            ) {

                JPanel row = new JPanel(
                    new BorderLayout(5, 6)
                );

                row.setOpaque(false);

                JPanel labels = new JPanel(
                    new BorderLayout()
                );

                labels.setOpaque(false);

                JLabel name = new JLabel(
                    entry.getKey()
                );

                JLabel count = new JLabel(
                    String.valueOf(entry.getValue())
                );

                count.setFont(
                    count.getFont().deriveFont(Font.BOLD)
                );

                labels.add(name, BorderLayout.WEST);
                labels.add(count, BorderLayout.EAST);

                JProgressBar bar =
                    new JProgressBar(0, max);

                bar.setValue(entry.getValue());

                bar.setForeground(GREEN);
                bar.setBackground(SOFT_GREEN);

                bar.setBorderPainted(false);

                bar.setPreferredSize(
                    new Dimension(100, 18)
                );

                row.add(labels, BorderLayout.NORTH);
                row.add(bar, BorderLayout.CENTER);

                row.setAlignmentX(
                    Component.LEFT_ALIGNMENT
                );

                row.setMaximumSize(
                    new Dimension(
                        Integer.MAX_VALUE, 55
                    )
                );

                chartPanel.add(row);

                chartPanel.add(
                    Box.createVerticalStrut(12)
                );
            }
        }

        chartPanel.revalidate();
        chartPanel.repaint();
    }

    // Отображение сообщения об ошибке
    private void showError(String message) {

        salesValue.setText("—");
        ticketsValue.setText("—");
        revenueValue.setText("—");

        popularValue.setText("Нет данных");

        popularCount.setText(
            "Не удалось сформировать статистику"
        );

        chartPanel.removeAll();

        chartPanel.add(
            new JLabel("Статистика недоступна.")
        );

        chartPanel.revalidate();
        chartPanel.repaint();

        JOptionPane.showMessageDialog(
            this,
            message,
            "Ошибка",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
