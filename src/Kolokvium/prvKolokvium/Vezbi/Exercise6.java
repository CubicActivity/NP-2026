////package Kolokvium.prvKolokvium;
//
//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.Scanner;
//import java.util.stream.Collectors;
//
//enum Color {
//    RED, GREEN, BLUE
//}
//
//interface Scalable {
//    void scale(float scaleFactor); // zgolemuvanje namaluvanje formata
//}
//interface Stackable{
//    float weight(); // ploshtina od canvasot(formata)
//}
//
//class Shape implements Scalable, Stackable{
//    private String id;
//    private Color color;
//
//    public Shape(String id, Color color) {
//        this.id = id;
//        this.color = color;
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
//    public Color getColor() {
//        return color;
//    }
//
//    public void setColor(Color color) {
//        this.color = color;
//    }
//
//    @Override
//    public void scale(float scaleFactor) {
//        // scales by some factor
//    }
//
//    @Override
//    public float weight() {
//        return 0; // returns the area of the shape
//    }
//}
//
//class Circle extends Shape{
//    private float radius;
//
//    public Circle(String id, Color color, float radius) {
//        super(id, color);
//        this.radius = radius;
//    }
//
//    public float getRadius() {
//        return radius;
//    }
//
//    @Override
//    public void scale(float scaleFactor) {
//        // scales by some factor
//        radius*=scaleFactor;
//    }
//
//    @Override
//    public float weight() {
//        return (float) (radius*radius*Math.PI);
//    }
//
//    @Override
//    public String toString() {
//        return String.format("C: %-5s%-10s%10.2f\n", this.getId(),this.getColor(), this.weight());
//    }
//}
//class Rectangle extends Shape{
//    private float width, height;
//    public Rectangle(String id, Color color, float width, float height) {
//        super(id, color);
//        this.width=width;
//        this.height=height;
//    }
//
//    public float getWidth() {
//        return width;
//    }
//
//    public void setWidth(float width) {
//        this.width = width;
//    }
//
//    public float getHeight() {
//        return height;
//    }
//
//    public void setHeight(float height) {
//        this.height = height;
//    }
//
//    @Override
//    public String toString() {
//        return String.format("R: %-5s%-10s%10.2f\n", this.getId(),this.getColor(), this.weight());
//    }
//
//    @Override
//    public void scale(float scaleFactor) {
//        // scales by some factor
//        width*=scaleFactor;
//        height*=scaleFactor;
//    }
//
//    @Override
//    public float weight() {
//        return (float) (width * height);
//    }
//
//}
//
//class Canvas{
//    private ArrayList<Shape> shapes;
//
//    public Canvas() {
//        this.shapes = new ArrayList<>();
//    }
//
//    public void add(String id, Color color, float radius){
//        Circle c = new Circle(id, color, radius);
//        shapes.add(c);
//        sortShapes();
//    }
//    public void add(String id, Color color, float width, float height){
//        Rectangle r = new Rectangle(id, color, width, height);
//        shapes.add(r);
//        sortShapes();
//    }
//
//    public void sortShapes(){
//        this.shapes = this.shapes.stream().sorted(Comparator.comparing(Shape::weight).reversed()).collect(Collectors.toCollection(ArrayList::new));
//    }
//
//    public void scale(String id, float scaleFactor){
//        shapes.stream().filter(s -> s.getId().equals(id)).findFirst().ifPresent(temp -> temp.scale(scaleFactor));
//        sortShapes();
//    }
//
//    @Override
//    public String toString() {
//        String res = "";
//        for(int i=0;i<shapes.size();i++){
//            res = res.concat(shapes.get(i).toString());
//        }
//
//        return res;
//    }
//}
//
//
//
//
//
//
//public class ShapesTest {
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        Canvas canvas = new Canvas();
//        while (scanner.hasNextLine()) {
//            String line = scanner.nextLine();
//            String[] parts = line.split(" ");
//            int type = Integer.parseInt(parts[0]);
//            String id = parts[1];
//            if (type == 1) {
//                Color color = Color.valueOf(parts[2]);
//                float radius = Float.parseFloat(parts[3]);
//                canvas.add(id, color, radius);
//            } else if (type == 2) {
//                Color color = Color.valueOf(parts[2]);
//                float width = Float.parseFloat(parts[3]);
//                float height = Float.parseFloat(parts[4]);
//                canvas.add(id, color, width, height);
//            } else if (type == 3) {
//                float scaleFactor = Float.parseFloat(parts[2]);
//                System.out.println("ORIGNAL:");
//                System.out.print(canvas);
//                canvas.scale(id, scaleFactor);
//                System.out.printf("AFTER SCALING: %s %.2f\n", id, scaleFactor);
//                System.out.print(canvas);
//            }
//
//        }
//    }
//}
//
//
