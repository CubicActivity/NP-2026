////package Kolokvium.prvKolokvium;
//
//
//import java.io.*;
//import java.util.ArrayList;
//import java.util.Comparator;
//
//class ShapesApplication{
//    // contains canvases with shapes(squares AND circles)
//    private double maxArea;
//    private ArrayList<canvas> canvases;
//
//    public ShapesApplication(double maxArea){
//        this.maxArea = maxArea; // max area for each shape
//        canvases = new ArrayList<>();
//    }
//
//
//    void readCanvases (InputStream inputStream) {
//        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
//
//        String line;
//
//        try{
//            while(br.ready()){
//                line = br.readLine();
//                String [] parts = line.split(" ");
//
//                String canvasId = parts[0];
//
//                canvas c = new canvas(canvasId);
//                boolean valid = true;
//
//                // C for circle, S for square
//                for(int i=1; i<parts.length;i++){
//                    try {
//                        if (parts[i].equals("C")) {
//                            circle cir = new circle(Integer.parseInt(parts[++i]));
//                            if (cir.getArea() > maxArea) throw new InvalidCanvasException(c, maxArea);
//                            else c.addShape(cir);
//                        } else if (parts[i].equals("S")) {
//                            square sq = new square(Integer.parseInt(parts[++i]));
//                            if (sq.getArea() > maxArea) throw new InvalidCanvasException(c, maxArea);
//                            else c.addShape(sq);
//                        }
//                    }catch (InvalidCanvasException e){valid=false;}
//                }
//                if(valid)canvases.add(c);
//
//            }
//        }
//        catch (IOException e){e.printStackTrace();}
//
//
//
//    }
//
//    public void printCanvases(PrintStream out) {
//        PrintWriter pw = new PrintWriter(out);
//        canvases.stream().sorted(Comparator.comparing(canvas::getShapeAreaSum).reversed()).forEach(pw::println);
//        pw.flush();
//    }
//}
//
//class InvalidCanvasException extends Exception{
//    public InvalidCanvasException(canvas c, double areaLimit) {
//        System.out.println(String.format("Canvas %s has a shape with area larger than %.2f", c.getCanvasId(), areaLimit));
////        System.out.println("Canvas " + c.getCanvasId() + " has a shape with area larger than " + areaLimit);
//
//    }
//}
//
//class canvas{
//    private String canvasId;
//    private ArrayList<shape> shapes;
//
//    public canvas(String canvasId) {
//        this.canvasId = canvasId;
//        this.shapes = new ArrayList<>();
//    }
//
//    public String getCanvasId() {
//        return canvasId;
//    }
//
//    public void addShape(shape s){
//        shapes.add(s);
//    }
//
//    public ArrayList<shape> getShapes() {
//        return shapes;
//    }
//
//    public double getShapeAreaSum(){
//        return shapes.stream().mapToDouble(shape::getArea).sum();
//    }
//
//    @Override
//    public String toString() {
//        long totalCircles = shapes.stream().filter(s -> s.getType() == 'C').count();
//        long totalSquares = shapes.stream().filter(s -> s.getType() == 'S').count();
//
//        double minArea = shapes.stream().mapToDouble(shape::getArea).min().orElse(0);
//        double maxArea = shapes.stream().mapToDouble(shape::getArea).max().orElse(0);
//        double avgArea = shapes.stream().mapToDouble(shape::getArea).average().orElse(0);
//
//        return String.format("%s %d %d %d %.2f %.2f %.2f", canvasId, shapes.size(), totalCircles, totalSquares, minArea,maxArea, avgArea);
////        return canvasId + " " + shapes.size() + " " + totalCircles + " " + totalSquares + " " + minArea + " " + maxArea + " " + avgArea;
//    }
//}
//
//abstract class shape{
//    public abstract char getType();
//    public abstract double getArea();
//}
//
//class circle extends shape{
//    private int radius;
//
//    public circle(int radius) {
//        this.radius = radius;
//    }
//
//    @Override
//    public char getType() {
//        return 'C';
//    }
//
//    @Override
//    public double getArea() {
//        return radius*radius*Math.PI;
//    }
//
//    public int getRadius() {
//        return radius;
//    }
//}
//class square extends shape{
//    private int side;
//
//    public square(int side) {
//        this.side = side;
//    }
//
//    public int getSide() {
//        return side;
//    }
//
//    @Override
//    public char getType() {
//        return 'S';
//    }
//
//    @Override
//    public double getArea() {
//        return side*side;
//    }
//}
//
//public class Shapes2Test {
//
//    public static void main(String[] args) {
//
//        ShapesApplication shapesApplication = new ShapesApplication(10000);
//
//        System.out.println("===READING CANVASES AND SHAPES FROM INPUT STREAM===");
//        shapesApplication.readCanvases(System.in);
//
//        System.out.println("===PRINTING SORTED CANVASES TO OUTPUT STREAM===");
//        shapesApplication.printCanvases(System.out);
//
//
//    }
//}