package questtree.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Неизменяемый проект квестов. При создании индексирует квесты по ID и проверяет граф,
 * чтобы прохождение всегда работало с существующими зависимостями без циклов.
 */
public final class QuestProject {
    /** Название проекта для отображения в редакторе. */
    private final String title;
    /** Главы в порядке отображения. */
    private final List<Chapter> chapters;
    /** Общий индекс позволяет находить квесты в любой главе. */
    private final Map<String, Quest> questsById;

    /**
     * Создаёт снимок проекта, проверяя уникальность ID и корректность зависимостей.
     *
     * @param title название проекта
     * @param chapters главы с определениями квестов
     */
    public QuestProject(String title, List<Chapter> chapters) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Проекту нужно название");
        }
        this.title = title;
        this.chapters = List.copyOf(chapters); // Фиксирует порядок глав на момент создания проекта.
        questsById = indexQuests(this.chapters); // Собирает квесты всех глав в одном индексе.
        validateDependencies(); // Отклоняет проект с отсутствующими ссылками или циклом.
    }

    /** Возвращает название проекта. */
    public String title() {
        return title;
    }

    /** Возвращает неизменяемый список глав в порядке отображения. */
    public List<Chapter> chapters() {
        return chapters;
    }

    /** Находит квест по общему для проекта ID или сообщает об ошибке. */
    public Quest quest(String id) {
        // Определение хранится в индексе независимо от расположения квеста по главам.
        Quest quest = questsById.get(id);
        if (quest == null) {
            throw new IllegalArgumentException("Неизвестный квест: " + id);
        }
        return quest;
    }

    /** Строит индекс квестов и выявляет повторяющиеся ID глав и квестов. */
    private static Map<String, Quest> indexQuests(List<Chapter> chapters) {
        // Множество отслеживает уже встреченные идентификаторы глав.
        Set<String> chapterIds = new HashSet<>();
        // Общий индекс собирает квесты из всех глав.
        Map<String, Quest> index = new HashMap<>();
        for (Chapter chapter : chapters) {
            if (!chapterIds.add(chapter.id())) {
                throw new IllegalArgumentException("Повторяется ID главы: " + chapter.id());
            }
            for (Quest quest : chapter.quests()) {
                if (index.putIfAbsent(quest.id(), quest) != null) {
                    throw new IllegalArgumentException("Повторяется ID квеста: " + quest.id());
                }
            }
        }
        return Map.copyOf(index);
    }

    /** Проверяет ссылки и обходит граф от квестов без зависимостей. Цикл оставит часть узлов в графе. */
    private void validateDependencies() {
        // Для каждой предпосылки храним квесты, которые от неё зависят.
        Map<String, List<String>> dependents = new HashMap<>();
        // Счётчик показывает, сколько предпосылок квеста ещё не обработано.
        Map<String, Integer> remaining = new HashMap<>();
        // В очередь попадают квесты, все предпосылки которых уже обработаны.
        Deque<String> ready = new ArrayDeque<>();
        for (Quest quest : questsById.values()) {
            remaining.put(quest.id(), quest.prerequisites().size()); // Сохраняет число предпосылок, ожидающих обработки.
            if (quest.prerequisites().isEmpty()) {
                ready.add(quest.id()); // Квест без предпосылок можно обработать сразу.
            }
            for (String prerequisite : quest.prerequisites()) {
                if (!questsById.containsKey(prerequisite)) {
                    throw new IllegalArgumentException(
                            "Квест %s ссылается на неизвестный квест %s".formatted(quest.id(), prerequisite));
                }
                dependents.computeIfAbsent(prerequisite, key -> new ArrayList<>()).add(quest.id()); // Запоминает, какие квесты надо проверить после этой предпосылки.
            }
        }

        // Число обработанных квестов должно совпасть с количеством узлов проекта.
        int visited = 0;
        while (!ready.isEmpty()) {
            // Квест больше не блокирует свои зависимые узлы.
            String completed = ready.remove(); // Берёт следующий узел, чьи предпосылки уже обработаны.
            visited++; // Учитывает узел при итоговой проверке на цикл.
            for (String dependent : dependents.getOrDefault(completed, List.of())) {
                if (remaining.merge(dependent, -1, Integer::sum) == 0) { // Снимает одну предпосылку и проверяет, была ли она последней.
                    ready.add(dependent); // Добавляет узел, готовый к обработке.
                }
            }
        }
        if (visited != questsById.size()) {
            throw new IllegalArgumentException("В графе квестов есть цикл зависимостей");
        }
    }
}
