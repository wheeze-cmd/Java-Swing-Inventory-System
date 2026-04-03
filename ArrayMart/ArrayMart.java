import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;

public class ArrayMart extends JFrame {

    // THEME COLORS
    private static final Color COLOR_PRIMARY = Color.decode("#008543");   // Lochinvar (dominant)
    private static final Color COLOR_ACCENT  = Color.decode("#8C6414");   // Hawaiian Tan (accent)
    private static final Color COLOR_TEXT    = Color.WHITE;

    // Data storage
    private HashMap<String, ArrayList<Product>> categories = new HashMap<>();

    // UI components
    private JComboBox<String> categoryDropdown;
    private JTable productTable;
    private DefaultTableModel tableModel;

    private JTextField nameField;
    private JTextField priceField;
    private JTextField stockField;
    private JTextField searchField;

    // Rack config
    private final int RACK_SIZE = 20;
    private JPanel racksContainer;
    private JScrollPane racksScrollPane;

    private DecimalFormat priceFormat = new DecimalFormat("#,##0.00");

    public ArrayMart() {
        setTitle("Puregold Jr. Inventory System");
        setSize(1100, 720);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top title
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(COLOR_PRIMARY);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        // Load logo (adjust file name)
		ImageIcon rawIcon = new ImageIcon("puregold1assetlogo.png");

		// Resize logo for cleaner UI (optional)
		Image scaled = rawIcon.getImage().getScaledInstance(70, 40, Image.SCALE_SMOOTH);
		ImageIcon logoIcon = new ImageIcon(scaled);

		// Left container for logo + title text
		JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		titleLeft.setBackground(COLOR_PRIMARY);

		// Logo Label
		JLabel logoLabel = new JLabel(logoIcon);

		// Title Label
		JLabel titleLabel = new JLabel("Puregold Jr. Inventory System");
		titleLabel.setForeground(COLOR_TEXT);
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

		// Add both to the left side
		titleLeft.add(logoLabel);
		titleLeft.add(titleLabel);

		// Add the combined container to the WEST side of titlePanel
		titlePanel.add(titleLeft, BorderLayout.WEST);

        add(titlePanel, BorderLayout.NORTH);

        // create sample categories & data
        initCategoriesWithSampleData();

        // Top control row (category + control buttons)
        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topControls.setBackground(Color.WHITE);

        categoryDropdown = new JComboBox<>(categories.keySet().toArray(new String[0]));
        categoryDropdown.addActionListener(e -> {
            refreshTable();
            rebuildRacks();
        });
        topControls.add(new JLabel("Category:"));
        topControls.add(categoryDropdown);

        // Buttons
        JButton sortPriceButton = styledButton("Sort by Price");
        JButton resetSortButton = styledButton("Return to Original Order");
        JButton lowStockButton = styledButton("Show Low Stock");
        JButton logoutButton = styledButton("Logout");
        JButton exitButton = styledButton("Exit");

        sortPriceButton.addActionListener(e -> sortByPriceDisplay());
        resetSortButton.addActionListener(e -> refreshTable());
        lowStockButton.addActionListener(e -> showLowStock());
        logoutButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame();
        });
        exitButton.addActionListener(e -> System.exit(0));

        topControls.add(sortPriceButton);
        topControls.add(resetSortButton);
        topControls.add(lowStockButton);
        topControls.add(logoutButton);
        topControls.add(exitButton);

        titlePanel.add(topControls, BorderLayout.EAST);

        // Split pane center: left = table/controls, right = racks
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(520);

        // ----- LEFT PANEL -----
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);

        tableModel = new DefaultTableModel(new Object[]{"Index", "Name", "Price", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Table header style
        JTableHeader header = productTable.getTableHeader();
        header.setBackground(COLOR_PRIMARY);
        header.setForeground(COLOR_TEXT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        leftPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Inputs and action buttons below table
        JPanel bottomLeft = new JPanel();
        bottomLeft.setLayout(new BoxLayout(bottomLeft, BoxLayout.Y_AXIS));
        bottomLeft.setBackground(Color.WHITE);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.setBackground(Color.WHITE);
        JLabel labelName = new JLabel("Name:");
        labelName.setForeground(COLOR_ACCENT);
        labelName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameField = new JTextField(12);

        JLabel labelPrice = new JLabel("Price:");
        labelPrice.setForeground(COLOR_ACCENT);
        labelPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
        priceField = new JTextField(7);

        JLabel labelStock = new JLabel("Stock:");
        labelStock.setForeground(COLOR_ACCENT);
        labelStock.setFont(new Font("Segoe UI", Font.BOLD, 13));
        stockField = new JTextField(5);

        inputPanel.add(labelName); inputPanel.add(nameField);
        inputPanel.add(labelPrice); inputPanel.add(priceField);
        inputPanel.add(labelStock); inputPanel.add(stockField);

        bottomLeft.add(inputPanel);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        searchField = new JTextField(12);
        JButton searchButton = styledButton("Search");
        JButton refreshButton = styledButton("Refresh");

        searchButton.addActionListener(e -> searchProduct());
        refreshButton.addActionListener(e -> { searchField.setText(""); refreshTable(); });

        searchPanel.add(new JLabel("Search (Name or Index):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        bottomLeft.add(searchPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);

        JButton addButton = styledButton("Add Product");
        JButton editButton = styledButton("Edit Selected");
        JButton deleteButton = styledButton("Delete (leave EMPTY)");

        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editSelectedProduct());
        deleteButton.addActionListener(e -> deleteSelectedProduct());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        bottomLeft.add(buttonPanel);

        leftPanel.add(bottomLeft, BorderLayout.SOUTH);

        split.setLeftComponent(leftPanel);

        // ----- RIGHT PANEL (Racks) -----
        racksContainer = new JPanel();
        racksContainer.setLayout(new BoxLayout(racksContainer, BoxLayout.Y_AXIS));
        racksContainer.setBackground(Color.WHITE);

        racksScrollPane = new JScrollPane(racksContainer);
        racksScrollPane.setBorder(BorderFactory.createLineBorder(COLOR_ACCENT, 2));
        racksScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        split.setRightComponent(racksScrollPane);

        add(split, BorderLayout.CENTER);

        // initial population
        refreshTable();
        rebuildRacks();

        setVisible(true);
    }

    // helper for styled buttons
    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(COLOR_ACCENT);
        btn.setForeground(COLOR_TEXT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(COLOR_ACCENT, 2));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return btn;
    }

    // Initialize categories and sample data
    private void initCategoriesWithSampleData() {
        categories.put("Snacks", new ArrayList<>());
        categories.put("Drinks", new ArrayList<>());
        categories.put("Frozen", new ArrayList<>());
        categories.put("Canned Goods", new ArrayList<>());
		categories.put("Soaps", new ArrayList<>());
		categories.put("Detergents", new ArrayList<>());
		
		//snacks
		categories.get("Snacks").add(new Product("Potato Chips", 27.00, 14));
		categories.get("Snacks").add(new Product("Chocolate Bar", 32.00, 9));
		categories.get("Snacks").add(new Product("Corn Chips", 22.00, 11));
		categories.get("Snacks").add(new Product("Cheese Puffs", 18.00, 7));
		categories.get("Snacks").add(new Product("Pretzel Twists", 24.00, 6));
		categories.get("Snacks").add(new Product("Salted Crackers", 15.00, 13));
		categories.get("Snacks").add(new Product("Butter Biscuits", 19.00, 8));
		categories.get("Snacks").add(new Product("Gummy Bears", 28.00, 10));
		categories.get("Snacks").add(new Product("Mixed Nuts", 42.00, 5));
		categories.get("Snacks").add(new Product("Caramel Popcorn", 30.00, 12));

		categories.get("Snacks").add(new Product("Tortilla Chips", 33.00, 9));
		categories.get("Snacks").add(new Product("BBQ Sticks", 12.00, 17));
		categories.get("Snacks").add(new Product("Sour Candy", 10.00, 20));
		categories.get("Snacks").add(new Product("Choco Pretzels", 25.00, 8));
		categories.get("Snacks").add(new Product("Banana Chips", 35.00, 6));
		categories.get("Snacks").add(new Product("Protein Bar", 55.00, 5));
		categories.get("Snacks").add(new Product("Seaweed Snacks", 14.00, 18));
		categories.get("Snacks").add(new Product("Taro Chips", 40.00, 7));
		categories.get("Snacks").add(new Product("Rice Crackers", 22.00, 13));
		categories.get("Snacks").add(new Product("Fruit Strips", 26.00, 10));

		categories.get("Snacks").add(new Product("Veggie Chips", 44.00, 5));
		categories.get("Snacks").add(new Product("Chocolate Wafer", 17.00, 22));
		categories.get("Snacks").add(new Product("Peanut Brittle", 32.00, 9));
		categories.get("Snacks").add(new Product("Caramel Wafers", 21.00, 15));
		categories.get("Snacks").add(new Product("Choco Mallows", 39.00, 8));
		categories.get("Snacks").add(new Product("Honey Graham", 28.00, 12));
		categories.get("Snacks").add(new Product("Onion Rings", 19.00, 14));
		categories.get("Snacks").add(new Product("Nacho Cheese Chips", 34.00, 9));
		categories.get("Snacks").add(new Product("Garlic Peanuts", 13.00, 16));
		categories.get("Snacks").add(new Product("Yogurt Raisins", 48.00, 4));

		categories.get("Snacks").add(new Product("Sweet Corn Snack", 20.00, 13));
		categories.get("Snacks").add(new Product("Mini Donuts", 30.00, 7));
		categories.get("Snacks").add(new Product("Choco Chip Cookies", 36.00, 10));
		categories.get("Snacks").add(new Product("Butter Cookies", 37.00, 6));
		categories.get("Snacks").add(new Product("Cashew Nuts", 75.00, 5));
		categories.get("Snacks").add(new Product("Trail Mix", 65.00, 4));
		categories.get("Snacks").add(new Product("Pita Chips", 29.00, 9));
		categories.get("Snacks").add(new Product("Sesame Sticks", 18.00, 12));
		categories.get("Snacks").add(new Product("Energy Balls", 52.00, 4));
		categories.get("Snacks").add(new Product("Butter Popcorn", 27.00, 11));

		categories.get("Snacks").add(new Product("Choco Flakes", 40.00, 6));
		categories.get("Snacks").add(new Product("Mini Pretzel Bites", 24.00, 10));
		categories.get("Snacks").add(new Product("Chocolate Coated Nuts", 58.00, 4));
		categories.get("Snacks").add(new Product("Milk Cookies", 22.00, 13));
		categories.get("Snacks").add(new Product("Salt & Vinegar Chips", 32.00, 8));
		categories.get("Snacks").add(new Product("Spicy Sticks", 12.00, 19));
		categories.get("Snacks").add(new Product("Matcha Cookies", 44.00, 6));
		categories.get("Snacks").add(new Product("Fruit Chips", 49.00, 5));
		categories.get("Snacks").add(new Product("Pretzel Nuggets", 31.00, 8));
		categories.get("Snacks").add(new Product("Hot Cheese Balls", 26.00, 11));


        // Drinks
		categories.get("Drinks").add(new Product("Mineral Water 500ml", 15.00, 30));
		categories.get("Drinks").add(new Product("Mineral Water 1L", 25.00, 22));
		categories.get("Drinks").add(new Product("Iced Tea Bottle", 28.00, 18));
		categories.get("Drinks").add(new Product("Green Tea Drink", 32.00, 12));
		categories.get("Drinks").add(new Product("Milk Tea Cup", 45.00, 10));
		categories.get("Drinks").add(new Product("Chocolate Milk", 30.00, 15));
		categories.get("Drinks").add(new Product("Strawberry Milk", 32.00, 14));
		categories.get("Drinks").add(new Product("Coffee Latte Can", 38.00, 11));
		categories.get("Drinks").add(new Product("Energy Drink", 52.00, 9));
		categories.get("Drinks").add(new Product("Sports Drink", 40.00, 13));

		categories.get("Drinks").add(new Product("Orange Juice", 45.00, 10));
		categories.get("Drinks").add(new Product("Apple Juice", 48.00, 9));
		categories.get("Drinks").add(new Product("Pineapple Juice", 44.00, 11));
		categories.get("Drinks").add(new Product("Mango Juice", 42.00, 12));
		categories.get("Drinks").add(new Product("Grapes Juice", 50.00, 8));
		categories.get("Drinks").add(new Product("Lemonade Drink", 36.00, 15));
		categories.get("Drinks").add(new Product("Kalamansi Juice", 30.00, 17));
		categories.get("Drinks").add(new Product("Citrus Mix Drink", 37.00, 12));
		categories.get("Drinks").add(new Product("Cranberry Juice", 60.00, 7));
		categories.get("Drinks").add(new Product("Lychee Juice", 55.00, 8));

		categories.get("Drinks").add(new Product("Cola Softdrink 1.5L", 65.00, 14));
		categories.get("Drinks").add(new Product("Cola Softdrink 500ml", 28.00, 20));
		categories.get("Drinks").add(new Product("Orange Softdrink", 30.00, 16));
		categories.get("Drinks").add(new Product("Root Beer", 32.00, 12));
		categories.get("Drinks").add(new Product("Ginger Ale", 45.00, 8));
		categories.get("Drinks").add(new Product("Soda Water", 22.00, 19));
		categories.get("Drinks").add(new Product("Tonic Water", 35.00, 10));
		categories.get("Drinks").add(new Product("Lime Soda", 30.00, 15));
		categories.get("Drinks").add(new Product("Cola Zero", 30.00, 14));
		categories.get("Drinks").add(new Product("Diet Soda", 32.00, 13));

		categories.get("Drinks").add(new Product("Yakult", 50.00, 11));
		categories.get("Drinks").add(new Product("Probiotic Drink", 58.00, 7));
		categories.get("Drinks").add(new Product("Drinking Yogurt", 42.00, 9));
		categories.get("Drinks").add(new Product("Chocolate Shake", 40.00, 8));
		categories.get("Drinks").add(new Product("Strawberry Shake", 45.00, 7));
		categories.get("Drinks").add(new Product("Soy Milk", 38.00, 13));
		categories.get("Drinks").add(new Product("Almond Milk", 70.00, 5));
		categories.get("Drinks").add(new Product("Coconut Water", 55.00, 10));
		categories.get("Drinks").add(new Product("Taho Soy Drink", 28.00, 17));
		categories.get("Drinks").add(new Product("Chocolate Soy Drink", 32.00, 12));

		categories.get("Drinks").add(new Product("Bottled Cold Brew", 75.00, 6));
		categories.get("Drinks").add(new Product("Espresso Shot Can", 65.00, 7));
		categories.get("Drinks").add(new Product("Cappuccino Bottle", 70.00, 8));
		categories.get("Drinks").add(new Product("Black Coffee Can", 48.00, 12));
		categories.get("Drinks").add(new Product("Milk Coffee Drink", 52.00, 11));
		categories.get("Drinks").add(new Product("Matcha Latte Bottle", 85.00, 5));
		categories.get("Drinks").add(new Product("Thai Milk Tea", 50.00, 9));
		categories.get("Drinks").add(new Product("Brown Sugar Milk Tea", 55.00, 8));
		categories.get("Drinks").add(new Product("Wintermelon Tea", 45.00, 12));
		categories.get("Drinks").add(new Product("Peach Tea", 42.00, 13));


        // Frozen
		categories.get("Frozen").add(new Product("Chicken Nuggets Family Pack", 145.00, 10));
		categories.get("Frozen").add(new Product("Chicken Hotdog 1kg", 130.00, 12));
		categories.get("Frozen").add(new Product("Pork Tocino 500g", 110.00, 14));
		categories.get("Frozen").add(new Product("Pork Longganisa 500g", 105.00, 15));
		categories.get("Frozen").add(new Product("Beef Tapa 450g", 155.00, 8));
		categories.get("Frozen").add(new Product("Skinless Longganisa 500g", 120.00, 10));
		categories.get("Frozen").add(new Product("Honeycured Bacon 250g", 95.00, 20));
		categories.get("Frozen").add(new Product("Smoked Bacon 250g", 110.00, 16));
		categories.get("Frozen").add(new Product("Burger Patties 4pcs", 135.00, 12));
		categories.get("Frozen").add(new Product("Beef Burger Patties 1kg", 260.00, 6));

		categories.get("Frozen").add(new Product("Tilapia Cleaned 1kg", 140.00, 9));
		categories.get("Frozen").add(new Product("Bangus Belly 500g", 160.00, 7));
		categories.get("Frozen").add(new Product("Bangus Marinated", 165.00, 8));
		categories.get("Frozen").add(new Product("Shrimp 1kg Medium", 350.00, 5));
		categories.get("Frozen").add(new Product("Salmon Slices 500g", 280.00, 6));
		categories.get("Frozen").add(new Product("Squid Rings 500g", 195.00, 9));
		categories.get("Frozen").add(new Product("Cream Dory Fillet 1kg", 180.00, 11));
		categories.get("Frozen").add(new Product("Fish Balls 1kg", 85.00, 17));
		categories.get("Frozen").add(new Product("Squid Balls 1kg", 90.00, 14));
		categories.get("Frozen").add(new Product("Chicken Balls 1kg", 95.00, 15));

		categories.get("Frozen").add(new Product("Pork Siomai 20pcs", 75.00, 19));
		categories.get("Frozen").add(new Product("Beef Siomai 20pcs", 85.00, 16));
		categories.get("Frozen").add(new Product("Japanese Siomai", 95.00, 12));
		categories.get("Frozen").add(new Product("Chicken Siopao (4pcs)", 68.00, 20));
		categories.get("Frozen").add(new Product("Asado Siopao (4pcs)", 72.00, 18));
		categories.get("Frozen").add(new Product("Bola-Bola Siopao (4pcs)", 70.00, 17));
		categories.get("Frozen").add(new Product("Pork Dumplings 500g", 98.00, 10));
		categories.get("Frozen").add(new Product("Gyoza 18pcs", 125.00, 8));
		categories.get("Frozen").add(new Product("Korean Mandu 1kg", 220.00, 6));
		categories.get("Frozen").add(new Product("Korean Fish Cake", 150.00, 9));

		categories.get("Frozen").add(new Product("French Fries 1kg", 110.00, 14));
		categories.get("Frozen").add(new Product("Hash Browns 10pcs", 145.00, 10));
		categories.get("Frozen").add(new Product("Potato Wedges 1kg", 120.00, 12));
		categories.get("Frozen").add(new Product("Mozzarella Sticks", 165.00, 7));
		categories.get("Frozen").add(new Product("Pizza Crust 12in", 55.00, 20));
		categories.get("Frozen").add(new Product("Frozen Pepperoni Pizza", 180.00, 6));
		categories.get("Frozen").add(new Product("Frozen Hawaiian Pizza", 175.00, 7));
		categories.get("Frozen").add(new Product("Frozen Four Cheese Pizza", 210.00, 5));
		categories.get("Frozen").add(new Product("Lasagna Tray (Frozen)", 230.00, 5));
		categories.get("Frozen").add(new Product("Mac & Cheese Tray (Frozen)", 220.00, 6));

		categories.get("Frozen").add(new Product("Mixed Vegetables 1kg", 80.00, 18));
		categories.get("Frozen").add(new Product("Frozen Broccoli 500g", 95.00, 10));
		categories.get("Frozen").add(new Product("Frozen Cauliflower 500g", 95.00, 10));
		categories.get("Frozen").add(new Product("Frozen Corn Kernels 1kg", 75.00, 16));
		categories.get("Frozen").add(new Product("Frozen Peas 1kg", 85.00, 14));
		categories.get("Frozen").add(new Product("Frozen Carrots Diced 1kg", 78.00, 15));
		categories.get("Frozen").add(new Product("Ube Halaya Frozen", 95.00, 12));
		categories.get("Frozen").add(new Product("Kakanin Frozen Mix", 105.00, 11));
		categories.get("Frozen").add(new Product("Halo-Halo Mix Frozen", 120.00, 10));
		categories.get("Frozen").add(new Product("Frozen Lumpiang Shanghai 1kg", 170.00, 9));


        // Canned Goods
		categories.get("Canned Goods").add(new Product("Sardines in Tomato Sauce", 22.00, 25));
		categories.get("Canned Goods").add(new Product("Sardines in Oil", 24.00, 20));
		categories.get("Canned Goods").add(new Product("Spicy Sardines", 25.00, 18));
		categories.get("Canned Goods").add(new Product("Tuna Flakes in Oil", 38.00, 15));
		categories.get("Canned Goods").add(new Product("Tuna Flakes in Brine", 36.00, 12));
		categories.get("Canned Goods").add(new Product("Hot & Spicy Tuna", 42.00, 10));
		categories.get("Canned Goods").add(new Product("Corned Beef", 55.00, 14));
		categories.get("Canned Goods").add(new Product("Premium Corned Beef", 78.00, 8));
		categories.get("Canned Goods").add(new Product("Beef Loaf", 32.00, 18));
		categories.get("Canned Goods").add(new Product("Chicken Loaf", 30.00, 20));

		categories.get("Canned Goods").add(new Product("Vienna Sausage", 28.00, 22));
		categories.get("Canned Goods").add(new Product("Luncheon Meat", 65.00, 10));
		categories.get("Canned Goods").add(new Product("Pork & Beans", 28.00, 17));
		categories.get("Canned Goods").add(new Product("Baked Beans", 36.00, 14));
		categories.get("Canned Goods").add(new Product("Green Peas", 24.00, 19));
		categories.get("Canned Goods").add(new Product("Whole Kernel Corn", 26.00, 17));
		categories.get("Canned Goods").add(new Product("Cream-Style Corn", 28.00, 16));
		categories.get("Canned Goods").add(new Product("Mushroom Pieces", 32.00, 15));
		categories.get("Canned Goods").add(new Product("Button Mushrooms", 42.00, 10));
		categories.get("Canned Goods").add(new Product("Cut Green Beans", 30.00, 12));

		categories.get("Canned Goods").add(new Product("Fruit Cocktail", 68.00, 11));
		categories.get("Canned Goods").add(new Product("Pineapple Chunks", 45.00, 14));
		categories.get("Canned Goods").add(new Product("Pineapple Tidbits", 42.00, 15));
		categories.get("Canned Goods").add(new Product("Lychee in Syrup", 70.00, 8));
		categories.get("Canned Goods").add(new Product("Peaches in Syrup", 75.00, 7));
		categories.get("Canned Goods").add(new Product("Mandarin Oranges", 58.00, 9));
		categories.get("Canned Goods").add(new Product("Mango Slices", 55.00, 8));
		categories.get("Canned Goods").add(new Product("Jackfruit in Syrup", 40.00, 13));
		categories.get("Canned Goods").add(new Product("Nata de Coco", 30.00, 16));
		categories.get("Canned Goods").add(new Product("Kaong (Sugar Palm)", 32.00, 15));

		categories.get("Canned Goods").add(new Product("Evaporated Milk", 32.00, 20));
		categories.get("Canned Goods").add(new Product("Condensed Milk", 45.00, 16));
		categories.get("Canned Goods").add(new Product("Coconut Milk", 38.00, 14));
		categories.get("Canned Goods").add(new Product("Corned Tuna", 40.00, 13));
		categories.get("Canned Goods").add(new Product("Chicken Spread", 28.00, 21));
		categories.get("Canned Goods").add(new Product("Liver Spread", 26.00, 18));
		categories.get("Canned Goods").add(new Product("Menudo Ready-to-Eat", 65.00, 8));
		categories.get("Canned Goods").add(new Product("Afritada Ready-to-Eat", 68.00, 7));
		categories.get("Canned Goods").add(new Product("Caldereta Ready-to-Eat", 75.00, 6));
		categories.get("Canned Goods").add(new Product("Pork Adobo Ready-to-Eat", 72.00, 6));

		categories.get("Canned Goods").add(new Product("Corned Pork", 50.00, 12));
		categories.get("Canned Goods").add(new Product("Chicken Nuggets in Can", 55.00, 10));
		categories.get("Canned Goods").add(new Product("Sausage Chili Style", 40.00, 14));
		categories.get("Canned Goods").add(new Product("Spaghetti Sauce Can", 32.00, 19));
		categories.get("Canned Goods").add(new Product("Tomato Sauce Can", 18.00, 25));
		categories.get("Canned Goods").add(new Product("Tomato Paste Can", 22.00, 20));
		categories.get("Canned Goods").add(new Product("Corned Chicken", 42.00, 11));
		categories.get("Canned Goods").add(new Product("Adobo Flakes", 55.00, 9));
		categories.get("Canned Goods").add(new Product("Beef Caldereta Sauce", 48.00, 10));
		categories.get("Canned Goods").add(new Product("Pork Afritada Sauce", 45.00, 12));

		//soaps
		categories.get("Soaps").add(new Product("Safeguard Bar Soap 130g", 40.50, 20));
		categories.get("Soaps").add(new Product("Green Cross Soap 85g", 21.80, 30));
		categories.get("Soaps").add(new Product("Palmolive Papaya Soap 60g", 25.00, 25));
		categories.get("Soaps").add(new Product("Silka Papaya Soap 65g", 22.00, 40)); 
		categories.get("Soaps").add(new Product("Cy Gabriel Special Green Soap 60g", 25.00, 35)); 
		categories.get("Soaps").add(new Product("Belo Moisturizing Bar 135g", 82.00, 25));
		categories.get("Soaps").add(new Product("Cetaphil Antibacterial Bar 127g", 295.00, 15));
		categories.get("Soaps").add(new Product("LS BL Pearl Barley Milk Soap 115g", 55.00, 30));
		categories.get("Soaps").add(new Product("Milea Carrot Honey Bath Soap", 40.00, 30));
		categories.get("Soaps").add(new Product("Milea Tomato Lime Antibacterial Soap", 40.00, 30));

		categories.get("Soaps").add(new Product("Antibacterial Body Bar Soap", 35.00, 20));
		categories.get("Soaps").add(new Product("Beauty Whitening Bar Soap", 30.00, 20));
		categories.get("Soaps").add(new Product("Gentle Baby Soap 80g", 45.00, 25));
		categories.get("Soaps").add(new Product("Charcoal Detox Soap 100g", 55.00, 22));
		categories.get("Soaps").add(new Product("Goat’s Milk Natural Soap 100g", 65.00, 18));
		categories.get("Soaps").add(new Product("Tea Tree Oil Soap 90g", 60.00, 15));
		categories.get("Soaps").add(new Product("Moisturizing Glycerin Soap 80g", 28.00, 25));
		categories.get("Soaps").add(new Product("Aloe Vera Sensitive Soap 95g", 50.00, 20));
		categories.get("Soaps").add(new Product("Activated Charcoal Bar Soap 100g", 58.00, 18));
		categories.get("Soaps").add(new Product("Herbal Oatmeal Exfoliant Soap 100g", 52.00, 20));

		categories.get("Soaps").add(new Product("Organic Coconut Oil Soap 110g", 60.00, 18));
		categories.get("Soaps").add(new Product("Premium Whitening Bar 120g", 70.00, 14));
		categories.get("Soaps").add(new Product("Sensitive Skin Moist Bar 90g", 48.00, 20));
		categories.get("Soaps").add(new Product("Luxury Moisturizing Bar 130g", 80.00, 12));
		categories.get("Soaps").add(new Product("Mens Cooling Bar Soap 100g", 55.00, 22));
		categories.get("Soaps").add(new Product("Kids Gentle Bar Soap 80g", 40.00, 25));
		categories.get("Soaps").add(new Product("Extra Soft Beauty Bar 110g", 65.00, 18));
		categories.get("Soaps").add(new Product("Papaya Orange Beauty Bar 100g", 50.00, 20));
		categories.get("Soaps").add(new Product("Milk & Honey Soap 120g", 75.00, 16));
		categories.get("Soaps").add(new Product("Bamboo Charcoal Soap 95g", 55.00, 18));

		categories.get("Soaps").add(new Product("Lemon Fresh Bar 100g", 45.00, 20));
		categories.get("Soaps").add(new Product("Cocoa Butter Soap 110g", 60.00, 15));
		categories.get("Soaps").add(new Product("Vitamin E Moisturizing Bar 100g", 65.00, 14));
		categories.get("Soaps").add(new Product("Honey & Almond Soap 100g", 70.00, 12));
		categories.get("Soaps").add(new Product("Luxury Lavender Soap 120g", 85.00, 10));
		categories.get("Soaps").add(new Product("Natural Mint Soap 100g", 50.00, 20));
		categories.get("Soaps").add(new Product("Charcoal & Tea Tree Bar 100g", 60.00, 15));
		categories.get("Soaps").add(new Product("Papaya Whitening Soap 95g", 48.00, 22));
		categories.get("Soaps").add(new Product("Moisturizing Shea Butter Soap 110g", 80.00, 11));
		categories.get("Soaps").add(new Product("Luxury Olive Oil Soap 125g", 95.00, 8));

		categories.get("Soaps").add(new Product("Belo Whitening Soap 100g", 75.00, 14));
		categories.get("Soaps").add(new Product("Natural Charcoal Exfoliating Bar 105g", 58.00, 15));
		categories.get("Soaps").add(new Product("Goat’s Milk & Honey Bar 110g", 72.00, 12));
		categories.get("Soaps").add(new Product("Deep Cleansing Tea Tree Bar 95g", 55.00, 18));
		categories.get("Soaps").add(new Product("Brightening Papaya Soap 100g", 50.00, 20));
		categories.get("Soaps").add(new Product("Sensitive Skin Aloe Bar 100g", 55.00, 17));
		categories.get("Soaps").add(new Product("Puregold Ultima Beauty Soap 85g", 30.00, 25));
		
		//detergents
		categories.get("Detergents").add(new Product("Champion Powder Detergent 120g", 20.00, 50));
		categories.get("Detergents").add(new Product("Champion Powder Detergent 50g", 10.00, 70));
		categories.get("Detergents").add(new Product("Pure Basics Liquid Laundry Detergent 1L", 120.00, 30));
		categories.get("Detergents").add(new Product("Member's Value 4L Liquid Detergent", 409.00, 15));
		categories.get("Detergents").add(new Product("Kingwash Advance Powder 920g", 89.00, 25));
		categories.get("Detergents").add(new Product("Uni-Love Liquid Detergent 1L", 140.00, 20));
		categories.get("Detergents").add(new Product("Bebeta Baby Mild Liquid 500ml", 139.75, 18));
		categories.get("Detergents").add(new Product("Champion Liquid Detergent 1L", 94.95, 25));
		categories.get("Detergents").add(new Product("Surf Powder Detergent 2kg", 220.00, 22));
		categories.get("Detergents").add(new Product("Surf Bar Blossom Fresh 145g", 30.00, 50));

		categories.get("Detergents").add(new Product("Patito Lemon Powder 150g", 50.00, 40));
		categories.get("Detergents").add(new Product("Speed Powder Babad 120g", 40.00, 35));
		categories.get("Detergents").add(new Product("Speed Powder with Fabcon 50g", 20.00, 40));
		categories.get("Detergents").add(new Product("Smart Dishwashing Liquid 500ml", 50.00, 30));
		categories.get("Detergents").add(new Product("Smart Dishwashing Liquid 1L", 90.00, 20));
		categories.get("Detergents").add(new Product("Puregold Private Label Laundry 2L", 220.00, 15));
		categories.get("Detergents").add(new Product("Biodegradable Laundry Powder 1kg", 180.00, 12));
		categories.get("Detergents").add(new Product("Fabric Softener 1L Floral", 130.00, 20));
		categories.get("Detergents").add(new Product("Low-Foam Laundry Detergent 1.5L", 150.00, 18));
		categories.get("Detergents").add(new Product("Gentle Baby Laundry 2L", 260.00, 9));

		categories.get("Detergents").add(new Product("Premium Ultra Concentrated Detergent 1L", 200.00, 12));
		categories.get("Detergents").add(new Product("Budget Powder Detergent 500g", 75.00, 22));
		categories.get("Detergents").add(new Product("Heavy Duty Powder Detergent 1kg", 150.00, 18));
		categories.get("Detergents").add(new Product("Eco-Friendly Laundry Powder 1kg", 180.00, 14));
		categories.get("Detergents").add(new Product("Liquid Laundry Detergent 2L Lemon Fresh", 220.00, 12));
		categories.get("Detergents").add(new Product("Hand Wash Laundry Soap Liquid 500ml", 60.00, 30));
		categories.get("Detergents").add(new Product("PO Powder Detergent 1kg", 160.00, 19));
		categories.get("Detergents").add(new Product("Color-Safe Laundry Detergent 1kg", 170.00, 15));
		categories.get("Detergents").add(new Product("Ultra Fabric Softener 1.5L", 190.00, 10));
		categories.get("Detergents").add(new Product("Anti-Bacterial Laundry Liquid 1L", 210.00, 13));

		categories.get("Detergents").add(new Product("Delicate Garment Wash 750ml", 120.00, 18));
		categories.get("Detergents").add(new Product("Sportswear Laundry Detergent 1L", 230.00, 11));
		categories.get("Detergents").add(new Product("Heavy Duty Liquid Detergent 2L", 350.00, 9));
		categories.get("Detergents").add(new Product("Budget Bar Detergent 200g", 45.00, 35));
		categories.get("Detergents").add(new Product("All-In-One Laundry Sheet Pack", 250.00, 8));
		categories.get("Detergents").add(new Product("Ultra-Concentrated Laundry Sheet Pack", 300.00, 7));
		categories.get("Detergents").add(new Product("Hand-Wash Only Detergent 500ml", 70.00, 20));
		categories.get("Detergents").add(new Product("Laundry Booster 500g", 140.00, 10));
		categories.get("Detergents").add(new Product("Detergent with Fabric Softener 1.8L", 330.00, 9));
		categories.get("Detergents").add(new Product("Eco-Liquid Laundry 2L", 260.00, 10));

		categories.get("Detergents").add(new Product("Rice Water Laundry Soap 500g", 95.00, 14));
		categories.get("Detergents").add(new Product("Scented Liquid Laundry 1L Fresh Breeze", 210.00, 11));
		categories.get("Detergents").add(new Product("Budget Generic Powder 750g", 110.00, 20));
		categories.get("Detergents").add(new Product("Premium Powder 1.5kg", 195.00, 12));
		categories.get("Detergents").add(new Product("Laundry Detergent 3L Mega Pack", 450.00, 8));
		categories.get("Detergents").add(new Product("Gentle Baby Powder Detergent 800g", 180.00, 10));
		categories.get("Detergents").add(new Product("Sport & Outdoor Laundry Liquid 1.2L", 250.00, 8));
		categories.get("Detergents").add(new Product("Stain Remover Powder 500g", 135.00, 15));
    }

    // Reloads the table in original index order (shows EMPTY for null slots)
    private void refreshTable() {
        tableModel.setRowCount(0);
        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);
        if (list == null) return;

        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            if (p == null) {
                tableModel.addRow(new Object[]{i, "EMPTY", "", ""});
            } else {
                tableModel.addRow(new Object[]{i, p.getName(), priceFormat.format(p.getPrice()), p.getStock()});
            }
        }
    }

    // Add product: fill first EMPTY (null) slot, otherwise append
    private void addProduct() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceText);
            stock = Integer.parseInt(stockText);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid price or stock.");
            return;
        }

        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);

        int nullIndex = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == null) { nullIndex = i; break; }
        }

        if (nullIndex != -1) {
            list.set(nullIndex, new Product(name, price, stock));
        } else {
            list.add(new Product(name, price, stock));
        }

        nameField.setText("");
        priceField.setText("");
        stockField.setText("");

        refreshTable();
        rebuildRacks();
    }

    // Edit selected product by index (table's index column holds original index)
    private void editSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }

        int originalIndex;
        try { originalIndex = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0))); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Cannot determine index."); return; }

        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);
        if (originalIndex < 0 || originalIndex >= list.size()) { JOptionPane.showMessageDialog(this, "Index out of range."); return; }

        Product p = list.get(originalIndex);
        if (p == null) { JOptionPane.showMessageDialog(this, "Selected slot is EMPTY. Use Add to place a product."); return; }

        String newName = JOptionPane.showInputDialog(this, "New name:", p.getName());
        if (newName == null || newName.trim().isEmpty()) return;
        String newPriceStr = JOptionPane.showInputDialog(this, "New price:", p.getPrice());
        String newStockStr = JOptionPane.showInputDialog(this, "New stock:", p.getStock());

        try {
            double newPrice = Double.parseDouble(newPriceStr);
            int newStock = Integer.parseInt(newStockStr);
            p.setName(newName);
            p.setPrice(newPrice);
            p.setStock(newStock);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid price or stock input.");
        }

        refreshTable();
        rebuildRacks();
    }

    // Delete => set slot to null (EMPTY)
    private void deleteSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }

        int originalIndex;
        try { originalIndex = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0))); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Cannot determine index."); return; }

        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);
        if (originalIndex < 0 || originalIndex >= list.size()) { JOptionPane.showMessageDialog(this, "Index out of range."); return; }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete product at index " + originalIndex + " (will leave EMPTY)?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        list.set(originalIndex, null);
        refreshTable();
        rebuildRacks();
    }

    // Search by index (selects even if EMPTY) or by name (first match)
    private void searchProduct() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter name or index."); return; }

        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);

        // try index
        try {
            int idx = Integer.parseInt(q);
            if (idx >= 0 && idx < list.size()) {
                for (int r = 0; r < tableModel.getRowCount(); r++) {
                    Object val = tableModel.getValueAt(r, 0);
                    if (val != null && Integer.parseInt(String.valueOf(val)) == idx) {
                        productTable.setRowSelectionInterval(r, r);
                        productTable.scrollRectToVisible(productTable.getCellRect(r, 0, true));
                        return;
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Index out of range.");
                return;
            }
        } catch (NumberFormatException ignore) {}

        // name search
        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            if (p != null && p.getName().toLowerCase().contains(q.toLowerCase())) {
                for (int r = 0; r < tableModel.getRowCount(); r++) {
                    Object val = tableModel.getValueAt(r, 0);
                    if (val != null && Integer.parseInt(String.valueOf(val)) == i) {
                        productTable.setRowSelectionInterval(r, r);
                        productTable.scrollRectToVisible(productTable.getCellRect(r, 0, true));
                        return;
                    }
                }
            }
        }

        JOptionPane.showMessageDialog(this, "Not found.");
    }

    // Low stock display 
    private void showLowStock() {
        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            if (p != null && p.getStock() <= 5) {
                sb.append("Index ").append(i).append(" - ").append(p.getName())
                  .append(" (Stock: ").append(p.getStock()).append(")\n");
            }
        }
        if (sb.length() == 0) JOptionPane.showMessageDialog(this, "No low-stock items.");
        else JOptionPane.showMessageDialog(this, sb.toString(), "Low Stock", JOptionPane.WARNING_MESSAGE);
    }

    // Display sorted (temporary) by price — does not change underlying list
    private void sortByPriceDisplay() {
        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);
        if (list == null) return;

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) if (list.get(i) != null) indices.add(i);

        indices.sort((a, b) -> Double.compare(list.get(a).getPrice(), list.get(b).getPrice()));

        tableModel.setRowCount(0);
        for (int idx : indices) {
            Product p = list.get(idx);
            tableModel.addRow(new Object[]{idx, p.getName(), priceFormat.format(p.getPrice()), p.getStock()});
        }
    }

    // Build racks visual panel
    private void rebuildRacks() {
        racksContainer.removeAll();
        String category = (String) categoryDropdown.getSelectedItem();
        ArrayList<Product> list = categories.get(category);
        if (list == null) {
            racksContainer.revalidate(); racksContainer.repaint(); return;
        }

        int maxIndex = list.size() - 1;
        if (maxIndex < 0) {
            JLabel emptyLabel = new JLabel("No products to show.");
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            racksContainer.add(emptyLabel);
            racksContainer.revalidate(); racksContainer.repaint();
            return;
        }

        int rackCount = (maxIndex / RACK_SIZE) + 1;

        for (int r = 0; r < rackCount; r++) {
            int start = r * RACK_SIZE;
            int end = Math.min(start + RACK_SIZE - 1, maxIndex);

            JPanel rackPanel = new JPanel(new BorderLayout());
            rackPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(8,8,8,8),
                    BorderFactory.createLineBorder(COLOR_ACCENT, 2)
            ));
            rackPanel.setBackground(Color.WHITE);

            JLabel rackLabel = new JLabel("Rack " + (r + 1) + " (Indexes " + start + " to " + (r*RACK_SIZE + RACK_SIZE -1) + ")");
            rackLabel.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
            rackLabel.setForeground(COLOR_ACCENT);
            rackLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            rackPanel.add(rackLabel, BorderLayout.NORTH);

            JPanel grid = new JPanel(new GridLayout(0, 5, 8, 8)); // 5 columns
            grid.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
            grid.setBackground(Color.WHITE);

            for (int idx = start; idx <= end; idx++) {
                Product p = list.get(idx);
                JPanel cell = new JPanel(new BorderLayout());
                cell.setPreferredSize(new Dimension(180, 72));
                cell.setBackground(p == null ? new Color(255, 250, 240) : COLOR_PRIMARY); // light tan for empty, primary for filled
                cell.setBorder(BorderFactory.createLineBorder(COLOR_ACCENT, 2));

                String text;
                if (p == null) {
                    text = "<html><div style='color:#8C6414;'><b>[" + idx + "]</b></div><div><i>EMPTY</i></div></html>";
                } else {
                    text = "<html><div style='color:white;'><b>[" + idx + "] " + escapeHtml(p.getName()) + "</b></div>"
                         + "<div style='color:white;'>₱" + priceFormat.format(p.getPrice()) + " - " + p.getStock() + " pcs</div></html>";
                }

                JLabel cellLabel = new JLabel(text);
                cellLabel.setBorder(BorderFactory.createEmptyBorder(6,8,6,8));
                // set font and color adjustments handled in HTML
                cell.add(cellLabel, BorderLayout.CENTER);

                final int selectedIndex = idx;
                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        // select corresponding table row
                        for (int tr = 0; tr < tableModel.getRowCount(); tr++) {
                            Object val = tableModel.getValueAt(tr, 0);
                            if (val != null && Integer.parseInt(String.valueOf(val)) == selectedIndex) {
                                productTable.setRowSelectionInterval(tr, tr);
                                productTable.scrollRectToVisible(productTable.getCellRect(tr, 0, true));
                                break;
                            }
                        }
                    }
                });

                grid.add(cell);
            }

            rackPanel.add(grid, BorderLayout.CENTER);
            racksContainer.add(rackPanel);
        }

        racksContainer.revalidate();
        racksContainer.repaint();
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
    }
}
