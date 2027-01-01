package Ispitni.vtorKolokvium.Vezbi.Exercise11;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

class DeadlineNotValidException extends Exception {
    DeadlineNotValidException(LocalDateTime deadline) {
        super(String.format("The deadline %s has already passed", deadline));
    }
}

// Decorator: заеднички интерфејс за основната задача и за декораторите
interface Task {
    String getCategory();

    LocalDateTime getDeadline(); // null ако нема рок

    Integer getPriority(); // null ако нема приоритет

    String describeFields(); // содржината меѓу заградите во toString
}

class SimpleTask implements Task {
    private final String category;
    private final String name;
    private final String description;

    SimpleTask(String category, String name, String description) {
        this.category = category;
        this.name = name;
        this.description = description;
    }

    @Override
    public String getCategory() {
        return category;
    }

    @Override
    public LocalDateTime getDeadline() {
        return null;
    }

    @Override
    public Integer getPriority() {
        return null;
    }

    @Override
    public String describeFields() {
        return "name='" + name + "', description='" + description + "'";
    }

    @Override
    public String toString() {
        return "Task{" + describeFields() + "}";
    }
}

// Ги препраќа сите повици до обвитканата задача; подкласите менуваат само што додаваат
abstract class TaskDecorator implements Task {
    protected final Task task;

    TaskDecorator(Task task) {
        this.task = task;
    }

    @Override
    public String getCategory() {
        return task.getCategory();
    }

    @Override
    public LocalDateTime getDeadline() {
        return task.getDeadline();
    }

    @Override
    public Integer getPriority() {
        return task.getPriority();
    }

    @Override
    public String toString() {
        return "Task{" + describeFields() + "}";
    }
}

class DeadlineTask extends TaskDecorator {
    private final LocalDateTime deadline;

    DeadlineTask(Task task, LocalDateTime deadline) {
        super(task);
        this.deadline = deadline;
    }

    @Override
    public LocalDateTime getDeadline() {
        return deadline;
    }

    @Override
    public String describeFields() {
        return task.describeFields() + ", deadline=" + deadline;
    }
}

class PriorityTask extends TaskDecorator {
    private final int priority;

    PriorityTask(Task task, int priority) {
        super(task);
        this.priority = priority;
    }

    @Override
    public Integer getPriority() {
        return priority;
    }

    @Override
    public String describeFields() {
        return task.describeFields() + ", priority=" + priority;
    }
}

// Factory: од еден ред текст создава задача со соодветните декоратори
class TaskFactory {
    private static final LocalDateTime EARLIEST_DEADLINE = LocalDateTime.of(2020, 6, 2, 0, 0);

    private TaskFactory() {
    }

    // категорија,име,опис[,рок][,приоритет]
    static Task create(String line) throws DeadlineNotValidException {
        String[] parts = line.split(",");
        Task task = new SimpleTask(parts[0].trim().toUpperCase(), parts[1], parts[2]);

        for (int i = 3; i < parts.length; i++) {
            String field = parts[i].trim();
            if (field.matches("\\d+")) { // само цифри е приоритет, инаку е рок
                task = new PriorityTask(task, Integer.parseInt(field));
            } else {
                task = new DeadlineTask(task, parseDeadline(field));
            }
        }
        return task;
    }

    private static LocalDateTime parseDeadline(String text) throws DeadlineNotValidException {
        LocalDateTime deadline = LocalDateTime.parse(text);
        if (deadline.isBefore(EARLIEST_DEADLINE)) {
            throw new DeadlineNotValidException(deadline);
        }
        return deadline;
    }
}

class TaskManager {
    // Растојанието рок - сега расте исто како и самиот рок, па доволно е да се споредат роковите.
    // Така резултатот не зависи од денот кога се извршува програмата.
    private static final Comparator<Task> BY_DEADLINE =
            Comparator.comparing(Task::getDeadline, Comparator.nullsLast(Comparator.naturalOrder()));

    private static final Comparator<Task> BY_PRIORITY =
            Comparator.comparing(Task::getPriority, Comparator.<Integer>nullsLast(Comparator.naturalOrder()))
                    .thenComparing(BY_DEADLINE);

    private final List<Task> tasks = new ArrayList<>();

    void readTasks(InputStream inputStream) {
        new BufferedReader(new InputStreamReader(inputStream))
                .lines()
                .filter(line -> !line.trim().isEmpty())
                .forEach(this::addTask);
    }

    // Исклучокот се фаќа за секој ред посебно, за да продолжи читањето на останатите
    private void addTask(String line) {
        try {
            tasks.add(TaskFactory.create(line));
        } catch (DeadlineNotValidException e) {
            System.out.println(e.getMessage());
        }
    }

    void printTasks(OutputStream os, boolean includePriority, boolean includeCategory) {
        PrintWriter writer = new PrintWriter(os);
        List<Task> sorted = tasks.stream()
                .sorted(includePriority ? BY_PRIORITY : BY_DEADLINE)
                .collect(Collectors.toList());

        if (includeCategory) {
            // groupingBy го задржува редоследот, па секоја група останува сортирана
            Map<String, List<Task>> byCategory = sorted.stream()
                    .collect(Collectors.groupingBy(Task::getCategory, TreeMap::new, Collectors.toList()));
            byCategory.forEach((category, group) -> {
                writer.println(category);
                group.forEach(writer::println);
            });
        } else {
            sorted.forEach(writer::println);
        }
        writer.flush(); // без close(), бидејќи би го затворило System.out
    }
}

public class TasksManagerTest {

    public static void main(String[] args) {

        TaskManager manager = new TaskManager();

        System.out.println("Tasks reading");
        manager.readTasks(System.in);
        System.out.println("By categories with priority");
        manager.printTasks(System.out, true, true);
        System.out.println("-------------------------");
        System.out.println("By categories without priority");
        manager.printTasks(System.out, false, true);
        System.out.println("-------------------------");
        System.out.println("All tasks without priority");
        manager.printTasks(System.out, false, false);
        System.out.println("-------------------------");
        System.out.println("All tasks with priority");
        manager.printTasks(System.out, true, false);
        System.out.println("-------------------------");

    }
}