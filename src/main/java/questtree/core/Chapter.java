package questtree.core;

import java.util.List;

/**
 * Группа квестов в порядке отображения. Зависимости могут пересекать границы глав.
 *
 * @param id идентификатор главы, уникальный в проекте
 * @param title название главы для отображения
 * @param quests квесты, входящие в главу
 */
public record Chapter(String id, String title, List<Quest> quests) {
    /** Сохраняет снимок списка квестов и проверяет реквизиты главы. */
    public Chapter {
        if (id == null || id.isBlank() || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Главе нужны идентификатор и название");
        }
        quests = List.copyOf(quests); // Фиксирует состав и порядок квестов главы.
    }
}
