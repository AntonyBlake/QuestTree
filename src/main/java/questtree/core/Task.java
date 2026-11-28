package questtree.core;

/**
 * Условие внутри квеста. Цель равна единице для ручной отметки и задаётся автором для счётчика.
 *
 * @param id идентификатор задания, уникальный внутри квеста
 * @param title название задания для редактора и прохождения
 * @param kind способ отображения и ввода прогресса в симуляторе
 * @param target число отметок или единиц прогресса, необходимых для выполнения
 */
public record Task(String id, String title, Kind kind, long target) {
    /** Различает ручную отметку и числовой счётчик даже при одинаковой цели. */
    public enum Kind {
        /** Одно ручное подтверждение. */
        CHECKMARK,
        /** Накопление прогресса до заданной цели. */
        COUNTER
    }

    /** Проверяет, что задание можно однозначно найти и выполнить. */
    public Task {
        if (id == null || id.isBlank() || title == null || title.isBlank() || kind == null || target < 1) {
            throw new IllegalArgumentException("Заданию нужны идентификатор, название и положительная цель");
        }
        if (kind == Kind.CHECKMARK && target != 1) {
            throw new IllegalArgumentException("Для ручного задания цель должна равняться единице");
        }
    }

    /** Создаёт ручное задание, которое выполняется одной отметкой. */
    public static Task checkmark(String id, String title) {
        return new Task(id, title, Kind.CHECKMARK, 1); // Одна отметка полностью выполняет это задание.
    }

    /** Создаёт счётчик с целевым количеством единиц прогресса. */
    public static Task counter(String id, String title, long target) {
        return new Task(id, title, Kind.COUNTER, target); // Счётчик завершится, когда накопит заданное значение.
    }
}
