package Ispitni.vtorKolokvium.Vezbi.Exercise12;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class CosineSimilarityCalculator {
    public static double cosineSimilarity (Collection<Integer> c1, Collection<Integer> c2) {
        int [] array1;
        int [] array2;
        array1 = c1.stream().mapToInt(i -> i).toArray();
        array2 = c2.stream().mapToInt(i -> i).toArray();
        double up = 0.0;
        double down1=0, down2=0;

        for (int i=0;i<c1.size();i++) {
            up+=(array1[i] * array2[i]);
        }

        for (int i=0;i<c1.size();i++) {
            down1+=(array1[i]*array1[i]);
        }

        for (int i=0;i<c1.size();i++) {
            down2+=(array2[i]*array2[i]);
        }

        return up/(Math.sqrt(down1)*Math.sqrt(down2));
    }
}

class TextProcessor {
    private final List<String> texts;                        // original lines, needed for mostSimilarTexts
    private final List<Map<String, Integer>> textFrequencies; // word -> count, one map per text
    private final Map<String, Integer> corpus;                // word -> count in all texts, sorted by word

    public TextProcessor() {
        texts = new ArrayList<>();
        textFrequencies = new ArrayList<>();
        corpus = new TreeMap<>();
    }

    public void readText(InputStream is) {
        new BufferedReader(new InputStreamReader(is)).lines().forEach(this::addText);
    }

    private void addText(String line) {
        Map<String, Integer> frequencies = new HashMap<>();

        // A line such as "\" In fact" starts with a space once the quote is removed,
        // so split returns an empty first word. The expected output counts that word.
        String[] words = line.replaceAll("[^A-Za-z\\s]", "").toLowerCase().split("\\s+");
        for (String word : words) {
            frequencies.merge(word, 1, Integer::sum);
            corpus.merge(word, 1, Integer::sum);
        }

        texts.add(line);
        textFrequencies.add(frequencies);
    }

    // Built only after everything is read, because the length depends on the words in all texts.
    private List<List<Integer>> getVectors() {
        return textFrequencies.stream()
                .map(frequencies -> corpus.keySet().stream()
                        .map(word -> frequencies.getOrDefault(word, 0))
                        .collect(Collectors.toList()))
                .collect(Collectors.toList());
    }

    public void printTextsVectors(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        getVectors().forEach(pw::println);
        pw.flush();
    }

    public void printCorpus(OutputStream os, int n, boolean ascending) {
        PrintWriter pw = new PrintWriter(os);

        Comparator<Map.Entry<String, Integer>> byFrequency = Map.Entry.comparingByValue();
        if (!ascending) {
            byFrequency = byFrequency.reversed();
        }

        // sorted() is stable, so words with equal frequency stay in the TreeMap's alphabetical order
        corpus.entrySet().stream()
                .sorted(byFrequency)
                .limit(n)
                .forEach(e -> pw.println(String.format("%s : %d", e.getKey(), e.getValue())));
        pw.flush();
    }

    public void mostSimilarTexts(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        List<List<Integer>> vectors = getVectors();

        double maxSimilarity = -1;
        int first = -1;
        int second = -1;

        for (int i = 0; i < vectors.size(); i++) {
            for (int j = i + 1; j < vectors.size(); j++) {
                double similarity = CosineSimilarityCalculator.cosineSimilarity(vectors.get(i), vectors.get(j));
                if (similarity > maxSimilarity) {
                    maxSimilarity = similarity;
                    first = i;
                    second = j;
                }
            }
        }

        if (first != -1) {
            pw.println(texts.get(first));
            pw.println(texts.get(second));
            pw.println(String.format("%.10f", maxSimilarity));
        }
        pw.flush();
    }
}

public class TextProcessorTest {

    public static void main(String[] args) {
        TextProcessor textProcessor = new TextProcessor();

        textProcessor.readText(System.in);

        System.out.println("===PRINT VECTORS===");
        textProcessor.printTextsVectors(System.out);

        System.out.println("PRINT FIRST 20 WORDS SORTED ASCENDING BY FREQUENCY ");
        textProcessor.printCorpus(System.out,  20, true);

        System.out.println("PRINT FIRST 20 WORDS SORTED DESCENDING BY FREQUENCY");
        textProcessor.printCorpus(System.out, 20, false);

        System.out.println("===MOST SIMILAR TEXTS===");
        textProcessor.mostSimilarTexts(System.out);
    }
}