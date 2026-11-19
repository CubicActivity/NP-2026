//// package Kolokvium.prvKolokvium;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//
//class Category{
//    private String category;
//
//    public Category(String category) {
//        this.category = category;
//    }
//
//    public String getCategory() {
//        return category;
//    }
//
//    public void setCategory(String category) {
//        this.category = category;
//    }
//}
//
//abstract class NewsItem{
//    private String title;
//    private Date date;
//    private Category category;
//
//    public NewsItem(String title, Date date, Category category) {
//        this.title = title;
//        this.date = date;
//        this.category = category;
//    }
//
//    public abstract String getTeaser();
//
//    public String getTitle() {
//        return title;
//    }
//
//    public void setTitle(String title) {
//        this.title = title;
//    }
//
//    public Date getDate() {
//        return date;
//    }
//
//    public void setDate(Date date) {
//        this.date = date;
//    }
//
//    public Category getCategory() {
//        return category;
//    }
//
//    public void setCategory(Category category) {
//        this.category = category;
//    }
//}
//
//
//class TextNewsItem extends NewsItem {
//    private String description;
//
//    public TextNewsItem(String title, Date date, Category category, String description) {
//        super(title, date, category);
//        this.description = description;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    @Override
//    public String getTeaser() {
//        // Calculate minutes passed from date to now (or use appropriate time difference)
//        long diffMinutes = (new Date().getTime() - getDate().getTime()) / (1000 * 60);
//        String shortDesc = description.length() > 80 ? description.substring(0, 80) : description;
//        return String.format("%s\n%d\n%s\n", getTitle(), diffMinutes, shortDesc);
//    }
//}
//
//class MediaNewsItem extends NewsItem {
//    private String url;
//    private int views;
//
//    public MediaNewsItem(String title, Date date, Category category, String url, int views) {
//        super(title, date, category);
//        this.url = url;
//        this.views = views;
//    }
//
//    public String getUrl() {
//        return url;
//    }
//
//    public void setUrl(String url) {
//        this.url = url;
//    }
//
//    public int getViews() {
//        return views;
//    }
//
//    public void setViews(int views) {
//        this.views = views;
//    }
//
//    @Override
//    public String getTeaser() {
//        long diffMinutes = (new Date().getTime() - getDate().getTime()) / (1000 * 60);
//        return String.format("%s\n%d\n%s\n%d\n", getTitle(), diffMinutes, url, views);
//    }
//}
//
//class FrontPage {
//    private List<NewsItem> news;
//    private List<Category> categories;
//
//    public FrontPage(Category[] categories) {
//        this.news = new ArrayList<>();
//        this.categories = new ArrayList<>(Arrays.asList(categories));
//    }
//
//    public void addNewsItem(NewsItem newsItem) {
//        news.add(newsItem);
//        boolean exists = categories.stream()
//                .anyMatch(c -> c.getCategory().equals(newsItem.getCategory().getCategory()));
//        if (!exists) {
//            categories.add(newsItem.getCategory());
//        }
//    }
//
//    public List<NewsItem> listByCategory(Category category) {
//        return news.stream()
//                .filter(n -> n.getCategory().getCategory().equals(category.getCategory()))
//                .collect(Collectors.toList());
//    }
//
//    public List<NewsItem> listByCategoryName(String categoryName) throws CategoryNotFoundException {
//        boolean exists = categories.stream()
//                .anyMatch(c -> c.getCategory().equals(categoryName));
//        if (!exists) {
//            throw new CategoryNotFoundException(categoryName);
//        }
//        return news.stream()
//                .filter(n -> n.getCategory().getCategory().equals(categoryName))
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public String toString() {
//        // Fix: Use joining("") instead of .toString() on the list to avoid [ ] and commas
//        return news.stream()
//                .map(NewsItem::getTeaser)
//                .collect(Collectors.joining(""));
//    }
//
//    public List<NewsItem> getNews() {
//        return news;
//    }
//
//    public void setNews(List<NewsItem> news) {
//        this.news = news;
//    }
//
//    public List<Category> getCategories() {
//        return categories;
//    }
//
//    public void setCategories(List<Category> categories) {
//        this.categories = categories;
//    }
//}
//
//class CategoryNotFoundException extends Exception {
//    public CategoryNotFoundException(String category) {
//        super(String.format("Category %s was not found", category));
//    }
//}
//
//public
//class FrontPageTest {
//    public static void main(String[] args) {
//        // Reading
//        Scanner scanner = new Scanner(System.in);
//        String line = scanner.nextLine();
//        String[] parts = line.split(" ");
//        Category[] categories = new Category[parts.length];
//        for (int i = 0; i < categories.length; ++i) {
//            categories[i] = new Category(parts[i]);
//        }
//        int n = scanner.nextInt();
//        scanner.nextLine();
//        FrontPage frontPage = new FrontPage(categories);
//        Calendar cal = Calendar.getInstance();
//        for (int i = 0; i < n; ++i) {
//            String title = scanner.nextLine();
//            cal = Calendar.getInstance();
//            int min = scanner.nextInt();
//            cal.add(Calendar.MINUTE, -min);
//            Date date = cal.getTime();
//            scanner.nextLine();
//            String text = scanner.nextLine();
//            int categoryIndex = scanner.nextInt();
//            scanner.nextLine();
//            TextNewsItem tni = new TextNewsItem(title, date, categories[categoryIndex], text);
//            frontPage.addNewsItem(tni);
//        }
//
//        n = scanner.nextInt();
//        scanner.nextLine();
//        for (int i = 0; i < n; ++i) {
//            String title = scanner.nextLine();
//            int min = scanner.nextInt();
//            cal = Calendar.getInstance();
//            cal.add(Calendar.MINUTE, -min);
//            scanner.nextLine();
//            Date date = cal.getTime();
//            String url = scanner.nextLine();
//            int views = scanner.nextInt();
//            scanner.nextLine();
//            int categoryIndex = scanner.nextInt();
//            scanner.nextLine();
//            MediaNewsItem mni = new MediaNewsItem(title, date, categories[categoryIndex], url, views);
//            frontPage.addNewsItem(mni);
//        }
//        // Execution
//        String category = scanner.nextLine();
//        System.out.println(frontPage);
//        for(Category c : categories) {
//            System.out.println(frontPage.listByCategory(c).size());
//        }
//        try {
//            System.out.println(frontPage.listByCategoryName(category).size());
//        } catch(CategoryNotFoundException e) {
//            System.out.println(e.getMessage());
//        }
//    }
//}
//
//
//// Vasiot kod ovde