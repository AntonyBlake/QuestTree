package questtree.core;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Определение квеста. Прохождение открывает его после завершения всех указанных зависимостей.
 *
 * @param id идентификатор квеста, уникальный во всём проекте
 * @param title название квеста для отображения
 * @param prerequisites идентификаторы квестов, которые нужно завершить раньше
 * @param tasks задания, каждое из которых обязательно для завершения квеста
 * @param reward награда за завершение, если автор её задал
 */
public record Quest(String id, String title, Set<String> prerequisites, List<Task> tasks,
                    Optional<Reward> reward) {
    /** Фиксирует состав квеста и проверяет, что задания можно различать по идентификаторам. */
    public Quest {
        if (id == null || id.isBlank() || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Квесту нужны идентификатор и название");
        }
        prerequisites = Set.copyOf(prerequisites); // Сохраняет неизменяемый набор идентификаторов зависимостей.
        tasks = List.copyOf(tasks); // Фиксирует порядок заданий и защищает список от изменений извне.
        // Индекс нужен для проверки повторов внутри одного квеста.
        Set<String> taskIds = tasks.stream().map(Task::id).collect(Collectors.toSet()); // Множество оставляет по одному экземпляру каждого ID.
        if (tasks.isEmpty() || taskIds.size() != tasks.size() || reward == null) {
            throw new IllegalArgumentException("Квесту нужны задания с уникальными ID и заданное поле награды");
        }
    }
}
