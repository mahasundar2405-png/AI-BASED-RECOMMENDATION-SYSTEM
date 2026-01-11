
import java.util.*;

public class RecommendationSystem {

    static Map<String, Map<String, Integer>> userRatings = new HashMap<>();

    public static void main(String[] args) {

        // -------- SAMPLE USER DATA --------
        addRating("User1", "Mobile", 5);
        addRating("User1", "Laptop", 3);
        addRating("User1", "Headphones", 4);

        addRating("User2", "Mobile", 4);
        addRating("User2", "Laptop", 5);
        addRating("User2", "Camera", 5);

        addRating("User3", "Mobile", 3);
        addRating("User3", "Camera", 4);
        addRating("User3", "SmartWatch", 2);

        // Recommendation
        String recommendedProduct = recommend("User1");

        // -------- EXACTLY 4 LINES OUTPUT --------
        System.out.println("AI BASED RECOMMENDATION SYSTEM");
        System.out.println("Target User : User1");
        System.out.println("Recommended Product : " + recommendedProduct);
        System.out.println("Algorithm Used : Collaborative Filtering");
    }

    static void addRating(String user, String product, int rating) {
        userRatings.putIfAbsent(user, new HashMap<>());
        userRatings.get(user).put(product, rating);
    }

    static String recommend(String targetUser) {

        Map<String, Double> scores = new HashMap<>();

        for (String otherUser : userRatings.keySet()) {
            if (!otherUser.equals(targetUser)) {

                double similarity = cosineSimilarity(
                        userRatings.get(targetUser),
                        userRatings.get(otherUser));

                for (String product : userRatings.get(otherUser).keySet()) {
                    if (!userRatings.get(targetUser).containsKey(product)) {
                        scores.put(product,
                                scores.getOrDefault(product, 0.0)
                                        + similarity * userRatings.get(otherUser).get(product));
                    }
                }
            }
        }

        // Return only TOP 1 recommendation
        return scores.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();
    }

    static double cosineSimilarity(Map<String, Integer> u1,
                                   Map<String, Integer> u2) {

        double dot = 0, normA = 0, normB = 0;

        for (String key : u1.keySet()) {
            if (u2.containsKey(key)) {
                dot += u1.get(key) * u2.get(key);
            }
            normA += Math.pow(u1.get(key), 2);
        }

        for (int val : u2.values()) {
            normB += Math.pow(val, 2);
        }

        return (normA == 0 || normB == 0)
                ? 0
                : dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
