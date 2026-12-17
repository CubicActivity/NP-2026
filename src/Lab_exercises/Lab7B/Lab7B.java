package Lab_exercises.Lab7B;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.stream.*;

class Main {
    public static void main(String[] args) throws Exception {
        LabSystem system = new LabSystem();
        system.addSubmission("LAB117", new Submission("221001", "T1", 80));
        system.addSubmission("LAB117", new Submission("221001", "T1", 95));
        system.addSubmission("LAB117", new Submission("221002", "T1", 40));
        system.addSubmission("LAB117", new Submission("221002", "T2", 70));
        system.addSubmission("LAB138", new Submission("221003", "T1", 95));
        system.addSubmission("LAB138", new Submission("221003", "T2", 50));
        system.addSubmission("LAB138", new Submission("221001", "T2", 60));
        system.addSubmission("LAB200", new Submission("221004", "T1", 30));

        // Part A
        System.out.println(system.passedSubmissions("T1"));
        System.out.println(system.totalPointsByStudent());
        System.out.println(system.countPassedConcurrently());
        System.out.println(system.bestPointsConcurrently("T1"));
        System.out.println(system.countSubmissionsByTask(3));
        system.averagePointsByRoom().forEach(
                (room, avg) -> System.out.printf(Locale.US, "%s: %.2f%n", room, avg));
        System.out.println(system.countPassedWithSharedCounter());

        // Part B
        Statistics st = system.statisticsConcurrently();
        System.out.println(st.getTotal() + " " + st.getPassed() + " " + st.getSum() + " " + st.getMax());
        System.out.println(system.studentsWithPassByRoom());
        System.out.println(system.bestStudentPerTask(3));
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
    static final int PASS = 50;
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

    // ================= PART A =================

    // 1
    public List<Submission> passedSubmissions(String task) {
        return all()
                .filter(s -> s.getTask().equals(task) && s.getPoints() >= PASS)
                .sorted(Comparator.comparingInt(Submission::getPoints).reversed()
                        .thenComparing(Submission::getStudentId))
                .collect(Collectors.toList());
    }

    // 2: keep the best submission per (student, task), then sum per student
    public Map<String, Integer> totalPointsByStudent() {
        return all()
                .collect(Collectors.toMap(s -> s.getStudentId() + " " + s.getTask(), s -> s,
                        (a, b) -> a.getPoints() >= b.getPoints() ? a : b))
                .values().stream()
                .collect(Collectors.groupingBy(Submission::getStudentId, TreeMap::new,
                        Collectors.summingInt(Submission::getPoints)));
    }

    // 3
    public int countPassedConcurrently() throws InterruptedException {
        List<RoomCounter> counters = new ArrayList<>();
        for (List<Submission> room : rooms.values()) {
            counters.add(new RoomCounter(room));
        }
        startAndJoin(counters);

        int total = 0;
        for (RoomCounter c : counters) {
            total += c.getPassed();
        }
        return total;
    }

    // 4
    public Map<String, Integer> bestPointsConcurrently(String task) throws InterruptedException {
        ConcurrentHashMap<String, Integer> best = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();
        for (List<Submission> room : rooms.values()) {
            threads.add(new Thread(() -> room.stream()
                    .filter(s -> s.getTask().equals(task))
                    .forEach(s -> best.merge(s.getStudentId(), s.getPoints(), Math::max))));
        }
        startAndJoin(threads);
        return new TreeMap<>(best);
    }

    // 5
    public Map<String, Integer> countSubmissionsByTask(int numThreads) throws InterruptedException {
        List<Submission> list = all().collect(Collectors.toList());
        int n = list.size();
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            int from = i * n / numThreads;
            int to = (i + 1) * n / numThreads;
            threads.add(new Thread(() -> list.subList(from, to)
                    .forEach(s -> counts.merge(s.getTask(), 1, Integer::sum))));
        }
        startAndJoin(threads);
        return new TreeMap<>(counts);
    }

    // 6
    public Map<String, Double> averagePointsByRoom() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(rooms.size() + 1);
        Map<String, Future<Double>> futures = new TreeMap<>();
        for (String room : rooms.keySet()) {
            Callable<Double> task = () -> rooms.get(room).stream()
                    .mapToInt(Submission::getPoints).average().orElse(0);
            futures.put(room, executor.submit(task));
        }
        Map<String, Double> result = new TreeMap<>();
        for (String room : futures.keySet()) {
            result.put(room, futures.get(room).get());
        }
        executor.shutdown();
        return result;
    }

    // 7
    public int countPassedWithSharedCounter() throws InterruptedException {
        SharedCounter counter = new SharedCounter();
        List<Thread> threads = new ArrayList<>();
        for (List<Submission> room : rooms.values()) {
            threads.add(new Thread(() -> room.stream()
                    .filter(s -> s.getPoints() >= PASS)
                    .forEach(s -> counter.increment())));
        }
        startAndJoin(threads);
        return counter.get();
    }

    // ================= PART B =================

    // B1
    public Statistics statisticsConcurrently() throws InterruptedException {
        Statistics stats = new Statistics();
        List<Thread> threads = new ArrayList<>();
        for (List<Submission> room : rooms.values()) {
            threads.add(new Thread(() -> room.forEach(stats::record)));
        }
        startAndJoin(threads);
        return stats;
    }

    // B2
    public Map<String, Integer> studentsWithPassByRoom() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(rooms.size() + 1);
        Map<String, Future<Integer>> futures = new TreeMap<>();
        for (String room : rooms.keySet()) {
            Callable<Integer> task = () -> (int) rooms.get(room).stream()
                    .filter(s -> s.getPoints() >= PASS)
                    .map(Submission::getStudentId)
                    .distinct()
                    .count();
            futures.put(room, executor.submit(task));
        }
        Map<String, Integer> result = new TreeMap<>();
        for (String room : futures.keySet()) {
            result.put(room, futures.get(room).get());
        }
        executor.shutdown();
        return result;
    }

    // B3
    public Map<String, String> bestStudentPerTask(int numThreads) throws InterruptedException {
        List<Submission> list = all().collect(Collectors.toList());
        int n = list.size();
        int size = n / numThreads;
        ConcurrentHashMap<String, Submission> best = new ConcurrentHashMap<>();

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        for (int i = 0; i < numThreads; i++) {
            int from = i * size;
            int to = (i == numThreads - 1) ? n : from + size;
            executor.submit(() -> list.subList(from, to)
                    .forEach(s -> best.merge(s.getTask(), s, LabSystem::better)));
        }
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        Map<String, String> result = new TreeMap<>();
        best.forEach((task, s) -> result.put(task, s.getStudentId()));
        return result;
    }

    // more points wins, on equal points the smaller index wins
    private static Submission better(Submission a, Submission b) {
        if (a.getPoints() != b.getPoints()) {
            return a.getPoints() > b.getPoints() ? a : b;
        }
        return a.getStudentId().compareTo(b.getStudentId()) <= 0 ? a : b;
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
        passed = (int) submissions.stream().filter(s -> s.getPoints() >= LabSystem.PASS).count();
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

// Part B
class Statistics {
    private int total = 0;
    private int passed = 0;
    private int sum = 0;
    private int max = 0;
    private final Lock lock = new ReentrantLock();

    public void record(Submission s) {
        lock.lock();
        try {
            total++;
            if(s.getPoints() >= 50) passed++;
            sum += s.getPoints();
            max = Math.max(max, s.getPoints());
        } finally {
            lock.unlock();
        }
    }

    public int getTotal() {
        lock.lock();
        try {
            return total;
        } finally {
            lock.unlock();
        }
    }

    public int getPassed() {
        lock.lock();
        try {
            return passed;
        } finally {
            lock.unlock();
        }
    }

    public int getSum() {
        lock.lock();
        try {
            return sum;
        } finally {
            lock.unlock();
        }
    }

    public int getMax() {
        lock.lock();
        try {
            return max;
        } finally {
            lock.unlock();
        }
    }
}