package com.meallab.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meallab.model.Meal;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Κλάση που διαχειρίζεται την επικοινωνία με το TheMealDB API.
 * Εκτελεί τα HTTP Requests και επιστρέφει λίστες από αντικείμενα Meal.
 */
public class MealApiClient {
    private static final String API_URL = "https://www.themealdb.com/api/json/v1/1/";
    private final ObjectMapper mapper = new ObjectMapper(); // Μετατρέπει JSON -> Java Objects

    // Αναζήτηση με βάση το όνομα (search.php)
    public List<Meal> searchMealsByName(String name) throws Exception {
        return fetchMeals(API_URL + "search.php?s=" + name.replace(" ", "%20"));
    }

    // Αναζήτηση με βάση το συστατικό (filter.php)
    public List<Meal> searchMealsByIngredient(String ingredient) throws Exception {
        return fetchMeals(API_URL + "filter.php?i=" + ingredient.replace(" ", "%20"));
    }

    // Λήψη τυχαίας συνταγής (random.php)
    public Meal getRandomMeal() throws Exception {
        List<Meal> meals = fetchMeals(API_URL + "random.php");
        return (meals != null && !meals.isEmpty()) ? meals.get(0) : null;
    }

    // Λήψη συνταγής με βάση το ID (lookup.php)
    public Meal getMealById(String id) throws Exception {
        List<Meal> meals = fetchMeals(API_URL + "lookup.php?i=" + id);
        return (meals != null && !meals.isEmpty()) ? meals.get(0) : null;
    }

    /**
     * Η κεντρική μέθοδος που εκτελεί το HTTP Request.
     * 1. Συνδέεται στο URL.
     * 2. Κατεβάζει τα δεδομένα.
     * 3. Χρησιμοποιεί τον Jackson mapper για να φτιάξει λίστα από Meal objects.
     */
    private List<Meal> fetchMeals(String urlStr) throws Exception {
        URL url = URI.create(urlStr).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0"); // Προσομοίωση browser
        conn.connect();

        if (conn.getResponseCode() != 200) return new ArrayList<>();

        // Ανάγνωση JSON
        JsonNode root = mapper.readTree(conn.getInputStream());
        JsonNode mealsNode = root.get("meals");
        if (mealsNode == null || mealsNode.isNull()) return new ArrayList<>();

        List<Meal> meals = new ArrayList<>();
        if (mealsNode.isArray()) {
            for (JsonNode node : mealsNode) meals.add(mapper.treeToValue(node, Meal.class));
        }
        return meals;
    }
}