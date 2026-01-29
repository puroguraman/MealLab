package com.meallab.api;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import com.meallab.model.Meal;

/**
 * Κλάση ελέγχου (Unit Test) για το MealApiClient.
 * Ελέγχει αν η σύνδεση με το API λειτουργεί σωστά και αν τα δεδομένα επιστρέφονται όπως αναμένεται.
 * Χρησιμοποιεί το JUnit 5.
 */
class MealApiClientTest {

    private MealApiClient apiClient;

    /**
     * Εκτελείται ΠΡΙΝ από κάθε @Test.
     * Δημιουργεί ένα νέο "καθαρό" αντικείμενο apiClient για κάθε δοκιμή.
     */
    @BeforeEach
    void setUp() {
        apiClient = new MealApiClient();
    }

    /**
     * Έλεγχος της αναζήτησης με Όνομα (Search by Name).
     * Δοκιμάζουμε με τη λέξη "Arrabiata".
     */
    @Test
    void testSearchByName() {
        try {
            System.out.println("Testing: Search by Name ('Arrabiata')...");
            List<Meal> meals = apiClient.searchMealsByName("Arrabiata");
            
            // Επιβεβαίωση ότι η λίστα δεν είναι null και δεν είναι άδεια
            assertNotNull(meals, "Η λίστα αποτελεσμάτων δεν πρέπει να είναι null");
            assertFalse(meals.isEmpty(), "Η λίστα δεν πρέπει να είναι άδεια");
            
            // Επιβεβαίωση ότι το πρώτο αποτέλεσμα είναι το σωστό
            assertEquals("Spicy Arrabiata Penne", meals.get(0).getName(), "Το όνομα της συνταγής δεν ταιριάζει");
            
            System.out.println("✅ Success! Found: " + meals.get(0).getName());
        } catch (Exception e) {
            fail("Network Error: " + e.getMessage());
        }
    }

    /**
     * Έλεγχος της αναζήτησης με Υλικό (Filter by Ingredient).
     * Δοκιμάζουμε με το υλικό "Chicken".
     */
    @Test
    void testSearchByIngredient() {
        try {
            System.out.println("Testing: Search by Ingredient ('Chicken')...");
            List<Meal> meals = apiClient.searchMealsByIngredient("Chicken");
            
            // Απλά ελέγχουμε ότι επιστρέφει κάποια αποτελέσματα
            assertNotNull(meals);
            assertFalse(meals.isEmpty());
            
            System.out.println("✅ Success! Found " + meals.size() + " recipes with Chicken.");
        } catch (Exception e) {
            fail("Network Error: " + e.getMessage());
        }
    }

    /**
     * Έλεγχος της λειτουργίας Τυχαίας Συνταγής (Random Meal).
     */
    @Test
    void testRandomMeal() {
        try {
            System.out.println("Testing: Random Meal...");
            Meal meal = apiClient.getRandomMeal();
            
            // Ελέγχουμε ότι πήραμε πίσω ένα αντικείμενο Meal και έχει όνομα
            assertNotNull(meal, "Το τυχαίο γεύμα δεν πρέπει να είναι null");
            assertNotNull(meal.getName(), "Το όνομα του γεύματος δεν πρέπει να είναι null");
            
            System.out.println("✅ Success! Got random meal: " + meal.getName());
        } catch (Exception e) {
            fail("Network Error: " + e.getMessage());
        }
    }

    /**
     * Έλεγχος της ανάκτησης με ID (Lookup by ID).
     * Χρησιμοποιούμε το ID "52772" που αντιστοιχεί στο "Teriyaki Chicken Casserole".
     */
    @Test
    void testGetMealById() {
        try {
            System.out.println("Testing: Lookup by ID (52772)...");
            
            Meal meal = apiClient.getMealById("52772"); 

            assertNotNull(meal);
            assertEquals("Teriyaki Chicken Casserole", meal.getName(), "Το ID έφερε λάθος συνταγή");
            
            System.out.println("✅ Success! ID matched correctly.");
        } catch (Exception e) {
            fail("Network Error: " + e.getMessage());
        }
    }
}