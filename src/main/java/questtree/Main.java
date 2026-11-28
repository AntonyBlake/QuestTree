package questtree;

import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showWindow);
    }

    private static void showWindow() {
        JFrame window = new JFrame("QuestTree");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLayout(new GridBagLayout());
        window.add(new JButton("Начать"));
        window.getContentPane().setPreferredSize(new Dimension(480, 320));
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
