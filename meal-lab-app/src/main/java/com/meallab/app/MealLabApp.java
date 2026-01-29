package com.meallab.app;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage; 

// Imports εξωτερικών βιβλιοθηκών
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.formdev.flatlaf.FlatLightLaf; // Μοντέρνο θέμα εμφάνισης
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

// Imports των δικών μας κλάσεων
import com.meallab.api.MealApiClient;
import com.meallab.model.Meal;

/**
 * Η κεντρική κλάση της εφαρμογής (GUI).
 * Διαχειρίζεται την αλληλεπίδραση με τον χρήστη και την προβολή των δεδομένων.
 */
public class MealLabApp extends JFrame {

    private static final long serialVersionUID = 1L;

    // --- Στοιχεία Διεπαφής Χρήστη (UI Components) ---
    private JTextField txtSearch;
    private JComboBox<String> comboSearchType;
    private JButton btnSearch, btnRefresh;
    private JLabel lblImage, lblTitle, lblCategoryArea, lblQR, lblScanMe; // Ετικέτες πληροφοριών
    private JPanel pnlInstructions; 
    private JScrollPane scrollInstructions;
    
    // Panels για τη διάταξη των στοιχείων (Layout)
    private JPanel mainPanel, topPanel, centerPanel, bottomPanel, leftPanel, rightPanel;

    // --- Κουμπιά Ενεργειών ---
    private JButton btnRandom, btnAddFav, btnCooked, btnRemove, btnShopList, btnFavorites, btnCookedList;

    // --- Μεταβλητές Λογικής & Κατάστασης ---
    private MealApiClient apiClient; // Αντικείμενο για κλήσεις στο API
    private Meal currentMeal;        // Η τρέχουσα συνταγή που προβάλλεται
    
    // Λίστες Αποθήκευσης και JSON Mapper
    private List<Meal> favoritesList = new ArrayList<>();
    private List<Meal> cookedList = new ArrayList<>();
    private ObjectMapper mapper = new ObjectMapper(); 

    // Μεταβλητές για την "Έξυπνη Αναζήτηση" (Cycling results)
    private List<Meal> cachedResults = null;
    private int currentResultIndex = 0;
    private String lastQueryKey = "";

    public MealLabApp() {
        apiClient = new MealApiClient();
        loadData(); // Φόρτωση αποθηκευμένων δεδομένων (αν υπάρχουν)

        setTitle("Meal Lab - Smart Cooking");
        setSize(1250, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Τοποθέτηση στο κέντρο της οθόνης

        initUI(); // Αρχικοποίηση γραφικών
    }

    /**
     * Δημιουργεί και τοποθετεί όλα τα γραφικά στοιχεία στο παράθυρο.
     */
    private void initUI() {
        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        // --- ΠΑΝΩ ΜΕΡΟΣ (Αναζήτηση) ---
        topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        
        JLabel lblLogo = new JLabel("Meal Lab");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        
        String[] searchTypes = {"Name", "Ingredient"};
        comboSearchType = new JComboBox<>(searchTypes);
        
        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.addActionListener(e -> performSearch()); // Αναζήτηση με Enter

        btnSearch = new JButton(" Search");
        btnSearch.setBackground(new Color(70, 130, 180)); 
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.putClientProperty("Component.arc", 999); // Στρογγυλεμένο κουμπί
        btnSearch.addActionListener(e -> performSearch());
        
        btnRefresh = new JButton("↻");
        btnRefresh.setToolTipText("Reset App");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.putClientProperty("Component.arc", 999);
        btnRefresh.addActionListener(e -> resetApp());

        topPanel.add(lblLogo);
        topPanel.add(comboSearchType);
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(btnRefresh);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // --- ΚΕΝΤΡΙΚΟ ΜΕΡΟΣ ---
        centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);

        // --- ΑΡΙΣΤΕΡΟ PANEL (Εικόνα & QR) ---
        leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        
        lblImage = new JLabel("No Image", SwingConstants.CENTER);
        lblImage.setPreferredSize(new Dimension(320, 320));
        lblImage.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        lblImage.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        lblQR = new JLabel("", SwingConstants.CENTER);
        lblQR.setPreferredSize(new Dimension(150, 150));
        lblQR.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Η ετικέτα "Scan Me!"
        lblScanMe = new JLabel("Scan Me!", SwingConstants.CENTER);
        lblScanMe.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 14));
        lblScanMe.setForeground(Color.DARK_GRAY);
        lblScanMe.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblScanMe.setVisible(false); // Κρυφό αρχικά, εμφανίζεται μόνο αν υπάρχει QR
        
        leftPanel.add(lblImage);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(lblQR);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(lblScanMe);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.NORTH;
        centerPanel.add(leftPanel, gbc);

        // --- ΔΕΞΙ PANEL (Πληροφορίες & Οδηγίες) ---
        rightPanel = new JPanel(new BorderLayout(5, 5));

        lblTitle = new JLabel("Welcome to Meal Lab");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(0, 100, 0)); 

        lblCategoryArea = new JLabel("Select Name or Ingredient and start cooking!");
        lblCategoryArea.setFont(new Font("Segoe UI", Font.ITALIC, 16));

        pnlInstructions = new JPanel();
        pnlInstructions.setLayout(new BoxLayout(pnlInstructions, BoxLayout.Y_AXIS));
        pnlInstructions.setBackground(Color.WHITE); 
        
        scrollInstructions = new JScrollPane(pnlInstructions);
        scrollInstructions.setPreferredSize(new Dimension(650, 450));
        scrollInstructions.setBorder(BorderFactory.createEtchedBorder()); 
        scrollInstructions.getVerticalScrollBar().setUnitIncrement(16);

        JPanel headerRight = new JPanel(new GridLayout(2, 1));
        headerRight.add(lblTitle);
        headerRight.add(lblCategoryArea);

        rightPanel.add(headerRight, BorderLayout.NORTH);
        rightPanel.add(scrollInstructions, BorderLayout.CENTER);

        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        centerPanel.add(rightPanel, gbc);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // --- ΚΑΤΩ ΜΕΡΟΣ (Κουμπιά) ---
        bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        
        btnRandom = createStyledButton(" Random", new Color(153, 50, 204));
        btnAddFav = createStyledButton("♥ Add Fav", new Color(220, 20, 60));
        btnCooked = createStyledButton("+ Cooked", new Color(46, 139, 87));
        btnRemove = createStyledButton("- Remove", Color.GRAY);
        btnShopList = createStyledButton(" Shop List", new Color(255, 140, 0));
        
        btnFavorites = createStyledButton(" Favorites", new Color(255, 215, 0));
        btnFavorites.setForeground(Color.BLACK); 
        
        btnCookedList = createStyledButton(" Cooked List", new Color(30, 144, 255));

        // Σύνδεση ενεργειών (Listeners)
        btnRandom.addActionListener(e -> performRandom());
        btnShopList.addActionListener(e -> copyShoppingList());
        btnAddFav.addActionListener(e -> addToFavorites());
        btnCooked.addActionListener(e -> addToCooked());
        btnRemove.addActionListener(e -> performRemoveSmart());
        btnFavorites.addActionListener(e -> showClickableList("Favorites", favoritesList));
        btnCookedList.addActionListener(e -> showClickableList("Cooked History", cookedList));

        bottomPanel.add(btnRandom);
        bottomPanel.add(btnAddFav);
        bottomPanel.add(btnCooked);
        bottomPanel.add(btnRemove);
        bottomPanel.add(btnShopList);
        bottomPanel.add(Box.createHorizontalStrut(20)); 
        bottomPanel.add(btnFavorites);
        bottomPanel.add(btnCookedList);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("Component.arc", 999); 
        return btn;
    }

    // ==========================================
    // ΔΙΑΧΕΙΡΙΣΗ ΔΕΔΟΜΕΝΩΝ (Αποθήκευση/Φόρτωση)
    // ==========================================
    
    private void saveData() {
        try {
            mapper.writeValue(new File("favorites.json"), favoritesList);
            mapper.writeValue(new File("cooked.json"), cookedList);
        } catch (Exception e) { System.out.println("Save Error: " + e.getMessage()); }
    }

    private void loadData() {
        try {
            File fFav = new File("favorites.json");
            if (fFav.exists()) favoritesList = mapper.readValue(fFav, new TypeReference<List<Meal>>(){});
            File fCook = new File("cooked.json");
            if (fCook.exists()) cookedList = mapper.readValue(fCook, new TypeReference<List<Meal>>(){});
        } catch (Exception e) { System.out.println("Load Error: " + e.getMessage()); }
    }

    /**
     * Εμφανίζει λίστα με τις αποθηκευμένες συνταγές.
     * Φορτώνει τα πλήρη δεδομένα από το API όταν επιλεγεί μια συνταγή.
     */
    private void showClickableList(String title, List<Meal> dataList) {
        if (dataList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "List is empty!", title, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JDialog dialog = new JDialog(this, title, true); 
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        DefaultListModel<Meal> listModel = new DefaultListModel<>();
        for (Meal m : dataList) listModel.addElement(m);
        
        JList<Meal> listComponent = new JList<>(listModel);
        listComponent.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        listComponent.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listComponent.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Listener για το κλικ στη λίστα
        listComponent.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 1) { 
                    Meal selected = listComponent.getSelectedValue();
                    if (selected != null) {
                        // Φορτώνουμε φρέσκα δεδομένα από το ID για να έχουμε όλα τα υλικά
                        loadFullMealById(selected.getId()); 
                        dialog.dispose();      
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(listComponent);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    // ==========================================
    // ΛΟΓΙΚΗ ΕΦΑΡΜΟΓΗΣ & API
    // ==========================================

    private void performSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) return;

        int typeIdx = comboSearchType.getSelectedIndex();
        String typeStr = (typeIdx == 0) ? "Name" : "Ingredient";
        String currentKey = typeStr + ":" + query;

        // Έλεγχος caching για επόμενο αποτέλεσμα
        if (currentKey.equals(lastQueryKey) && cachedResults != null && !cachedResults.isEmpty()) {
            currentResultIndex++;
            if (currentResultIndex >= cachedResults.size()) {
                currentResultIndex = 0; 
                JOptionPane.showMessageDialog(this, "Cycle complete. Back to start.");
            }
            Meal nextMeal = cachedResults.get(currentResultIndex);
            lblCategoryArea.setText("Loading result " + (currentResultIndex + 1) + " of " + cachedResults.size() + "...");
            loadFullMealById(nextMeal.getId());
            return;
        }

        lastQueryKey = currentKey;
        currentResultIndex = 0;
        btnSearch.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)); 
        lblCategoryArea.setText("Searching...");
        lblImage.setIcon(null);
        pnlInstructions.removeAll(); 
        lblScanMe.setVisible(false); // Απόκρυψη Scan Me σε νέα αναζήτηση
        pnlInstructions.revalidate(); pnlInstructions.repaint();

        // Εκτέλεση σε παρασκήνιο (SwingWorker)
        SwingWorker<List<Meal>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Meal> doInBackground() throws Exception {
                if ("Name".equals(typeStr)) return apiClient.searchMealsByName(query);
                else return apiClient.searchMealsByIngredient(query);
            }
            @Override
            protected void done() {
                try {
                    List<Meal> meals = get();
                    if (meals == null || meals.isEmpty()) {
                        cachedResults = null;
                        JOptionPane.showMessageDialog(MealLabApp.this, "No recipes found!");
                        lblCategoryArea.setText("No results.");
                    } else {
                        cachedResults = meals;
                        currentResultIndex = 0;
                        if (meals.size() > 1) lblCategoryArea.setText("Found " + meals.size() + ". Loading #1...");
                        loadFullMealById(meals.get(0).getId()); 
                    }
                } catch (Exception e) {
                    lblCategoryArea.setText("Error: " + e.getMessage());
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                    btnSearch.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void loadFullMealById(String id) {
        SwingWorker<Meal, Void> worker = new SwingWorker<>() {
            @Override
            protected Meal doInBackground() throws Exception {
                return apiClient.getMealById(id);
            }
            @Override
            protected void done() {
                try {
                    Meal m = get();
                    if (m != null) displayMeal(m);
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        worker.execute();
    }

    private void displayMeal(Meal meal) {
        this.currentMeal = meal;
        lblTitle.setText(meal.getName());
        String counterStr = (cachedResults != null && cachedResults.size() > 1) 
                ? " (Result " + (currentResultIndex + 1) + "/" + cachedResults.size() + ")" : "";
        lblCategoryArea.setText(meal.getCategory() + " | " + meal.getArea() + counterStr);

        pnlInstructions.removeAll();
        
        JLabel lblIngr = new JLabel("Ingredients:");
        lblIngr.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlInstructions.add(lblIngr);
        
        if (meal.getIngredientsWithMeasures() != null) {
            for (String ing : meal.getIngredientsWithMeasures()) {
                JLabel l = new JLabel("• " + ing);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                pnlInstructions.add(l);
            }
        }
        
        pnlInstructions.add(Box.createVerticalStrut(20));
        
        JLabel lblInstr = new JLabel("Instructions (Check as you go!):");
        lblInstr.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblInstr.setForeground(new Color(200, 50, 50)); 
        pnlInstructions.add(lblInstr);

        if (meal.getInstructions() != null && !meal.getInstructions().isEmpty()) {
            String[] steps = meal.getInstructions().split("\r\n|\n");
            for (String step : steps) {
                String cleanStep = step.trim();
                if (cleanStep.length() > 1) {
                    if (cleanStep.toUpperCase().startsWith("STEP") && cleanStep.length() < 15) {
                        JLabel lblStep = new JLabel(cleanStep);
                        lblStep.setFont(new Font("Segoe UI", Font.BOLD, 14));
                        lblStep.setForeground(Color.DARK_GRAY);
                        pnlInstructions.add(lblStep);
                    } else {
                        String htmlStep = "<html><body style='width: 480px'>" + cleanStep + "</body></html>";
                        JCheckBox cb = new JCheckBox(htmlStep);
                        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        cb.setOpaque(false); 
                        pnlInstructions.add(cb);
                    }
                    pnlInstructions.add(Box.createVerticalStrut(5));
                }
            }
        }
        
        pnlInstructions.revalidate(); pnlInstructions.repaint();
        SwingUtilities.invokeLater(() -> scrollInstructions.getVerticalScrollBar().setValue(0));
        
        loadMealImage(meal.getThumb());
        genQR(meal);
        updateButtonStates();
    }

    private void genQR(Meal m) {
        String data = (m.getYoutube() != null && !m.getYoutube().isEmpty()) ? m.getYoutube() : m.getSource();
        
        if (data == null || data.isEmpty()) {
            lblQR.setIcon(null); lblQR.setText("No Link"); 
            lblScanMe.setVisible(false); // Κρύβουμε το Scan Me
            return;
        }
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 150, 150);
            BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
            lblQR.setIcon(new ImageIcon(qrImage));
            lblQR.setText(""); 
            lblScanMe.setVisible(true); // Εμφανίζουμε το Scan Me!
        } catch (Exception e) { 
            lblQR.setText("QR Error"); 
            lblScanMe.setVisible(false);
        }
    }

    private void loadMealImage(String urlStr) {
        lblImage.setText("Loading...");
        lblImage.setIcon(null);
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                URL url = URI.create(urlStr).toURL();
                Image img = ImageIO.read(url);
                Image scaled = img.getScaledInstance(320, 320, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
            @Override
            protected void done() {
                try {
                    lblImage.setIcon(get()); lblImage.setText("");
                } catch (Exception e) { lblImage.setText("Err"); }
            }
        };
        worker.execute();
    }

    private void performRandom() {
        btnRandom.setEnabled(false);
        Timer t = new Timer(1500, e -> btnRandom.setEnabled(true));
        t.setRepeats(false); t.start();
        
        lblCategoryArea.setText("Fetching random...");
        SwingWorker<Meal, Void> worker = new SwingWorker<>() {
            @Override
            protected Meal doInBackground() throws Exception { return apiClient.getRandomMeal(); }
            @Override
            protected void done() {
                try {
                    Meal m = get();
                    if (m != null) displayMeal(m);
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        worker.execute();
    }

    private void performRemoveSmart() {
        if (currentMeal == null) return;
        boolean inFav = favoritesList.contains(currentMeal);
        boolean inCook = cookedList.contains(currentMeal);
        if (!inFav && !inCook) return;

        if (inFav && inCook) {
            Object[] options = {"Favorites Only", "Cooked Only", "Both Lists"};
            int n = JOptionPane.showOptionDialog(this, 
                "Remove from where?", "Remove Options",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[2]);
            
            if (n == JOptionPane.CLOSED_OPTION) return;

            if (n == 0) favoritesList.remove(currentMeal);
            else if (n == 1) cookedList.remove(currentMeal);
            else if (n == 2) { favoritesList.remove(currentMeal); cookedList.remove(currentMeal); }
        } else if (inFav) {
            int confirm = JOptionPane.showConfirmDialog(this, "Remove from Favorites?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            favoritesList.remove(currentMeal);
        } else {
            int confirm = JOptionPane.showConfirmDialog(this, "Remove from Cooked?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            cookedList.remove(currentMeal);
        }
        
        saveData(); 
        updateButtonStates();
        JOptionPane.showMessageDialog(this, "Removed successfully!");
    }

    private void copyShoppingList() {
        if (currentMeal == null) return;
        StringBuilder sb = new StringBuilder("Shopping List: " + currentMeal.getName() + "\n");
        for (String ing : currentMeal.getIngredientsWithMeasures()) sb.append("- ").append(ing).append("\n");
        StringSelection sel = new StringSelection(sb.toString());
        java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, sel);
        JOptionPane.showMessageDialog(this, "Copied to Clipboard!");
    }

    private void addToFavorites() {
        if (currentMeal != null && !favoritesList.contains(currentMeal)) {
            favoritesList.add(currentMeal);
            saveData(); 
            updateButtonStates();
            JOptionPane.showMessageDialog(this, "Added to Favorites!");
        }
    }

    private void addToCooked() {
        if (currentMeal != null && !cookedList.contains(currentMeal)) {
            cookedList.add(currentMeal);
            saveData(); 
            updateButtonStates();
            JOptionPane.showMessageDialog(this, "Marked as Cooked!");
        }
    }

    private void updateButtonStates() {
        if (currentMeal == null) {
            btnAddFav.setEnabled(false); btnCooked.setEnabled(false); btnRemove.setEnabled(false); return;
        }
        boolean inFav = favoritesList.contains(currentMeal);
        boolean inCook = cookedList.contains(currentMeal);
        btnAddFav.setEnabled(!inFav);
        btnCooked.setEnabled(!inCook);
        btnRemove.setEnabled(inFav || inCook);
    }
    
    private void resetApp() {
        lblTitle.setText("Welcome to Meal Lab");
        lblCategoryArea.setText("Select Name or Ingredient...");
        lblImage.setIcon(null); lblImage.setText("No Image");
        lblQR.setIcon(null); lblQR.setText(""); 
        lblScanMe.setVisible(false); // Απόκρυψη Scan Me
        pnlInstructions.removeAll(); pnlInstructions.repaint();
        txtSearch.setText("");
        currentMeal = null; cachedResults = null;
        updateButtonStates();
    }

    public static void main(String[] args) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        
        // Ρυθμίσεις για Πράσινα Checkboxes
        UIManager.put("CheckBox.icon.checkmarkColor", new Color(0, 150, 0)); 
        UIManager.put("CheckBox.icon.selectedBorderColor", new Color(0, 150, 0)); 
        UIManager.put("CheckBox.icon.focusedBorderColor", new Color(0, 150, 0));
        UIManager.put("CheckBox.icon.hoverBorderColor", new Color(0, 150, 0));

        try { UIManager.setLookAndFeel(new FlatLightLaf()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new MealLabApp().setVisible(true));
    }
}