//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Scanner;
//import java.util.stream.Collectors;
//
//class Component{
//    private String color;
//    private int weight;
//
//    private int position;
//
//    private List<Component> componentsList;
//
//    public Component(String color, int weight) {
//        this.color = color;
//        this.weight = weight;
//        this.componentsList = new ArrayList<>();
//
//        position= -1;
//    }
//
//    public void addComponent(Component component) {
//        this.componentsList.add(component);
//        componentsList.sort(Comparator.comparingInt(Component::getWeight).thenComparing(Component::getColor));
//    }
//
//    public String getColor() {
//        return color;
//    }
//
//    public void setColor(String color) {
//        this.color = color;
//    }
//
//    public int getWeight() {
//        return weight;
//    }
//
//    public void setWeight(int weight) {
//        this.weight = weight;
//    }
//
//    public int getPosition() {
//        return position;
//    }
//
//    public void setPosition(int position) {
//        this.position = position;
//    }
//
//
//    public String toStringModified(int indentsTimes3) {
//        String indentation = "";
//        for(int i=0 ;i<indentsTimes3; i++){
//            indentation = indentation.concat( "---" );
//        }
//
//        String res;
//        if(indentsTimes3==0) {
//            res = position + ":" + weight + ":" + color + "\n";
//        }
//        else {
//            res = indentation + weight + ":" + color + "\n";
//        }
//
//        for(Component c : componentsList){
//           res = res.concat( c.toStringModified(indentsTimes3+1) );
//        }
//        return res;
//    }
//
//    public List<Component> getComponentsList() {
//        return componentsList;
//    }
//
//    public void changeColorForAll(int weight, String color, List<Component> components){
//        for(Component comp : components){
//            if(comp.getWeight() < weight) comp.setColor(color);
//
//            comp.changeColorForAll(weight, color, comp.getComponentsList());
//        }
//    }
//
//}
//
//
//class Window{
//    String name;
//    List<Component> componentList;
//
//    public Window(String name) {
//        this.name = name;
//        componentList = new ArrayList<>();
//    }
//
//    public void addComponent(int position, Component component) throws InvalidPositionException {
//        if(componentList.stream().filter(c -> c.getPosition() == position).findFirst().isPresent()){
//            throw new InvalidPositionException(position);
//        }
//        else{
//            component.setPosition(position);
//            componentList.add(component);
//
//            componentList = componentList.stream().sorted(Comparator.comparing(Component::getPosition)).collect(Collectors.toList());
//        }
//    }
//
//    @Override
//    public String toString() {
//        String res = "WINDOW " + name + "\n";
//
//        for(Component c : componentList){
//            res = res.concat(c.toStringModified(0));
//        }
//
//        return res;
//    }
//
//    public void changeColor(int weight, String color){
//        componentList.forEach(c-> {
//            if(c.getWeight() < weight) {
////                System.out.println("Color set for component " + c.toStringModified(0));
//                c.setColor(color);
//               }
//
//
//            for(int i = 0; i< c.getComponentsList().size(); i++){
//                c.changeColorForAll(weight,color, c.getComponentsList());
//                if(c.getComponentsList().get(i).getWeight() < weight){
////                    System.out.println("Component also changed: " + c.componentsList.get(i).toStringModified(0));
//                    c.getComponentsList().get(i).setColor(color);
//                }
//            }
//        });
//    }
//
//    public void swichComponents(int pos1, int pos2){
//        Component c1 = componentList.stream().filter(c -> c.getPosition() == pos1).findFirst().orElse(null);
//        Component c2 = componentList.stream().filter(c -> c.getPosition() == pos2).findFirst().orElse(null);
//
//        if(c1 != null && c2!= null){
//            int tempPosition = c1.getPosition();
//            c1.setPosition(c2.getPosition());
//            c2.setPosition(tempPosition);
//        }
//
//        componentList = componentList.stream().sorted(Comparator.comparing(Component::getPosition)).collect(Collectors.toList());
//
//    }
//
//}
//
//class InvalidPositionException extends Exception{
//    public InvalidPositionException(int pos) {
//        super("Invalid position " + pos + ", alredy taken!");
//    }
//}
//
//
//
//
//public class ComponentTest {
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        String name = scanner.nextLine();
//        Window window = new Window(name);
//        Component prev = null;
//        while (true) {
//            try {
//                int what = scanner.nextInt();
//                scanner.nextLine();
//                if (what == 0) {
//                    int position = scanner.nextInt();
//                    window.addComponent(position, prev);
//                } else if (what == 1) {
//                    String color = scanner.nextLine();
//                    int weight = scanner.nextInt();
//                    Component component = new Component(color, weight);
//                    prev = component;
//                } else if (what == 2) {
//                    String color = scanner.nextLine();
//                    int weight = scanner.nextInt();
//                    Component component = new Component(color, weight);
//                    prev.addComponent(component);
//                    prev = component;
//                } else if (what == 3) {
//                    String color = scanner.nextLine();
//                    int weight = scanner.nextInt();
//                    Component component = new Component(color, weight);
//                    prev.addComponent(component);
//                } else if(what == 4) {
//                    break;
//                }
//
//            } catch (InvalidPositionException e) {
//                System.out.println(e.getMessage());
//            }
//            scanner.nextLine();
//        }
//
//        System.out.println("=== ORIGINAL WINDOW ===");
//        System.out.println(window);
//        int weight = scanner.nextInt();
//        scanner.nextLine();
//        String color = scanner.nextLine();
//        window.changeColor(weight, color);
//        System.out.println(String.format("=== CHANGED COLOR (%d, %s) ===", weight, color));
//        System.out.println(window);
//        int pos1 = scanner.nextInt();
//        int pos2 = scanner.nextInt();
//        System.out.println(String.format("=== SWITCHED COMPONENTS %d <-> %d ===", pos1, pos2));
//        window.swichComponents(pos1, pos2);
//        System.out.println(window);
//    }
//}
//
//// вашиот код овде