package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Product;
import service.StoreService;

public class StoreGUI extends JFrame {
    // Modern Color Palette
    private static final Color BG_APP = new Color(244, 246, 250);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color HEADER_DARK = new Color(15, 23, 42);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color SUCCESS_HOVER = new Color(21, 128, 61);
    private static final Color WARNING = new Color(217, 119, 6);
    private static final Color WARNING_HOVER = new Color(180, 83, 9);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);
    private static final Color ROW_ALT = new Color(248, 250, 252);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private final StoreService service = new StoreService();

    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Mouse", "Keyboard", "Headphone"});
    private final DefaultListModel<Product> productListModel = new DefaultListModel<>();
    private final JList<Product> productList = new JList<>(productListModel);
    private final JLabel lblSelectedName = new JLabel("Select a product");
    private final JLabel lblSelectedPrice = new JLabel("৳0");
    private final JLabel lblSelectedStock = new JLabel("Stock: 0");
    private final JTextField txtQty = new JTextField("1", 4);

    // Stat labels
    private final JLabel lblStatProducts = new JLabel("0");
    private final JLabel lblStatUnits = new JLabel("0");
    private final JLabel lblStatLow = new JLabel("0");

    private final DefaultTableModel stockTableModel = new DefaultTableModel(
            new String[]{"ID", "Category", "Product Name", "Price (৳)", "Stock"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    // Add Product inputs
    private final JComboBox<String> addCategoryBox = new JComboBox<>(new String[]{"Mouse", "Keyboard", "Headphone"});
    private final JTextField txtNewName = new JTextField(12);
    private final JTextField txtNewPrice = new JTextField(6);
    private final JTextField txtNewStock = new JTextField(4);

    // Update Price inputs
    private final JComboBox<Product> priceProductBox = new JComboBox<>();
    private final JTextField txtNewPriceUpdate = new JTextField(7);

    public StoreGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setTitle("IT Store Management System");
        setSize(1160, 740);
        setMinimumSize(new Dimension(980, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);

        initUI();
        askWhatToBuyOnStartup();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));

        // 1. Top Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_DARK);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("IT Store Manager");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Inventory, Sales & Pricing Control  •  Mouse • Keyboard • Headphone");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(new Color(148, 163, 184));

        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(subtitle);
        headerPanel.add(titleGroup, BorderLayout.WEST);

        // Quick Stat Pills inside Header
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        statsRow.setOpaque(false);
        statsRow.add(createStatPill("Total Products", lblStatProducts, new Color(56, 189, 248)));
        statsRow.add(createStatPill("Units in Stock", lblStatUnits, new Color(74, 222, 128)));
        statsRow.add(createStatPill("Low Stock (<7)", lblStatLow, new Color(251, 191, 36)));
        headerPanel.add(statsRow, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 2. Main Body Container
        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setBackground(BG_APP);
        body.setBorder(new EmptyBorder(16, 20, 18, 20));

        // Center Split: Buy Card (Left) + Inventory Table Card (Right)
        JPanel centerGrid = new JPanel(new BorderLayout(14, 0));
        centerGrid.setOpaque(false);

        JPanel buyCard = createCardPanel("Browse & Checkout");
        buyCard.setPreferredSize(new Dimension(410, 420));

        JPanel topBuy = new JPanel(new BorderLayout(8, 0));
        topBuy.setOpaque(false);
        topBuy.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel catLbl = new JLabel("Category:");
        catLbl.setFont(FONT_BOLD);
        catLbl.setForeground(TEXT_DARK);
        categoryBox.setFont(FONT_BODY);
        categoryBox.setBackground(Color.WHITE);
        topBuy.add(catLbl, BorderLayout.WEST);
        topBuy.add(categoryBox, BorderLayout.CENTER);
        buyCard.add(topBuy, BorderLayout.NORTH);

        // Custom Styled Product List
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productList.setFixedCellHeight(56);
        productList.setBackground(Color.WHITE);
        productList.setCellRenderer(new ProductCellRenderer());
        JScrollPane listScroll = new JScrollPane(productList);
        listScroll.setBorder(new LineBorder(BORDER_LIGHT, 1));
        buyCard.add(listScroll, BorderLayout.CENTER);

        // Checkout Summary Box
        JPanel checkoutBox = new JPanel(new BorderLayout(8, 8));
        checkoutBox.setBackground(new Color(248, 250, 252));
        checkoutBox.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(10, 0, 0, 0),
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_LIGHT, 1),
                        new EmptyBorder(10, 12, 10, 12)
                )
        ));

        JPanel selectedInfo = new JPanel(new BorderLayout());
        selectedInfo.setOpaque(false);
        lblSelectedName.setFont(FONT_BOLD);
        lblSelectedName.setForeground(TEXT_DARK);
        lblSelectedPrice.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSelectedPrice.setForeground(PRIMARY);
        lblSelectedStock.setFont(FONT_SUBTITLE);
        lblSelectedStock.setForeground(TEXT_MUTED);

        JPanel leftSel = new JPanel();
        leftSel.setOpaque(false);
        leftSel.setLayout(new BoxLayout(leftSel, BoxLayout.Y_AXIS));
        leftSel.add(lblSelectedName);
        leftSel.add(lblSelectedStock);

        selectedInfo.add(leftSel, BorderLayout.WEST);
        selectedInfo.add(lblSelectedPrice, BorderLayout.EAST);
        checkoutBox.add(selectedInfo, BorderLayout.NORTH);

        JPanel checkoutAction = new JPanel(new BorderLayout(8, 0));
        checkoutAction.setOpaque(false);
        JPanel qtyGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        qtyGroup.setOpaque(false);
        JLabel qLbl = new JLabel("Qty:");
        qLbl.setFont(FONT_BOLD);
        qLbl.setForeground(TEXT_DARK);
        styleTextField(txtQty);
        txtQty.setHorizontalAlignment(JTextField.CENTER);
        qtyGroup.add(qLbl);
        qtyGroup.add(txtQty);

        JButton btnCheckout = createStyledButton("Checkout Now", SUCCESS, SUCCESS_HOVER);
        checkoutAction.add(qtyGroup, BorderLayout.WEST);
        checkoutAction.add(btnCheckout, BorderLayout.CENTER);
        checkoutBox.add(checkoutAction, BorderLayout.SOUTH);

        buyCard.add(checkoutBox, BorderLayout.SOUTH);

        // Right: Inventory Table Card
        JPanel stockCard = createCardPanel("Inventory & Remaining Stock");
        JTable stockTable = new JTable(stockTableModel);
        styleTable(stockTable);
        JScrollPane tableScroll = new JScrollPane(stockTable);
        tableScroll.setBorder(new LineBorder(BORDER_LIGHT, 1));
        tableScroll.getViewport().setBackground(Color.WHITE);
        stockCard.add(tableScroll, BorderLayout.CENTER);

        centerGrid.add(buyCard, BorderLayout.WEST);
        centerGrid.add(stockCard, BorderLayout.CENTER);
        body.add(centerGrid, BorderLayout.CENTER);

        // 3. Bottom Management Row (2 Side-by-Side Cards)
        JPanel manageRow = new JPanel(new GridLayout(1, 2, 14, 0));
        manageRow.setOpaque(false);

        // Add Product Card
        JPanel addCard = createCardPanel("Add New Product");
        JPanel addForm = new JPanel(new GridBagLayout());
        addForm.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        addCategoryBox.setFont(FONT_BODY);
        styleTextField(txtNewName);
        styleTextField(txtNewPrice);
        styleTextField(txtNewStock);
        JButton btnAdd = createStyledButton("Add Product", PRIMARY, PRIMARY_HOVER);

        g.gridx = 0; g.gridy = 0; addForm.add(makeLabel("Category"), g);
        g.gridx = 1; g.weightx = 0.4; addForm.add(addCategoryBox, g);
        g.gridx = 2; g.weightx = 0; addForm.add(makeLabel("Name"), g);
        g.gridx = 3; g.weightx = 0.6; addForm.add(txtNewName, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0; addForm.add(makeLabel("Price (৳)"), g);
        g.gridx = 1; g.weightx = 0.4; addForm.add(txtNewPrice, g);
        g.gridx = 2; g.weightx = 0; addForm.add(makeLabel("Stock"), g);
        g.gridx = 3; g.weightx = 0.6; addForm.add(txtNewStock, g);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; g.insets = new Insets(10, 4, 2, 4);
        addForm.add(btnAdd, g);
        addCard.add(addForm, BorderLayout.CENTER);

        // Update Price Card
        JPanel updateCard = createCardPanel("Update Product Price");
        JPanel updateForm = new JPanel(new GridBagLayout());
        updateForm.setOpaque(false);
        GridBagConstraints u = new GridBagConstraints();
        u.insets = new Insets(4, 4, 4, 6);
        u.fill = GridBagConstraints.HORIZONTAL;

        priceProductBox.setFont(FONT_BODY);
        styleTextField(txtNewPriceUpdate);
        JButton btnUpdatePrice = createStyledButton("Update Price", WARNING, WARNING_HOVER);

        u.gridx = 0; u.gridy = 0; u.weightx = 0; updateForm.add(makeLabel("Select Product"), u);
        u.gridx = 1; u.weightx = 1.0; updateForm.add(priceProductBox, u);

        u.gridx = 0; u.gridy = 1; u.weightx = 0; updateForm.add(makeLabel("New Price (৳)"), u);
        u.gridx = 1; u.weightx = 1.0; updateForm.add(txtNewPriceUpdate, u);

        u.gridx = 0; u.gridy = 2; u.gridwidth = 2; u.insets = new Insets(10, 4, 2, 4);
        updateForm.add(btnUpdatePrice, u);
        updateCard.add(updateForm, BorderLayout.CENTER);

        manageRow.add(addCard);
        manageRow.add(updateCard);
        body.add(manageRow, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        // Listeners
        categoryBox.addActionListener(e -> refreshProductList());
        productList.addListSelectionListener(e -> updateSelectedInfo());
        btnCheckout.addActionListener(e -> handleCheckout());
        btnAdd.addActionListener(e -> handleAddProduct());
        btnUpdatePrice.addActionListener(e -> handleUpdatePrice());

        refreshAll();
    }

    private JPanel createCardPanel(String headingText) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel heading = new JLabel(headingText);
        heading.setFont(FONT_SECTION);
        heading.setForeground(TEXT_DARK);
        heading.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        card.add(heading, BorderLayout.NORTH);
        return card;
    }

    private JPanel createStatPill(String labelText, JLabel valueLabel, Color accent) {
        JPanel pill = new JPanel();
        pill.setBackground(new Color(30, 41, 59));
        pill.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        pill.setLayout(new BoxLayout(pill, BoxLayout.Y_AXIS));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(new Color(203, 213, 225));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        pill.add(valueLabel);
        pill.add(lbl);
        return pill;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
    }

    private JButton createStyledButton(String text, Color bg, Color hover) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_LIGHT);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(HEADER_DARK);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                c.setBackground(HEADER_DARK);
                c.setForeground(Color.WHITE);
                setFont(FONT_BOLD);
                setOpaque(true);
                setBorder(BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 0, 1, 1, new Color(30, 41, 59)),
                        new EmptyBorder(0, 8, 0, 8)
                ));
                setHorizontalAlignment(column == 3 || column == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return c;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(TEXT_DARK);
                    if (column == 4 && value instanceof Integer) {
                        int st = (Integer) value;
                        c.setForeground(st < 7 ? new Color(220, 38, 38) : new Color(22, 163, 74));
                    }
                }
                setHorizontalAlignment(column == 3 || column == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(95);
        table.getColumnModel().getColumn(2).setPreferredWidth(230);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
    }

    private static class ProductCellRenderer extends JPanel implements ListCellRenderer<Product> {
        private final JLabel lblName = new JLabel();
        private final JLabel lblPrice = new JLabel();
        private final JLabel lblStock = new JLabel();

        public ProductCellRenderer() {
            setLayout(new BorderLayout(8, 2));
            setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                    new EmptyBorder(8, 12, 8, 12)
            ));

            lblName.setFont(FONT_BOLD);
            lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblStock.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            JPanel right = new JPanel();
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
            lblPrice.setAlignmentX(Component.RIGHT_ALIGNMENT);
            lblStock.setAlignmentX(Component.RIGHT_ALIGNMENT);
            right.add(lblPrice);
            right.add(lblStock);

            add(lblName, BorderLayout.CENTER);
            add(right, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Product> list, Product p,
                int index, boolean isSelected, boolean cellHasFocus) {
            lblName.setText(p.getName());
            lblPrice.setText("৳" + (int) p.getPrice());
            lblStock.setText("Stock: " + p.getStock());

            if (isSelected) {
                setBackground(new Color(219, 234, 254));
                lblName.setForeground(HEADER_DARK);
                lblPrice.setForeground(PRIMARY);
                lblStock.setForeground(TEXT_DARK);
            } else {
                setBackground(index % 2 == 0 ? Color.WHITE : ROW_ALT);
                lblName.setForeground(TEXT_DARK);
                lblPrice.setForeground(PRIMARY);
                if (p.getStock() < 7) {
                    lblStock.setForeground(new Color(220, 38, 38));
                } else if (p.getStock() < 12) {
                    lblStock.setForeground(WARNING);
                } else {
                    lblStock.setForeground(SUCCESS);
                }
            }
            return this;
        }
    }

    private void askWhatToBuyOnStartup() {
        String[] options = {"Mouse", "Keyboard", "Headphone"};
        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Welcome to IT Store! What would you like to buy today?",
                "Select Category",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        if (choice != null) {
            categoryBox.setSelectedItem(choice);
            refreshProductList();
        }
    }

    private void handleCheckout() {
        Product selected = productList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a product first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String result = service.checkout(selected, qty);
        JOptionPane.showMessageDialog(this, result, "Order Status", JOptionPane.INFORMATION_MESSAGE);
        txtQty.setText("1");
        refreshAll();
    }

    private void handleAddProduct() {
        try {
            String cat = (String) addCategoryBox.getSelectedItem();
            String name = txtNewName.getText();
            double price = Double.parseDouble(txtNewPrice.getText().trim());
            int stock = Integer.parseInt(txtNewStock.getText().trim());

            if (service.addProduct(cat, name, price, stock)) {
                JOptionPane.showMessageDialog(this, "Product added to " + cat + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
                txtNewName.setText("");
                txtNewPrice.setText("");
                txtNewStock.setText("");
                categoryBox.setSelectedItem(cat);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid input. Check name, price, and stock.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and Stock must be valid numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdatePrice() {
        Product selected = (Product) priceProductBox.getSelectedItem();
        if (selected == null) return;
        try {
            double newPrice = Double.parseDouble(txtNewPriceUpdate.getText().trim());
            if (service.updatePrice(selected.getId(), newPrice)) {
                JOptionPane.showMessageDialog(this, "Price updated for " + selected.getName(), "Updated", JOptionPane.INFORMATION_MESSAGE);
                txtNewPriceUpdate.setText("");
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Price must be greater than 0.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid price.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAll() {
        refreshProductList();
        refreshStockTable();
        refreshPriceDropdown();
        refreshStats();
    }

    private void refreshProductList() {
        String cat = (String) categoryBox.getSelectedItem();
        List<Product> list = service.getByCategory(cat);
        int prevIndex = productList.getSelectedIndex();
        productListModel.clear();
        for (Product p : list) {
            productListModel.addElement(p);
        }
        if (!productListModel.isEmpty()) {
            productList.setSelectedIndex(Math.min(Math.max(prevIndex, 0), productListModel.size() - 1));
        }
        updateSelectedInfo();
    }

    private void updateSelectedInfo() {
        Product p = productList.getSelectedValue();
        if (p != null) {
            lblSelectedName.setText(p.getName());
            lblSelectedPrice.setText("৳" + (int) p.getPrice());
            lblSelectedStock.setText("Remaining Stock: " + p.getStock() + " pcs");
        } else {
            lblSelectedName.setText("Select a product");
            lblSelectedPrice.setText("৳0");
            lblSelectedStock.setText("Remaining Stock: 0 pcs");
        }
    }

    private void refreshStockTable() {
        stockTableModel.setRowCount(0);
        for (Product p : service.getAllProducts()) {
            stockTableModel.addRow(new Object[]{
                    p.getId(), p.getCategory(), p.getName(), (int) p.getPrice(), p.getStock()
            });
        }
    }

    private void refreshPriceDropdown() {
        priceProductBox.removeAllItems();
        for (Product p : service.getAllProducts()) {
            priceProductBox.addItem(p);
        }
    }

    private void refreshStats() {
        List<Product> all = service.getAllProducts();
        int totalUnits = 0;
        int lowStock = 0;
        for (Product p : all) {
            totalUnits += p.getStock();
            if (p.getStock() < 7) lowStock++;
        }
        lblStatProducts.setText(String.valueOf(all.size()));
        lblStatUnits.setText(String.valueOf(totalUnits));
        lblStatLow.setText(String.valueOf(lowStock));
    }
}