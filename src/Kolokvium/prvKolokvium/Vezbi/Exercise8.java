//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.Scanner;
//
//abstract class Archive{
//    private int id;
//    private Date dateArchived;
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
//    public Date getDateArchived() {
//        return dateArchived;
//    }
//
//    public void setDateArchived(Date dateArchived) {
//        this.dateArchived = dateArchived;
//    }
//
//    public abstract char getType();
//}
//
//
//class LockedArchive extends Archive{
//    private Date dateToOpen; //datum do koj ne smee da se unlock
//
//    public LockedArchive(int id, Date dateToOpen) {
//        super(id);
//        this.dateToOpen = dateToOpen;
//    }
//
//    public Date getDateToOpen() {
//        return dateToOpen;
//    }
//
//    public void setDateToOpen(Date dateToOpen) {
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
//    public void archiveItem(Archive item, Date date){
//        item.setDateArchived(date);
//        archived.add(item);
//        archiveMessages.add("Item " + item.getId() + " archived at " +date);
//    }
//
//    public void openItem(int id, Date date) throws NonExistingItemException {
//        Archive arc = archived.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
//
//        if(arc != null){
//            if(arc.getType() == 'L'){
//                LockedArchive la = (LockedArchive) arc;
//                if(date.before(la.getDateToOpen())){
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
//                else {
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
//
//public class ArchiveStoreTest {
//    @SuppressWarnings("deprecation")
//    public static void main(String[] args) {
//        ArchiveStore store = new ArchiveStore();
//        Date date = new Date(113, 10, 7); // DEPRECATED API PROGRAM CAN't RUN IN COURSES
//        Scanner scanner = new Scanner(System.in);
//        scanner.nextLine();
//        int n = scanner.nextInt();
//        scanner.nextLine();
//        scanner.nextLine();
//        int i;
//        for (i = 0; i < n; ++i) {
//            int id = scanner.nextInt();
//            long days = scanner.nextLong();
//            Date dateToOpen = new Date(date.getTime() + (days * 24 * 60 * 60 * 1000));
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