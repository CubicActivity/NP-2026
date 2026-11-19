//package Kolokvium.prvKolokvium;
//
//import java.io.*;
//import java.util.ArrayList;
//import java.util.Comparator;
//
//class window{
//    private int width;
//
//    public window(int width){
//        this.width = width;
//    }
//
//    public int getArea() {
//        return width*width;
//    }
//
//    public int getPerimeter(){
//        return 4*width;
//    }
//
//    public int getWidth() {
//        return width;
//    }
//
//    public void setWidth(int width) {
//        this.width = width;
//    }
//}
//
//
//class canvas{
//    private String id;
//    private ArrayList<window> windows;
//
//    public canvas(String id) {
//        this.id = id;
//        this.windows = new ArrayList<>();
//    }
//
//    public String getId() {
//        return id;
//    }
//
//    public void setId(String id) {
//        this.id = id;
//    }
//
//    public ArrayList<window> getSquares() {
//        return windows;
//    }
//
//    public void addWindow(window w){
//        windows.add(w);
//    }
//
//    public ArrayList<window> getWindows() {
//        return windows;
//    }
//
//
//    public int getPerimeterSum(){
//        return windows.stream().mapToInt(window::getPerimeter).sum();
//    }
//
//    @Override
//    public String toString() {
//        return id + " " + windows.size() + " " + getPerimeterSum();
//    }
//}
//
//
//// multiple windows on which we draw squares
//class ShapesApplication{
//    private ArrayList<canvas> canvases;
//
//
//    public ShapesApplication(){
//        this.canvases = new ArrayList<>();
//    }
//
//    public int readCanvases(InputStream inputStream) throws IOException {
//        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
//
//        String line;
//
//        int totalWindows = 0;
//
//        while(reader.ready()){
//            line=reader.readLine();
//            String [] parts = line.split(" ");
//
//            String canvasId = parts[0];
//
//            canvas c = new canvas(canvasId);
//
//
//            for(int i=1; i<parts.length;i++){
//                int size = Integer.parseInt(parts[i]);
//                window w = new window(size);
//                c.addWindow(w);
//                totalWindows++;
//            }
//
//            canvases.add(c);
//
//        }
//        return totalWindows;
//    }
//
//    public void printLargestCanvasTo(OutputStream outputStream) {
//        PrintWriter pw = new PrintWriter(outputStream);
//
//        // pecati canvas so kvadrati koi imaat najgolem perimetar sum?
//
//        canvas largestPerimeter = canvases.stream().max(Comparator.comparing(canvas::getPerimeterSum)).orElse(null);
//
//        pw.println(largestPerimeter);
//
//        pw.flush();
//
//    }
//
//    public ArrayList<canvas> getCanvases() {
//        return canvases;
//    }
//}
//
//public class Shapes1Test {
//
//    public static void main(String[] args) throws IOException {
//        ShapesApplication shapesApplication = new ShapesApplication();
//
//        System.out.println("===READING SQUARES FROM INPUT STREAM===");
//        System.out.println(shapesApplication.readCanvases(System.in));
//        System.out.println("===PRINTING LARGEST CANVAS TO OUTPUT STREAM===");
//        shapesApplication.printLargestCanvasTo(System.out);
//
//    }
//}