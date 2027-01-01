package Ispitni.vtorKolokvium.Vezbi.Exercise24;

import java.util.*;
import java.util.stream.Collectors;

public class MoviesTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MoviesList moviesList = new MoviesList();
        int n = scanner.nextInt();
        scanner.nextLine();
        for (int i = 0; i < n; ++i) {
            String title = scanner.nextLine();
            int x = scanner.nextInt();
            int[] ratings = new int[x];
            for (int j = 0; j < x; ++j) {
                ratings[j] = scanner.nextInt();
            }
            scanner.nextLine();
            moviesList.addMovie(title, ratings);
        }
        scanner.close();
        List<Movie> movies = moviesList.top10ByAvgRating();
        System.out.println("=== TOP 10 BY AVERAGE RATING ===");
        for (Movie movie : movies) {
            System.out.println(movie);
        }
        movies = moviesList.top10ByRatingCoef();
        System.out.println("=== TOP 10 BY RATING COEFFICIENT ===");
        for (Movie movie : movies) {
            System.out.println(movie);
        }
    }
}

class Movie {
    private final String title;
    private final int[] ratings;
    private final double averageRating;

    public Movie(String title, int[] ratings) {
        this.title = title;
        this.ratings = ratings;
        this.averageRating = Arrays.stream(ratings).average().orElse(0);
    }

    public String getTitle() {
        return title;
    }

    public int getRatingsCount() {
        return ratings.length;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public double getRatingCoef(int maxRatings) {
        return averageRating * ratings.length / maxRatings;
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f) of %d ratings", title, averageRating, ratings.length);
    }
}

class MoviesList {
    private final List<Movie> movies = new ArrayList<>();

    public void addMovie(String title, int[] ratings) {
        movies.add(new Movie(title, ratings));
    }

    public List<Movie> top10ByAvgRating() {
        return top10(Comparator.comparingDouble(Movie::getAverageRating));
    }

    public List<Movie> top10ByRatingCoef() {
        int maxRatings = movies.stream().mapToInt(Movie::getRatingsCount).max().orElse(1);
        return top10(Comparator.comparingDouble(movie -> movie.getRatingCoef(maxRatings)));
    }

    private List<Movie> top10(Comparator<Movie> comparator) {
        return movies.stream()
                .sorted(comparator.reversed().thenComparing(Movie::getTitle))
                .limit(10)
                .collect(Collectors.toList());
    }
}