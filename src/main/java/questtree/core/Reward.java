package questtree.core;

/**
 * Локальная награда, которую прохождение возвращает при успешном получении.
 *
 * @param title название награды для отображения
 */
public record Reward(String title) {
    /** Проверяет, что у награды есть название. */
    public Reward {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Награде нужно название");
        }
    }
}
