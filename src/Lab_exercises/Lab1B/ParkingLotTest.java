package Lab_exercises.Lab1B;//Задача: Систем за паркинг-гаража
//
//Во Дел A дома ги пишувате основните класи. Во Дел B (на лабораториската вежба во живо) ќе ги проширувате вашите класи од Дел A, затоа строго придржувајте се до именувањата и потписите подолу.
//        1. Класа Labs.Lab1B.Ticket
//
//        Креирајте апстрактна, immutable класа Labs.Lab1B.Ticket што претставува тикет за едно возило.
//
//Атрибути:
//
//private final String plate — регистарска ознака на возилото.
//
//private final int minutes — должина на престојот во минути.
//
//        Методи:
//
//protected Labs.Lab1B.Ticket(String plate, int minutes) — конструктор што ги иницијализира атрибутите. Регистарската ознака не смее да биде null или празен стринг, а времетраењето мора да биде поголемо од 0. За невалидни вредности фрлете IllegalArgumentException.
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
//        2. Класа Labs.Lab1B.HourlyTicket
//
//Креирајте класа Labs.Lab1B.HourlyTicket што наследува од Labs.Lab1B.Ticket и претставува тикет со часовна наплата.
//
//        Методи:
//
//public Labs.Lab1B.HourlyTicket(String plate, int minutes) — конструктор што ги иницијализира атрибутите преку конструкторот на Labs.Lab1B.Ticket.
//
//public double price() — ја враќа цената според бројот на започнати часови. Секој започнат час чини 50.
//
//Пример: 60 минути чинат 50, 61 минута чинат 100.
//        3. Класа Labs.Lab1B.DailyTicket
//
//Креирајте класа Labs.Lab1B.DailyTicket што наследува од Labs.Lab1B.Ticket и претставува тикет со дневна наплата.
//
//        Методи:
//
//public Labs.Lab1B.DailyTicket(String plate, int minutes) — конструктор што ги иницијализира атрибутите преку конструкторот на Labs.Lab1B.Ticket.
//
//public double price() — ја враќа цената според бројот на започнати денови. Секој започнат ден чини 300, при што еден ден трае 1440 минути.
//
//4. Исклучок Labs.Lab1B.LotFullException
//
//Креирајте класа за исклучок Labs.Lab1B.LotFullException што наследува од Exception со конструктор Labs.Lab1B.LotFullException(). Се фрла само кога во гаражата нема место. По неуспешен обид состојбата на гаражата не смее да се промени (бројот на тикети и приходот остануваат исти).
//        5. Класа Labs.Lab1B.ParkingLot
//
//Креирајте класа Labs.Lab1B.ParkingLot што ги чува тикетите за паркирање во низа.
//
//        Атрибути:
//
//private Labs.Lab1B.Ticket[] tickets — низа во која се чуваат тикетите.
//
//private int ticketCount — број на тикети што моментално се зачувани во гаражата.
//private int capacity — капацитет на гаражата.
//
//        Методи:
//
//public Labs.Lab1B.ParkingLot(int capacity) — конструктор што ја креира низата со зададениот капацитет. Капацитетот мора да биде поголем од 0, во спротивно фрлете IllegalArgumentException.
//
//public void addTicket(Labs.Lab1B.Ticket ticket) throws Labs.Lab1B.LotFullException — го додава тикетот во гаражата. Ако тикетот е null, фрлете IllegalArgumentException. Ако гаражата е полна, фрлете Labs.Lab1B.LotFullException.
//
//public int getTicketCount() — го враќа бројот на тикети.
//
//public double totalRevenue() — го враќа вкупниот приход, односно збирот на цените на сите додадени тикети. Ако гаражата е празна, враќа 0.0.
//
//Важно: Ако обидот за додавање тикет не успее, состојбата на гаражата не смее да се промени. Бројот на тикети и вкупниот приход мора да останат исти.
//Task: Parking Garage System
//
//In Part A, you implement the basic classes at home. In Part B (during the lab session), you will extend your own classes from Part A, so follow the names and signatures below exactly.
//        1. Class Labs.Lab1B.Ticket
//
//Create an abstract, immutable class Labs.Lab1B.Ticket representing a parking ticket for one vehicle.
//
//Attributes:
//
//private final String plate — the vehicle's license plate.
//
//private final int minutes — the length of the stay in minutes.
//
//        Methods:
//
//protected Labs.Lab1B.Ticket(String plate, int minutes) — a constructor that initializes the attributes. The license plate must not be null or an empty string, and the duration must be greater than 0. Throw IllegalArgumentException for invalid values.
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
//2. Class Labs.Lab1B.HourlyTicket
//
//Create a class Labs.Lab1B.HourlyTicket that extends Labs.Lab1B.Ticket and represents a ticket with hourly billing.
//
//Methods:
//
//public Labs.Lab1B.HourlyTicket(String plate, int minutes) — a constructor that initializes the attributes through the Labs.Lab1B.Ticket constructor.
//
//public double price() — returns the price based on the number of started hours. Each started hour costs 50.
//
//Example: 60 minutes cost 50, while 61 minutes cost 100.
//        3. Class Labs.Lab1B.DailyTicket
//
//Create a class Labs.Lab1B.DailyTicket that extends Labs.Lab1B.Ticket and represents a ticket with daily billing.
//
//Methods:
//
//public Labs.Lab1B.DailyTicket(String plate, int minutes) — a constructor that initializes the attributes through the Labs.Lab1B.Ticket constructor.
//
//public double price() — returns the price based on the number of started days. Each started day costs 300, where one day is 1440 minutes.
//
//4. Exception Labs.Lab1B.LotFullException
//
//Create an exception class Labs.Lab1B.LotFullException that extends Exception, with a constructor Labs.Lab1B.LotFullException(). It is thrown only when there is no space left in the parking garage. After a failed attempt, the state of the garage must not change (the ticket count and revenue must remain the same).
//        5. Class Labs.Lab1B.ParkingLot
//
//Create a class Labs.Lab1B.ParkingLot that stores parking tickets in an array.
//
//Attributes:
//
//private Labs.Lab1B.Ticket[] tickets — the array used to store tickets.
//
//private int ticketCount — the number of tickets currently stored in the garage.
//
//private int capacity — the capacity of the garage.
//
//        Methods:
//
//public Labs.Lab1B.ParkingLot(int capacity) — a constructor that creates the array with the specified capacity. The capacity must be greater than 0; otherwise, throw IllegalArgumentException.
//
//public void addTicket(Labs.Lab1B.Ticket ticket) throws Labs.Lab1B.LotFullException — adds a ticket to the garage. If the ticket is null, throw IllegalArgumentException. If the garage is full, throw Labs.Lab1B.LotFullException.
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
//Labs.Lab1B.HourlyTicket SK1234AB 1 50.0
//Labs.Lab1B.HourlyTicket SK1234AB 60 50.0
//Labs.Lab1B.HourlyTicket SK1234AB 61 100.0
//Labs.Lab1B.DailyTicket BT5678CD 1440 300.0
//Labs.Lab1B.DailyTicket BT5678CD 1441 600.0
//Labs.Lab1B.DailyTicket OH9012EF 3000 900.0


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Predicate;

// ===================== Part A: solution classes =====================

/*
TODO: your code here
*/

// ===================== Main: command interpreter =====================
//
// Reads commands from standard input (one per line) and calls the matching constructor / method.
//
//   LOT <capacity>                  new Labs.Lab1B.ParkingLot(capacity)
//   NEW_HOURLY <plate> <minutes>    new Labs.Lab1B.HourlyTicket(plate, minutes)   -> prints type, plate, minutes, price()
//   NEW_DAILY  <plate> <minutes>    new Labs.Lab1B.DailyTicket(plate, minutes)    -> prints type, plate, minutes, price()
//   ADD_HOURLY <plate> <minutes>    lot.addTicket(new Labs.Lab1B.HourlyTicket(plate, minutes))
//   ADD_DAILY  <plate> <minutes>    lot.addTicket(new Labs.Lab1B.DailyTicket(plate, minutes))
//   ADD_NULL                        lot.addTicket(null)
//   COUNT                           lot.getTicketCount()
//   REVENUE                         lot.totalRevenue()
//   END                             stop reading
//
// In <plate>, the word NULL means a null plate and the word EMPTY means the empty string "".


@FunctionalInterface
interface PricingRule{
    double adjust(Ticket ticket, double price);
}

class PricingRules implements PricingRule{
    public static final PricingRule GRACE_PERIOD = (t, p) -> (t.getMinutes()<=20)? 0 : p; // price is 0 at 20 minutes
    public static final PricingRule LONG_STAY_DISCOUNT = (t, p) -> ( (t.getMinutes()>600)? (3*p)/4 : p); // price is 3/4 of cost after more than 600 minutes

    private PricingRules(){
    }

    public static PricingRule flatOff(double amount){
        if(amount<0) throw new IllegalArgumentException();

        return (t, p) -> ((p-amount)<0)? 0 : (p-amount);

//        return new Labs.Lab1B.PricingRule(){
//            @Override
//            public double adjust(Labs.Lab1B.Ticket ticket, double price) {
//                double newPrice = price-amount;
//
//                if(newPrice<0) return 0; //throw new IllegalArgumentException();
//                else return newPrice;
//            }
//        };
    }

    public static PricingRule chain(PricingRule first, PricingRule second) throws IllegalArgumentException{
        if(first == null || second == null) throw new IllegalArgumentException();

        return (t,  p) -> (second.adjust(t,first.adjust(t,p)));

//        return new Labs.Lab1B.PricingRule() {
//            @Override
//            public double adjust(Labs.Lab1B.Ticket ticket, double price) {
//                double res = first.adjust(ticket,price);
//                res = second.adjust(ticket, res);
//                return res;
//            }
//        };
    }

    @Override
    public double adjust(Ticket ticket, double price) {
        if(ticket.getMinutes() <= 20 ) return 0;
        else if(ticket.getMinutes() > 600) return (price*3)/4;
        else return price;
    }
}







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
//        for(Labs.Lab1B.Ticket t : tickets){  // foreach frla error oti ide i niz praznite elementi vo array, primer tickets[10] = null...
//            sum += t.price();
//        }
//        Potential fix is to wrap it with an if(t != null) {sum += t.price();}

        for(int i=0; i<ticketCount; i++){ // so ova sopirame tocno do posledno definiraniot element i indeks vo nizata.
            sum+= tickets[i].price();
        }

        return sum;
    }


    public double revenueWithRule(PricingRule rule) throws IllegalArgumentException{
        if(rule == null) throw new IllegalArgumentException();

        double revenue = 0;
        for(int i=0; i<ticketCount; i++){
            revenue += rule.adjust(tickets[i], tickets[i].price());
        }

        return revenue;
    }

    public static Predicate<Ticket> shorterThan(int minutes){
        Predicate<Ticket> t = new Predicate<Ticket>() {
            @Override
            public boolean test(Ticket ticket) {
                return ticket.getMinutes() < minutes;
            }
        };

        return t;
    }

    public int countWhere(Predicate<Ticket> condition) throws IllegalArgumentException{
        if(condition==null) throw new IllegalArgumentException();

        int count =0;
        for(int i=0; i < ticketCount;i++){
            if(condition.test(tickets[i])){
                count++;
            }
        }
        return count;
    }

    public Ticket findLast(Predicate<Ticket> condition){
        if(condition == null) throw new IllegalArgumentException();

        Ticket last = null;
        for(int i=0; i <ticketCount; i++){
            if(condition.test(tickets[i])){
                last=tickets[i];
            }
        }
        return last;
    }

    public String[] describeWhere(Predicate<Ticket> condition, Function<Ticket, String> describer){
        if(condition == null || describer == null) throw new IllegalArgumentException();



        //you create a string array of length 0
        // starting index is 0 too
        // if a ticket passes the condition and you get the result
        // you create new string array with size +1

        // you add all the old elements (loop breaks from 0 to index)


        String [] results = new String[0];
        int index = 0;

        for(int i=0; i < ticketCount; i++){
            if(condition.test(tickets[i])){ // if condition is true
                String result = describer.apply(tickets[i]); //use describer to get result string

                String [] newResults = new String[index+1]; //increase array by size 1
                index++;

                for(int j = 0; j < index-1; j++){
                    newResults[j] = results[j];
                }

                newResults[index-1] = result; // add new result to string array

                results = newResults;

            }
        }

        return results;
    }

}


public class ParkingLotTest {
    private static ParkingLot lot = null;

    private static String plateArg(String token) {
        if (token.equals("NULL")) return null;
        if (token.equals("EMPTY")) return "";
        return token;
    }

    private static boolean noLot() {
        if (lot == null) {
            System.out.println("No lot created");
            return true;
        }
        return false;
    }

    private static PricingRule ruleByName(String name) {
        if (name.startsWith("FLAT:")) return PricingRules.flatOff(Double.parseDouble(name.substring(5)));
        switch (name) {
            case "GRACE": return PricingRules.GRACE_PERIOD;
            case "LONG": return PricingRules.LONG_STAY_DISCOUNT;
            case "PLUS10": return (t, p) -> p + 10;
            case "TIMES2": return (t, p) -> p * 2;
            case "IDENTITY": return (t, p) -> p;
            case "NULL": return null;
            default: throw new IllegalStateException("unknown rule " + name);
        }
    }

    // "A,B,C" applies A first, then B to A's result, then C (built only from the test's own lambdas).
    private static PricingRule parseRules(String expr) {
        PricingRule result = (t, p) -> p;
        for (String name : expr.split(",")) {
            PricingRule before = result;
            PricingRule next = ruleByName(name);
            result = (t, p) -> next.adjust(t, before.adjust(t, p));
        }
        return result;
    }

    private static Predicate<Ticket> atom(String s) {
        if (s.startsWith("!")) {
            return atom(s.substring(1)).negate();
        }
        if (s.equals("ALL")) return t -> true;
        if (s.equals("NONE")) return t -> false;
        if (s.startsWith("SHORTER:")) return ParkingLot.shorterThan(Integer.parseInt(s.substring(8)));
        if (s.startsWith("LONGER:")) {
            int n = Integer.parseInt(s.substring(7));
            return t -> t.getMinutes() > n;
        }
        if (s.startsWith("PLATE:")) {
            String prefix = s.substring(6);
            return t -> t.getPlate().startsWith(prefix);
        }
        throw new IllegalStateException("unknown predicate " + s);
    }

    // "|" separates alternatives, "&" joins conditions, "!" negates one condition.
    private static Predicate<Ticket> parsePredicate(String expr) {
        Predicate<Ticket> or = null;
        for (String orPart : expr.split("\\|")) {
            Predicate<Ticket> and = null;
            for (String a : orPart.split("&")) {
                Predicate<Ticket> p = atom(a);
                and = (and == null) ? p : and.and(p);
            }
            or = (or == null) ? and : or.or(and);
        }
        return or;
    }

    private static Function<Ticket, String> describerByName(String name) {
        switch (name) {
            case "PLATE": return Ticket::getPlate;
            case "PLATE_MINUTES": return t -> t.getPlate() + ":" + t.getMinutes();
            case "PRICE": return t -> "" + t.price();
            case "PLATE_PRICE": return t -> t.getPlate() + ":" + t.price();
            default: throw new IllegalStateException("unknown function " + name);
        }
    }

    private static Ticket ticketOf(String type, String minutes) {
        return type.equals("HOURLY")
                ? new HourlyTicket("X", Integer.parseInt(minutes))
                : new DailyTicket("X", Integer.parseInt(minutes));
    }

    private static void run(String cmd, String[] p) throws LotFullException {
        switch (cmd) {
            case "LOT":
                lot = new ParkingLot(Integer.parseInt(p[1]));
                System.out.println("Lot created (capacity " + p[1] + ")");
                break;

            case "NEW_HOURLY": {
                Ticket t = new HourlyTicket(plateArg(p[1]), Integer.parseInt(p[2]));
                System.out.println("Labs.Lab1B.HourlyTicket " + t.getPlate() + " " + t.getMinutes() + " " + t.price());
                break;
            }
            case "NEW_DAILY": {
                Ticket t = new DailyTicket(plateArg(p[1]), Integer.parseInt(p[2]));
                System.out.println("Labs.Lab1B.DailyTicket " + t.getPlate() + " " + t.getMinutes() + " " + t.price());
                break;
            }

            case "ADD_HOURLY":
                if (noLot()) break;
                lot.addTicket(new HourlyTicket(plateArg(p[1]), Integer.parseInt(p[2])));
                System.out.println("Added");
                break;
            case "ADD_DAILY":
                if (noLot()) break;
                lot.addTicket(new DailyTicket(plateArg(p[1]), Integer.parseInt(p[2])));
                System.out.println("Added");
                break;
            case "ADD_NULL":
                if (noLot()) break;
                lot.addTicket(null);
                System.out.println("Added");
                break;

            case "COUNT":
                if (noLot()) break;
                System.out.println("Count: " + lot.getTicketCount());
                break;
            case "REVENUE":
                if (noLot()) break;
                System.out.println("Revenue: " + lot.totalRevenue());
                break;

            // RULE_ADJUST <rules> <HOURLY|DAILY> <minutes> <price>
            case "RULE_ADJUST":
                System.out.println("Adjusted: " + parseRules(p[1]).adjust(ticketOf(p[2], p[3]), Double.parseDouble(p[4])));
                break;
            // CHAIN_ADJUST <first> <second> <HOURLY|DAILY> <minutes> <price>
            case "CHAIN_ADJUST": {
                PricingRule c = PricingRules.chain(ruleByName(p[1]), ruleByName(p[2]));
                System.out.println("Chained: " + c.adjust(ticketOf(p[3], p[4]), Double.parseDouble(p[5])));
                break;
            }
            case "RULE_REVENUE":
                if (noLot()) break;
                System.out.println("Rule revenue: " + lot.revenueWithRule(parseRules(p[1])));
                break;
            case "RULE_NULL":
                if (noLot()) break;
                lot.revenueWithRule(null);
                System.out.println("No exception");
                break;
            case "RULE_CALLS": {
                if (noLot()) break;
                int[] calls = {0};
                lot.revenueWithRule((t, price) -> {
                    calls[0]++;
                    return price;
                });
                System.out.println("Calls: " + calls[0]);
                break;
            }

            case "SHORTER_TEST":
                System.out.println("Shorter: " + ParkingLot.shorterThan(Integer.parseInt(p[1]))
                        .test(new HourlyTicket("X", Integer.parseInt(p[2]))));
                break;
            case "COUNT_WHERE":
                if (noLot()) break;
                System.out.println("CountWhere: " + lot.countWhere(parsePredicate(p[1])));
                break;
            case "COUNT_WHERE_NULL":
                if (noLot()) break;
                lot.countWhere(null);
                System.out.println("No exception");
                break;

            case "FIND_LAST": {
                if (noLot()) break;
                Ticket t = lot.findLast(parsePredicate(p[1]));
                System.out.println("Found: " + (t == null ? "none" : t.getPlate()));
                break;
            }
            case "FIND_LAST_NULL":
                if (noLot()) break;
                lot.findLast(null);
                System.out.println("No exception");
                break;

            case "DESCRIBE_WHERE": {
                if (noLot()) break;
                String[] r = lot.describeWhere(parsePredicate(p[1]), describerByName(p[2]));
                System.out.println("Describe: " + r.length + " " + Arrays.toString(r));
                break;
            }
            case "DESCRIBE_NULL_COND":
                if (noLot()) break;
                lot.describeWhere(null, describerByName("PLATE"));
                System.out.println("No exception");
                break;
            case "DESCRIBE_NULL_FN":
                if (noLot()) break;
                lot.describeWhere(parsePredicate("ALL"), null);
                System.out.println("No exception");
                break;
            case "DESCRIBE_CALLS": {
                if (noLot()) break;
                int[] calls = {0};
                lot.describeWhere(parsePredicate(p[1]), t -> {
                    calls[0]++;
                    return "x";
                });
                System.out.println("Calls: " + calls[0]);
                break;
            }

            default:
                System.out.println("Unknown command");
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            if (p[0].equals("END")) break;
            try {
                run(p[0], p);
            } catch (LotFullException e) {
                System.out.println("Labs.Lab1B.LotFullException");
            } catch (IllegalArgumentException e) {
                System.out.println("IllegalArgumentException");
            }
        }
    }
}


/*
Задача: Систем за паркинг-гаража — Дел Б

Во Дел Б ќе ги проширите класите од Дел A. Задржете ги постојните имиња на класите и потписите на методите. Не ги менувајте класите Labs.Lab1B.Ticket, Labs.Lab1B.HourlyTicket, Labs.Lab1B.DailyTicket и Labs.Lab1B.LotFullException.
1. Интерфејс Labs.Lab1B.PricingRule

Креирајте функционален интерфејс Labs.Lab1B.PricingRule со една апстрактна метода:

double adjust(Labs.Lab1B.Ticket ticket, double price);

Методата прима билет и основна цена, а враќа коригирана цена. Интерфејсот означете го со @FunctionalInterface. Не додавајте други методи.
2. Класа Labs.Lab1B.PricingRules

Креирајте класа Labs.Lab1B.PricingRules со приватен конструктор.

Во класата дефинирајте две јавни, статички и непроменливи полиња од типот Labs.Lab1B.PricingRule (public static final). Двете правила мора да бидат имплементирани со lambda-изрази.

    GRACE_PERIOD: Ако паркирањето трае најмногу 20 минути, цената е 0. Во спротивно, цената останува непроменета.

    LONG_STAY_DISCOUNT: Ако паркирањето трае повеќе од 600 минути, цената се намалува за 25%. Во спротивно, цената останува непроменета.

Дефинирајте ги и следниве две статички методи:

    public static Labs.Lab1B.PricingRule flatOff(double amount) — враќа ново правило кое од секоја цена одзема фиксен износ amount, но резултатот никогаш не смее да биде помал од 0. Ако amount е негативен, фрлете IllegalArgumentException.

    public static Labs.Lab1B.PricingRule chain(Labs.Lab1B.PricingRule first, Labs.Lab1B.PricingRule second) — враќа ново правило кое прво го применува first, а на неговиот резултат го применува second. Ако било кој од аргументите е null, фрлете IllegalArgumentException.

Правилата вратени од flatOff и chain мора да бидат lambda-изрази.
3. Проширување на класата Labs.Lab1B.ParkingLot

Во класата Labs.Lab1B.ParkingLot имплементирајте ги следниве методи.
3.1. revenueWithRule

public double revenueWithRule(Labs.Lab1B.PricingRule rule)

Методата ја пресметува вкупната заработка од сите тековно паркирани возила, применувајќи го даденото правило врз цената на секој билет (rule.adjust(ticket, ticket.price())). Не смеете да ги менувате билетите или нивните цени. Ако rule е null, фрлете IllegalArgumentException.
3.2. shorterThan

public static Predicate<Labs.Lab1B.Ticket> shorterThan(int minutes)

Методата враќа Predicate<Labs.Lab1B.Ticket> што проверува дали времетраењето на паркирањето е строго помало од зададениот број минути. Вратениот предикат треба да може да се комбинира со and(), or() и negate().
3.3. countWhere

public int countWhere(Predicate<Labs.Lab1B.Ticket> condition)

Методата го враќа бројот на тековно зачувани билети што го исполнуваат условот. Ако condition е null, фрлете IllegalArgumentException.
3.4. findLast

public Labs.Lab1B.Ticket findLast(Predicate<Labs.Lab1B.Ticket> condition)

Методата го враќа последниот додаден билет што го исполнува условот. Ако ниту еден билет не го исполнува условот, вратете null. Ако condition е null, фрлете IllegalArgumentException.
3.5. describeWhere

public String[] describeWhere(Predicate<Labs.Lab1B.Ticket> condition, Function<Labs.Lab1B.Ticket, String> describer)

Методата враќа низа од текстуални описи само за билетите што го исполнуваат условот.

    Функцијата describer се повикува само за билетите што го исполнуваат условот.

    Резултатите се чуваат по редоследот по кој билетите биле додадени.

    Ако ниту еден билет не го исполнува условот (или гаражата е празна), вратете празна низа.

    Ако condition или describer е null, фрлете IllegalArgumentException.

Користете ги соодветните Java функционални интерфејси: Predicate и Function.
Task: Parking Garage System — Part B

In Part B, you will extend the classes from Part A. Keep the existing class names and method signatures. Do not modify the Labs.Lab1B.Ticket, Labs.Lab1B.HourlyTicket, Labs.Lab1B.DailyTicket, and Labs.Lab1B.LotFullException classes.
1. Interface Labs.Lab1B.PricingRule

Create a functional interface Labs.Lab1B.PricingRule with one abstract method:

double adjust(Labs.Lab1B.Ticket ticket, double price);

The method receives a ticket and a base price and returns an adjusted price. Annotate the interface with @FunctionalInterface. Do not add any other methods.
2. Class Labs.Lab1B.PricingRules

Create a class Labs.Lab1B.PricingRules with a private constructor.

In the class, define two public, static, final fields of type Labs.Lab1B.PricingRule (public static final). Both rules must be implemented using lambda expressions.

    GRACE_PERIOD: If the parking lasts at most 20 minutes, the price is 0. Otherwise, the price remains unchanged.

    LONG_STAY_DISCOUNT: If the parking lasts more than 600 minutes, the price is reduced by 25%. Otherwise, the price remains unchanged.

Also define the following two static methods:

    public static Labs.Lab1B.PricingRule flatOff(double amount) — returns a new rule that subtracts the fixed amount from every price, but the result must never be less than 0. If amount is negative, throw IllegalArgumentException.

    public static Labs.Lab1B.PricingRule chain(Labs.Lab1B.PricingRule first, Labs.Lab1B.PricingRule second) — returns a new rule that first applies first and then applies second to its result. If either argument is null, throw IllegalArgumentException.

The rules returned by flatOff and chain must be lambda expressions.
3. Extending the Labs.Lab1B.ParkingLot class

Implement the following methods in the Labs.Lab1B.ParkingLot class.
3.1. revenueWithRule

public double revenueWithRule(Labs.Lab1B.PricingRule rule)

The method calculates the total revenue from all currently parked vehicles by applying the given rule to each ticket's price (rule.adjust(ticket, ticket.price())). You must not modify the tickets or their prices. If rule is null, throw IllegalArgumentException.
3.2. shorterThan

public static Predicate<Labs.Lab1B.Ticket> shorterThan(int minutes)

The method returns a Predicate<Labs.Lab1B.Ticket> that checks whether the ticket's parking duration is strictly less than the specified number of minutes. The returned predicate must be combinable using and(), or(), and negate().
3.3. countWhere

public int countWhere(Predicate<Labs.Lab1B.Ticket> condition)

The method returns the number of currently stored tickets that satisfy the condition. If condition is null, throw IllegalArgumentException.
3.4. findLast

public Labs.Lab1B.Ticket findLast(Predicate<Labs.Lab1B.Ticket> condition)

The method returns the last added ticket that satisfies the condition. If no ticket satisfies the condition, return null. If condition is null, throw IllegalArgumentException.
3.5. describeWhere

public String[] describeWhere(Predicate<Labs.Lab1B.Ticket> condition, Function<Labs.Lab1B.Ticket, String> describer)

The method returns an array of text descriptions only for the tickets that satisfy the condition.

    The describer function is called only for tickets that satisfy the condition.

    The results are stored in the order in which the tickets were added.

    If no ticket satisfies the condition (or the garage is empty), return an empty array.

    If condition or describer is null, throw IllegalArgumentException.

Use the appropriate Java functional interfaces: Predicate and Function.
 */