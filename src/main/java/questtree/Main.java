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
        SwingUtilities.invokeLater(Main::showWindow); // Ставит создание окна в очередь потока событий Swing.
    }

    /** Собирает и показывает базовое окно с кнопкой по центру. */
    private static void showWindow() {
        // Главное окно владеет компонентами стартового экрана.
        JFrame window = new JFrame("QuestTree"); // Создаёт окно с заголовком QuestTree.
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Завершает программу при закрытии главного окна.
        window.setLayout(new GridBagLayout()); // Удерживает единственный компонент в центре при изменении размера окна.
        window.add(new JButton("Начать")); // Добавляет кнопку в область содержимого окна.
        window.getContentPane().setPreferredSize(new Dimension(1080, 720)); // Задаёт желаемый размер области содержимого в пикселях.
        window.pack(); // Рассчитывает размер окна по содержимому с учётом рамки и заголовка.
        window.setLocationRelativeTo(null); // Помещает окно по центру экрана после расчёта размера.
        window.setVisible(true); // Показывает настроенное окно пользователю.
    }
}
