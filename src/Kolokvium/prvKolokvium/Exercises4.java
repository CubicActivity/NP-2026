////package midterms.m1;
//
//import java.io.*;
//import java.util.*;
//import java.util.stream.Collectors;
//
//
//class Candidate{
//    private String id;
//    private List<String> candidateSkills;
//
//    public Candidate(String id, List<String> candidateSkills) {
//        this.id = id;
//        this.candidateSkills = candidateSkills;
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
//    public List<String> getCandidateSkills() {
//        return candidateSkills;
//    }
//
//    public void setCandidateSkills(List<String> candidateSkills) {
//        this.candidateSkills = candidateSkills;
//    }
//
//    public String toString(long count) {
//        return  id + " " +  count;
//    }
//}
//
//class SkillsMatcher{
//    private List<String> requiredSkills;
//    private List<Candidate> candidates;
//
//    public SkillsMatcher(List<String> requiredSkills) {
//        this.requiredSkills = requiredSkills;
//        candidates = new ArrayList<>();
//    }
//
//    public void evaluateCandidates(InputStream is, OutputStream os) throws IOException {
//        BufferedReader br = new BufferedReader(new InputStreamReader(is));
//        PrintWriter pw = new PrintWriter(os);
//
//        String line;
//        while( (line = br.readLine()) != null){
//            String [] candidateStuff = line.split(" ");
//            String id = candidateStuff[0];
//            List<String> cs = Arrays.stream(candidateStuff).collect(Collectors.toList()).subList(1, candidateStuff.length);
//            Candidate c = new Candidate(id, cs);
//            candidates.add(c);
//        }
//
////        candidates.forEach(c -> pw.println(c.getCandidateSkills()));
////        pw.println(requiredSkills);
//        candidates.stream().sorted(Comparator.comparing(c -> getSkillCount((Candidate) c, requiredSkills)).reversed()).forEach(c-> pw.println(c.toString(getSkillCount(c, requiredSkills))));
//
//        pw.flush();
//    }
//
//    public static long getSkillCount(Candidate c, List<String> requiredSkills){
//        return  c.getCandidateSkills().stream().distinct().filter(requiredSkills::contains).count();
//    }
//}
//
//
//public class SkillsMatcherTest {
//
//    public static void wtf(Scanner in) throws FileNotFoundException {
//        PrintWriter pw = new PrintWriter(new FileOutputStream("input.txt"));
//        while (in.hasNextLine()) {
//            pw.println(in.nextLine());
//        }
//        pw.flush();
//        pw.close();
//        in.close();
//    }
//
//    public static void main(String[] args) throws IOException {
//
//        Scanner sc = new Scanner(System.in);
//
//
//        List<String> required = Arrays.stream(sc.nextLine().split(";"))
//                .collect(Collectors.toList());
//
//
//        wtf(sc);
//
//        SkillsMatcher matcher = new SkillsMatcher(required);
//
//
//        matcher.evaluateCandidates(new FileInputStream("input.txt"), System.out);
//    }
//}
