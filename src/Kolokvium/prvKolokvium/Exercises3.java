////package Kolokvium.prvKolokvium;//package midterms.m1;
//
//import java.io.*;
//import java.util.*;
//import java.util.stream.Collectors;
//import java.util.stream.IntStream;
//
//
//class Student{
//    private String index;
//    private int correctCount;
//
//    public Student(String index, int correctCount) {
//        this.index = index;
//        this.correctCount = correctCount;
//    }
//
//    public String getIndex() {
//        return index;
//    }
//
//    public void setIndex(String index) {
//        this.index = index;
//    }
//
//    public int getCorrectCount() {
//        return correctCount;
//    }
//
//    public void setCorrectCount(int correctCount) {
//        this.correctCount = correctCount;
//    }
//
//    @Override
//    public String toString() {
//        return  index + " " + correctCount;
//    }
//}
//
//class QuizEvaluator{
//    private List<String> correctAnswers;
//    private List<Student> students;
//
//    public QuizEvaluator(List<String> correctAnswers){
//        this.correctAnswers=correctAnswers;
//        this.students=new ArrayList<>();
//    }
//
//    public void evaluateQuizAttempts(InputStream is, OutputStream os) throws IOException {
//        BufferedReader br = new BufferedReader(new InputStreamReader(is));
//        PrintWriter pw = new PrintWriter(os);
//
//        String line;
//        while ((line = br.readLine()) != null){
//            String [] parts = line.split(" ");
//
//            String index = parts[0];
//            int correctCount=0;
//            for(int i=0; i<correctAnswers.size(); i++){
//                if(correctAnswers.get(i).equals(parts[i+1])){
//                    correctCount++;
//                }
//            }
//            Student s = new Student(index, correctCount);
//            students.add(s);
//        }
//        students.sort(Comparator.comparing(Student::getCorrectCount).reversed());
//        students.forEach(pw::println);
//
//        pw.flush();
//
//    }
//
//    public List<String> getCorrectAnswers() {
//        return correctAnswers;
//    }
//
//    public void setCorrectAnswers(List<String> correctAnswers) {
//        this.correctAnswers = correctAnswers;
//    }
//}
//
//public class QuizEvaluatorTest {
//
//    public static void wtf (Scanner in) throws FileNotFoundException {
//        /*
//        Read all lines from scanner and write them to a file input.txt
//        * */
//        PrintWriter pw = new PrintWriter(new FileOutputStream("input.txt"));
//        while (in.hasNextLine()) {
//            String line = in.nextLine();
//            pw.println(line);
//        }
//
//        in.close();
//        pw.flush();
//    }
//
//    public static void main(String[] args) throws IOException {
//
//        Scanner sc = new Scanner(System.in);
//        List<String> correct = Arrays.stream(sc.nextLine().split(";")).collect(Collectors.toList());
//
//        wtf(sc);
//
//        QuizEvaluator qe = new QuizEvaluator(correct);
//
//        qe.evaluateQuizAttempts(new FileInputStream("input.txt"), System.out);
//    }
//}
