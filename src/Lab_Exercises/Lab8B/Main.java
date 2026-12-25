package Lab_Exercises.Lab8B;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class Main {
    static class Ticket {
        final int id, category;

        Ticket(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    static class Customer {
        final int id, category;

        Customer(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    static final List<Ticket> allTickets = new ArrayList<>();
    static final ReentrantReadWriteLock allTicketsLock = new ReentrantReadWriteLock();
    static final BlockingQueue<Customer> waitingCustomers = new LinkedBlockingQueue<>();
    static final ReentrantLock salesLock = new ReentrantLock(true);
    static final Set<Integer> soldTicketIds = new HashSet<>();

    static final Random r = new Random();

    // Counters
    static final AtomicInteger customerId = new AtomicInteger(1);
    static final AtomicInteger handled = new AtomicInteger();
    static final AtomicInteger sold = new AtomicInteger();
    static final AtomicInteger rejected = new AtomicInteger();
    static final AtomicInteger timeouts = new AtomicInteger();

    // One counter per category (index 0 is not used)
    static final AtomicInteger[] soldByCategory = new AtomicInteger[4];
    static final AtomicInteger[] rejectedByCategory = new AtomicInteger[4];

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 4; i++) {
            soldByCategory[i] = new AtomicInteger();
            rejectedByCategory[i] = new AtomicInteger();
        }

        // 20 tickets per category
        int id = 1;
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 1));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 2));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 3));

        // 2 threads that create customers
        ExecutorService customers = Executors.newFixedThreadPool(2);

        for (int i = 0; i < 2; i++) {
            customers.submit(Main::addCustomers);
        }

        // 3 cashiers
        ExecutorService cashiers = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 3; i++) {
            cashiers.submit(Main::serveCustomers);
        }

        // Print the results every 3 seconds
        ScheduledExecutorService printer = Executors.newScheduledThreadPool(1);

        printer.scheduleWithFixedDelay(() -> {
            allTicketsLock.readLock().lock();

            try {
                int[] totalByCategory = new int[4];

                for (Ticket ticket : allTickets) {
                    totalByCategory[ticket.category]++;
                }

                for (int category = 1; category <= 3; category++) {
                    int free = totalByCategory[category] - soldByCategory[category].get();
                    System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n",
                            category, soldByCategory[category].get(), rejectedByCategory[category].get(), free);
                }

                int doubleSold = sold.get() - soldTicketIds.size();

                System.out.printf("HANDLED %d%nSOLD %d%nREJECTED %d%nTIMEOUTS %d%nDOUBLE_SOLD %d%n%n",
                        handled.get(), sold.get(), rejected.get(), timeouts.get(), doubleSold);
            } finally {
                allTicketsLock.readLock().unlock();
            }
        }, 3, 3, TimeUnit.SECONDS);

        // Everything runs for 15 seconds, then stops
        customers.shutdown();
        if (!customers.awaitTermination(15, TimeUnit.SECONDS)) {
            customers.shutdownNow();
        }

        cashiers.shutdownNow();
        cashiers.awaitTermination(1, TimeUnit.SECONDS);

        printer.shutdown();
        if (!printer.awaitTermination(1, TimeUnit.SECONDS)) {
            printer.shutdownNow();
        }
    }

    static void addCustomers() {
        while (true) {
            try {
                int category = r.nextInt(1, 4);
                waitingCustomers.put(new Customer(customerId.getAndIncrement(), category));
                Thread.sleep(r.nextInt(150, 301));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    static Ticket findSmallestFreeTicket(int category) {
        allTicketsLock.readLock().lock();

        try {
            Ticket smallest = null;

            for (Ticket ticket : allTickets) {
                if (ticket.category == category && !soldTicketIds.contains(ticket.id)) {
                    if (smallest == null || ticket.id < smallest.id) {
                        smallest = ticket;
                    }
                }
            }

            return smallest;
        } finally {
            allTicketsLock.readLock().unlock();
        }
    }

    static void reject(Customer customer) {
        rejected.incrementAndGet();
        rejectedByCategory[customer.category].incrementAndGet();
    }

    static void sellTicket(Customer customer) {
        Ticket ticket = findSmallestFreeTicket(customer.category);

        if (ticket == null) {
            reject(customer);
            return;
        }

        soldTicketIds.add(ticket.id);
        sold.incrementAndGet();
        soldByCategory[customer.category].incrementAndGet();
    }

    static void serveCustomers() {
        while (true) {
            try {
                Customer customer = waitingCustomers.poll(500, TimeUnit.MILLISECONDS);

                if (customer == null) {
                    continue;
                }

                if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                    timeouts.incrementAndGet();
                    reject(customer);
                    handled.incrementAndGet();
                    continue;
                }

                try {
                    Thread.sleep(r.nextInt(50, 151));

                    allTicketsLock.writeLock().lock();
                    try {
                        sellTicket(customer);
                        handled.incrementAndGet();
                    } finally {
                        allTicketsLock.writeLock().unlock();
                    }
                } finally {
                    salesLock.unlock();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
// using the seperate Runnable approach to print
/*
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class Main {
    static class Ticket {
        final int id, category;

        Ticket(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    static class Customer {
        final int id, category;

        Customer(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    static final List<Ticket> allTickets = new ArrayList<>();
    static final ReentrantReadWriteLock allTicketsLock = new ReentrantReadWriteLock();
    static final BlockingQueue<Customer> waitingCustomers = new LinkedBlockingQueue<>();
    static final ReentrantLock salesLock = new ReentrantLock(true);
    static final Set<Integer> soldTicketIds = new HashSet<>();

    static final Random r = new Random();

    // Counters
    static final AtomicInteger customerId = new AtomicInteger(1);
    static final AtomicInteger handled = new AtomicInteger();
    static final AtomicInteger sold = new AtomicInteger();
    static final AtomicInteger rejected = new AtomicInteger();
    static final AtomicInteger timeouts = new AtomicInteger();

    // One counter per category (index 0 is not used)
    static final AtomicInteger[] soldByCategory = new AtomicInteger[4];
    static final AtomicInteger[] rejectedByCategory = new AtomicInteger[4];

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 4; i++) {
            soldByCategory[i] = new AtomicInteger();
            rejectedByCategory[i] = new AtomicInteger();
        }

        // 20 tickets per category
        int id = 1;
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 1));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 2));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 3));

        // 2 threads that create customers
        ExecutorService customers = Executors.newFixedThreadPool(2);

        for (int i = 0; i < 2; i++) {
            customers.submit(Main::addCustomers);
        }

        // 3 cashiers
        ExecutorService cashiers = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 3; i++) {
            cashiers.submit(Main::serveCustomers);
        }

        // Print the results every 3 seconds
        Runnable print = () -> {
            allTicketsLock.readLock().lock();

            try {
                int[] totalByCategory = new int[4];

                for (Ticket ticket : allTickets) {
                    totalByCategory[ticket.category]++;
                }

                for (int category = 1; category <= 3; category++) {
                    int free = totalByCategory[category] - soldByCategory[category].get();
                    System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n",
                            category, soldByCategory[category].get(), rejectedByCategory[category].get(), free);
                }

                int doubleSold = sold.get() - soldTicketIds.size();

                System.out.printf("HANDLED %d%nSOLD %d%nREJECTED %d%nTIMEOUTS %d%nDOUBLE_SOLD %d%n%n",
                        handled.get(), sold.get(), rejected.get(), timeouts.get(), doubleSold);
            } finally {
                allTicketsLock.readLock().unlock();
            }
        };

        ScheduledExecutorService printer = Executors.newScheduledThreadPool(1);
        printer.scheduleWithFixedDelay(print, 3, 3, TimeUnit.SECONDS);

        // Everything runs for 15 seconds, then stops
        customers.shutdown();
        if (!customers.awaitTermination(15, TimeUnit.SECONDS)) {
            customers.shutdownNow();
        }

        cashiers.shutdownNow();
        cashiers.awaitTermination(1, TimeUnit.SECONDS);

        printer.shutdown();
        if (!printer.awaitTermination(1, TimeUnit.SECONDS)) {
            printer.shutdownNow();
        }

        // Final result
        print.run();
    }

    static void addCustomers() {
        while (true) {
            try {
                int category = r.nextInt(1, 4);
                waitingCustomers.put(new Customer(customerId.getAndIncrement(), category));
                Thread.sleep(r.nextInt(150, 301));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    static Ticket findSmallestFreeTicket(int category) {
        allTicketsLock.readLock().lock();

        try {
            Ticket smallest = null;

            for (Ticket ticket : allTickets) {
                if (ticket.category == category && !soldTicketIds.contains(ticket.id)) {
                    if (smallest == null || ticket.id < smallest.id) {
                        smallest = ticket;
                    }
                }
            }

            return smallest;
        } finally {
            allTicketsLock.readLock().unlock();
        }
    }

    static void reject(Customer customer) {
        rejected.incrementAndGet();
        rejectedByCategory[customer.category].incrementAndGet();
    }

    static void sellTicket(Customer customer) {
        Ticket ticket = findSmallestFreeTicket(customer.category);

        if (ticket == null) {
            reject(customer);
            return;
        }

        soldTicketIds.add(ticket.id);
        sold.incrementAndGet();
        soldByCategory[customer.category].incrementAndGet();
    }

    static void serveCustomers() {
        while (true) {
            try {
                Customer customer = waitingCustomers.poll(500, TimeUnit.MILLISECONDS);

                if (customer == null) {
                    continue;
                }

                if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                    timeouts.incrementAndGet();
                    reject(customer);
                    handled.incrementAndGet();
                    continue;
                }

                try {
                    Thread.sleep(r.nextInt(50, 151));

                    allTicketsLock.writeLock().lock();
                    try {
                        sellTicket(customer);
                        handled.incrementAndGet();
                    } finally {
                        allTicketsLock.writeLock().unlock();
                    }
                } finally {
                    salesLock.unlock();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
*/