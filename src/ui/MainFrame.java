package ui;

import model.Game;
import model.ScoredGame;
import model.Preferences;
import model.CompletionRecord;

import service.GameCatalog;
import service.BacklogManager;
import service.RecommendationEngine;
import service.StorageManager;
import java.io.IOException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.Locale;

public class MainFrame extends JFrame {

    private final GameCatalog catalog;
    private final BacklogManager manager;
    private final RecommendationEngine engine;
    private final StorageManager storage;

    private final CardLayout cardLayout;
    private final JPanel pages;

    private final JLabel statusLabel;
    private final JLabel catalogCount;
    private final JLabel backlogCount;
    private final JLabel completedCount;
    private final JLabel totalGames;

    private final JButton[] navigation;

    private final String[] pageNames = {
            "Catalog",
            "My Backlog",
            "Recommendations",
            "History"
    };

    private JTable catalogTable;
    private JTable backlogTable;
    private JTable recommendationTable;
    private JTable historyTable;

    private DefaultTableModel catalogModel;
    private DefaultTableModel backlogModel;
    private DefaultTableModel recommendationModel;
    private DefaultTableModel historyModel;

    private JTextField catalogSearch;
    private JTextField backlogSearch;
    private JTextField minimumRating;
    private JTextField maximumRating;

    private JTextField preferredRating;
    private JTextField preferredHours;

    private JComboBox<String> preferredDifficulty;
    private JComboBox<String> preferredGenre;

    private JLabel recommendationSummary;

    private int activeMinimum = 0;
    private int activeMaximum = 100;

    private final ArrayList<Game> visibleCatalog = new ArrayList<>();

    private final ArrayList<Game> visibleBacklog = new ArrayList<>();

    private final ArrayList<ScoredGame> visibleRecommendations = new ArrayList<>();

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public MainFrame(
            GameCatalog catalog,
            BacklogManager manager,
            StorageManager storage) {
        {

            this.catalog = catalog;
            this.manager = manager;
            this.storage = storage;
            this.engine = new RecommendationEngine();

            this.cardLayout = new CardLayout();
            this.pages = new JPanel(cardLayout);

            this.statusLabel = new JLabel("Ready.");
            this.catalogCount = new JLabel();
            this.backlogCount = new JLabel();
            this.completedCount = new JLabel();
            this.totalGames = new JLabel();

            this.navigation = new JButton[4];

            setTitle("Archivist - Gaming Backlog Manager");
            setSize(1200, 800);
            setMinimumSize(new Dimension(900, 650));

            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

            addWindowListener(new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosing(
                        java.awt.event.WindowEvent e) {

                    if (saveData()) {

                        dispose();
                        System.exit(0);

                    } else {

                        int answer = JOptionPane.showConfirmDialog(
                                MainFrame.this,
                                "Saving failed. Exit anyway?",
                                "Unsaved changes",
                                JOptionPane.YES_NO_OPTION);

                        if (answer == JOptionPane.YES_OPTION) {

                            dispose();
                            System.exit(0);
                        }
                    }
                }
            });
            setLocationRelativeTo(null);

            getContentPane().setBackground(Theme.BACKGROUND);
            setLayout(new BorderLayout());

            add(buildHeader(), BorderLayout.NORTH);

            pages.setBackground(Theme.BACKGROUND);

            pages.add(buildCatalogPage(), "Catalog");
            pages.add(buildBacklogPage(), "My Backlog");
            pages.add(buildRecommendationPage(), "Recommendations");
            pages.add(buildHistoryPage(), "History");

            add(pages, BorderLayout.CENTER);
            add(buildFooter(), BorderLayout.SOUTH);

            refreshAll();
            showPage("Catalog");
        }
    }

    // =========================================
    // HEADER AND NAVIGATION
    // =========================================

    private JPanel buildHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SIDEBAR);

        JPanel branding = new JPanel(new BorderLayout());
        branding.setBackground(Theme.SIDEBAR);
        branding.setBorder(
                new EmptyBorder(22, 40, 14, 40));

        JLabel logo = new JLabel("Archivist.");

        logo.setFont(
                new Font("Segoe UI", Font.BOLD, 34));

        logo.setForeground(Theme.ACCENT_LIGHT);

        JLabel tagline = new JLabel(
                "PERSONAL GAME COLLECTION");

        tagline.setFont(Theme.SMALL);
        tagline.setForeground(Theme.MUTED);

        branding.add(logo, BorderLayout.WEST);
        branding.add(tagline, BorderLayout.EAST);

        header.add(branding, BorderLayout.NORTH);

        JPanel navigationPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 0));

        navigationPanel.setBackground(Theme.SIDEBAR);

        navigationPanel.setBorder(
                new EmptyBorder(0, 20, 0, 20));

        for (int i = 0; i < pageNames.length; i++) {

            String page = pageNames[i];

            JButton button = Theme.navigationButton(page);

            button.addActionListener(e -> showPage(page));

            navigation[i] = button;

            navigationPanel.add(button);
        }

        header.add(navigationPanel, BorderLayout.SOUTH);

        header.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, Theme.BORDER));

        return header;
    }

    private void showPage(String page) {

        cardLayout.show(pages, page);

        for (int i = 0; i < navigation.length; i++) {

            boolean selected = pageNames[i].equals(page);

            navigation[i].setForeground(
                    selected
                            ? Theme.ACCENT_LIGHT
                            : Theme.MUTED);

            navigation[i].setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(
                                    0, 0, 2, 0,
                                    selected
                                            ? Theme.ACCENT_LIGHT
                                            : Theme.SIDEBAR),
                            new EmptyBorder(12, 24, 10, 24)));
        }
    }

    // =========================================
    // SHARED COMPONENTS
    // =========================================

    private JPanel createPage() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 18));

        panel.setBackground(Theme.BACKGROUND);

        panel.setBorder(
                new EmptyBorder(28, 40, 28, 40));

        return panel;
    }

    private JPanel pageHeading(
            String title, String subtitle) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBackground(Theme.BACKGROUND);

        JLabel heading = Theme.heading(title);
        JLabel description = Theme.subtitle(subtitle);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(description);

        return panel;
    }

    private JPanel verticalPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBackground(Theme.BACKGROUND);

        return panel;
    }

    private JPanel controlPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 6));

        panel.setBackground(Theme.BACKGROUND);

        return panel;
    }

    private DefaultTableModel createModel(
            String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };
    }

    private JTable createTable(
            DefaultTableModel model) {

        JTable table = new JTable(model);

        Theme.styleTable(table);

        return table;
    }

    private void styleNumericColumn(
            JTable table, int column) {

        String name = table.getColumnName(column);

        boolean accent = name.equals("Rating") ||
                name.equals("Rank") ||
                name.equals("Matches");

        table.getColumnModel().getColumn(column)
                .setCellRenderer(
                        Theme.cellRenderer(
                                SwingConstants.CENTER,
                                accent));
    }

    private JPanel statisticCard(
            String label, JLabel value) {

        JPanel panel = new JPanel(
                new GridLayout(2, 1, 0, 4));

        panel.setBackground(Theme.PANEL);

        panel.setBorder(
                new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel(label);

        title.setFont(Theme.SMALL);
        title.setForeground(Theme.MUTED);

        title.setHorizontalAlignment(
                SwingConstants.CENTER);

        value.setFont(
                new Font("Segoe UI", Font.BOLD, 30));

        value.setForeground(Theme.ACCENT_LIGHT);

        value.setHorizontalAlignment(
                SwingConstants.CENTER);

        panel.add(title);
        panel.add(value);

        return panel;
    }

    private void onTextChange(
            JTextField field,
            Runnable action) {

        field.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        action.run();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        action.run();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        action.run();
                    }
                });
    }

    private void setStatus(String text) {

        statusLabel.setText(text);
    }

    private void showError(String text) {

        JOptionPane.showMessageDialog(
                this,
                text,
                "Archivist",
                JOptionPane.ERROR_MESSAGE);
    }

    // =========================================
    // GAME CATALOG
    // =========================================

    private JPanel buildCatalogPage() {

        JPanel page = createPage();
        JPanel top = verticalPanel();

        JPanel overview = new JPanel(
                new BorderLayout(20, 0));

        overview.setBackground(Theme.BACKGROUND);

        overview.add(
                pageHeading(
                        "Game catalog",
                        "Discover titles and build your personal collection."),
                BorderLayout.CENTER);

        JPanel catalogStatistic = statisticCard(
                "TITLES AVAILABLE",
                catalogCount);

        catalogStatistic.setPreferredSize(
                new Dimension(180, 90));

        overview.add(
                catalogStatistic,
                BorderLayout.EAST);

        overview.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(overview);
        top.add(Box.createVerticalStrut(20));

        JPanel controls = new JPanel(
                new BorderLayout(12, 0));

        controls.setBackground(Theme.BACKGROUND);

        JLabel searchLabel = new JLabel("Search catalog");
        searchLabel.setForeground(Theme.MUTED);

        catalogSearch = Theme.textField(24);

        catalogSearch.setToolTipText(
                "Search by game title or genre");

        controls.add(searchLabel, BorderLayout.WEST);
        controls.add(catalogSearch, BorderLayout.CENTER);

        controls.setAlignmentX(Component.LEFT_ALIGNMENT);

        controls.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44));

        top.add(controls);

        page.add(top, BorderLayout.NORTH);

        catalogModel = createModel(
                "Title",
                "Rating",
                "Hours",
                "Difficulty",
                "Genre",
                "Status");

        catalogTable = createTable(catalogModel);

        catalogTable.getColumnModel()
                .getColumn(0).setPreferredWidth(280);

        catalogTable.getColumnModel()
                .getColumn(1).setPreferredWidth(80);

        catalogTable.getColumnModel()
                .getColumn(2).setPreferredWidth(80);

        catalogTable.getColumnModel()
                .getColumn(3).setPreferredWidth(100);

        catalogTable.getColumnModel()
                .getColumn(4).setPreferredWidth(130);

        catalogTable.getColumnModel()
                .getColumn(5).setPreferredWidth(120);

        styleNumericColumn(catalogTable, 1);
        styleNumericColumn(catalogTable, 2);

        page.add(
                Theme.scrollPane(catalogTable),
                BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new BorderLayout());

        actions.setBackground(Theme.BACKGROUND);

        JLabel hint = Theme.subtitle(
                "Select a title to add it to your backlog.");

        JButton add = Theme.button(
                "Add to backlog", true);

        add.addActionListener(e -> addSelectedGame());

        actions.add(hint, BorderLayout.WEST);
        actions.add(add, BorderLayout.EAST);

        page.add(actions, BorderLayout.SOUTH);

        onTextChange(
                catalogSearch,
                this::refreshCatalog);

        return page;
    }

    private void refreshCatalog() {

        String search = catalogSearch.getText()
                .trim().toLowerCase(Locale.ROOT);

        visibleCatalog.clear();
        catalogModel.setRowCount(0);

        for (Game game : catalog.getAllGames()) {

            boolean matches = game.getTitle().toLowerCase(Locale.ROOT)
                    .contains(search) ||
                    game.getGenre().toLowerCase(Locale.ROOT)
                            .contains(search);

            if (!matches) {
                continue;
            }

            visibleCatalog.add(game);

String status;

if (manager.isCompleted(game)) {
    status = "Completed";
} else if (manager.containsGame(game)) {
    status = "In backlog";
} else {
    status = "Available";
}

            catalogModel.addRow(new Object[] {
                    game.getTitle(),
                    game.getRating(),
                    game.getCompletionHours(),
                    game.getDifficulty(),
                    game.getGenre(),
                    status
            });
        }

        int availableCount = 0;

for (Game game : catalog.getAllGames()) {

    if (!manager.containsGame(game) &&
        !manager.isCompleted(game)) {

        availableCount++;
    }
}

catalogCount.setText(
    String.valueOf(availableCount)
);
    }

private void addSelectedGame() {

    int row = catalogTable.getSelectedRow();

    if (row < 0) {
        showError("Select a game first.");
        return;
    }

    Game game = visibleCatalog.get(row);

    if (manager.isCompleted(game)) {
        showError("You have already completed this game.");
        return;
    }

    if (manager.addGame(game)) {

        refreshAll();

        if (saveData()) {
            setStatus(
                "Added " + game.getTitle() +
                " to backlog. Saved."
            );
        }

    } else {
        showError("This game is already in your backlog.");
    }
}

    // =========================================
    // BACKLOG
    // =========================================

    private JPanel buildBacklogPage() {

        JPanel page = createPage();
        JPanel top = verticalPanel();

        top.add(
                pageHeading(
                        "Your backlog",
                        "Organize the games waiting to be played."));

        top.add(Box.createVerticalStrut(20));

        JPanel stats = new JPanel(
                new GridLayout(1, 3, 16, 0));

        stats.setBackground(Theme.BACKGROUND);

        stats.add(
                statisticCard("ACTIVE GAMES", backlogCount));

        stats.add(
                statisticCard("COMPLETED", completedCount));

        stats.add(
                statisticCard("TOTAL GAMES", totalGames));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(stats);
        top.add(Box.createVerticalStrut(16));

        JPanel controls = controlPanel();

        controls.setAlignmentX(Component.LEFT_ALIGNMENT);

        backlogSearch = Theme.textField(16);
        minimumRating = Theme.textField(4);
        maximumRating = Theme.textField(4);

        minimumRating.setHorizontalAlignment(
                SwingConstants.CENTER);

        maximumRating.setHorizontalAlignment(
                SwingConstants.CENTER);

        minimumRating.setText("0");
        maximumRating.setText("100");

        JButton filter = Theme.button("Filter", true);
        JButton reset = Theme.button("Reset", false);

        JLabel searchLabel = new JLabel("Search");
        JLabel ratingLabel = new JLabel("Rating");
        JLabel toLabel = new JLabel("to");

        searchLabel.setForeground(Theme.MUTED);
        ratingLabel.setForeground(Theme.MUTED);
        toLabel.setForeground(Theme.MUTED);

        controls.add(searchLabel);
        controls.add(backlogSearch);

        controls.add(ratingLabel);
        controls.add(minimumRating);
        controls.add(toLabel);
        controls.add(maximumRating);

        controls.add(filter);
        controls.add(reset);

        filter.addActionListener(
                e -> applyRatingFilter());

        reset.addActionListener(
                e -> resetRatingFilter());

        top.add(controls);

        page.add(top, BorderLayout.NORTH);

        backlogModel = createModel(
                "Title",
                "Rating",
                "Hours",
                "Difficulty",
                "Genre");

        backlogTable = createTable(backlogModel);

        backlogTable.getColumnModel()
                .getColumn(0).setPreferredWidth(300);

        backlogTable.getColumnModel()
                .getColumn(1).setPreferredWidth(80);

        backlogTable.getColumnModel()
                .getColumn(2).setPreferredWidth(80);

        backlogTable.getColumnModel()
                .getColumn(3).setPreferredWidth(120);

        backlogTable.getColumnModel()
                .getColumn(4).setPreferredWidth(150);

        styleNumericColumn(backlogTable, 1);
        styleNumericColumn(backlogTable, 2);

        page.add(
                Theme.scrollPane(backlogTable),
                BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setBackground(Theme.BACKGROUND);

        JButton remove = Theme.button(
                "Remove game", false);

        JButton complete = Theme.button(
                "Mark completed", true);

        remove.addActionListener(
                e -> removeSelectedGame());

        complete.addActionListener(
                e -> completeSelectedGame());

        actions.add(remove);
        actions.add(complete);

        page.add(actions, BorderLayout.SOUTH);

        onTextChange(
                backlogSearch,
                this::refreshBacklog);

        return page;
    }

    private void refreshBacklog() {

        List<Game> games = manager.filterByRating(
                activeMinimum,
                activeMaximum);

        String search = backlogSearch.getText()
                .trim().toLowerCase(Locale.ROOT);

        visibleBacklog.clear();
        backlogModel.setRowCount(0);

        for (Game game : games) {

            boolean matches = game.getTitle().toLowerCase(Locale.ROOT)
                    .contains(search) ||
                    game.getGenre().toLowerCase(Locale.ROOT)
                            .contains(search);

            if (!matches) {
                continue;
            }

            visibleBacklog.add(game);

            backlogModel.addRow(new Object[] {
                    game.getTitle(),
                    game.getRating(),
                    game.getCompletionHours(),
                    game.getDifficulty(),
                    game.getGenre()
            });
        }

        backlogCount.setText(
                String.valueOf(manager.getBacklogSize()));

        completedCount.setText(
                String.valueOf(manager.getCompletedCount()));

        totalGames.setText(
                String.valueOf(
                        manager.getBacklogSize() + manager.getCompletedCount()));
    }

    private void applyRatingFilter() {

        try {

            int min = Integer.parseInt(
                    minimumRating.getText().trim());

            int max = Integer.parseInt(
                    maximumRating.getText().trim());

            if (min < 0 || max > 100 || min > max) {

                showError(
                        "Enter a valid rating range from 0 to 100.");

                return;
            }

            activeMinimum = min;
            activeMaximum = max;

            refreshBacklog();

            setStatus(
                    "Rating filter: " + min + " to " + max +
                            " | " + visibleBacklog.size() +
                            " matching games.");

        } catch (NumberFormatException e) {

            showError("Ratings must be whole numbers.");
        }
    }

    private void resetRatingFilter() {

        activeMinimum = 0;
        activeMaximum = 100;

        minimumRating.setText("0");
        maximumRating.setText("100");
        backlogSearch.setText("");

        refreshBacklog();

        setStatus("Backlog filters cleared.");
    }

    private void removeSelectedGame() {

        int row = backlogTable.getSelectedRow();

        if (row < 0) {

            showError("Select a game first.");
            return;
        }

        Game game = visibleBacklog.get(row);

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Remove " + game.getTitle() +
                        " from your backlog?",
                "Confirm removal",
                JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {

            manager.removeGame(game);

            refreshAll();

            if (saveData()) {

                setStatus(
                        "Removed " + game.getTitle() +
                                ". Saved.");
            }
        }
    }

    private void completeSelectedGame() {

        int row = backlogTable.getSelectedRow();

        if (row < 0) {

            showError("Select a game first.");

            return;
        }

        Game game = visibleBacklog.get(row);

        JTextArea notes = new JTextArea(6, 36);

        notes.setFont(Theme.NORMAL);
        notes.setBackground(Theme.PANEL);
        notes.setForeground(Theme.TEXT);
        notes.setCaretColor(Theme.TEXT);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);

        notes.setBorder(
                new EmptyBorder(10, 12, 10, 12));

        JPanel content = new JPanel(
                new BorderLayout(0, 12));

        content.setBackground(Theme.BACKGROUND);

        JLabel label = Theme.subtitle(
                "Completion notes (optional)");

        JScrollPane notesScroll = new JScrollPane(notes);

        notesScroll.setBorder(
                new EmptyBorder(0, 0, 0, 0));

        content.add(label, BorderLayout.NORTH);
        content.add(notesScroll, BorderLayout.CENTER);

        int answer = JOptionPane.showConfirmDialog(
                this,
                content,
                "Complete " + game.getTitle(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        if (manager.completeGame(game, notes.getText())) {

            refreshAll();

            if (saveData()) {

                setStatus(
                        "Completed " + game.getTitle() +
                                ". Saved.");
            }
        }
    }

    // =========================================
    // RECOMMENDATIONS
    // =========================================

    private JPanel buildRecommendationPage() {

        JPanel page = createPage();
        JPanel top = verticalPanel();

        top.add(
                pageHeading(
                        "Recommendations",
                        "Find your next game based on your preferences."));

        top.add(Box.createVerticalStrut(24));

        JPanel form = new JPanel(
                new GridLayout(1, 4, 16, 0));

        form.setBackground(Theme.BACKGROUND);

        preferredRating = Theme.textField(6);
        preferredHours = Theme.textField(6);

        preferredRating.setHorizontalAlignment(
                SwingConstants.CENTER);

        preferredHours.setHorizontalAlignment(
                SwingConstants.CENTER);

        preferredDifficulty = new JComboBox<>(
    getDifficultyOptions()
);

preferredGenre = new JComboBox<>(
    getGenreOptions()
);

Theme.styleComboBox(preferredDifficulty);
Theme.styleComboBox(preferredGenre);

preferredDifficulty.setMaximumRowCount(
    preferredDifficulty.getItemCount()
);

preferredGenre.setMaximumRowCount(8);

        form.add(
                preferenceField(
                        "MINIMUM RATING",
                        preferredRating));

        form.add(
                preferenceField(
                        "MAXIMUM HOURS",
                        preferredHours));

        form.add(
                preferenceField(
                        "DIFFICULTY",
                        preferredDifficulty));

        form.add(
                preferenceField(
                        "GENRE",
                        preferredGenre));

        form.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(form);
        top.add(Box.createVerticalStrut(16));

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setBackground(Theme.BACKGROUND);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton clear = Theme.button(
                "Clear preferences", false);

        JButton recommend = Theme.button(
                "Find recommendations", true);

        recommend.addActionListener(
                e -> generateRecommendations());

        clear.addActionListener(
                e -> clearPreferences());

        actions.add(clear);
        actions.add(recommend);

        top.add(actions);
        top.add(Box.createVerticalStrut(12));

        top.add(
                Theme.subtitle(
                        "All preferences are optional. " +
                                "Blank fields are ignored."));

        page.add(top, BorderLayout.NORTH);

        recommendationModel = createModel(
                "Rank",
                "Title",
                "Matches",
                "Rating",
                "Hours",
                "Difficulty",
                "Genre");

        recommendationTable = createTable(
                recommendationModel);

        recommendationTable.getColumnModel()
                .getColumn(0).setPreferredWidth(55);

        recommendationTable.getColumnModel()
                .getColumn(1).setPreferredWidth(280);

        recommendationTable.getColumnModel()
                .getColumn(2).setPreferredWidth(100);

        recommendationTable.getColumnModel()
                .getColumn(3).setPreferredWidth(80);

        recommendationTable.getColumnModel()
                .getColumn(4).setPreferredWidth(80);

        recommendationTable.getColumnModel()
                .getColumn(5).setPreferredWidth(110);

        recommendationTable.getColumnModel()
                .getColumn(6).setPreferredWidth(130);

        styleNumericColumn(recommendationTable, 0);
        styleNumericColumn(recommendationTable, 2);
        styleNumericColumn(recommendationTable, 3);
        styleNumericColumn(recommendationTable, 4);

        page.add(
                Theme.scrollPane(recommendationTable),
                BorderLayout.CENTER);

        recommendationSummary = Theme.subtitle(
                "Select preferences to generate your top five games.");

        page.add(
                recommendationSummary,
                BorderLayout.SOUTH);

        return page;
    }

    private JPanel preferenceField(
            String label,
            JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 8));

        panel.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel(label);

        title.setFont(Theme.SMALL);
        title.setForeground(Theme.MUTED);

        title.setHorizontalAlignment(
                SwingConstants.CENTER);

        component.setPreferredSize(
                new Dimension(150, 44));

        panel.add(title, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private String[] getDifficultyOptions() {

        TreeSet<String> options = new TreeSet<>(
                String.CASE_INSENSITIVE_ORDER);

        for (Game game : catalog.getAllGames()) {

            options.add(game.getDifficulty());
        }

        ArrayList<String> result = new ArrayList<>();

        result.add("Any");
        result.addAll(options);

        return result.toArray(new String[0]);
    }

    private String[] getGenreOptions() {

        TreeSet<String> options = new TreeSet<>(
                String.CASE_INSENSITIVE_ORDER);

        for (Game game : catalog.getAllGames()) {

            options.add(game.getGenre());
        }

        ArrayList<String> result = new ArrayList<>();

        result.add("Any");
        result.addAll(options);

        return result.toArray(new String[0]);
    }

    private Integer optionalInteger(JTextField field) {

        String text = field.getText().trim();

        if (text.isEmpty()) {
            return null;
        }

        return Integer.parseInt(text);
    }

    private String optionalSelection(
            JComboBox<String> box) {

        String selected = (String) box.getSelectedItem();

        if (selected == null || selected.equals("Any")) {

            return null;
        }

        return selected;
    }

    private void generateRecommendations() {

        try {

            Integer rating = optionalInteger(preferredRating);

            Integer hours = optionalInteger(preferredHours);

            if (rating != null &&
                    (rating < 0 || rating > 100)) {

                showError(
                        "Minimum rating must be between 0 and 100.");

                return;
            }

            if (hours != null && hours <= 0) {

                showError(
                        "Maximum hours must be positive.");

                return;
            }

            Preferences preferences = new Preferences(
                    rating,
                    hours,
                    optionalSelection(preferredDifficulty),
                    optionalSelection(preferredGenre));

            List<ScoredGame> results = engine.recommend(
                    manager.getBacklog(),
                    preferences);

            visibleRecommendations.clear();

            visibleRecommendations.addAll(results);

            recommendationModel.setRowCount(0);

            int active = preferences.countActivePreferences();

            for (int i = 0; i < results.size(); i++) {

                ScoredGame scored = results.get(i);
                Game game = scored.getGame();

                String matches = active == 0
                        ? "No filters"
                        : scored.getScore() + "/" + active;

                recommendationModel.addRow(
                        new Object[] {
                                i + 1,
                                game.getTitle(),
                                matches,
                                game.getRating(),
                                game.getCompletionHours(),
                                game.getDifficulty(),
                                game.getGenre()
                        });
            }

            if (results.isEmpty()) {

                recommendationSummary.setText(
                        "No matching games found in your backlog.");

            } else {

                recommendationSummary.setText(
                        "Showing " + results.size() +
                                " recommendations ranked by preference matches.");
            }

            setStatus(
                    "Generated " + results.size() +
                            " recommendations.");

        } catch (IllegalArgumentException e) {

            showError(
                    "Please enter valid preference values.");
        }
    }

    private void clearPreferences() {

        preferredRating.setText("");
        preferredHours.setText("");

        preferredDifficulty.setSelectedIndex(0);
        preferredGenre.setSelectedIndex(0);

        visibleRecommendations.clear();

        recommendationModel.setRowCount(0);

        recommendationSummary.setText(
                "Select preferences to generate your top five games.");

        setStatus("Preferences cleared.");
    }

    // =========================================
    // COMPLETION HISTORY
    // =========================================

    private JPanel buildHistoryPage() {

    JPanel page = createPage();

    page.add(
        pageHeading(
            "Completion history",
            "An archive of the games you have finished."
        ),
        BorderLayout.NORTH
    );

    historyModel = createModel(
        "Title",
        "Rating",
        "Completed on",
        "Notes"
    );

    historyTable = createTable(historyModel);

    historyTable.getColumnModel()
        .getColumn(0).setPreferredWidth(250);

    historyTable.getColumnModel()
        .getColumn(1).setPreferredWidth(90);

    historyTable.getColumnModel()
        .getColumn(2).setPreferredWidth(140);

    historyTable.getColumnModel()
        .getColumn(3).setPreferredWidth(380);

    styleNumericColumn(historyTable, 1);

    page.add(
        Theme.scrollPane(historyTable),
        BorderLayout.CENTER
    );

    JPanel actions = new JPanel(new BorderLayout());

    actions.setBackground(Theme.BACKGROUND);

    JLabel hint = Theme.subtitle(
        "Select a completed game to manage its record."
    );

    JPanel buttons = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 0)
    );

    buttons.setBackground(Theme.BACKGROUND);

    JButton viewNotes = Theme.button(
        "View full notes", false
    );

    JButton remove = Theme.button(
        "Remove from history", true
    );

    viewNotes.addActionListener(
        e -> showCompletionNotes()
    );

    remove.addActionListener(
        e -> removeSelectedCompletion()
    );

    buttons.add(viewNotes);
    buttons.add(remove);

    actions.add(hint, BorderLayout.WEST);
    actions.add(buttons, BorderLayout.EAST);

    page.add(actions, BorderLayout.SOUTH);

    return page;
}

    private void refreshHistory() {

        historyModel.setRowCount(0);

        for (CompletionRecord record : manager.getCompletedGames()) {

            Game game = record.getGame();

            historyModel.addRow(new Object[] {
                    game.getTitle(),
                    game.getRating(),
                    record.getCompletionDate().toString(),
                    record.getNotes()
            });
        }
    }

    private void showCompletionNotes() {

        int row = historyTable.getSelectedRow();

        if (row < 0) {

            showError(
                    "Select a completion record first.");

            return;
        }

        CompletionRecord record = manager.getCompletedGames().get(row);

        String text = record.getNotes();

        if (text == null || text.isBlank()) {

            text = "No completion notes recorded.";
        }

        JTextArea notes = new JTextArea(text, 8, 36);

        notes.setFont(Theme.NORMAL);
        notes.setBackground(Theme.PANEL);
        notes.setForeground(Theme.TEXT);

        notes.setBorder(
                new EmptyBorder(12, 14, 12, 14));

        notes.setEditable(false);
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);

        notes.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(notes);

        scroll.setBorder(
                new EmptyBorder(0, 0, 0, 0));

        JOptionPane.showMessageDialog(
                this,
                scroll,
                record.getGame().getTitle() + " - Notes",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void removeSelectedCompletion() {

    int row = historyTable.getSelectedRow();

    if (row < 0) {

        showError("Select a completion record first.");
        return;
    }

    CompletionRecord record =
        manager.getCompletedGames().get(row);

    Game game = record.getGame();

    int answer = JOptionPane.showConfirmDialog(
        this,
        "Remove " + game.getTitle() +
        " from your completion history?\n\n" +
        "Its completion date and notes will be deleted.",
        "Confirm removal",
        JOptionPane.YES_NO_OPTION
    );

    if (answer != JOptionPane.YES_OPTION) {
        return;
    }

    if (manager.removeCompletionRecord(record)) {

        refreshAll();

        if (saveData()) {

            setStatus(
                "Removed " + game.getTitle() +
                " from completion history. Saved."
            );
        }
    }
}

    // =========================================
    // FOOTER
    // =========================================

    private JPanel buildFooter() {

        JPanel footer = new JPanel(
                new BorderLayout());

        footer.setBackground(Theme.SIDEBAR);

        footer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                1, 0, 0, 0, Theme.BORDER),
                        new EmptyBorder(12, 40, 12, 40)));

        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setFont(Theme.SMALL);

        JLabel version = new JLabel(
                "ARCHIVIST / V1.0");

        version.setForeground(Theme.MUTED);
        version.setFont(Theme.SMALL);

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(version, BorderLayout.EAST);

        return footer;
    }

    // =========================================
    // REFRESH APPLICATION
    // =========================================

    public void refreshAll() {

        refreshCatalog();
        refreshBacklog();
        refreshHistory();

        visibleRecommendations.clear();

        recommendationModel.setRowCount(0);

        recommendationSummary.setText(
                "Generate recommendations from your current backlog.");
    }

    // =========================================
    // Persistent Storage
    // =========================================

    private boolean saveData() {

        try {

            storage.save(manager);
            return true;

        } catch (IOException e) {

            e.printStackTrace();

            setStatus("Unable to save changes.");

            showError(
                    "Unable to save your collection.\n" +
                            "Your changes are still in memory.\n\n" +
                            e.getMessage());

            return false;
        }
    }
}