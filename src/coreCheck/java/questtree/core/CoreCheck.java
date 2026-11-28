package questtree.core;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Проверяет ядро без графической сессии и внешнего тестового фреймворка. */
public final class CoreCheck {
    /** Запрещает создание экземпляров класса проверки. */
    private CoreCheck() {}

    /** Запускает сценарии. Параметры командной строки не используются. */
    public static void main(String[] args) {
        verifyPlaythrough(); // Проверяет доступность квестов, прогресс и награду.
        verifyInvalidGraphs(); // Проверяет, что некорректные связи отклоняются.
        System.out.println("Проверки ядра QuestTree пройдены.");
    }

    /** Проверяет открытие C после A и B, цели счётчиков и однократную выдачу награды. */
    private static void verifyPlaythrough() {
        // A проверяет ручную отметку, B проверяет накопление и ограничение прогресса.
        Quest a = quest("A", Set.of());
        Quest b = new Quest("B", "B", Set.of(), List.of(Task.counter("task", "Счётчик", 3)), Optional.empty());
        // C проверяет межглавные зависимости, обязательность обоих заданий и награду.
        Reward reward = new Reward("Медаль");
        Quest c = new Quest("C", "C", Set.of("A", "B"),
                List.of(Task.checkmark("task", "Отметка"), Task.counter("total", "Счётчик", Long.MAX_VALUE)),
                Optional.of(reward));
        // Проект разделён на две главы, чтобы зависимости проходили через границу главы.
        QuestProject project = new QuestProject("Проверка", List.of(
                new Chapter("first", "Первая глава", List.of(a, b)),
                new Chapter("second", "Вторая глава", List.of(c))));
        // Это прохождение меняется, а новый экземпляр затем проверит независимость состояния.
        Playthrough run = new Playthrough(project);

        require(run.status("A") == Playthrough.Status.AVAILABLE, "A должен быть доступен");
        require(run.status("B") == Playthrough.Status.AVAILABLE, "B должен быть доступен");
        require(run.status("C") == Playthrough.Status.LOCKED, "C должен быть закрыт");
        expectFailure(IllegalStateException.class, () -> run.advance("C", "task", 1));
        require(run.claimReward("C").isEmpty(), "Ранняя выдача награды");
        run.advance("A", "task", 1); // Выполняет ручное задание и закрывает первую предпосылку C.
        expectFailure(IllegalArgumentException.class, () -> run.advance("B", "task", 0));
        require(run.advance("B", "task", 2) == 2, "Счётчик B должен сохранить частичный прогресс");
        require(run.status("C") == Playthrough.Status.LOCKED, "Одного завершённого квеста недостаточно");
        require(run.advance("B", "task", 10) == 3, "Счётчик B должен остановиться на цели");
        require(run.progress("C", "task") == 0, "Прогресс одноимённых заданий должен быть раздельным");
        require(run.status("C") == Playthrough.Status.AVAILABLE, "Оба квеста должны открыть C");
        run.advance("C", "task", 1); // Выполняет первое из двух обязательных заданий C.
        require(run.status("C") == Playthrough.Status.AVAILABLE, "У C осталось второе задание");
        run.advance("C", "total", 1); // Задаёт ненулевой прогресс для проверки сложения у предела long.
        require(run.advance("C", "total", Long.MAX_VALUE) == Long.MAX_VALUE, "Переполнение счётчика C");
        require(run.status("C") == Playthrough.Status.COMPLETED, "C должен завершиться");
        require(run.claimReward("C").equals(Optional.of(reward)), "Награда должна быть доступна");
        require(run.claimReward("C").isEmpty(), "Повторное получение награды");
        require(new Playthrough(project).status("C") == Playthrough.Status.LOCKED, "Прогресс должен быть локальным");
    }

    /** Проверяет отсутствующую ссылку, зависимость на себя, цикл и повтор ID. */
    private static void verifyInvalidGraphs() {
        expectFailure(IllegalArgumentException.class, () -> project(quest("A", Set.of("B"))));
        expectFailure(IllegalArgumentException.class, () -> project(quest("A", Set.of("A"))));
        expectFailure(IllegalArgumentException.class, () -> project(quest("A", Set.of("B")), quest("B", Set.of("A"))));
        expectFailure(IllegalArgumentException.class, () -> project(quest("A", Set.of()), quest("A", Set.of())));
    }

    /** Создаёт квест для проверки с одним заданием и указанными зависимостями. */
    private static Quest quest(String id, Set<String> prerequisites) {
        return new Quest(id, id, prerequisites, List.of(Task.checkmark("task", "Отметка")), Optional.empty());
    }

    /** Помещает переданные квесты в общую главу для проверки графа. */
    private static QuestProject project(Quest... quests) {
        return new QuestProject("Проверка", List.of(new Chapter("chapter", "Глава", List.of(quests))));
    }

    /** Завершает проверку с пояснением, если ожидаемое условие нарушено. */
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Проверяет, что действие отклонено исключением ожидаемого типа. */
    private static void expectFailure(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run(); // Выполняет действие, которое должно быть отклонено.
        } catch (RuntimeException exception) {
            if (type.isInstance(exception)) {
                return;
            }
            throw exception;
        }
        throw new AssertionError("Ожидалось исключение " + type.getSimpleName());
    }
}
