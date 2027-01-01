package Ispitni.vtorKolokvium.Vezbi.Exercise13;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class WordVectors {
    private static final int VECTOR_SIZE = 5;
    private static final List<Integer> NEUTRAL = Collections.nCopies(VECTOR_SIZE, 5);

    private final Map<String, List<Integer>> vectorsByWord;
    private List<List<Integer>> textVectors; // one vector per word of the text, in order

    public WordVectors(String[] words, List<List<Integer>> vectors) {
        vectorsByWord = new HashMap<>();
        for (int i = 0; i < words.length; i++) {
            vectorsByWord.put(words[i], vectors.get(i));
        }
        textVectors = new ArrayList<>();
    }

    public void readWords(List<String> words) {
        textVectors = words.stream()
                .map(word -> vectorsByWord.getOrDefault(word, NEUTRAL))
                .collect(Collectors.toList());
    }

    public List<Integer> slidingWindow(int n) {
        // m words give m - n + 1 windows; if n > m the range is empty and so is the result
        return IntStream.rangeClosed(0, textVectors.size() - n)
                .mapToObj(start -> maxOfSum(textVectors.subList(start, start + n)))
                .collect(Collectors.toList());
    }
    private static int maxOfSum(List<List<Integer>> window) {
        return IntStream.range(0, VECTOR_SIZE)
                .map(i -> window.stream().mapToInt(vector -> vector.get(i)).sum())
                .max()
                .getAsInt();
    }
}

public class WordVectorsTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine();
        String[] words = new String[n];
        List<List<Integer>> vectors = new ArrayList<>(n);
        for (int i = 0; i < n; ++i) {
            String line = scanner.nextLine();
            String[] parts = line.split("\\s+");
            words[i] = parts[0];
            List<Integer> vector = Arrays.stream(parts[1].split(":"))
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            vectors.add(vector);
        }
        n = scanner.nextInt();
        scanner.nextLine();
        List<String> wordsList = new ArrayList<>(n);
        for (int i = 0; i < n; ++i) {
            wordsList.add(scanner.nextLine());
        }
        WordVectors wordVectors = new WordVectors(words, vectors);
        wordVectors.readWords(wordsList);
        n = scanner.nextInt();
        List<Integer> result = wordVectors.slidingWindow(n);
        System.out.println(result.stream()
                .map(Object::toString)
                .collect(Collectors.joining(",")));
        scanner.close();
    }
}