/*
Продажба на билети за концерт

Билетите за еден концерт се поделени во категории 1, 2, …, K. Секој билет има единствен id и категорија. Секој купувач има единствен id и бара еден билет од одредена категорија. Еден билет може да се продаде само еднаш.

Прочитајте го влезот и симулирајте ја продажбата со нишки на следниов начин.

    Стартувајте 4 нишки: 2 за билетите и 2 за купувачите. Нишката со број k (k = 0 или 1) ги обработува елементите од својата листа на позиции k, k+2, k+4, … Билетите се додаваат во заедничка листа allTickets додека се држи write lock од ReentrantReadWriteLock, а купувачите се ставаат во BlockingQueue. Почекајте ги сите 4 нишки со join().
    Направете ExecutorService со 3 нишки и пратете 3 каси. Секоја каса зема купувач со poll() и работи додека редицата не се испразни.
    За секој купувач, касата повикува tryLock(2, TimeUnit.SECONDS) на една заедничка ReentrantLock (salesLock). Ако не успее, купувачот се одбива и се брои како timeout. Ако успее, касата го бара слободниот билет со најмал id од бараната категорија, при што го држи read lock од ReentrantReadWriteLock. Ако таков билет постои, се означува како продаден, а во спротивно купувачот се одбива. salesLock секогаш се отклучува во finally.
    Обработените и одбиените купувачи и timeout-ите се бројат со AtomicInteger.
    Кога сите каси ќе завршат, главната нишка го печати резултатот.

Влез

K T C
T линии:  ticketId category
C линии:  customerId category

Излез

CATEGORY c SOLD s REJECTED r FREE f     (по една линија за секоја категорија 1..K)
HANDLED h
SOLD s
REJECTED r
TIMEOUTS t
DOUBLE_SOLD d

FREE е бројот на непродадени билети во категоријата. REJECTED во вкупниот дел ги вклучува и timeout-ите. DOUBLE_SOLD е бројот на продажби минус бројот на различни продадени билети, и при правилно клучање е 0.

Пример

Влез:
2 3 4
1 1
2 1
3 2
10 1
11 1
12 1
13 2

Излез:
CATEGORY 1 SOLD 2 REJECTED 1 FREE 0
CATEGORY 2 SOLD 1 REJECTED 0 FREE 0
HANDLED 4
SOLD 3
REJECTED 1
TIMEOUTS 0
DOUBLE_SOLD 0

Кој купувач ќе биде одбиен зависи од нишките, па тестовите проверуваат само овие броеви.
Concert ticket sale

The tickets for a concert are divided into categories 1, 2, …, K. Each ticket has a unique id and a category. Each customer has a unique id and wants one ticket of a given category. A ticket can be sold only once.

Read the input and simulate the sale with threads as follows.

    Start 4 threads: 2 for the tickets and 2 for the customers. Thread number k (k = 0 or 1) handles the elements of its list at positions k, k+2, k+4, … Tickets are added to a shared list allTickets while holding the write lock of a ReentrantReadWriteLock, and customers are put into a BlockingQueue. Wait for all 4 threads with join().
    Create an ExecutorService with 3 threads and submit 3 cashiers. Each cashier takes a customer with poll() and works until the queue is empty.
    For each customer, the cashier calls tryLock(2, TimeUnit.SECONDS) on one shared ReentrantLock (salesLock). If it fails, the customer is rejected and counted as a timeout. If it succeeds, the cashier looks for the free ticket with the smallest id in the requested category, holding the read lock of the ReentrantReadWriteLock during the search. If such a ticket exists, it is marked as sold. Otherwise the customer is rejected. salesLock is always unlocked in a finally block.
    Handled customers, rejected customers and timeouts are counted with AtomicInteger.
    When all cashiers have finished, the main thread prints the result.

Input

K T C
T lines:  ticketId category
C lines:  customerId category

Output

CATEGORY c SOLD s REJECTED r FREE f     (one line for each category 1..K)
HANDLED h
SOLD s
REJECTED r
TIMEOUTS t
DOUBLE_SOLD d

FREE is the number of unsold tickets in the category. REJECTED in the totals includes the timeouts. DOUBLE_SOLD is the number of sales minus the number of different tickets sold, and with correct locking it is 0.

Example

Input:
2 3 4
1 1
2 1
3 2
10 1
11 1
12 1
13 2

Output:
CATEGORY 1 SOLD 2 REJECTED 1 FREE 0
CATEGORY 2 SOLD 1 REJECTED 0 FREE 0
HANDLED 4
SOLD 3
REJECTED 1
TIMEOUTS 0
DOUBLE_SOLD 0

Which customer is rejected depends on the threads, so the tests check only these numbers.

For example:
Input   Result

2 3 4
1 1
2 1
3 2
10 1
11 1
12 1
13 2



CATEGORY 1 SOLD 2 REJECTED 1 FREE 0
CATEGORY 2 SOLD 1 REJECTED 0 FREE 0
HANDLED 4
SOLD 3
REJECTED 1
TIMEOUTS 0
DOUBLE_SOLD 0
*/
package Lab_Exercises.Lab8A;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class Main {
    static class Ticket {
        final int id, category;
        Ticket(int id, int category) { this.id = id; this.category = category; }
    }
    static class Customer {
        final int id, category;
        Customer(int id, int category) { this.id = id; this.category = category; }
    }

    // TODO: shared state (allTickets + ReentrantReadWriteLock, BlockingQueue, salesLock, sold tickets, counters)
    static final List<Ticket> allTickets = new ArrayList<>();
    static final BlockingQueue<Customer> waitingCustomers = new LinkedBlockingQueue<>();
    static final Set<Integer> soldTicketIds = ConcurrentHashMap.newKeySet();

    static final ReentrantReadWriteLock allTicketsLock = new ReentrantReadWriteLock();
    static final ReentrantLock salesLock = new ReentrantLock();

    static final AtomicInteger handledCount = new AtomicInteger();
    static final AtomicInteger soldCount = new AtomicInteger();
    static final AtomicInteger rejectedCount = new AtomicInteger();
    static final AtomicInteger timeoutCount = new AtomicInteger();

    static AtomicIntegerArray soldByCategory;
    static AtomicIntegerArray rejectedByCategory;

    static void addTickets(List<Ticket> inputTickets, int startIndex) {
        for(int i=startIndex; i<inputTickets.size(); i+=2){
            allTicketsLock.writeLock().lock();
            try{
                allTickets.add(inputTickets.get(i));
            }
            finally{
                allTicketsLock.writeLock().unlock();
            }
        }
    }

    static void addCustomers(List<Customer> inputCustomers, int startIndex) {
        for(int i=startIndex; i<inputCustomers.size(); i+=2){
            waitingCustomers.add(inputCustomers.get(i));
        }
    }

    static Ticket findSmallestFreeTicket(int category) {
        allTicketsLock.readLock().lock();
        try{
            Ticket smallestTicket = null;
            for(Ticket ticket : allTickets){
                if(ticket.category != category){
                    continue;
                }
                if(soldTicketIds.contains(ticket.id)){
                    continue;
                }
                if(smallestTicket == null || ticket.id < smallestTicket.id){
                    smallestTicket = ticket;
                }
            }
            return smallestTicket;
        }
        finally{
            allTicketsLock.readLock().unlock();
        }
    }

    static void serveCustomers() {
        try{
            while(true){
                Customer customer = waitingCustomers.poll();
                if(customer == null){
                    break;
                }
                handledCount.incrementAndGet();

                boolean gotLock = salesLock.tryLock(2, TimeUnit.SECONDS);
                if(!gotLock){
                    timeoutCount.incrementAndGet();
                    rejectedCount.incrementAndGet();
                    rejectedByCategory.incrementAndGet(customer.category);
                    continue;
                }

                try{
                    Ticket ticket = findSmallestFreeTicket(customer.category);
                    if(ticket != null){
                        soldTicketIds.add(ticket.id);
                        soldCount.incrementAndGet();
                        soldByCategory.incrementAndGet(customer.category);
                    }
                    else{
                        rejectedCount.incrementAndGet();
                        rejectedByCategory.incrementAndGet(customer.category);
                    }
                }
                finally{
                    salesLock.unlock();
                }
            }
        }
        catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        int K = sc.nextInt(), T = sc.nextInt(), C = sc.nextInt();

        soldByCategory = new AtomicIntegerArray(K + 1);
        rejectedByCategory = new AtomicIntegerArray(K + 1);

        // TODO: read tickets and customers
        List<Ticket> inputTickets = new ArrayList<>();
        for(int i=0; i<T; i++){
            int ticketId = sc.nextInt();
            int category = sc.nextInt();
            inputTickets.add(new Ticket(ticketId, category));
        }

        List<Customer> inputCustomers = new ArrayList<>();
        for(int i=0; i<C; i++){
            int customerId = sc.nextInt();
            int category = sc.nextInt();
            inputCustomers.add(new Customer(customerId, category));
        }

        // TODO: 4 generator threads, join()
        Thread evenTicketsThread = new Thread(() -> addTickets(inputTickets, 0));
        Thread oddTicketsThread = new Thread(() -> addTickets(inputTickets, 1));
        Thread evenCustomersThread = new Thread(() -> addCustomers(inputCustomers, 0));
        Thread oddCustomersThread = new Thread(() -> addCustomers(inputCustomers, 1));

        evenTicketsThread.start();
        oddTicketsThread.start();
        evenCustomersThread.start();
        oddCustomersThread.start();

        evenTicketsThread.join();
        oddTicketsThread.join();
        evenCustomersThread.join();
        oddCustomersThread.join();

        // TODO: ExecutorService with 3 cashiers
        ExecutorService cashiers = Executors.newFixedThreadPool(3);
        for(int i=0; i<3; i++){
            cashiers.submit(() -> serveCustomers());
        }
        cashiers.shutdown();
        cashiers.awaitTermination(1, TimeUnit.HOURS);

        // TODO: print the result
        for(int category=1; category<=K; category++){
            int freeCount = 0;
            for(Ticket ticket : allTickets){
                if(ticket.category == category && !soldTicketIds.contains(ticket.id)){
                    freeCount++;
                }
            }

            System.out.println("CATEGORY " + category
                    + " SOLD " + soldByCategory.get(category)
                    + " REJECTED " + rejectedByCategory.get(category)
                    + " FREE " + freeCount);
        }

        int doubleSoldCount = soldCount.get() - soldTicketIds.size();

        System.out.println("HANDLED " + handledCount.get());
        System.out.println("SOLD " + soldCount.get());
        System.out.println("REJECTED " + rejectedCount.get());
        System.out.println("TIMEOUTS " + timeoutCount.get());
        System.out.println("DOUBLE_SOLD " + doubleSoldCount);
    }
}