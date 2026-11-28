package questtree.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Локальное прохождение одного проекта. Хранит прогресс в памяти отдельно от определений.
 * Изменяющие методы рассчитаны на последовательные вызовы из одного потока.
 */
public final class Playthrough {
    /** Состояние квеста для редактора и симулятора. */
    public enum Status {
        /** Хотя бы одна зависимость ещё не завершена. */
        LOCKED,
        /** Все зависимости завершены и можно выполнять задания. */
        AVAILABLE,
        /** Выполнены все задания квеста. */
        COMPLETED
    }

    /** Пара ID различает задания с одинаковыми локальными ID в разных квестах. */
    private record TaskKey(String questId, String taskId) {}

    /** Определения, общие для всех прохождений проекта. */
    private final QuestProject project;
    /** Ненулевой накопленный прогресс каждого начатого задания. */
    private final Map<TaskKey, Long> progress = new HashMap<>();
    /** Завершённые квесты, по которым проверяются зависимости. */
    private final Set<String> completed = new HashSet<>();
    /** Квесты, награды за которые уже получены в этом прохождении. */
    private final Set<String> claimed = new HashSet<>();

    /** Начинает прохождение с нулевым прогрессом. */
    public Playthrough(QuestProject project) {
        this.project = java.util.Objects.requireNonNull(project);
    }

    /** Проверяет состояние квеста с учётом завершённых зависимостей. */
    public Status status(String questId) {
        // Определение содержит полный набор условий открытия.
        Quest quest = project.quest(questId);
        if (completed.contains(questId)) {
            return Status.COMPLETED;
        }
        return completed.containsAll(quest.prerequisites()) ? Status.AVAILABLE : Status.LOCKED;
    }

    /** Возвращает накопленный прогресс задания. Для нового задания это ноль. */
    public long progress(String questId, String taskId) {
        findTask(project.quest(questId), taskId); // Проверяет, что задание с таким ID есть в указанном квесте.
        return progress.getOrDefault(new TaskKey(questId, taskId), 0L); // Для задания без записи возвращает нулевой прогресс.
    }

    /**
     * Добавляет прогресс доступному заданию и возвращает его новое значение.
     * Для ручной отметки передайте единицу. Повторный вызов насыщается на цели.
     *
     * @param questId ID квеста, которому принадлежит задание
     * @param taskId локальный ID задания
     * @param amount положительный прирост прогресса
     */
    public long advance(String questId, String taskId, long amount) {
        // Определения нужны для проверки принадлежности задания и его цели.
        Quest quest = project.quest(questId);
        Task task = findTask(quest, taskId);
        if (amount <= 0) {
            throw new IllegalArgumentException("Прирост прогресса должен быть положительным");
        }
        if (status(questId) == Status.LOCKED) {
            throw new IllegalStateException("Квест ещё закрыт: " + questId);
        }

        // Составной ключ отделяет одноимённые задания разных квестов.
        TaskKey key = new TaskKey(questId, taskId);
        // Ограничиваем прирост до сложения, чтобы поддержать даже цель Long.MAX_VALUE.
        long current = progress.getOrDefault(key, 0L); // Читает накопленное значение до обновления.
        long updated = current + Math.min(amount, task.target() - current); // Добавляет столько, сколько ещё помещается до цели.
        progress.put(key, updated); // Сохраняет прогресс для следующего вызова.

        if (updated == task.target() && quest.tasks().stream().allMatch(
                required -> progress.getOrDefault(new TaskKey(questId, required.id()), 0L) == required.target())) {
            completed.add(questId); // Учитывает завершённый квест при открытии зависимых квестов.
        }
        return updated;
    }

    /**
     * Возвращает награду только при первом получении после завершения квеста.
     * Если награды нет, квест ещё не завершён или награду уже получили, возвращает пустой результат.
     */
    public Optional<Reward> claimReward(String questId) {
        // Квест определяет наличие и содержимое локальной награды.
        Quest quest = project.quest(questId);
        if (completed.contains(questId) && quest.reward().isPresent() && claimed.add(questId)) { // Добавление ID проходит только при первом получении награды.
            return quest.reward(); // Передаёт полученную награду вызывающему коду.
        }
        return Optional.empty();
    }

    /** Находит задание в указанном квесте и сообщает о неверном ID. */
    private static Task findTask(Quest quest, String taskId) {
        return quest.tasks().stream().filter(task -> task.id().equals(taskId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Неизвестное задание: " + taskId));
    }
}
