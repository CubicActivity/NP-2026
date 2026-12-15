/*
Students solve programming tasks in the faculty laboratories. Each laboratory keeps its own list of submitted solutions. You need to build a small system that analyses these submissions.

One submission has a student index, a task code (for example T1) and points from 0 to 100. A submission is passed if it has at least 50 points. A student may submit the same task more than once, and in any laboratory. Only the best result per task counts.

The class Submission and the method addSubmission(String room, Submission s) are already given. Implement the following methods in the class LabSystem.

    List<Submission> passedSubmissions(String task): all passed submissions for the task, sorted by points (highest first), then by index.
    Map<String, Integer> totalPointsByStudent(): for each student, the sum of their best points on every task they submitted. Sorted by index.
    int countPassedConcurrently(): the number of passed submissions. The class RoomCounter is given in the code and extends Thread. Write its run method and use one RoomCounter for each laboratory.
    Map<String, Integer> bestPointsConcurrently(String task): for each student who submitted the task, their best points. Use one thread for each laboratory. All threads write into the same ConcurrentHashMap. The result is sorted by index.
    Map<String, Integer> countSubmissionsByTask(int numThreads): the number of submissions for each task. Use numThreads threads, each processing one part of all submissions. The parts are of almost equal size. The result is sorted by task. The method must also work when there are more threads than submissions.
    Map<String, Double> averagePointsByRoom(): for each laboratory, the average points of all its submissions. Use an ExecutorService, with one Callable<Double> for each laboratory, and Future. Sorted by laboratory.
    int countPassedWithSharedCounter(): the same result as method 3, but all threads update one object of the given class SharedCounter. Use one thread for each laboratory and increment() for every passed submission. Make the class thread-safe with synchronized.

Use the Streams API in methods 1 and 2, without loops. Use threads in methods 3, 4, 5 and 7, without parallelStream().

For example:
Test 	Result

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
system.passedSubmissions("T1").forEach(s ->
    System.out.println(s.getStudentId() + " " + s.getPoints()));



221001 95
221003 95
221001 80

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.totalPointsByStudent());



{221001=155, 221002=110, 221003=145, 221004=30}

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.countPassedConcurrently());



6

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.bestPointsConcurrently("T1"));



{221001=95, 221002=40, 221003=95, 221004=30}

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.countSubmissionsByTask(3));



{T1=5, T2=3}

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
system.averagePointsByRoom().forEach((room, avg) ->
    System.out.println(room + ": " + String.format(Locale.US, "%.2f", avg)));



LAB117: 71.25
LAB138: 68.33
LAB200: 30.00

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.countPassedWithSharedCounter());



6
*/

//package Lab_exercises.Lab7A;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Main {
    public static void main(String[] args) throws Exception {
        // пример податоци, менувајте ги за тестирање / sample data, change it while testing
        LabSystem system = new LabSystem();
        system.addSubmission("LAB117", new Submission("221001", "T1", 80));
        system.addSubmission("LAB117", new Submission("221001", "T1", 95));
        system.addSubmission("LAB117", new Submission("221002", "T1", 40));
        system.addSubmission("LAB117", new Submission("221002", "T2", 70));
        system.addSubmission("LAB138", new Submission("221003", "T1", 95));
        system.addSubmission("LAB138", new Submission("221003", "T2", 50));
        system.addSubmission("LAB138", new Submission("221001", "T2", 60));
        system.addSubmission("LAB200", new Submission("221004", "T1", 30));

        System.out.println(system.passedSubmissions("T1"));
        System.out.println(system.totalPointsByStudent());
        System.out.println(system.countPassedConcurrently());
        System.out.println(system.bestPointsConcurrently("T1"));
        System.out.println(system.countSubmissionsByTask(3));
        system.averagePointsByRoom().forEach(
                (room, avg) -> System.out.printf(Locale.US, "%s: %.2f%n", room, avg));
        System.out.println(system.countPassedWithSharedCounter());
    }
}

class Submission {
    private final String studentId;
    private final String task;
    private final int points;

    public Submission(String studentId, String task, int points) {
        this.studentId = studentId;
        this.task = task;
        this.points = points;
    }

    public String getStudentId() { return studentId; }
    public String getTask() { return task; }
    public int getPoints() { return points; }

    @Override
    public String toString() {
        return "(" + studentId + ", " + points + ")";
    }
}

class LabSystem {
    private static final int PASS = 50;
    private final Map<String, List<Submission>> rooms = new TreeMap<>();

    public void addSubmission(String room, Submission s) {
        rooms.computeIfAbsent(room, r -> new ArrayList<>()).add(s);
    }

    private Stream<Submission> all() {
        return rooms.values().stream().flatMap(List::stream);
    }

    private void startAndJoin(List<? extends Thread> threads) throws InterruptedException {
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
    }

    // 1
    public List<Submission> passedSubmissions(String task) {
        Comparator<Submission> order = Comparator
                .comparingInt(Submission::getPoints).reversed()
                .thenComparing(Submission::getStudentId);

        return all()
                .filter(s -> s.getTask().equals(task))
                .filter(s -> s.getPoints() >= PASS)
                .sorted(order)
                .collect(Collectors.toList());
    }

    // 2
    public Map<String, Integer> totalPointsByStudent() {
        Collector<Submission, ?, Map<String, Integer>> bestPerTask =
                Collectors.toMap(Submission::getTask, Submission::getPoints, Math::max);

        Collector<Submission, ?, Integer> sumOfBest =
                Collectors.collectingAndThen(bestPerTask,
                        best -> best.values().stream().mapToInt(Integer::intValue).sum());

        return all().collect(Collectors.groupingBy(Submission::getStudentId, TreeMap::new, sumOfBest));
    }

    // 3
    public int countPassedConcurrently() throws InterruptedException {
        List<RoomCounter> counters = new ArrayList<>();
        for (List<Submission> roomSubmissions : rooms.values()) {
            counters.add(new RoomCounter(roomSubmissions));
        }

        startAndJoin(counters);

        int total = 0;
        for (RoomCounter counter : counters) {
            total += counter.getPassed();
        }
        return total;
    }

    // 4
    public Map<String, Integer> bestPointsConcurrently(String task) throws InterruptedException {
        ConcurrentHashMap<String, Integer> best = new ConcurrentHashMap<>();

        List<Thread> threads = new ArrayList<>();
        for (List<Submission> roomSubmissions : rooms.values()) {
            threads.add(new Thread(() -> {
                for (Submission s : roomSubmissions) {
                    if (s.getTask().equals(task)) {
                        best.merge(s.getStudentId(), s.getPoints(), Math::max);
                    }
                }
            }));
        }

        startAndJoin(threads);
        return new TreeMap<>(best);
    }

    // 5
    public Map<String, Integer> countSubmissionsByTask(int numThreads) throws InterruptedException {
        List<Submission> allSubmissions = all().collect(Collectors.toList());
        int total = allSubmissions.size();
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            int from = (int) ((long) i * total / numThreads);
            int to = (int) ((long) (i + 1) * total / numThreads);

            threads.add(new Thread(() -> {
                for (int j = from; j < to; j++) {
                    counts.merge(allSubmissions.get(j).getTask(), 1, Integer::sum);
                }
            }));
        }

        startAndJoin(threads);
        return new TreeMap<>(counts);
    }

    // 6
    public Map<String, Double> averagePointsByRoom() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, rooms.size()));
        try {
            Map<String, Future<Double>> futures = new TreeMap<>();
            for (Map.Entry<String, List<Submission>> entry : rooms.entrySet()) {
                List<Submission> roomSubmissions = entry.getValue();

                Callable<Double> averageTask = () -> {
                    double sum = 0;
                    for (Submission s : roomSubmissions) {
                        sum += s.getPoints();
                    }
                    return roomSubmissions.isEmpty() ? 0.0 : sum / roomSubmissions.size();
                };

                futures.put(entry.getKey(), executor.submit(averageTask));
            }

            Map<String, Double> averages = new TreeMap<>();
            for (Map.Entry<String, Future<Double>> entry : futures.entrySet()) {
                averages.put(entry.getKey(), entry.getValue().get());
            }
            return averages;
        } finally {
            executor.shutdown();
        }
    }

    // 7
    public int countPassedWithSharedCounter() throws InterruptedException {
        SharedCounter counter = new SharedCounter();

        List<Thread> threads = new ArrayList<>();
        for (List<Submission> roomSubmissions : rooms.values()) {
            threads.add(new Thread(() -> {
                for (Submission s : roomSubmissions) {
                    if (s.getPoints() >= PASS) {
                        counter.increment();
                    }
                }
            }));
        }

        startAndJoin(threads);
        return counter.get();
    }
}

class RoomCounter extends Thread {
    private final List<Submission> submissions;
    private int passed = 0;

    public RoomCounter(List<Submission> submissions) {
        this.submissions = submissions;
    }

    @Override
    public void run() {
        int count = 0;
        for (Submission s : submissions) {
            if (s.getPoints() >= 50) {
                count++;
            }
        }
        passed = count;
    }

    public int getPassed() {
        return passed;
    }
}

class SharedCounter {
    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public synchronized int get() {
        return count;
    }
}