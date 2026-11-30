package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;

public final class Theme {

    // Color palette

    public static final Color BACKGROUND = new Color(20, 20, 20);
    public static final Color SIDEBAR = new Color(25, 25, 25);
    public static final Color PANEL = new Color(34, 34, 34);
    public static final Color BORDER = new Color(44, 44, 44);

    public static final Color ACCENT = new Color(185, 54, 54);
    public static final Color ACCENT_LIGHT = new Color(237, 98, 98);
    public static final Color SELECTION = new Color(51, 32, 32);

    public static final Color TEXT = new Color(238, 238, 238);
    public static final Color MUTED = new Color(150, 150, 150);
    public static final Color SUCCESS = new Color(120, 190, 140);

    public static final Color ALTERNATE_ROW =
        new Color(24, 24, 24);

    // Typography

    public static final Font NORMAL =
        new Font("Segoe UI", Font.PLAIN, 14);

    public static final Font BOLD =
        new Font("Segoe UI", Font.BOLD, 14);

    public static final Font HEADING =
        new Font("Segoe UI", Font.BOLD, 28);

    public static final Font SMALL =
        new Font("Segoe UI", Font.PLAIN, 12);

    private Theme() {
    }

    public static void apply() {

        UIManager.put("Panel.background", BACKGROUND);

        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", NORMAL);

        UIManager.put("Button.background", PANEL);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.font", BOLD);
        UIManager.put("Button.focus", PANEL);
        UIManager.put("Button.select", SELECTION);

        UIManager.put("TextField.background", PANEL);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.selectionBackground", ACCENT);
        UIManager.put("TextField.font", NORMAL);

        UIManager.put("TextArea.background", PANEL);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("TextArea.font", NORMAL);

        UIManager.put("ComboBox.background", PANEL);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("ComboBox.border",
            new EmptyBorder(4, 8, 4, 8));

        UIManager.put("Table.background", BACKGROUND);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.gridColor", BACKGROUND);
        UIManager.put("Table.font", NORMAL);

        UIManager.put("TableHeader.background", SIDEBAR);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("TableHeader.font", SMALL);
        UIManager.put("TableHeader.cellBorder",
            new EmptyBorder(0, 12, 0, 12));

        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("ScrollPane.border", new EmptyBorder(0, 0, 0, 0));
        UIManager.put("Viewport.background", BACKGROUND);

        UIManager.put("ScrollBar.width", 8);
        UIManager.put("ScrollBar.background", BACKGROUND);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("ScrollBar.thumb", BORDER);

        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("CheckBox.background", BACKGROUND);
        UIManager.put("CheckBox.foreground", TEXT);
    }

    // Buttons

    public static JButton button(String text, boolean primary) {

        Color normal = primary ? ACCENT : PANEL;

        Color hover = primary
            ? new Color(205, 65, 65)
            : new Color(48, 48, 48);

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color fill = normal;

                if (getModel().isPressed()) {
                    fill = normal.darker();
                } else if (getModel().isRollover()) {
                    fill = hover;
                }

                if (!isEnabled()) {
                    fill = BORDER;
                }

                g2.setColor(fill);

                g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 10, 10
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(BOLD);
        button.setForeground(TEXT);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);

        button.setBorder(new EmptyBorder(11, 20, 11, 20));

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Navigation buttons

    public static JButton navigationButton(String text) {

        JButton button = new JButton(text);

        button.setFont(BOLD);
        button.setForeground(MUTED);

        button.setBackground(SIDEBAR);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setOpaque(false);

        button.setBorder(new EmptyBorder(12, 24, 12, 24));

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Labels

    public static JLabel heading(String text) {

        JLabel label = new JLabel(text);

        label.setFont(HEADING);
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    public static JLabel subtitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(NORMAL);
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    // Text fields

    public static JTextField textField(int columns) {

        JTextField field = new JTextField(columns);

        field.setBackground(PANEL);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(NORMAL);

        field.setBorder(new EmptyBorder(10, 12, 10, 12));

        return field;
    }

    // Dropdown menus

    public static void styleComboBox(JComboBox<String> box) {

        box.setBackground(PANEL);
        box.setForeground(TEXT);
        box.setFont(NORMAL);
        box.setFocusable(false);

        box.setBorder(new EmptyBorder(4, 8, 4, 8));

        box.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focused) {

                JLabel label = (JLabel)
                    super.getListCellRendererComponent(
                        list, value, index, selected, focused
                    );

                label.setBackground(
                    selected ? SELECTION : PANEL
                );

                label.setForeground(TEXT);
                label.setFont(NORMAL);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));

                return label;
            }
        });

        box.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton arrow = new JButton() {

                    @Override
                    protected void paintComponent(Graphics g) {

                        Graphics2D g2 =
                            (Graphics2D) g.create();

                        g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                        );

                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(
                            1.5f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                        ));

                        int x = getWidth() / 2;
                        int y = getHeight() / 2;

                        g2.drawLine(x - 4, y - 2, x, y + 2);
                        g2.drawLine(x, y + 2, x + 4, y - 2);

                        g2.dispose();
                    }
                };

                arrow.setBorderPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setFocusable(false);

                return arrow;
            }
        });

        Object popup = box.getUI().getAccessibleChild(box, 0);

if (popup instanceof JPopupMenu) {

    JPopupMenu menu = (JPopupMenu) popup;

    menu.setBorder(
        BorderFactory.createEmptyBorder()
    );

    for (Component component : menu.getComponents()) {

        if (component instanceof JScrollPane) {

            JScrollPane scroll = (JScrollPane) component;

            scroll.setBorder(
                BorderFactory.createEmptyBorder()
            );

            scroll.setBackground(BACKGROUND);

            styleScrollBar(scroll.getVerticalScrollBar());

            scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            );
        }
    }
}
    }

    // Table cell rendering

    public static DefaultTableCellRenderer cellRenderer(
            int alignment, boolean accent) {

        return new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column
                );

                setOpaque(true);
                setFont(NORMAL);
                setHorizontalAlignment(alignment);
                setVerticalAlignment(SwingConstants.CENTER);

                setBorder(new EmptyBorder(0, 12, 0, 12));

                if (selected) {
                    setBackground(SELECTION);
                } else {
                    setBackground(
                        row % 2 == 0
                            ? BACKGROUND
                            : ALTERNATE_ROW
                    );
                }

                setForeground(accent ? ACCENT_LIGHT : TEXT);

                return this;
            }
        };
    }

    // Table styling

    public static void styleTable(JTable table) {

        table.setBackground(BACKGROUND);
        table.setForeground(TEXT);
        table.setFont(NORMAL);

        table.setRowHeight(46);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);

        table.setFillsViewportHeight(true);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setBorder(new EmptyBorder(0, 0, 0, 0));

        for (int i = 0; i < table.getColumnCount(); i++) {

            String name = table.getColumnName(i);

            boolean leftAligned =
                name.equals("Title") ||
                name.equals("Notes");

            boolean accent =
                name.equals("Rating") ||
                name.equals("Rank") ||
                name.equals("Matches");

            int alignment = leftAligned
                ? SwingConstants.LEFT
                : SwingConstants.CENTER;

            table.getColumnModel().getColumn(i)
                .setCellRenderer(
                    cellRenderer(alignment, accent)
                );
        }

        // Clean, borderless table headers.

        table.getTableHeader().setDefaultRenderer(
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                        JTable table,
                        Object value,
                        boolean selected,
                        boolean focused,
                        int row,
                        int column) {

                    super.getTableCellRendererComponent(
                        table, value, false, false, row, column
                    );

                    setOpaque(true);
                    setBackground(SIDEBAR);
                    setForeground(MUTED);
                    setFont(SMALL);

                    setBorder(new EmptyBorder(0, 12, 0, 12));

                    String name = String.valueOf(value);

                    setText(name.toUpperCase(
                        java.util.Locale.ROOT
                    ));

                    setHorizontalAlignment(
                        name.equals("Title") ||
                        name.equals("Notes")
                            ? SwingConstants.LEFT
                            : SwingConstants.CENTER
                    );

                    setVerticalAlignment(
                        SwingConstants.CENTER
                    );

                    return this;
                }
            }
        );

        table.getTableHeader().setBackground(SIDEBAR);

        table.getTableHeader().setReorderingAllowed(false);

        table.getTableHeader().setPreferredSize(
            new Dimension(0, 40)
        );

        table.getTableHeader().setBorder(
            new EmptyBorder(0, 0, 0, 0)
        );
    }

    // Scroll panes

    public static JScrollPane scrollPane(JTable table) {

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));

        scroll.getViewport().setBackground(BACKGROUND);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scroll.setCorner(
            JScrollPane.UPPER_RIGHT_CORNER,
            new JPanel()
        );

        styleScrollBar(scroll.getVerticalScrollBar());

        return scroll;
    }

    // Minimalist scrollbar

    private static void styleScrollBar(JScrollBar bar) {

        bar.setPreferredSize(new Dimension(8, 8));
        bar.setBackground(BACKGROUND);
        bar.setUnitIncrement(24);
        bar.setBorder(new EmptyBorder(0, 0, 0, 0));

        bar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                thumbColor = new Color(65, 65, 65);
                trackColor = BACKGROUND;
            }

            @Override
            protected JButton createDecreaseButton(
                    int orientation) {

                return invisibleButton();
            }

            @Override
            protected JButton createIncreaseButton(
                    int orientation) {

                return invisibleButton();
            }

            private JButton invisibleButton() {

                JButton button = new JButton();

                Dimension zero = new Dimension(0, 0);

                button.setPreferredSize(zero);
                button.setMinimumSize(zero);
                button.setMaximumSize(zero);

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent c,
                    Rectangle bounds) {

                g.setColor(BACKGROUND);

                g.fillRect(
                    bounds.x,
                    bounds.y,
                    bounds.width,
                    bounds.height
                );
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent c,
                    Rectangle bounds) {

                if (bounds.isEmpty() || !c.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                    isDragging || isThumbRollover()
                        ? new Color(110, 110, 110)
                        : new Color(65, 65, 65)
                );

                g2.fillRoundRect(
                    bounds.x + 2,
                    bounds.y + 2,
                    Math.max(1, bounds.width - 4),
                    Math.max(1, bounds.height - 4),
                    6,
                    6
                );

                g2.dispose();
            }
        });
    }
}