package Lab_exercises.Lab1A;//Задача: Систем за паркинг-гаража
//
//Во Дел A дома ги пишувате основните класи. Во Дел B (на лабораториската вежба во живо) ќе ги проширувате вашите класи од Дел A, затоа строго придржувајте се до именувањата и потписите подолу.
//        1. Класа Labs.Lab1A.Ticket
//
//        Креирајте апстрактна, immutable класа Labs.Lab1A.Ticket што претставува тикет за едно возило.
//
//Атрибути:
//
//private final String plate — регистарска ознака на возилото.
//
//private final int minutes — должина на престојот во минути.
//
//        Методи:
//
//protected Labs.Lab1A.Ticket(String plate, int minutes) — конструктор што ги иницијализира атрибутите. Регистарската ознака не смее да биде null или празен стринг, а времетраењето мора да биде поголемо од 0. За невалидни вредности фрлете IllegalArgumentException.
//
//public String getPlate() — ја враќа регистарската ознака.
//
//public int getMinutes() — го враќа времетраењето во минути.
//
//public abstract double price() — ја враќа цената на тикетот.
//
//public String toString() — враќа текстуална репрезентација што ја содржи регистарската ознака.
//
//Забелешка: Сите атрибути мора да бидат private final. Не смеете да додавате set методи.
//        2. Класа Labs.Lab1A.HourlyTicket
//
//Креирајте класа Labs.Lab1A.HourlyTicket што наследува од Labs.Lab1A.Ticket и претставува тикет со часовна наплата.
//
//        Методи:
//
//public Labs.Lab1A.HourlyTicket(String plate, int minutes) — конструктор што ги иницијализира атрибутите преку конструкторот на Labs.Lab1A.Ticket.
//
//public double price() — ја враќа цената според бројот на започнати часови. Секој започнат час чини 50.
//
//Пример: 60 минути чинат 50, 61 минута чинат 100.
//        3. Класа Labs.Lab1A.DailyTicket
//
//Креирајте класа Labs.Lab1A.DailyTicket што наследува од Labs.Lab1A.Ticket и претставува тикет со дневна наплата.
//
//        Методи:
//
//public Labs.Lab1A.DailyTicket(String plate, int minutes) — конструктор што ги иницијализира атрибутите преку конструкторот на Labs.Lab1A.Ticket.
//
//public double price() — ја враќа цената според бројот на започнати денови. Секој започнат ден чини 300, при што еден ден трае 1440 минути.
//
//4. Исклучок Labs.Lab1A.LotFullException
//
//Креирајте класа за исклучок Labs.Lab1A.LotFullException што наследува од Exception со конструктор Labs.Lab1A.LotFullException(). Се фрла само кога во гаражата нема место. По неуспешен обид состојбата на гаражата не смее да се промени (бројот на тикети и приходот остануваат исти).
//        5. Класа Labs.Lab1A.ParkingLot
//
//Креирајте класа Labs.Lab1A.ParkingLot што ги чува тикетите за паркирање во низа.
//
//        Атрибути:
//
//private Labs.Lab1A.Ticket[] tickets — низа во која се чуваат тикетите.
//
//private int ticketCount — број на тикети што моментално се зачувани во гаражата.
//private int capacity — капацитет на гаражата.
//
//        Методи:
//
//public Labs.Lab1A.ParkingLot(int capacity) — конструктор што ја креира низата со зададениот капацитет. Капацитетот мора да биде поголем од 0, во спротивно фрлете IllegalArgumentException.
//
//public void addTicket(Labs.Lab1A.Ticket ticket) throws Labs.Lab1A.LotFullException — го додава тикетот во гаражата. Ако тикетот е null, фрлете IllegalArgumentException. Ако гаражата е полна, фрлете Labs.Lab1A.LotFullException.
//
//public int getTicketCount() — го враќа бројот на тикети.
//
//public double totalRevenue() — го враќа вкупниот приход, односно збирот на цените на сите додадени тикети. Ако гаражата е празна, враќа 0.0.
//
//Важно: Ако обидот за додавање тикет не успее, состојбата на гаражата не смее да се промени. Бројот на тикети и вкупниот приход мора да останат исти.
//Task: Parking Garage System
//
//In Part A, you implement the basic classes at home. In Part B (during the lab session), you will extend your own classes from Part A, so follow the names and signatures below exactly.
//        1. Class Labs.Lab1A.Ticket
//
//Create an abstract, immutable class Labs.Lab1A.Ticket representing a parking ticket for one vehicle.
//
//Attributes:
//
//private final String plate — the vehicle's license plate.
//
//private final int minutes — the length of the stay in minutes.
//
//        Methods:
//
//protected Labs.Lab1A.Ticket(String plate, int minutes) — a constructor that initializes the attributes. The license plate must not be null or an empty string, and the duration must be greater than 0. Throw IllegalArgumentException for invalid values.
//
//public String getPlate() — returns the license plate.
//
//public int getMinutes() — returns the duration in minutes.
//
//public abstract double price() — returns the ticket price.
//
//public String toString() — returns a string representation containing the license plate.
//
//Note: All attributes must be private final. You must not add any set methods.
//2. Class Labs.Lab1A.HourlyTicket
//
//Create a class Labs.Lab1A.HourlyTicket that extends Labs.Lab1A.Ticket and represents a ticket with hourly billing.
//
//Methods:
//
//public Labs.Lab1A.HourlyTicket(String plate, int minutes) — a constructor that initializes the attributes through the Labs.Lab1A.Ticket constructor.
//
//public double price() — returns the price based on the number of started hours. Each started hour costs 50.
//
//Example: 60 minutes cost 50, while 61 minutes cost 100.
//        3. Class Labs.Lab1A.DailyTicket
//
//Create a class Labs.Lab1A.DailyTicket that extends Labs.Lab1A.Ticket and represents a ticket with daily billing.
//
//Methods:
//
//public Labs.Lab1A.DailyTicket(String plate, int minutes) — a constructor that initializes the attributes through the Labs.Lab1A.Ticket constructor.
//
//public double price() — returns the price based on the number of started days. Each started day costs 300, where one day is 1440 minutes.
//
//4. Exception Labs.Lab1A.LotFullException
//
//Create an exception class Labs.Lab1A.LotFullException that extends Exception, with a constructor Labs.Lab1A.LotFullException(). It is thrown only when there is no space left in the parking garage. After a failed attempt, the state of the garage must not change (the ticket count and revenue must remain the same).
//        5. Class Labs.Lab1A.ParkingLot
//
//Create a class Labs.Lab1A.ParkingLot that stores parking tickets in an array.
//
//Attributes:
//
//private Labs.Lab1A.Ticket[] tickets — the array used to store tickets.
//
//private int ticketCount — the number of tickets currently stored in the garage.
//
//private int capacity — the capacity of the garage.
//
//        Methods:
//
//public Labs.Lab1A.ParkingLot(int capacity) — a constructor that creates the array with the specified capacity. The capacity must be greater than 0; otherwise, throw IllegalArgumentException.
//
//public void addTicket(Labs.Lab1A.Ticket ticket) throws Labs.Lab1A.LotFullException — adds a ticket to the garage. If the ticket is null, throw IllegalArgumentException. If the garage is full, throw Labs.Lab1A.LotFullException.
//
//public int getTicketCount() — returns the number of tickets.
//
//public double totalRevenue() — returns the total revenue, calculated as the sum of the prices of all added tickets. If the garage is empty, return 0.0.
//
//Important: If an attempt to add a ticket fails, the state of the garage must not change. The ticket count and total revenue must remain the same.
//
//For example:
//Input 	Result
//
//NEW_HOURLY SK1234AB 1
//NEW_HOURLY SK1234AB 60
//NEW_HOURLY SK1234AB 61
//NEW_DAILY BT5678CD 1440
//NEW_DAILY BT5678CD 1441
//NEW_DAILY OH9012EF 3000
//END
//
//
//
//Labs.Lab1A.HourlyTicket SK1234AB 1 50.0
//Labs.Lab1A.HourlyTicket SK1234AB 60 50.0
//Labs.Lab1A.HourlyTicket SK1234AB 61 100.0
//Labs.Lab1A.DailyTicket BT5678CD 1440 300.0
//Labs.Lab1A.DailyTicket BT5678CD 1441 600.0
//Labs.Lab1A.DailyTicket OH9012EF 3000 900.0


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

// ===================== Part A: solution classes =====================

/*
TODO: your code here
*/

// ===================== Main: command interpreter =====================
//
// Reads commands from standard input (one per line) and calls the matching constructor / method.
//
//   LOT <capacity>                  new Labs.Lab1A.ParkingLot(capacity)
//   NEW_HOURLY <plate> <minutes>    new Labs.Lab1A.HourlyTicket(plate, minutes)   -> prints type, plate, minutes, price()
//   NEW_DAILY  <plate> <minutes>    new Labs.Lab1A.DailyTicket(plate, minutes)    -> prints type, plate, minutes, price()
//   ADD_HOURLY <plate> <minutes>    lot.addTicket(new Labs.Lab1A.HourlyTicket(plate, minutes))
//   ADD_DAILY  <plate> <minutes>    lot.addTicket(new Labs.Lab1A.DailyTicket(plate, minutes))
//   ADD_NULL                        lot.addTicket(null)
//   COUNT                           lot.getTicketCount()
//   REVENUE                         lot.totalRevenue()
//   END                             stop reading
//
// In <plate>, the word NULL means a null plate and the word EMPTY means the empty string "".


abstract class Ticket{
    private final String plate;
    private final int minutes;  // final nepromenlivi variables oti e immutable class

    Ticket(String plate, int minutes) throws IllegalArgumentException{
            if(plate == null || plate.isEmpty() || minutes <= 0) throw new IllegalArgumentException();

            this.plate = plate;
            this.minutes = minutes;
    }

    // Getters deka imame private immutable class variables
    public String getPlate() {
        return plate;
    }

    public int getMinutes() {
        return minutes;
    }

    // obviously nema Setter methods oti se final variables.

    public abstract double price();

    public String toString(){
        return "Plate number for the ticket is " + plate;
    }
}


class HourlyTicket extends Ticket{

    HourlyTicket(String plate, int minutes) throws IllegalArgumentException {
        super(plate, minutes);
    }

    @Override
    public double price() {
        return Math.ceil(getMinutes()/60.0)*50;
    }
}


class DailyTicket extends Ticket{

    DailyTicket(String plate, int minutes) throws IllegalArgumentException {
        super(plate, minutes);
    }

    @Override
    public double price() {
        return Math.ceil(getMinutes()/1440.0) * 300 ;
    }
}


class LotFullException extends Exception {
    public LotFullException() {
        super("The garage is full"); // can't park if full, tickets and income stay same
    }
}


class ParkingLot{
    private Ticket [] tickets;
    private int ticketCount;
    private int capacity;

    public ParkingLot(int capacity) throws IllegalArgumentException{
        if(capacity <= 0) throw new IllegalArgumentException();
        this.capacity = capacity;
        tickets = new Ticket[capacity];
        ticketCount = 0;
    }

    public void addTicket(Ticket ticket) throws LotFullException, IllegalArgumentException{
        if(ticket == null) throw new IllegalArgumentException();

        if(ticketCount == capacity) throw new LotFullException();
        else {
            tickets[ticketCount] = ticket;
            ticketCount++;
        }
    }

    public int getTicketCount(){
        return ticketCount;
    }
    public double totalRevenue(){
        if(ticketCount == 0) return 0.0;

        double sum = 0;
//        for(Labs.Lab1A.Ticket t : tickets){  // foreach frla error oti ide i niz praznite elementi vo array, primer tickets[10] = null...
//            sum += t.price();
//        }
//        Potential fix is to wrap it with an if(t != null) {sum += t.price();}

        for(int i=0; i<ticketCount; i++){ // so ova sopirame tocno do posledno definiraniot element i indeks vo nizata.
            sum+= tickets[i].price();
        }

        return sum;
    }

}



public class Lab1 {
    private static ParkingLot lot = null;

    private static String plateArg(String token) {
        if (token.equals("NULL")) return null;
        if (token.equals("EMPTY")) return "";
        return token;
    }

    private static void addToLot(Ticket ticket) {
        // 'ticket' may be null (ADD_NULL) or the constructor may already have failed (handled by the caller)
        try {
            lot.addTicket(ticket);
            System.out.println("Added");
        } catch (LotFullException e) {
            System.out.println("Labs.Lab1A.LotFullException");
        } catch (IllegalArgumentException e) {
            System.out.println("IllegalArgumentException");
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            String cmd = p[0];
            if (cmd.equals("END")) break;

            switch (cmd) {
                case "LOT":
                    try {
                        lot = new ParkingLot(Integer.parseInt(p[1]));
                        System.out.println("Lot created (capacity " + p[1] + ")");
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;

                case "NEW_HOURLY":
                case "NEW_DAILY":
                    try {
                        Ticket t = cmd.equals("NEW_HOURLY")
                                ? new HourlyTicket(plateArg(p[1]), Integer.parseInt(p[2]))
                                : new DailyTicket(plateArg(p[1]), Integer.parseInt(p[2]));
                        System.out.println((cmd.equals("NEW_HOURLY") ? "Labs.Lab1A.HourlyTicket " : "Labs.Lab1A.DailyTicket ")
                                + t.getPlate() + " " + t.getMinutes() + " " + t.price());
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;

                case "ADD_HOURLY":
                case "ADD_DAILY":
                    if (lot == null) {
                        System.out.println("No lot created");
                        break;
                    }
                    Ticket ticket;
                    try {
                        ticket = cmd.equals("ADD_HOURLY")
                                ? new HourlyTicket(plateArg(p[1]), Integer.parseInt(p[2]))
                                : new DailyTicket(plateArg(p[1]), Integer.parseInt(p[2]));
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                        break;
                    }
                    addToLot(ticket);
                    break;

                case "ADD_NULL":
                    if (lot == null) {
                        System.out.println("No lot created");
                    } else {
                        addToLot(null);
                    }
                    break;

                case "COUNT":
                    System.out.println(lot == null ? "No lot created" : "Count: " + lot.getTicketCount());
                    break;

                case "REVENUE":
                    System.out.println(lot == null ? "No lot created" : "Revenue: " + lot.totalRevenue());
                    break;

                default:
                    System.out.println("Unknown command");
            }
        }
    }
}