////package Kolokvium.prvKolokvium;
//
//import java.io.*;
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.util.ArrayList;
//import java.util.List;
//
//
//class Purchase{
//    private int price;
//    private char taxType;
//
//    public Purchase(int price, char taxType) {
//        this.price = price;
//        this.taxType = taxType;
//    }
//
//    public int getPrice() {
//        return price;
//    }
//
//    public void setPrice(int price) {
//        this.price = price;
//    }
//
//    public char getTaxType() {
//        return taxType;
//    }
//
//    public void setTaxType(char taxType) {
//        this.taxType = taxType;
//    }
//}
//
//class Receipt{
//    private String id;
//    private List<Purchase> purchasesList;
//
//    public Receipt(String id) {
//        this.id = id;
//        this.purchasesList= new ArrayList<>();
//    }
//    public void addPurchase(Purchase p){
//        this.purchasesList.add(p);
//    }
//
//    public String getId() {
//        return id;
//    }
//
//    public void setId(String id) {
//        this.id = id;
//    }
//    public List<Purchase> getPurchasesList() {
//        return purchasesList;
//    }
//
//    public int getTotalAmount(){
//        return purchasesList.stream().mapToInt(Purchase::getPrice).sum();
//    }
//
//    // fixed version without rounding errors during double multiplication (.sum is more accurate in decimals)
//    public double getTaxReturns() {
//        return purchasesList.stream()
//                .mapToDouble(p -> {
//                    if (p.getTaxType() == 'A') return p.getPrice() * 0.18 * 0.15;
//                    if (p.getTaxType() == 'B') return p.getPrice() * 0.05 * 0.15;
//                    return 0.0;
//                })
//                .sum();
//    }
//
////    public double getTaxReturns() {
////        double taxRefund =0;
////
////        for(Purchase p : purchasesList){
////            double ddv = p.getPrice();
////
////            if(p.getTaxType() == 'A'){
////                // 18% ddv
////                ddv= (ddv*18)/100;
////            }
////            else if(p.getTaxType() == 'B'){
////                //5% ddv
////                ddv= (ddv*5)/100;
////            }
////            else {
////                //0 % ddv
////                ddv = 0;
////            }
////
////            taxRefund+= (ddv*15)/100;
////            // povratok na ddv e 15% of its actual ddv amount
////        }
////
//////        return (double)((int) (taxRefund*100))/100; // ni ova ne raboti
////        return taxRefund;
////    }
//
//
//}
//
//
//
//
//class MojDDV{
//    List<Receipt> receipts;
//
//    public MojDDV() {
//        this.receipts = new ArrayList<>();
//    }
//
//    public void readRecords (InputStream inputStream)  {
//        BufferedReader bf = new BufferedReader(new InputStreamReader(inputStream));
//
//        String line;
//        try {
//            while ((line = bf.readLine()) != null) {
//                String [] parts = line.split(" ");
//
//                String id = parts[0];
//                Receipt r = new Receipt(id);
//
//                for(int i=1; i<parts.length;i++){
//
//                    int amount = Integer.parseInt(parts[i]);
//                    String tax = parts[++i];
//                    Purchase p = new Purchase(amount, tax.charAt(0));
//                    r.addPurchase(p);
//                }
//                try {
//                    if (r.getTotalAmount() > 30000) throw new AmountNotAllowedException(r.getTotalAmount());
//                    receipts.add(r);
//                }catch (AmountNotAllowedException e){}
//            }
//        }catch (IOException e){}
//    }
//
//    public void printTaxReturns (OutputStream outputStream){
//        PrintWriter pw = new PrintWriter(outputStream);
//
//        for(Receipt r : receipts){
//            pw.printf(String.format("%s %d %.2f\n", r.getId(), r.getTotalAmount(), r.getTaxReturns()));
////            pw.println(r.getId() + " " + r.getTotalAmount() + " " + r.getTaxReturns());
//        }
//
//        pw.flush();
//    }
//
//
//}
//
//class AmountNotAllowedException extends Exception{
//    public AmountNotAllowedException(int sum) {
//        System.out.println("Receipt with amount " + sum + " is not allowed to be scanned");
//
//    }
//}
//
//public class MojDDVTest {
//
//    public static void main(String[] args) {
//
//        MojDDV mojDDV = new MojDDV();
//
//        System.out.println("===READING RECORDS FROM INPUT STREAM===");
//        mojDDV.readRecords(System.in);
//
//        System.out.println("===PRINTING TAX RETURNS RECORDS TO OUTPUT STREAM ===");
//        mojDDV.printTaxReturns(System.out);
//
//    }
//}