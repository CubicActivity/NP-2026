import java.util.*;
import java.util.stream.Collectors;

class Post {
    // TODO: fields for the post's data
    private String id;
    private String author;
    private String text;

    public Post(String id, String author, String text) {
        // TODO
        this.id=id;
        this.author=author;
        this.text=text;
    }

    public String getId() {
        // TODO
        return id;
    }

    public String getAuthor() {
        // TODO
        return author;
    }

    public String getText() {
        // TODO
        return text;
    }

    public Set<String> getHashtags() {
        // TODO
        String [] parts = text.split(" ");

        Set<String> tags = new TreeSet<>();

        for(int i = 0; i < parts.length; i++){
            if(parts[i].contains("#") && parts[i].length()>1) tags.add(parts[i].trim().toLowerCase().substring(1, parts[i].length()));
        }

        return tags;
    }

    @Override
    public String toString() {
        // TODO: ID @author: text
        return String.format("%s @%s: %s", id, author, text);
    }
}

class Feed {
    // TODO: choose a collection for the posts
    Map<String, Post> postMap;

    public Feed() {
        this.postMap = new HashMap<>();
    }

    public boolean addPost(Post post) {
        // TODO
        if (postMap.get(post.getId()) != null) return false;

        postMap.put(post.getId(), post);
        return true;
    }

    public Post findById(String id) {
        // TODO
        return postMap.get(id);
    }

    public boolean removePost(String id) {
        // TODO
        if (postMap.get(id) == null) return false;
        postMap.remove(id);
        return true;
    }

    public int size() {
        // TODO
        return postMap.size();
    }

    public Set<String> getAuthors() {
        // TODO
        return postMap.values().stream().map(Post::getAuthor).collect(Collectors.toCollection(TreeSet::new));
    }

    public Set<String> postsBy(String author) {
        // TODO
        return postMap.values().stream().filter(p -> p.getAuthor().equals(author)).map(Post::getId).collect(Collectors.toCollection(TreeSet::new));
    }

    public Map<String, Integer> tagCounts() {
        // TODO
        return postMap.values().stream().flatMap(p -> p.getHashtags().stream()).collect(Collectors.toMap(tag -> tag, tag -> 1, Integer::sum, TreeMap::new));
    }

    public Set<String> postsWithTag(String tag) {
        // TODO
        return postMap.values().stream().filter(p -> p.getHashtags().contains(tag.toLowerCase())).map(Post::getId).collect(Collectors.toCollection(TreeSet::new));
    }
}

// Kviz B preparation

//import java.util.*;
//import java.util.stream.Collectors;
//
//class Post {
//    // TODO: fields for the post's data
//    private String id;
//    private String author;
//    private String text;
//
//    public Post(String id, String author, String text) {
//        // TODO
//        this.id=id;
//        this.author=author;
//        this.text=text;
//    }
//
//    public String getId() {
//        // TODO
//        return id;
//    }
//
//    public String getAuthor() {
//        // TODO
//        return author;
//    }
//
//    public String getText() {
//        // TODO
//        return text;
//    }
//
//    public Set<String> getHashtags() {
//        // TODO
//        String [] parts = text.split(" ");
//
//        Set<String> tags = new TreeSet<>();
//
//        for(int i = 0; i < parts.length; i++){
//            if(parts[i].contains("#") && parts[i].length()>1) tags.add(parts[i].trim().toLowerCase().substring(1, parts[i].length()));
//        }
//
//        return tags;
//    }
//
//    @Override
//    public String toString() {
//        // TODO: ID @author: text
//        return String.format("%s @%s: %s", id, author, text);
//    }
//}
//
//class Feed {
//    // TODO: choose a collection for the posts
//    Map<String, Post> postMap;
//
//    Map<String, Set<String>> following;
//    Map<String, Set<String>> followers;
//
//    public Feed() {
//        this.postMap = new HashMap<>();
//        this.following = new HashMap<>();
//        this.followers = new HashMap<>();
//    }
//
//    public boolean addPost(Post post) {
//        // TODO
//        if (postMap.get(post.getId()) != null) return false;
//
//        postMap.put(post.getId(), post);
//        return true;
//    }
//
//    public Post findById(String id) {
//        // TODO
//        return postMap.get(id);
//    }
//
//    public boolean removePost(String id) {
//        // TODO
//        if (postMap.get(id) == null) return false;
//        postMap.remove(id);
//        return true;
//    }
//
//    public int size() {
//        // TODO
//        return postMap.size();
//    }
//
//    public Set<String> getAuthors() {
//        // TODO
//        return postMap.values().stream().map(Post::getAuthor).collect(Collectors.toCollection(TreeSet::new));
//    }
//
//    public Set<String> postsBy(String author) {
//        // TODO
//        return postMap.values().stream().filter(p -> p.getAuthor().equals(author)).map(Post::getId).collect(Collectors.toCollection(TreeSet::new));
//    }
//
//    public Map<String, Integer> tagCounts() {
//        // TODO
//        return postMap.values().stream().flatMap(p -> p.getHashtags().stream()).collect(Collectors.toMap(tag -> tag, tag -> 1, Integer::sum, TreeMap::new));
//    }
//
//    public Set<String> postsWithTag(String tag) {
//        // TODO
//        return postMap.values().stream().filter(p -> p.getHashtags().contains(tag.toLowerCase())).map(Post::getId).collect(Collectors.toCollection(TreeSet::new));
//    }
//
//    public boolean follow(String user, String target){
//        if(user.equals(target)) return false;
//        if(following.get(user) == null) following.put(user, new TreeSet<>());
//        boolean added = following.get(user).add(target);
//
//        if(added){
//            if(followers.get(target) == null) followers.put(target, new TreeSet<>());
//            followers.get(target).add(user);
//        }
//        return added;
//    }
//
//    public boolean unfollow(String user, String target){
//        if(following.get(user) == null) return false;
//        boolean removed = following.get(user).remove(target);
//
//        if(removed) followers.get(target).remove(user);
//        return removed;
//    }
//
//    public Set<String> getFollowing(String user){
//        if(following.get(user) == null) return new TreeSet<>();
//        return new TreeSet<>(following.get(user));
//    }
//
//    public Set<String> getFollowers(String user){
//        if(followers.get(user) == null) return new TreeSet<>();
//        return new TreeSet<>(followers.get(user));
//    }
//
//    public Set<String> mutualFollowers(String user){
//        Set<String> result = getFollowing(user);
//        result.retainAll(getFollowers(user));
//
//        return result;
//    }
//
//    public List<String> trendingHashtags(int n){
//        Map<String, Integer> counts = tagCounts();
//        List<String> tags = new ArrayList<>(counts.keySet());
//
//        tags.sort((a, b) -> counts.get(b) - counts.get(a));
//
//        if(tags.size() > n) return new ArrayList<>(tags.subList(0, n));
//        return tags;
//    }
//
//    public List<Post> feedFor(String user){
//        List<Post> result = new ArrayList<>();
//        if(following.get(user) == null) return result;
//
//        for(Post p : postMap.values()){
//            if(following.get(user).contains(p.getAuthor())){
//                result.add(p);
//            }
//        }
//
//        result.sort(Comparator.comparing(Post::getId));
//        return result;
//    }
//
//}
// Kviz A