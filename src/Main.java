import javax.swing.*;

import java.nio.file.Path;

import service.GameCatalog;
import service.BacklogManager;

import ui.MainFrame;
import ui.Theme;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
                );

                Theme.apply();

                GameCatalog catalog = new GameCatalog(
                    Path.of("data", "games.csv")
                );

                BacklogManager manager = new BacklogManager();

                MainFrame frame = new MainFrame(
                    catalog,
                    manager
                );

                frame.setVisible(true);

            } catch (Exception e) {

                e.printStackTrace();

                JOptionPane.showMessageDialog(
                    null,
                    "Unable to launch Archivist:\n" + e.getMessage(),
                    "Startup error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}