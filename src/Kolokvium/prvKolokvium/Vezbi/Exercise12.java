////package Kolokvium.prvKolokvium;
//import java.util.Scanner;
//
//
//class GenericFraction <T extends Number, U extends Number>{
//    private T numerator;
//    private U denominator;
//
//    public GenericFraction(T numerator, U denominator) throws ZeroDenominatorException {
//        this.numerator = numerator;
//        if(denominator.equals(0)) throw new ZeroDenominatorException();
//        this.denominator = denominator;
//    }
//
//    public GenericFraction<Double, Double> add(GenericFraction<? extends Number, ? extends Number> gf) throws ZeroDenominatorException {
//        // a/b + c/d = ad/bd + bc/bd = (ad+bc)/bd
//
//        GenericFraction <Double, Double> result = new GenericFraction<>
//                (numerator.doubleValue()*gf.denominator.doubleValue() + denominator.doubleValue()*gf.numerator.doubleValue(),
//                        denominator.doubleValue()*gf.denominator.doubleValue());
//
//        return result;
//    }
//
//    public Double toDouble() {
//        return numerator.doubleValue() / denominator.doubleValue();
//    }
//
//    @Override
//    public String toString() {
//
//        double num = numerator.doubleValue();
//        double den = denominator.doubleValue();
//
//        // gcd works when you go from largest delitel to smallest
//        // but not from smallest to largest
//        for(double i=Math.min(numerator.doubleValue(), denominator.doubleValue()); i >= 2; i--){
//            if(num % i == 0 && den % i == 0){
//                num /= i;
//                den /= i;
//            }
//        }
//        return String.format("%.2f / %.2f", num, den);
//    }
//}
//
//class ZeroDenominatorException extends Exception{
//    public ZeroDenominatorException() {
//        super("Denominator cannot be zero");
//    }
//}
//
//
//public class GenericFractionTest {
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//        double n1 = scanner.nextDouble();
//        double d1 = scanner.nextDouble();
//        float n2 = scanner.nextFloat();
//        float d2 = scanner.nextFloat();
//        int n3 = scanner.nextInt();
//        int d3 = scanner.nextInt();
//        try {
//            GenericFraction<Double, Double> gfDouble = new GenericFraction<Double, Double>(n1, d1);
//            GenericFraction<Float, Float> gfFloat = new GenericFraction<Float, Float>(n2, d2);
//            GenericFraction<Integer, Integer> gfInt = new GenericFraction<Integer, Integer>(n3, d3);
//            System.out.printf("%.2f\n", gfDouble.toDouble());
//            System.out.println(gfDouble.add(gfFloat));
//            System.out.println(gfInt.add(gfFloat));
//            System.out.println(gfDouble.add(gfInt));
//            gfInt = new GenericFraction<Integer, Integer>(n3, 0);
//        } catch(ZeroDenominatorException e) {
//            System.out.println(e.getMessage());
//        }
//
//        scanner.close();
//    }
//
//}
//
//// вашиот код овде
