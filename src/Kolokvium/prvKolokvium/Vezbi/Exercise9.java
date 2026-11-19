//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.Scanner;
//import java.util.List;
//
//
//abstract class Archive{
//    private int id;
//    private LocalDate dateArchived;
//
//    public Archive(int id) {
//        this.id = id;
//    }
//
//    public int getId() {
//        return id;
//    }
//
//    public void setId(int id) {
//        this.id = id;
//    }
//
//    public LocalDate getDateArchived() {
//        return dateArchived;
//    }
//
//    public void setDateArchived(LocalDate dateArchived) {
//        this.dateArchived = dateArchived;
//    }
//
//    public abstract char getType();
//}
//
//
//class LockedArchive extends Archive{
//    private LocalDate dateToOpen; //datum do koj ne smee da se unlock
//
//    public LockedArchive(int id, LocalDate dateToOpen) {
//        super(id);
//        this.dateToOpen = dateToOpen;
//    }
//
//    public LocalDate getDateToOpen() {
//        return dateToOpen;
//    }
//
//    public void setDateToOpen(LocalDate dateToOpen) {
//        this.dateToOpen = dateToOpen;
//    }
//
//    @Override
//    public char getType() {
//        return 'L';
//    }
//}
//
//class SpecialArchive extends Archive{
//    int maxOpen; //maks dozvoleni otvaranja
//    int currentOpen;
//
//    public SpecialArchive(int id, int maxOpen) {
//        super(id);
//        this.maxOpen=maxOpen;
//        currentOpen = 0;
//    }
//
//    public int getMaxOpen() {
//        return maxOpen;
//    }
//
//    public void setMaxOpen(int maxOpen) {
//        this.maxOpen = maxOpen;
//    }
//
//    @Override
//    public char getType() {
//        return 'S';
//    }
//
//    public int getCurrentOpen() {
//        return currentOpen;
//    }
//
//    public void setCurrentOpen(int currentOpen) {
//        this.currentOpen = currentOpen;
//    }
//}
//
//class ArchiveStore{
//    private List<Archive> archived;
//
//    private List<String> archiveMessages;
//
//    public ArchiveStore() {
//        archived = new ArrayList<>();
//        archiveMessages = new ArrayList<>();
//    }
//
//    public void archiveItem(Archive item, LocalDate date){
//        item.setDateArchived(date);
//
//        archived.add(item);
//        archiveMessages.add("Item " + item.getId() +" archived at " + date);
//    }
//
//    public void openItem(int id, LocalDate date) throws NonExistingItemException {
//        Archive arc = archived.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
//
//        if(arc != null){
//            if(arc.getType() == 'L'){
//                LockedArchive la = (LockedArchive) arc;
//                if(date.isBefore(la.getDateToOpen())){
//                    archiveMessages.add("Item " + id + " cannot be opened before " + la.getDateToOpen());
//                }else{
//                    archiveMessages.add("Item " + id + " opened at " + date);
//                }
//            }
//            else if(arc.getType() == 'S'){
//                SpecialArchive sa = (SpecialArchive) arc;
//                if(sa.getCurrentOpen() >= sa.getMaxOpen()){
//                    archiveMessages.add("Item " + id + " cannot be opened more than " + sa.getMaxOpen() + " times");
//                }
//                else {;
//                    archiveMessages.add("Item " + id + " opened at " + date);
//                    ((SpecialArchive) arc).setCurrentOpen(((SpecialArchive) arc).getCurrentOpen()+1);
//                }
//
//            }
//        }else throw new NonExistingItemException(id);
//    }
//
//    public List<Archive> getArchived() {
//        return archived;
//    }
//
//    public String getLog() {
//        String res="";
//
//        for(String msg : archiveMessages){
//            res = res.concat(msg+ "\n");
//        }
//
//        return res;
//    }
//}
//
//class NonExistingItemException extends Exception{
//    public NonExistingItemException(int id) {
//        super("Item with id "+id+" doesn't exist");
//    }
//}
//
//public class ArchiveStoreTest {
//    public static void main(String[] args) {
//        ArchiveStore store = new ArchiveStore();
//        LocalDate date = LocalDate.of(2013, 10, 7);
//        Scanner scanner = new Scanner(System.in);
//        scanner.nextLine();
//        int n = scanner.nextInt();
//        scanner.nextLine();
//        scanner.nextLine();
//        int i;
//        for (i = 0; i < n; ++i) {
//            int id = scanner.nextInt();
//            long days = scanner.nextLong();
//
//            LocalDate dateToOpen = date.atStartOfDay().plusSeconds(days * 24 * 60 * 60).toLocalDate();
//            LockedArchive lockedArchive = new LockedArchive(id, dateToOpen);
//            store.archiveItem(lockedArchive, date);
//        }
//        scanner.nextLine();
//        scanner.nextLine();
//        n = scanner.nextInt();
//        scanner.nextLine();
//        scanner.nextLine();
//        for (i = 0; i < n; ++i) {
//            int id = scanner.nextInt();
//            int maxOpen = scanner.nextInt();
//            SpecialArchive specialArchive = new SpecialArchive(id, maxOpen);
//            store.archiveItem(specialArchive, date);
//        }
//        scanner.nextLine();
//        scanner.nextLine();
//        while(scanner.hasNext()) {
//            int open = scanner.nextInt();
//            try {
//                store.openItem(open, date);
//            } catch(NonExistingItemException e) {
//                System.out.println(e.getMessage());
//            }
//        }
//        System.out.println(store.getLog());
//    }
//}