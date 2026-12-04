/*
public class Lab5Task2 {
    private static final Feed feed = new Feed();

    private static String rest(String[] p, int from) {
        return String.join(" ", java.util.Arrays.copyOfRange(p, from, p.length));
    }

    private static void run(String[] p) {
        switch (p[0]) {
            case "POST":
                System.out.println("Added: " + feed.addPost(new Post(p[1], p[2], rest(p, 3))));
                break;
            case "FIND": {
                Post post = feed.findById(p[1]);
                System.out.println(post == null ? "Not found" : post.toString());
                break;
            }
            case "TAGS": {
                Post post = feed.findById(p[1]);
                System.out.println(post == null ? "Not found" : "Tags of " + p[1] + ": " + post.getHashtags());
                break;
            }
            case "CLEAR_TAGS":
                try {
                    feed.findById(p[1]).getHashtags().clear();
                } catch (UnsupportedOperationException e) {
                    // an unmodifiable result is also fine
                }
                System.out.println("Cleared copy");
                break;
            case "REMOVE":
                System.out.println("Removed: " + feed.removePost(p[1]));
                break;
            case "SIZE":
                System.out.println("Size: " + feed.size());
                break;
            case "AUTHORS":
                System.out.println("Authors: " + feed.getAuthors());
                break;
            case "CLEAR_AUTHORS":
                try {
                    feed.getAuthors().clear();
                } catch (UnsupportedOperationException e) {
                    // an unmodifiable result is also fine
                }
                System.out.println("Cleared copy");
                break;
            case "BY":
                System.out.println("Posts by " + p[1] + ": " + feed.postsBy(p[1]));
                break;
            case "TAG_COUNTS":
                System.out.println("Tag counts: " + feed.tagCounts());
                break;
            case "WITH_TAG":
                System.out.println("Posts with #" + p[1] + ": " + feed.postsWithTag(p[1]));
                break;
            case "CLEAR_WITH_TAG":
                try {
                    feed.postsWithTag(p[1]).clear();
                } catch (UnsupportedOperationException e) {
                    // an unmodifiable result is also fine
                }
                System.out.println("Cleared copy");
                break;
            case "FOLLOW":
                System.out.println("Followed: " + feed.follow(p[1], p[2]));
                break;
            case "UNFOLLOW":
                System.out.println("Unfollowed: " + feed.unfollow(p[1], p[2]));
                break;
            case "FOLLOWING":
                System.out.println(p[1] + " follows: " + feed.getFollowing(p[1]));
                break;
            case "CLEAR_FOLLOWING":
                try {
                    feed.getFollowing(p[1]).clear();
                } catch (UnsupportedOperationException e) {
                    // an unmodifiable result is also fine
                }
                System.out.println("Cleared copy");
                break;
            case "FOLLOWERS":
                System.out.println("Followers of " + p[1] + ": " + feed.getFollowers(p[1]));
                break;
            case "MUTUAL":
                System.out.println("Mutual of " + p[1] + ": " + feed.mutualFollows(p[1]));
                break;
            case "FEED":
                System.out.println("Feed for " + p[1] + ": " + feed.feedFor(p[1]));
                break;
            case "TRENDING":
                System.out.println("Trending: " + feed.trending(Integer.parseInt(p[1])));
                break;
            default:
                System.out.println("Unknown command");
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            if (p[0].equals("END")) break;
            run(p);
        }
    }
}
*/

package Lab_exercises.Lab5B;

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
    Map<String, List<String>> followers; // username has followers
    Map<String, List<String>> following; // username has following

    public Feed() {
        this.postMap = new HashMap<>();
        this.followers = new HashMap<>();
        this.following = new HashMap<>();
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

    public boolean follow(String user, String other) {
        // TODO
        // user starts following other and returns true
        if(user.equals(other)) return false;
        if(following.get(user) != null && following.get(user).contains(other) ) return false; // nemora i followers

        if(following.get(user) == null) following.put(user, new ArrayList<String>());
        following.get(user).add(other);

        if(followers.get(other) == null) followers.put(other, new ArrayList<String>());
        followers.get(other).add(user);

        return true;
    }

    public boolean unfollow(String user, String other) {
        // TODO
        if(following.get(user) == null || followers.get(other) == null) return false;
        if(!following.get(user).contains(other)) return false;

        following.get(user).remove(other);
        followers.get(other).remove(user);
        return true;
    }

    public Set<String> getFollowing(String user) {
        // TODO
        if(following.get(user) == null) return new TreeSet<>();

        Set<String> f = new TreeSet<>(following.get(user));
        return f;
    }

    public Set<String> getFollowers(String user) {
        // TODO
        if(followers.get(user) == null) return new TreeSet<>();
        Set<String> f = new TreeSet<>(followers.get(user));

        return f;
    }

    public Set<String> mutualFollows(String user) {
        // TODO
        Set<String> followBacked = new TreeSet<>();

        if(following.get(user) == null) return followBacked;

        for(String other : following.get(user)){ // for each follower for user
            // check if theyre also following the user

            if(following.get(other) != null && following.get(other).contains(user)) followBacked.add(other);
        }

        return followBacked;
    }

    public Set<String> feedFor(String user) {
        // TODO
        //returns the IDs of the posts by the users that user follows treeset
        Set<String> postIds = new TreeSet<>();

        if(following.get(user) == null) return postIds;

        following.get(user).forEach(s -> {
            Set<String> pids = postMap.values().stream().filter(p -> p.getAuthor().equals(s)).map(Post::getId).collect(Collectors.toSet());
            postIds.addAll(pids);
        });

        return postIds;
    }

    public List<String> trending(int n) {
        // TODO
        //returns the most popular hashtags: at most n hashtags,
        // ordered by the number of posts they appear in
        // (the ones with the most posts first)

        // hashtag and sorted by # of posts it apppears in
        Map <String, Integer> hashtagAppearance= new TreeMap<>();


        postMap.values().forEach(p -> { // foreach post
            for(String tag : p.getHashtags()){ // for each hashtag in that post
                if(hashtagAppearance.get(tag) == null) hashtagAppearance.put(tag, 1); // if hashtag isnt counted, set to 1
                hashtagAppearance.put(tag, hashtagAppearance.get(tag)+1); // else just increment
            }
        });

        // are they sorted??

        List<String> mostPopular = hashtagAppearance.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).limit(n).map(Map.Entry::getKey).collect(Collectors.toList());


        return mostPopular;
    }

}