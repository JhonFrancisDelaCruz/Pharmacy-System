
package screens;

import dao.BundleDAO;
import dao.InteractionDAO;
import dao.MissedSaleDAO;
import java.util.HashSet;
import java.util.Set;
import model.Bundle;

import util.Theme;
import dao.BatchDAO;
import dao.ProductDAO;
import dao.SaleDAO;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Batch;
import model.Product;
import model.Sale;
import model.SaleItem;
import model.Role;
import model.User;
import util.Refreshable;
import util.UiHelper;
import util.Validator;

public class SalesPanel extends javax.swing.JPanel implements Refreshable {

    
    public SalesPanel() {
        this(new User(1, "user", "Cashier", Role.CASHIER, true, false));
    }

    public SalesPanel(User user) {
        this.user = user;
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
        // Builds the form controls managed by the NetBeans Swing Form Editor.

    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        qty = new javax.swing.JButton();
        addToCart = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        NewSaleTable = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        Total = new javax.swing.JLabel();
        Cash = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        Change = new javax.swing.JLabel();
        CompleteSale = new javax.swing.JButton();

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(util.Theme.TEXT);
        jLabel2.setText("New sale");

        qty.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        qty.setText("Qty");

        addToCart.setBackground(util.Theme.GREEN);
        addToCart.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        addToCart.setForeground(new java.awt.Color(255, 255, 255));
        addToCart.setText("Add to cart");

        NewSaleTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Medicine", "Batch use", "Qty", "Price", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, true, true
            };

            // Checks is cell editable and returns whether the condition is satisfied.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(NewSaleTable);
        if (NewSaleTable.getColumnModel().getColumnCount() > 0) {
            NewSaleTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        }

        jPanel1.setBackground(util.Theme.SURFACE);

        Total.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        Total.setText("TOTAL ₱0");

        jLabel3.setText("Cash");

        Change.setText("Change ₱0.00");

        CompleteSale.setBackground(util.Theme.GREEN);
        CompleteSale.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        CompleteSale.setForeground(new java.awt.Color(255, 255, 255));
        CompleteSale.setText("Complete sale");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(Total, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(95, 95, 95)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Cash, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Change)
                .addGap(34, 34, 34)
                .addComponent(CompleteSale, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(Cash, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel3)
                        .addComponent(Change)
                        .addComponent(CompleteSale, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(Total))
                .addContainerGap(27, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 834, Short.MAX_VALUE)
                        .addGap(29, 29, 29))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(search, javax.swing.GroupLayout.PREFERRED_SIZE, 643, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(qty)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(addToCart, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(search)
                    .addComponent(addToCart, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(qty, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 185, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );
    }// </editor-fold>//GEN-END:initComponents

    private final User user;
    private final Sale sale = new Sale();
    private final JComboBox<Product> matches = new JComboBox<>();
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private DefaultTableModel model;

    private final javax.swing.JPanel bundleRow = UiHelper.row();
    private final javax.swing.JLabel missedText = new javax.swing.JLabel();
    private final javax.swing.JButton logMissed = new javax.swing.JButton("Log missed request");
    private javax.swing.JPanel missedBar;
    private final javax.swing.JLabel warning = new javax.swing.JLabel();
    private javax.swing.JPanel warningBar;
    private final javax.swing.JButton removeConflict = new javax.swing.JButton("Remove conflict");
    private final Set<Integer> conflictRows = new HashSet<>();
    private List<InteractionDAO.Conflict> conflicts = new ArrayList<>();

    // discount choices; percents come from Settings (Senior / PWD / promo presets)
    private int[] discountPercents = {0, 20, 20, 0};
    private final JComboBox<String> discountBox = new JComboBox<>();
    private final javax.swing.JTextField customDiscount = new javax.swing.JTextField(4);
    private final javax.swing.JLabel discountNote = new javax.swing.JLabel(" ");
    private final javax.swing.JLabel summary = new javax.swing.JLabel(" ");
    private int customChoiceIndex = 3;

    // Saves or updates up using the supplied values.
    private void setup() {
        model = UiHelper.setupTable(NewSaleTable, "Medicine", "Batch used", "Qty", "Price", "Discount", "Subtotal", "Check");
        NewSaleTable.setAutoCreateRowSorter(false);
        NewSaleTable.setRowSorter(null);
        NewSaleTable.putClientProperty("flagRows", (java.util.function.IntPredicate) conflictRows::contains);
        Theme.search(search, "Search medicine", this::findProducts);
        search.setPreferredSize(new java.awt.Dimension(260, 38));
        Theme.combo(matches);
        Theme.spinner(quantity);
        quantity.setPreferredSize(new java.awt.Dimension(80, 38));
        Theme.primary(addToCart);
        Theme.primary(CompleteSale);
        Theme.danger(removeConflict);
        Theme.danger(logMissed);
        Theme.field(Cash, "0.00");
        Cash.setColumns(9);
        Total.setFont(Theme.font(java.awt.Font.BOLD, 26));
        Change.setFont(Theme.font(java.awt.Font.BOLD, 14));

        javax.swing.JPanel picker = Theme.clear(new java.awt.BorderLayout(8, 0));
        picker.add(search, java.awt.BorderLayout.WEST);
        picker.add(matches, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel add = Theme.clear(new java.awt.BorderLayout(8, 0));
        add.add(quantity, java.awt.BorderLayout.WEST);
        add.add(addToCart, java.awt.BorderLayout.EAST);
        picker.add(add, java.awt.BorderLayout.EAST);

        missedText.setForeground(Theme.RED);
        missedBar = Theme.card(new java.awt.BorderLayout(12, 0));
        missedBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 14));
        missedBar.add(missedText, java.awt.BorderLayout.CENTER);
        missedBar.add(logMissed, java.awt.BorderLayout.EAST);
        missedBar.setVisible(false);

        warning.setForeground(Theme.RED);
        warningBar = Theme.card(new java.awt.BorderLayout());
        warningBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        warningBar.add(warning);
        warningBar.setVisible(false);

        rebuildDiscountOptions();
        Theme.combo(discountBox);
        discountBox.setPreferredSize(new java.awt.Dimension(220, 38));
        Theme.field(customDiscount, "0");
        customDiscount.setPreferredSize(new java.awt.Dimension(70, 38));
        customDiscount.setVisible(false);
        discountNote.setForeground(Theme.MUTED);
        discountNote.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        summary.setForeground(Theme.MUTED);
        summary.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        javax.swing.JLabel discountLabel = new javax.swing.JLabel("Discount");
        discountLabel.setFont(Theme.font(java.awt.Font.BOLD, 13));
        javax.swing.JPanel discountRow = UiHelper.row(discountLabel, discountBox, customDiscount, discountNote);
        discountBox.addActionListener(e -> {
            customDiscount.setVisible(discountBox.getSelectedIndex() == customChoiceIndex);
            applyDiscount();
        });
        customDiscount.getDocument().addDocumentListener(changed(this::applyDiscount));

        javax.swing.JPanel top = Theme.clear(null);
        top.setLayout(new javax.swing.BoxLayout(top, javax.swing.BoxLayout.Y_AXIS));
        for (javax.swing.JComponent part : new javax.swing.JComponent[]{bundleRow, picker, discountRow, missedBar, warningBar}) {
            part.setAlignmentX(0f);
            top.add(part);
            top.add(javax.swing.Box.createVerticalStrut(10));
        }
        javax.swing.JPanel body = Theme.clear(new java.awt.BorderLayout(0, 4));
        body.add(top, java.awt.BorderLayout.NORTH);
        body.add(Theme.table(NewSaleTable, jScrollPane1));

        javax.swing.JPanel payment = UiHelper.row(jLabel3, Cash, new javax.swing.JLabel(" "), Change,
                new javax.swing.JLabel(" "), removeConflict, CompleteSale);
        javax.swing.JPanel right = Theme.clear(new java.awt.GridBagLayout());
        right.add(payment);
        javax.swing.JPanel footer = Theme.card(new java.awt.BorderLayout());
        javax.swing.JPanel totals = Theme.clear(new java.awt.GridLayout(0, 1, 0, 0));
        totals.add(Total);
        totals.add(summary);
        footer.add(totals, java.awt.BorderLayout.WEST);
        footer.add(right, java.awt.BorderLayout.EAST);
        Theme.page(this, jLabel2, "Record what the customer buys",
                UiHelper.row(UiHelper.button("Remove item", this::removeItem),
                        UiHelper.button("Clear cart", this::clearCart)), body, footer);

        matches.addActionListener(e -> updateMissedBar());
        Cash.getDocument().addDocumentListener(changed(this::showChange));
        addToCart.addActionListener(e -> addItem());
        CompleteSale.addActionListener(e -> completeSale());
        logMissed.addActionListener(e -> logMissedRequest());
        removeConflict.addActionListener(e -> removeConflicts());

        applySalesTheme();
        // Keep Sales colors in sync when Dark Mode is toggled in Settings
        util.AppSettings.get().addListener(this::applySalesTheme);
    }

    /** Apply current Theme palette to Sales controls (light and dark). */
    // Performs apply sales theme as part of this class's responsibility.
    private void applySalesTheme() {
        setBackground(Theme.PAGE);
        setOpaque(true);

        if (jLabel2 != null) {
            jLabel2.setForeground(Theme.TEXT);
        }
        if (jLabel3 != null) {
            jLabel3.setForeground(Theme.TEXT);
        }
        if (Total != null) {
            Total.setForeground(Theme.TEXT);
            Total.setFont(Theme.font(java.awt.Font.BOLD, 26));
        }
        if (Change != null) {
            Change.setForeground(Theme.MUTED);
            Change.setFont(Theme.font(java.awt.Font.BOLD, 14));
        }
        if (summary != null) {
            summary.setForeground(Theme.MUTED);
        }
        if (discountNote != null) {
            discountNote.setForeground(Theme.MUTED);
        }
        if (missedText != null) {
            missedText.setForeground(Theme.RED);
        }
        if (warning != null) {
            warning.setForeground(Theme.RED);
        }
        if (Cash != null) {
            Cash.setBackground(Theme.SURFACE);
            Cash.setForeground(Theme.TEXT);
            Cash.setCaretColor(Theme.TEXT);
        }
        if (customDiscount != null) {
            customDiscount.setBackground(Theme.SURFACE);
            customDiscount.setForeground(Theme.TEXT);
            customDiscount.setCaretColor(Theme.TEXT);
        }
        if (search != null) {
            search.setBackground(Theme.SURFACE);
            search.setForeground(Theme.TEXT);
            search.setCaretColor(Theme.TEXT);
        }
        if (NewSaleTable != null) {
            NewSaleTable.setBackground(Theme.SURFACE);
            NewSaleTable.setForeground(Theme.TEXT);
            NewSaleTable.setGridColor(Theme.LINE);
            NewSaleTable.setSelectionBackground(Theme.selectionFill());
            NewSaleTable.setSelectionForeground(Theme.TEXT);
            if (NewSaleTable.getTableHeader() != null) {
                NewSaleTable.getTableHeader().setBackground(
                        Theme.isDark() ? new java.awt.Color(24, 30, 38) : Theme.SURFACE);
                NewSaleTable.getTableHeader().setForeground(Theme.MUTED);
            }
            NewSaleTable.repaint();
        }
        if (jScrollPane1 != null) {
            jScrollPane1.getViewport().setBackground(Theme.SURFACE);
            jScrollPane1.setBackground(Theme.SURFACE);
        }

        Theme.restyleTree(this);
        revalidate();
        repaint();
    }

    // Performs changed as part of this class's responsibility.
    private DocumentListener changed(Runnable action) {
        return new DocumentListener() {
            @Override
            // Performs insert update as part of this class's responsibility.
            public void insertUpdate(DocumentEvent e) { action.run(); }

            @Override
            // Removes the requested update while preserving related data rules.
            public void removeUpdate(DocumentEvent e) { action.run(); }

            @Override
            // Performs changed update as part of this class's responsibility.
            public void changedUpdate(DocumentEvent e) { action.run(); }
        };
    }

    @Override
    // Updates  so the latest state is displayed.
    public void refresh() {
        applySalesTheme();
        rebuildDiscountOptions();
        search.setText("");
        findProducts();
        clearCart();
        loadBundles();
    }

    // Retrieves bundles for the current operation.
    private void loadBundles() {
        bundleRow.removeAll();
        javax.swing.JLabel label = new javax.swing.JLabel("Bundles");
        label.setFont(Theme.font(java.awt.Font.BOLD, 13));
        bundleRow.add(label);
        try {
            List<Bundle> bundles = new BundleDAO().findAll();
            for (Bundle bundle : bundles) {
                bundleRow.add(UiHelper.button(bundle.getName(), () -> addBundle(bundle)));
            }
            if (bundles.isEmpty()) {
                bundleRow.add(new javax.swing.JLabel("None yet. Create one on the Bundles screen."));
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
        bundleRow.revalidate();
        bundleRow.repaint();
    }

    /** One click adds every item of the bundle, or nothing if any item is short. */
    // Performs add bundle as part of this class's responsibility.
    private void addBundle(Bundle bundle) {
        if (bundle.getItems().isEmpty()) {
            UiHelper.warn(this, bundle.getName() + " has no items yet.");
            return;
        }
        for (Bundle.Item item : bundle.getItems()) {
            SaleItem inCart = sale.find(item.getProduct().getId());
            int wanted = item.getQuantity() + (inCart == null ? 0 : inCart.getQuantity());
            if (wanted > item.getProduct().getStock()) {
                UiHelper.warn(this, "Not enough " + item.getProduct().getName() + " (have "
                        + item.getProduct().getStock() + ", need " + wanted + "). The bundle was not added.");
                return;
            }
        }
        try {
            for (Bundle.Item item : bundle.getItems()) {
                putInCart(item.getProduct(), item.getQuantity());
            }
            showCart();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Retrieves products for the current operation.
    private void findProducts() {
        try {
            matches.removeAllItems();
            for (Product p : new ProductDAO().search(search.getText())) {
                matches.addItem(p);
            }
            updateMissedBar();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** Shows the "log missed request" strip when what the customer wants cannot be sold. */
    // Updates missed bar so the latest state is displayed.
    private void updateMissedBar() {
        String typed = search.getText().trim();
        Product product = (Product) matches.getSelectedItem();
        boolean missing = !typed.isEmpty() && (product == null || product.getStock() == 0);
        missedBar.setVisible(missing);
        if (missing) {
            String name = product == null ? typed : product.getName();
            missedText.setText("<html><b>" + name + (product == null ? " is not in the system." : " is out of stock.")
                    + "</b> A customer asked for it? Log it so the owner knows what to order.</html>");
        }
        missedBar.getParent().revalidate();
    }

    // Performs log missed request as part of this class's responsibility.
    private void logMissedRequest() {
        Product product = (Product) matches.getSelectedItem();
        String name = product == null ? search.getText().trim() : product.getName();
        try {
            new MissedSaleDAO().log(product == null ? 0 : product.getId(), name, (Integer) quantity.getValue());
            UiHelper.info(this, "Logged. It will show in Reports and help the Reorder list.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs add item as part of this class's responsibility.
    private void addItem() {
        Product product = (Product) matches.getSelectedItem();
        if (product == null) {
            UiHelper.warn(this, "Search and choose a medicine first.");
            return;
        }
        SaleItem item = sale.find(product.getId());
        int wanted = (Integer) quantity.getValue() + (item == null ? 0 : item.getQuantity());
        if (wanted > product.getStock()) {
            UiHelper.warn(this, "Only " + product.getStock() + " of " + product.getName()
                    + " can be sold. Expired stock cannot be sold.");
            return;
        }
        try {
            putInCart(product, (Integer) quantity.getValue());
            showCart();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** Adds quantity of a product to the cart (stock was already checked). */
    // Performs put in cart as part of this class's responsibility.
    private void putInCart(Product product, int add) throws SQLException {
        SaleItem item = sale.find(product.getId());
        int wanted = add + (item == null ? 0 : item.getQuantity());
        if (item == null) {
            item = new SaleItem(product, wanted);
            item.setBatchUsed(batchesFor(product, wanted));
            sale.add(item);
        } else {
            item.setBatchUsed(batchesFor(product, wanted));
            item.setQuantity(wanted);
        }
        item.setAutoDiscount(batchDiscount(product, wanted));
    }

    /**
     * Discount that comes by itself from the batches that will be used: a batch marked
     * "Discounted 30%" on the Alerts screen is sold 30% cheaper.
     */
    private BigDecimal batchDiscount(Product product, int needed) throws SQLException {
        java.util.Map<Integer, Integer> percents = new dao.StockDAO().discountPercents();
        BigDecimal off = BigDecimal.ZERO;
        for (Batch b : new BatchDAO().findByProduct(product.getId())) {
            if (needed > 0 && b.getQuantity() > 0 && product.canSell(b.getExpiryDate(), LocalDate.now())) {
                int take = Math.min(needed, b.getQuantity());
                needed -= take;
                int percent = percents.getOrDefault(b.getId(), 0);
                off = off.add(product.getPrice().multiply(BigDecimal.valueOf((long) take * percent))
                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP));
            }
        }
        return off;
    }

    /** Rebuilds Senior/PWD/promo options from AppSettings. */
    // Performs rebuild discount options as part of this class's responsibility.
    private void rebuildDiscountOptions() {
        util.AppSettings s = util.AppSettings.get();
        int senior = s.getSeniorDiscountPercent();
        int pwd = s.getPwdDiscountPercent();
        int[] promos = s.promoPresetPercents();
        java.util.List<String> names = new java.util.ArrayList<>();
        java.util.List<Integer> pcts = new java.util.ArrayList<>();
        names.add("No discount");
        pcts.add(0);
        names.add("Senior citizen " + senior + "%");
        pcts.add(senior);
        names.add("PWD " + pwd + "%");
        pcts.add(pwd);
        for (int p : promos) {
            names.add("Promo " + p + "%");
            pcts.add(p);
        }
        names.add("Custom %");
        pcts.add(0);
        customChoiceIndex = names.size() - 1;
        discountPercents = pcts.stream().mapToInt(Integer::intValue).toArray();
        discountBox.removeAllItems();
        for (String n : names) {
            discountBox.addItem(n);
        }
    }

    /** Reads the chosen discount, tells the cart and shows the new prices. */
    // Performs apply discount as part of this class's responsibility.
    private void applyDiscount() {
        int choice = discountBox.getSelectedIndex();
        if (choice < 0 || choice >= discountPercents.length) {
            choice = 0;
        }
        BigDecimal percent = BigDecimal.valueOf(discountPercents[choice]);
        discountNote.setText(" ");
        if (choice == customChoiceIndex) {
            try {
                percent = new BigDecimal(customDiscount.getText().trim());
                if (percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                percent = BigDecimal.ZERO;
                discountNote.setText(customDiscount.getText().isBlank() ? "Type a percent from 0 to 100"
                        : "Percent must be a number from 0 to 100");
            }
        } else if (choice > 0) {
            discountNote.setText("Best discount for each item is applied automatically");
        }
        sale.setCustomerPercent(percent);
        showCart();
    }

    /** Which batches will be used, earliest expiry first. */
    // Performs batches for as part of this class's responsibility.
    private String batchesFor(Product product, int needed) throws SQLException {
        List<String> used = new ArrayList<>();
        for (Batch b : new BatchDAO().findByProduct(product.getId())) {
            if (needed > 0 && b.getQuantity() > 0 && product.canSell(b.getExpiryDate(), LocalDate.now())) {
                used.add(b.getBatchNumber());
                needed -= b.getQuantity();
            }
        }
        return String.join(", ", used);
    }

    // Displays show cart to the user.
    private void showCart() {
        checkInteractions();
        model.setRowCount(0);
        for (int i = 0; i < sale.getItems().size(); i++) {
            SaleItem item = sale.getItems().get(i);
            BigDecimal off = item.getDiscount(sale.getCustomerPercent());
            model.addRow(new Object[]{item.getProduct().getName(), item.getBatchUsed(), item.getQuantity(),
                "₱" + item.getProduct().getPrice(),
                off.signum() == 0 ? "-" : "-₱" + off.setScale(2),
                "₱" + item.getSubtotal().subtract(off).setScale(2),
                conflictRows.contains(i) ? "Conflict" : "OK"});
        }
        Total.setText("Total  ₱" + sale.getTotal().setScale(2));
        summary.setText(sale.getDiscount().signum() == 0 ? " "
                : "Price ₱" + sale.getSubtotal().setScale(2) + "  −  Discount ₱" + sale.getDiscount().setScale(2));
        showChange();
    }

    /** Looks for medicines in the cart that should not be sold together. */
    // Checks check interactions and returns whether the condition is satisfied.
    private void checkInteractions() {
        conflictRows.clear();
        conflicts = new ArrayList<>();
        try {
            List<String> names = new ArrayList<>();
            for (SaleItem item : sale.getItems()) {
                names.add(item.getProduct().getName());
            }
            conflicts = new InteractionDAO().check(names);
            StringBuilder text = new StringBuilder("<html><b>Interaction warning:</b> ");
            for (InteractionDAO.Conflict c : conflicts) {
                conflictRows.add(c.first);
                conflictRows.add(c.second);
                text.append(names.get(c.first)).append(" and ").append(names.get(c.second)).append(": ")
                        .append(c.warning).append(" ");
            }
            text.append("Check with the pharmacist before selling.</html>");
            warning.setText(text.toString());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
        warningBar.setVisible(!conflicts.isEmpty());
        removeConflict.setVisible(!conflicts.isEmpty());
        warningBar.getParent().revalidate();
    }

    /** Takes out the medicine that was added later from each conflicting pair. */
    // Removes the requested conflicts while preserving related data rules.
    private void removeConflicts() {
        while (!conflicts.isEmpty()) {
            sale.remove(conflicts.get(0).second);
            checkInteractions();
        }
        showCart();
    }

    // Displays show change to the user.
    private void showChange() {
        String text = "Change ₱0.00";
        try {
            BigDecimal change = sale.getChange(new BigDecimal(Cash.getText().trim()));
            if (change.signum() >= 0) {
                text = "Change ₱" + change.setScale(2, java.math.RoundingMode.HALF_UP);
            }
        } catch (NumberFormatException e) {
            // cash is empty or still being typed
        }
        Change.setText(text);
    }

    // Removes the requested item while preserving related data rules.
    private void removeItem() {
        int row = NewSaleTable.getSelectedRow();
        if (row < 0) {
            UiHelper.warn(this, "Select an item in the cart first.");
            return;
        }
        sale.remove(row);
        showCart();
    }

    // Removes the requested cart while preserving related data rules.
    private void clearCart() {
        sale.clear();
        discountBox.setSelectedIndex(0);
        customDiscount.setText("");
        sale.setCustomerPercent(BigDecimal.ZERO);
        Cash.setText("");
        quantity.setValue(1);
        showCart();
    }

    // Performs complete sale as part of this class's responsibility.
    private void completeSale() {
        if (sale.isEmpty()) {
            UiHelper.warn(this, "The cart is empty.");
            return;
        }
        try {
            BigDecimal cash = Validator.money(Cash.getText(), "Cash");
            if (sale.getChange(cash).signum() < 0) {
                UiHelper.warn(this, "Cash is less than the total.");
                return;
            }
            if (!conflicts.isEmpty() && !UiHelper.confirm(this,
                    "Some medicines in this cart may interact.\nHas the pharmacist approved this sale?")) {
                return;
            }
            new SaleDAO().completeSale(sale, user.getId(), cash);
            UiHelper.info(this, "Sale completed. " + Change.getText());
            refresh();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField Cash;
    private javax.swing.JLabel Change;
    private javax.swing.JButton CompleteSale;
    private javax.swing.JTable NewSaleTable;
    private javax.swing.JLabel Total;
    private javax.swing.JButton addToCart;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton qty;
    private javax.swing.JTextField search;
    // End of variables declaration//GEN-END:variables
}
