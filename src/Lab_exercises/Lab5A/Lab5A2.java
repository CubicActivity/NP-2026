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