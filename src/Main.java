import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.Font;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Archivist");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);

            JLabel label = new JLabel(
                    "Archivist - Setup Successful",
                    SwingConstants.CENTER
            );

            label.setFont(new Font("SansSerif", Font.BOLD, 24));

            frame.add(label);
            frame.setVisible(true);
        });
    }
}