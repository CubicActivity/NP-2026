////package Kolokvium.prvKolokvium;
//
//import java.io.*;
//import java.util.ArrayList;
//import java.util.DoubleSummaryStatistics;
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
//    public double getTaxReturns() {
//        double taxRefund = purchasesList.stream().mapToDouble(p -> {
//            if(p.getTaxType() == 'A') return p.getPrice()*0.18*0.15;
//            else if(p.getTaxType() == 'B') return p.getPrice()*0.05*0.15;
//            else return 0;
//        }).sum();
//
//        return taxRefund;
//    }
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
//            pw.printf(String.format("%10s\t     %5d\t %9.5f\n", r.getId(), r.getTotalAmount(), r.getTaxReturns()));
////            pw.println(r.getId() + " " + r.getTotalAmount() + " " + r.getTaxReturns());
//        }
//
//        pw.flush();
//    }
//
//
//    public void printStatistics(PrintStream out) {
//        PrintWriter pw = new PrintWriter(out);
//
//        Double min = receipts.stream().mapToDouble(Receipt::getTaxReturns).min().orElse(0);
//        Double max = receipts.stream().mapToDouble(Receipt::getTaxReturns).max().orElse(0);
//        Double sum = receipts.stream().mapToDouble(Receipt::getTaxReturns).sum();
//        Double avg = receipts.stream().mapToDouble(Receipt::getTaxReturns).average().orElse(0);
//
//
//        pw.printf("min:\t%5.3f\n", min);
//        pw.printf("max:\t%5.3f\n", max);
//        pw.printf("sum:\t%5.3f\n", sum);
//        pw.printf("count:\t%d\n", receipts.size());
//        pw.printf("avg:\t%5.3f\n", avg);
//
//        pw.flush();
//    }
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
//        System.out.println("===PRINTING SUMMARY STATISTICS FOR TAX RETURNS TO OUTPUT STREAM===");
//        mojDDV.printStatistics(System.out);
//
//    }
//}