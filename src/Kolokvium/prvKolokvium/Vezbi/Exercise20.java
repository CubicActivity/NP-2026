////package Kolokvium.prvKolokvium;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.time.LocalTime;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Scanner;
//
//
//class SubtitleLine{
//    private int orderNumber;
//    private LocalTime start, end;
//    private String description;
//
//    public SubtitleLine(int orderNumber, LocalTime start, LocalTime end, String description) {
//        this.orderNumber = orderNumber;
//        this.start = start;
//        this.end = end;
//        this.description = description;
//    }
//
//    public int getOrderNumber() {
//        return orderNumber;
//    }
//
//    public void setOrderNumber(int orderNumber) {
//        this.orderNumber = orderNumber;
//    }
//
//    public LocalTime getStart() {
//        return start;
//    }
//
//    public void setStart(LocalTime start) {
//        this.start = start;
//    }
//
//    public LocalTime getEnd() {
//        return end;
//    }
//
//    public void setEnd(LocalTime end) {
//        this.end = end;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    @Override
//    public String toString() {
//
//        return orderNumber + "\n" + start.format(DateTimeFormatter.ofPattern("HH:mm:ss,SSS")) + " --> " +         end.format(DateTimeFormatter.ofPattern("HH:mm:ss,SSS"))+ "\n" + description + "\n";
//    }
//}
//
//class Subtitles{
//
//    List<SubtitleLine> subtitleLines;
//
//    public Subtitles() {
//        subtitleLines=new ArrayList<>();
//    }
//
//    public int loadSubtitles(InputStream inputStream){
//        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
//        int counter = 0;
//        try {
//            String orderNum;
//            while( (orderNum = br.readLine()) != null){
//                if(orderNum.isBlank()){
////                    System.out.println("continue for line: " +counter + " ?" + orderNum);;
//                    continue;
//                } int orderNum1 = Integer.parseInt(orderNum);
//                String [] timeParts = br.readLine().split(" ");
//
//                LocalTime start = LocalTime.parse(timeParts[0], DateTimeFormatter.ofPattern("HH:mm:ss,SSS"));
//                LocalTime end = LocalTime.parse(timeParts[2], DateTimeFormatter.ofPattern("HH:mm:ss,SSS"));
//
//
//                String desc = "";
//                String res;
//                while( ( res = br.readLine()) != null){
//                    if(res.isBlank()) break;
//                    desc = desc.concat(res+'\n');
//                }
//
//                desc=desc.substring(0, desc.length()-1);
//
////                br.readLine(); // skips the blank lines
//
//                SubtitleLine line = new SubtitleLine(orderNum1, start, end, desc);
//                subtitleLines.add(line);
//                counter++;
//            }
//        }
//        catch (IOException e){}
//        return counter;
//    }
//
//    public void print(){
//        subtitleLines.forEach(System.out::println);
//    }
//
//    public void shift(int ms){
//            subtitleLines.forEach(l -> {
//                l.setStart(l.getStart().plusNanos(ms* 1000000L));
//                l.setEnd(l.getEnd().plusNanos(ms*1000000L));
//            });
//    }
//
//}
//
//public class SubtitlesTest {
//    public static void main(String[] args) {
//        Subtitles subtitles = new Subtitles();
//        int n = subtitles.loadSubtitles(System.in);
//        System.out.println("+++++ ORIGINIAL SUBTITLES +++++");
//        subtitles.print();
//        int shift = n * 37;
//        shift = (shift % 2 == 1) ? -shift : shift;
//        System.out.println(String.format("SHIFT FOR %d ms", shift));
//        subtitles.shift(shift);
//        System.out.println("+++++ SHIFTED SUBTITLES +++++");
//        subtitles.print();
//    }
//}
//
//// Вашиот код овде
