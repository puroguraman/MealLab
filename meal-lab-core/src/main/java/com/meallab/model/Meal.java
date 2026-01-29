package com.meallab.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects; // Απαραίτητο για τη σωστή σύγκριση αντικειμένων

/**
 * Κλάση Μοντέλου (POJO) που αντιπροσωπεύει μια Συνταγή (Meal).
 * Χρησιμοποιείται για να αποθηκεύουμε τα δεδομένα που λαμβάνουμε από το API.
 * Οι annotation του Jackson (@JsonProperty) αντιστοιχίζουν τα πεδία JSON σε μεταβλητές Java.
 */
@JsonIgnoreProperties(ignoreUnknown = true) // Αγνοούμε πεδία του JSON που δεν χρειαζόμαστε στην εφαρμογή μας
public class Meal {
    
    // --- Αντιστοίχιση πεδίων JSON σε μεταβλητές Java ---
    @JsonProperty("idMeal") private String id;
    @JsonProperty("strMeal") private String name;
    @JsonProperty("strCategory") private String category;
    @JsonProperty("strArea") private String area;
    @JsonProperty("strInstructions") private String instructions;
    @JsonProperty("strMealThumb") private String thumb;
    @JsonProperty("strYoutube") private String youtube;
    @JsonProperty("strSource") private String source;

    // Χάρτης (Map) για να αποθηκεύουμε δυναμικά πεδία (π.χ. υλικά strIngredient1...20)
    private Map<String, Object> otherFields = new HashMap<>();

    // --- Getters: Μέθοδοι για να διαβάζουμε τις τιμές των πεδίων ---
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getArea() { return area; }
    public String getInstructions() { return instructions; }
    public String getThumb() { return thumb; }
    public String getYoutube() { return youtube; }
    public String getSource() { return source; }

    /**
     * Αυτή η ειδική μέθοδος "πιάνει" οποιοδήποτε πεδίο JSON δεν έχει δηλωθεί ρητά παραπάνω.
     * Είναι απαραίτητη για να μαζέψουμε τα 20 διαφορετικά πεδία υλικών και δοσολογιών.
     */
    @JsonAnySetter
    public void setOtherField(String key, Object value) {
        otherFields.put(key, value);
    }

    /**
     * Βοηθητική μέθοδος που επεξεργάζεται τα δυναμικά πεδία.
     * Ενώνει το Υλικό (Ingredient) με τη Δοσολογία (Measure) σε μία εύχρηστη λίστα (List<String>).
     * Φιλτράρει τα κενά ή null πεδία.
     */
    public List<String> getIngredientsWithMeasures() {
        List<String> list = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            String ing = (String) otherFields.get("strIngredient" + i);
            String measure = (String) otherFields.get("strMeasure" + i);
            
            // Προσθέτουμε στη λίστα μόνο αν υπάρχει πραγματικό υλικό
            if (ing != null && !ing.trim().isEmpty()) {
                // Αν υπάρχει και δοσολογία, τα ενώνουμε. Αλλιώς βάζουμε μόνο το υλικό.
                list.add((measure != null && !measure.trim().isEmpty()) ? measure + " " + ing : ing);
            }
        }
        return list;
    }

    /**
     * Επιστρέφει το όνομα της συνταγής. 
     * Χρησιμοποιείται αυτόματα από τα Swing Components (π.χ. JList) για την εμφάνιση του αντικειμένου.
     */
    @Override
    public String toString() {
        return name; 
    }

    // --- ΣΗΜΑΝΤΙΚΟ: Μέθοδοι για σωστή λειτουργία των Λιστών (Remove/Contains) ---

    /**
     * Καθορίζει πότε δύο αντικείμενα Meal θεωρούνται "ίσα".
     * Λέμε στη Java ότι δύο συνταγές είναι ίδιες αν έχουν το ίδιο ID, 
     * ανεξάρτητα από το αν είναι διαφορετικά αντικείμενα στη μνήμη.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Meal meal = (Meal) o;
        return Objects.equals(id, meal.id); // Σύγκριση βάσει μοναδικού ID
    }

    /**
     * Απαραίτητο συμπλήρωμα της equals(). 
     * Επιστρέφει έναν μοναδικό αριθμό (hash) βάσει του ID.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}