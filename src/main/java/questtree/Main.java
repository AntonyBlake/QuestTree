package questtree;

import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Точка входа Swing. Создаёт стартовое окно в потоке обработки событий интерфейса. */
public final class Main {
    /** Запрещает создание экземпляров класса, поскольку точка входа статическая. */
    private Main() {
    }

    /** Передаёт создание окна потоку Swing. Параметры командной строки пока не используются. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showWindow);
    }

    /** Собирает и показывает базовое окно с кнопкой по центру. */
    private static void showWindow() {
        // Главное окно владеет компонентами стартового экрана.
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
