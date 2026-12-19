package amusementpark.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

// Фирменное оформление Retro Ticket Office
public class AppTheme {

    public static final Color NAVY =
        new Color(40, 68, 56);

    public static final Color ACCENT =
        new Color(185, 85, 64);

    public static final Color GOLD =
        new Color(233, 189, 120);

    public static final Color BACKGROUND =
        new Color(247, 241, 229);

    public static final Color WHITE =
        new Color(255, 253, 247);

    public static final Color TEXT =
        new Color(40, 68, 56);

    public static final Color MUTED =
        new Color(117, 105, 88);

    public static final Color BORDER =
        new Color(222, 213, 196);

    public static final Color SOFT_ACCENT =
        new Color(238, 226, 204);

    public static final Color SUCCESS =
        new Color(72, 118, 83);

    public static final Color ERROR =
        new Color(185, 85, 64);

    public static final Color SOFT_GREEN =
        new Color(220, 231, 215);

    public static final Color SOFT_RED =
        new Color(241, 215, 203);

    public static void apply() {

        FlatLightLaf.setup();

        UIManager.put("defaultFont",
            new Font("Segoe UI", Font.PLAIN, 14));

        // Основные цвета
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);

        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("Component.focusColor", GOLD);
        UIManager.put("Component.borderColor", BORDER);

        // Скругление компонентов
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.thumbArc", 999);

        // Кнопки
        UIManager.put("Button.background", WHITE);
        UIManager.put("Button.foreground", TEXT);

        UIManager.put("Button.default.background", SOFT_ACCENT);
        UIManager.put("Button.default.foreground", TEXT);
        UIManager.put("Button.default.focusedBackground", SOFT_ACCENT);
        UIManager.put("Button.default.hoverBackground", GOLD);
        UIManager.put("Button.default.pressedBackground", BORDER);

        UIManager.put("Button.margin",
            new Insets(8, 16, 8, 16));

        // Поля ввода
        UIManager.put("TextField.background", WHITE);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("TextArea.background", WHITE);

        // Таблицы
        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.rowHeight", 38);

        UIManager.put("Table.alternateRowColor",
            new Color(249, 245, 236));

        UIManager.put("Table.selectionBackground",
            SOFT_ACCENT);

        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);

        UIManager.put("TableHeader.background", SOFT_ACCENT);
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("TableHeader.height", 40);
    }

    // Оформление основных кнопок
    public static void primaryButton(JButton button) {

        button.setBackground(ACCENT);
        button.setForeground(WHITE);

        button.setFont(
            button.getFont().deriveFont(Font.BOLD)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }
}