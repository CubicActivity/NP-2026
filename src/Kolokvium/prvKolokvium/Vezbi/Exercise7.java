////package Kolokvium.prvKolokvium;
//
//import java.io.*;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.time.format.DateTimeFormatter;
//import java.time.temporal.TemporalAmount;
//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Locale;
//
//class TimeTable{
//    List<LocalTime> timeList;
//
//    public TimeTable(){
//        timeList = new ArrayList<>();
//    }
//
//    public void readTimes(InputStream in) throws UnsupportedFormatException, InvalidTimeException {
//        BufferedReader br = new BufferedReader(new InputStreamReader(in));
//        String line;
//
//        try {
//            while ( (line = br.readLine()) != null) {
////                System.out.println("inside");
//                String[] parts = line.split(" ");
//
//                for(int i=0; i< parts.length;i++){
//                    // now each item in parts holds hh:mm or hh.mm (24 casoven format)
//                    String currentTime = parts[i];
//
//                    if (currentTime.contains(".")) {
//                        String [] parts2 = currentTime.split("\\.");
//
//                        int hours = Integer.parseInt(parts2[0]);
//                        int minutes = Integer.parseInt(parts2[1]);
//                        if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) throw new InvalidTimeException(line);
//
//                        LocalTime t = LocalTime.of(hours, minutes);
//                        timeList.add(t);
//                    }
//                    else if (currentTime.contains(":")) {
//                        String [] parts2 = currentTime.split(":");
//
//                        int hours = Integer.parseInt(parts2[0]);
//                        int minutes = Integer.parseInt(parts2[1]);
//                        if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) throw new InvalidTimeException(line);
//
//
//                        LocalTime t = LocalTime.of(hours, minutes);
//                        timeList.add(t);
//
//                    } else throw new UnsupportedFormatException(currentTime);
//
//                }
//
//            }
//        }
//        catch(IOException e){}
//    }
//
//    public void writeTimes(PrintStream out, TimeFormat timeFormat) {
//        PrintWriter pw = new PrintWriter(out);
//        timeList.sort(Comparator.comparing(LocalTime::getHour).thenComparing(LocalTime::getMinute));
//
//        for (LocalTime cur : timeList) {
//            int h = cur.getHour();
//            int m = cur.getMinute();
//
//            if (timeFormat == TimeFormat.FORMAT_AMPM) {
//                int h12 = h % 12 == 0 ? 12 : h % 12; // its 12 am or 12PM not 00:00
//                String ampm = h < 12 ? "AM" : "PM";
//
//                // AM/PM format: %2d pads single-digit 12-hour values with a space
//                pw.println(String.format(Locale.ROOT, "%2d:%02d %s", h12, m, ampm));
//            } else {
//                // 24-hour format: %2d pads single-digit 24-hour values (0-9) with a space
//                pw.println(String.format(Locale.ROOT, "%2d:%02d", h, m));
//            }
//        }
//        pw.flush();
//    }
//}
//
//
//class UnsupportedFormatException extends Exception{
//    public UnsupportedFormatException(String line){
//        super(line);
//    }
//}
//
//class InvalidTimeException extends Exception{
//    public InvalidTimeException(String line){
//        super(line);
//    }
//}
//
//public class TimesTest {
//
//    public static void main(String[] args) {
//        TimeTable timeTable = new TimeTable();
//        try {
//            timeTable.readTimes(System.in);
//        } catch (UnsupportedFormatException e) {
//            System.out.println("UnsupportedFormatException: " + e.getMessage());
//        } catch (InvalidTimeException e) {
//            System.out.println("InvalidTimeException: " + e.getMessage());
//        }
//        System.out.println("24 HOUR FORMAT");
//        timeTable.writeTimes(System.out, TimeFormat.FORMAT_24);
//        System.out.println("AM/PM FORMAT");
//        timeTable.writeTimes(System.out, TimeFormat.FORMAT_AMPM);
//    }
//
//}
//
//enum TimeFormat {
//    FORMAT_24, FORMAT_AMPM
//}