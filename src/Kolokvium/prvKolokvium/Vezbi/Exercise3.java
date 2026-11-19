////package Kolokvium.prvKolokvium;
//
//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Scanner;
//import java.util.stream.Collectors;
//
//interface IFile{
//    String getFileName();
//    long getFileSize();
//    String getFileInfo(int tabCount); // ??? for variables
//    void sortBySize();
//    IFile findLargestFile();
//}
//
//class File implements IFile{
//    private String name;
//    private long size;
//
//    public File(String name, long size) {
//        this.name = name;
//        this.size = size;
//    }
//
//    @Override
//    public String getFileName() {
//        return name;
//    }
//
//    @Override
//    public long getFileSize() {
//        return size;
//    }
//
//    @Override
//    public String getFileInfo(int tabCount) {
//        String res = "";
//        for(int i=0; i< tabCount; i++) res = res.concat("    ");
//        return res.concat(String.format("File name: %10s File size: %10d\n", name, size));
//    }
//
//    @Override
//    public void sortBySize() {
//    }
//
//    @Override
//    public IFile findLargestFile() {
//        return null;
//    }
//}
//
//
//class FileNameExistsException extends Exception{
//    public FileNameExistsException(String existingFileName, String folderName) {
//        super(String.format("There is already a file named %s in the folder %s", existingFileName,folderName));
//    }
//}
//
//class Folder implements IFile{
//    private String name;
//    private long size;
//    private List<IFile> files;
//
//    public Folder(String name) {
//        this.name = name;
//        this.size = 0;
//        this.files = new ArrayList<>();
//    }
//
//
//    public void addFile (IFile file) throws FileNameExistsException {
//        if(files.stream().filter(f -> f.getFileName().equals(file.getFileName())).findFirst().isEmpty()){
//            files.add(file);
//
//        }else throw new FileNameExistsException(file.getFileName(), name);
//    }
//
//
//    @Override
//    public String getFileName() {
//        return name;
//    }
//
//    @Override
//    public long getFileSize() {
//        long totalSize = 0;
//
//        for (IFile file : files) {
//            totalSize += file.getFileSize();
////            System.out.println("added size " + file.getFileSize());
//        }
////        System.out.println("total size is " + totalSize);
//
//        return totalSize;
//    }
//
//    @Override
//    public String getFileInfo(int tabsCount) {
//        String info = "";
//        for(int i=0;i<tabsCount;i++){
//            info = info.concat("    ");
//        }
//         info += String.format("Folder name: %10s Folder size: %10d\n", name, getFileSize());
//
//        // folder -> indents by 4 for all files/folders -> recursively indent for inner folders too
////        System.out.println("getFileInfo() is called?");
//
//        for(int i=0; i<files.size();i++){
//            if(files.get(i) instanceof File){
//                info = info.concat( files.get(i).getFileInfo(tabsCount+1)); // ne mu dodavash davash tab na every string line
//            }else if(files.get(i) instanceof Folder){
//                Folder f = (Folder) files.get(i);
//                info = info.concat(f.getFileInfo(tabsCount+1));
//            }
//        }
//
//        // root
//
////         List<String> fileStrings =  files.stream().map(IFile::getFileInfo).collect(Collectors.toUnmodifiableList());
////
////        for (String s : fileStrings) {
//////            if(s.contains("Folder"))info = info.concat("    " + s);
//////            else
////
////            System.out.println("WTF");
////        }
//
//        return info;
//    }
//
//    @Override
//    public void sortBySize() {
//
//        files = files.stream().sorted(Comparator.comparing(IFile::getFileSize)).collect(Collectors.toUnmodifiableList()); // or just .toList()
//
//        files.stream().filter(f -> f instanceof Folder).forEach(IFile::sortBySize);
//    }
//
//    @Override
//    public IFile findLargestFile() {
//        IFile largestFile = new File("null", 0);
//        long largestSize=0;
//
//        for(int i=0; i<files.size();i++){
//            if(files.get(i) instanceof File){
//                if(files.get(i).getFileSize() > largestSize){
//                    largestFile=files.get(i);
//                    largestSize=largestFile.getFileSize();
//                }
//            }
//            else{
//                IFile subfolderLargest = files.get(i).findLargestFile();
//                if(subfolderLargest.getFileSize() > largestSize){
//                    largestFile = subfolderLargest;
//                    largestSize = subfolderLargest.getFileSize();
//                }
//            }
//        }
//
////        IFile largest = files.stream().max(Comparator.comparing(IFile::getFileSize)).orElse(null);
//        return largestFile;
//    }
//
//    public List<IFile> getFiles() {
//        return files;
//    }
//}
//
//class FileSystem{
//
//    private Folder rootDirectory;
//
//    public FileSystem() {
//        rootDirectory = new Folder("root");
//    }
//
//    public Folder getRootDirectory() {
//        return rootDirectory;
//    }
//
//    public void addFile (IFile file) throws FileNameExistsException {
//        if(rootDirectory.getFiles().stream().filter(f -> f.getFileName().equals(file.getFileName())).collect(Collectors.toUnmodifiableList()).isEmpty()){
//            rootDirectory.addFile(file);
//        }else throw new FileNameExistsException(file.getFileName(), rootDirectory.getFileName());
//    }
//
//    public long findLargestFile (){
//        long largestFileSize = 0;
//
////        System.out.println("ROOT HAS: " + rootDirectory.getFiles().size());
////        System.out.println("they are ");
////        rootDirectory.getFiles().forEach(System.out::println);
//
//        //they want you to go through all subfolders too
//
//        for(int i=0; i<rootDirectory.getFiles().size(); i++){
//            IFile f = rootDirectory.getFiles().get(i);
//            if(rootDirectory.getFiles().get(i) instanceof File){
//                if(f.getFileSize() > largestFileSize) largestFileSize = f.getFileSize();
//            }else{
//                if(f.findLargestFile().getFileSize() > largestFileSize) largestFileSize = f.findLargestFile().getFileSize();
//            }
//        }
//        return largestFileSize;
////        return rootDirectory.getFiles().stream().filter(f -> f instanceof File).mapToLong(IFile::getFileSize).max().orElse(0);
//    }
//
//    public void sortBySize(){
//        rootDirectory.sortBySize();
//    }
//
//    @Override
//    public String toString() {
//        return rootDirectory.getFileInfo(0);
//    }
//}
//
//public class FileSystemTest {
//
//    public static Folder readFolder (Scanner sc)  {
//
//        Folder folder = new Folder(sc.nextLine());
//        int totalFiles = Integer.parseInt(sc.nextLine());
//
//        for (int i=0;i<totalFiles;i++) {
//            String line = sc.nextLine();
//
//            if (line.startsWith("0")) {
//                String fileInfo = sc.nextLine();
//                String [] parts = fileInfo.split("\\s+");
//                try {
//                    folder.addFile(new File(parts[0], Long.parseLong(parts[1])));
//                } catch (FileNameExistsException e) {
//                    System.out.println(e.getMessage());
//                }
//            }
//            else {
//                try {
//                    folder.addFile(readFolder(sc));
//                } catch (FileNameExistsException e) {
//                    System.out.println(e.getMessage());
//                }
//            }
//        }
//
//        return folder;
//    }
//
//    public static void main(String[] args)  {
//
//        //file reading from input
//
//        Scanner sc = new Scanner (System.in);
//
//        System.out.println("===READING FILES FROM INPUT===");
//        FileSystem fileSystem = new FileSystem();
//        try {
//            fileSystem.addFile(readFolder(sc));
//        } catch (FileNameExistsException e) {
//            System.out.println(e.getMessage());
//        }
//
//        System.out.println("===PRINTING FILE SYSTEM INFO===");
//        System.out.println(fileSystem.toString());
//
//        System.out.println("===PRINTING FILE SYSTEM INFO AFTER SORTING===");
//        fileSystem.sortBySize();
//        System.out.println(fileSystem.toString());
//
//        System.out.println("===PRINTING THE SIZE OF THE LARGEST FILE IN THE FILE SYSTEM===");
//        System.out.println(fileSystem.findLargestFile());
//
//
//
//
//    }
//}