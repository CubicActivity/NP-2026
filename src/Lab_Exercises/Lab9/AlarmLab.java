//package Lab_Exercises.Lab9;
import java.util.*;


interface AlarmDevice {
    void react(boolean ringing);
}

class Siren implements AlarmDevice {
    private String id;

    public Siren(String id) {
        this.id = id;
    }

    public void react(boolean ringing) {
        System.out.println(String.format("[Siren %s] %s", id, ringing ? "ON" : "OFF"));
    }
}

class Phone implements AlarmDevice {
    private String id;

    public Phone(String id) {
        this.id = id;
    }

    public void react(boolean ringing) {
        System.out.println(String.format("[Phone %s] Alarm %s", id, ringing ? "started" : "stopped"));
    }
}

abstract class AlarmState {
    public abstract String getName();

    public void onEnter() { }
    public void onExit() { }

    public void arm() { System.out.println("Rejected"); }
    public void armNight() { System.out.println("Rejected"); }
    public void correctPin() { switchState(new DisarmedState()); }
    public void wrongPin() { ignored(); }
    public void door() { ignored(); }
    public void window() { ignored(); }
    public void motion() { ignored(); }
    public void timeout() { ignored(); }

    public void sensorTriggered(String sensor) {
        if (sensor.equals("DOOR")) door();
        else if (sensor.equals("WINDOW")) window();
        else if (sensor.equals("MOTION")) motion();
        else ignored();
    }

    protected void ignored() { System.out.println("Ignored"); }
    protected void switchState(AlarmState next) { AlarmSystem.getInstance().changeState(next); }
}

class DisarmedState extends AlarmState {
    public String getName() { return "DISARMED"; }
    public void arm() { switchState(new ArmedState()); }
    public void armNight() { switchState(new NightState()); }
    public void correctPin() { ignored(); }
}

abstract class GuardingState extends AlarmState {
    public void wrongPin() { switchState(new RingingState(this)); }
    public void window() { switchState(new RingingState(this)); }
    public void door() { switchState(new EntryDelayState(this)); }
}

class ArmedState extends GuardingState {
    public String getName() { return "ARMED"; }
    public void motion() { switchState(new RingingState(this)); }
}

class NightState extends GuardingState {
    public String getName() { return "NIGHT"; }
}

class EntryDelayState extends AlarmState {
    private AlarmState previous;

    public EntryDelayState(AlarmState previous) {
        this.previous = previous;
    }

    public String getName() { return "ENTRY_DELAY"; }
    public void wrongPin() { switchState(new RingingState(previous)); }
    public void window() { switchState(new RingingState(previous)); }
    public void timeout() { switchState(new RingingState(previous)); }
}

class RingingState extends AlarmState {
    private AlarmState previous;

    public RingingState(AlarmState previous) {
        this.previous = previous;
    }

    public String getName() { return "RINGING"; }
    public void onEnter() { AlarmSystem.getInstance().alarmStarted(); }
    public void onExit() { AlarmSystem.getInstance().alarmStopped(); }
    public void sensorTriggered(String sensor) { AlarmSystem.getInstance().addToIncident(sensor); }
    public void timeout() { switchState(previous); }
}

class AlarmSystem {
    private static AlarmSystem instance = new AlarmSystem();

    private Map<String, AlarmDevice> devices = new LinkedHashMap<>();
    private List<String> log = new ArrayList<>();
    private List<String> incident = new ArrayList<>();
    private String pin = "";
    private AlarmState state = new DisarmedState();

    private AlarmSystem() {
    }

    public static AlarmSystem getInstance() { return instance; }

    public void install(String pin) {
        this.pin = pin;
        state = new DisarmedState();
        devices.clear();
        log.clear();
        incident.clear();
    }

    public void arm() { state.arm(); }
    public void armNight() { state.armNight(); }
    public void sensorTriggered(String sensor) { state.sensorTriggered(sensor); }
    public void timeout() { state.timeout(); }

    public void enterPin(String code) {
        if (pin.equals(code)) state.correctPin();
        else state.wrongPin();
    }

    public boolean addDevice(String type, String id) {
        if (devices.containsKey(id)) return false;

        if (type.equals("SIREN")) devices.put(id, new Siren(id));
        else if (type.equals("PHONE")) devices.put(id, new Phone(id));
        else return false;

        return true;
    }

    public boolean removeDevice(String id) { return devices.remove(id) != null; }

    public String getMode() { return state.getName(); }
    public List<String> getIncident() { return new ArrayList<>(incident); }
    public List<String> getLog() { return new ArrayList<>(log); }

    void changeState(AlarmState next) {
        String change = String.format("%s -> %s", state.getName(), next.getName());
        System.out.println(change);
        log.add(change);
        state.onExit();
        state = next;
        state.onEnter();
    }

    void alarmStarted() {
        incident.clear();
        devices.values().forEach(d -> d.react(true));
    }

    void alarmStopped() { devices.values().forEach(d -> d.react(false)); }

    void addToIncident(String sensor) {
        incident.add(sensor);
        System.out.println(String.format("Added to incident: %s", sensor));
    }
}

/** Ги чита командите од стандарден влез. Оваа класа е готова, не ја менувајте. / Do not change this class. */
public class AlarmLab {
    public static void main(String[] args) {
        AlarmSystem.getInstance().install("1234");
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (!line.isEmpty()) {
                System.out.println("> " + line);
                execute(line.split("\\s+"));
            }
        }
    }

    private static void execute(String[] p) {
        AlarmSystem alarm = AlarmSystem.getInstance();
        switch (p[0]) {
            case "ARM":       alarm.arm(); break;
            case "ARM_NIGHT": alarm.armNight(); break;
            case "PIN":       alarm.enterPin(p[1]); break;
            case "SENSOR":    alarm.sensorTriggered(p[1]); break;
            case "TIMEOUT":   alarm.timeout(); break;
            case "ADD":       System.out.println(alarm.addDevice(p[1], p[2]) ? "OK" : "Failed"); break;
            case "REMOVE":    System.out.println(alarm.removeDevice(p[1]) ? "OK" : "Failed"); break;
            case "MODE":      System.out.println(alarm.getMode()); break;
            case "INCIDENT":  System.out.println(alarm.getIncident()); break;
            case "LOG":       alarm.getLog().forEach(System.out::println); break;
            default:          System.out.println("Unknown command");
        }
    }
}