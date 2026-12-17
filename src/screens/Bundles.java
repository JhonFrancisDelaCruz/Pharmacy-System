package screens;

import dao.BundleDAO;
import dao.ProductDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.Bundle;
import model.Product;
import util.Theme;
import util.UiHelper;

public class Bundles extends javax.swing.JPanel implements util.Refreshable {

    // Creates bundles with the supplied values and prepares its required state.
    public Bundles() {
        initComponents();
        setup();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    // Builds the form controls managed by the NetBeans Swing Form Editor.
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jToggleButton1 = new javax.swing.JToggleButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Bundles");

        jToggleButton1.setBackground(new java.awt.Color(0, 153, 51));
        jToggleButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jToggleButton1.setForeground(new java.awt.Color(255, 255, 255));
        jToggleButton1.setText("New bundle");

        jLabel1.setText("Quick-select buttons for the Sales screen. One click adds every item and deducts each one from stock.");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(153, 153, 153), null));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Fever kit");

        jLabel7.setText("3 items 0.00");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(153, 153, 153), null));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Wound care");

        jLabel8.setText("3 items 0.00");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(jLabel8)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(153, 153, 153), null));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Travel kit");

        jLabel9.setText("3 items 0.00");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, 179, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(153, 153, 153), null));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Cough and cold");

        jLabel10.setText("3 items 0.00");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 186, Short.MAX_VALUE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addComponent(jLabel10)
                .addContainerGap())
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Item", "Qty in kit", "Regular price", "In stock", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, true, false
            };

            // Returns whether is cell editable is true.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jButton1.setText("Add item");

        jButton2.setText("Delete bundle");

        jButton3.setBackground(new java.awt.Color(0, 153, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Save bundle");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jToggleButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(22, 22, 22))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jToggleButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 56, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
        );
    }// </editor-fold>//GEN-END:initComponents

    private DefaultTableModel model;
    private List<Bundle> bundles = new ArrayList<>();
    private Bundle current = new Bundle(0, "");
    private final JTextField nameField = new JTextField();
    private final JTextField bundleSearchField = new JTextField();
    private final JPanel cards = UiHelper.row();

    // Updates p with the supplied value.
    private void setup() {
        model = UiHelper.setupTable(jTable1, "Medicine", "Qty", "Price", "Subtotal");
        jTable1.setAutoCreateRowSorter(false);
        jTable1.setRowSorter(null);
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(260);
        Theme.field(nameField, "Bundle name, for example Fever kit");
        nameField.setPreferredSize(new java.awt.Dimension(300, 38));
        // Keep the unsaved draft synchronized while the user types. A screen refresh
        // must never replace the draft and clear the name field.
        nameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void syncName() {
                if (current.getId() == 0) {
                    current.setName(nameField.getText());
                }
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { syncName(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { syncName(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { syncName(); }
        });
        Theme.field(bundleSearchField, "Search bundles by name...");
        bundleSearchField.setPreferredSize(new java.awt.Dimension(210, 36));
        bundleSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { showCards(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { showCards(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { showCards(); }
        });
        Theme.primary(newBundleButton());
        Theme.secondary(jButton1).setText("Add item");
        Theme.danger(jButton2).setText("Delete bundle");
        Theme.primary(jButton3).setText("Save bundle");
        jLabel1.setForeground(Theme.MUTED);
        jButton1.addActionListener(e -> addItem());
        jButton2.addActionListener(e -> deleteBundle());
        jButton3.addActionListener(e -> save());

        JPanel cardBar = Theme.clear(new java.awt.BorderLayout(12, 0));
        cardBar.add(bundleSearchField, java.awt.BorderLayout.WEST);
        cardBar.add(cards, java.awt.BorderLayout.CENTER);
        cardBar.add(newButton, java.awt.BorderLayout.EAST);

        JPanel editor = Theme.clear(new java.awt.BorderLayout(0, 12));
        JPanel nameRow = UiHelper.row(new javax.swing.JLabel("Name"), nameField,
                UiHelper.button("Remove item", this::removeItem));
        editor.add(nameRow, java.awt.BorderLayout.NORTH);
        editor.add(Theme.table(jTable1, jScrollPane1));

        JPanel body = Theme.clear(new java.awt.BorderLayout(0, 16));
        body.add(cardBar, java.awt.BorderLayout.NORTH);
        body.add(editor);

        JPanel footer = Theme.clear(new java.awt.BorderLayout());
        footer.add(UiHelper.row(jButton1), java.awt.BorderLayout.WEST);
        footer.add(UiHelper.row(jButton2, jButton3), java.awt.BorderLayout.EAST);
        Theme.page(this, jLabel2, "Quick-select buttons for the Sales screen. One click adds every item "
                + "and deducts each one from stock.", null, body, footer);
    }

    private final JButton newButton = new JButton("New bundle");

    // Handles the new bundle button operation for this screen.
    private JButton newBundleButton() {
        newButton.addActionListener(e -> {
            current = new Bundle(0, "");
            showCurrent();
            showCards();
            nameField.requestFocusInWindow();
        });
        return newButton;
    }

    // Reloads the latest data and refreshes the displayed controls.
    @Override
    public void refresh() {
        try {
            bundles = new BundleDAO().findAll();
        } catch (SQLException e) {
            UiHelper.error(this, e);
            return;
        }
        Bundle same = null;
        for (Bundle b : bundles) {
            if (b.getId() == current.getId() && current.getId() != 0) {
                same = b;
            }
        }
        // Keep an unsaved bundle draft intact. Replacing it here would erase
        // the name and medicines whenever another part of the app refreshes this page.
        current = same != null ? same : current.getId() == 0 ? current
                : bundles.isEmpty() ? new Bundle(0, "") : bundles.get(0);
        showCards();
        showCurrent();
    }

    /** One selectable card for each saved bundle. */

    private void showCards() {
        cards.removeAll();
        ButtonGroup group = new ButtonGroup();
        String keyword = bundleSearchField.getText().trim().toLowerCase();
        for (Bundle b : bundles) {
            if (!b.getName().toLowerCase().contains(keyword)) {
                continue;
            }
            JToggleButton card = new JToggleButton("<html><b>" + b.getName() + "</b><br>"
                    + b.getItems().size() + " items · ₱" + b.getTotal().setScale(2) + "</html>");
            Theme.chip(card);
            card.setFont(Theme.font(java.awt.Font.PLAIN, 12));
            card.setPreferredSize(new java.awt.Dimension(150, 48));
            card.setSelected(b.getId() == current.getId());
            card.addActionListener(e -> {
                current = b;
                showCurrent();
            });
            group.add(card);
            cards.add(card);
        }
        cards.revalidate();
        cards.repaint();
    }

    // Displays the requested information to the user.
    private void showCurrent() {
        nameField.setText(current.getName());
        jButton3.setText(current.getId() == 0 ? "Save new bundle" : "Update bundle");
        showItems();
    }

    /** Refreshes only the item table, so a name that is being typed is kept. */

    private void showItems() {
        model.setRowCount(0);
        for (Bundle.Item item : current.getItems()) {
            model.addRow(new Object[]{item.getProduct().getName(), item.getQuantity(),
                "₱" + item.getProduct().getPrice(), "₱" + item.getSubtotal()});
        }
    }

    // Adds a medicine through a searchable picker so users do not need to scroll a long dropdown.
    private void addItem() {
        try {
            List<Product> allProducts = new ProductDAO().search("");
            if (allProducts.isEmpty()) {
                UiHelper.warn(this, "There are no active medicines to add. Add a medicine first.");
                return;
            }

            javax.swing.JTextField searchField = new javax.swing.JTextField();
            javax.swing.DefaultListModel<Product> listModel = new javax.swing.DefaultListModel<>();
            javax.swing.JList<Product> productList = new javax.swing.JList<>(listModel);
            productList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            productList.setVisibleRowCount(9);
            productList.setCellRenderer((list, product, index, selected, focus) -> {
                javax.swing.JLabel label = new javax.swing.JLabel(
                        "<html><b>" + product.getName() + "</b> &nbsp; · &nbsp; "
                        + product.getCategory() + "<br><span style='color:#777'>Stock: "
                        + product.getStock() + " &nbsp; | &nbsp; Price: ₱"
                        + product.getPrice() + "</span></html>");
                label.setOpaque(true);
                label.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 9, 7, 9));
                label.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
                label.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
                return label;
            });

            Runnable filterProducts = () -> {
                String keyword = searchField.getText().trim().toLowerCase();
                listModel.clear();
                for (Product product : allProducts) {
                    if (keyword.isEmpty()
                            || product.getName().toLowerCase().contains(keyword)
                            || product.getCategory().toLowerCase().contains(keyword)) {
                        listModel.addElement(product);
                    }
                }
                if (!listModel.isEmpty()) {
                    productList.setSelectedIndex(0);
                }
            };
            searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filterProducts.run(); }
                @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filterProducts.run(); }
                @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filterProducts.run(); }
            });
            filterProducts.run();

            JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
            Theme.spinner(qty);
            JPanel form = new JPanel(new java.awt.BorderLayout(0, 8));
            JPanel searchPanel = new JPanel(new java.awt.BorderLayout(0, 4));
            searchPanel.add(new javax.swing.JLabel("Search by medicine name or category"), java.awt.BorderLayout.NORTH);
            searchPanel.add(searchField, java.awt.BorderLayout.CENTER);
            form.add(searchPanel, java.awt.BorderLayout.NORTH);
            form.add(new javax.swing.JScrollPane(productList), java.awt.BorderLayout.CENTER);
            JPanel quantityPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
            quantityPanel.add(new javax.swing.JLabel("Quantity in this bundle:"));
            quantityPanel.add(qty);
            form.add(quantityPanel, java.awt.BorderLayout.SOUTH);
            form.setPreferredSize(new java.awt.Dimension(460, 390));

            searchField.requestFocusInWindow();
            int choice = javax.swing.JOptionPane.showConfirmDialog(this, form,
                    "Add medicine to bundle", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.PLAIN_MESSAGE);
            if (choice != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            Product product = productList.getSelectedValue();
            if (product == null) {
                UiHelper.warn(this, "Select a medicine from the list.");
                return;
            }

            int amount = (Integer) qty.getValue();
            for (Bundle.Item item : current.getItems()) {
                if (item.getProduct().getId() == product.getId()) {
                    int previousQuantity = item.getQuantity();
                    item.setQuantity(previousQuantity + amount);
                    showItems();
                    if (!persistAddedItem()) {
                        item.setQuantity(previousQuantity);
                        showItems();
                    }
                    return;
                }
            }

            Bundle.Item addedItem = new Bundle.Item(product, amount);
            current.getItems().add(addedItem);
            showItems();
            if (!persistAddedItem()) {
                current.getItems().remove(addedItem);
                showItems();
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Saves an addition immediately for an existing bundle so a later screen refresh
    // cannot reload the old database contents and make the new medicine disappear.
    // New bundles remain drafts until the user clicks Save new bundle.
    private boolean persistAddedItem() {
        if (current.getId() == 0) {
            return true;
        }
        try {
            current.setName(nameField.getText().trim());
            int savedId = current.getId();
            new BundleDAO().save(current);
            for (Bundle saved : new BundleDAO().findAll()) {
                if (saved.getId() == savedId) {
                    current = saved;
                    break;
                }
            }
            bundles = new BundleDAO().findAll();
            showCards();
            showItems();
            return true;
        } catch (SQLException e) {
            UiHelper.error(this, e);
            return false;
        }
    }

    // Removes the selected medicine and immediately persists the change for saved bundles.
    private void removeItem() {
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            UiHelper.warn(this, "Select an item in the table first.");
            return;
        }

        int row = jTable1.convertRowIndexToModel(selectedRow);
        if (row < 0 || row >= current.getItems().size()) {
            UiHelper.warn(this, "The selected item could not be found. Please select it again.");
            return;
        }

        Bundle.Item removedItem = current.getItems().remove(row);
        showItems();

        // A saved bundle must persist removals immediately; otherwise reloading
        // the bundle can show the old database item again.
        if (current.getId() != 0) {
            try {
                current.setName(nameField.getText().trim());
                new BundleDAO().save(current);
                int savedId = current.getId();
                refresh();
                for (Bundle saved : bundles) {
                    if (saved.getId() == savedId) {
                        current = saved;
                        break;
                    }
                }
                showCards();
                showCurrent();
                UiHelper.info(this, removedItem.getProduct().getName() + " was removed from the bundle.");
            } catch (SQLException e) {
                // Restore the item in the editor when the database save fails.
                current.getItems().add(Math.min(row, current.getItems().size()), removedItem);
                showItems();
                UiHelper.error(this, e);
            }
        }
    }

    // Saves the supplied values to the configured data store.
    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            UiHelper.warn(this, "Enter a bundle name.");
            return;
        }
        if (current.getItems().isEmpty()) {
            UiHelper.warn(this, "Add at least one item to the bundle.");
            return;
        }
        current.setName(name);
        boolean updating = current.getId() != 0;
        try {
            new BundleDAO().save(current);
            if (updating) {
                int savedId = current.getId();
                UiHelper.info(this, "Bundle updated successfully.");
                refresh();
                for (Bundle saved : bundles) {
                    if (saved.getId() == savedId) {
                        current = saved;
                        break;
                    }
                }
                showCards();
                showCurrent();
            } else {
                UiHelper.info(this, "Bundle saved. You can create another bundle now.");
                current = new Bundle(0, "");
                refresh();
                nameField.requestFocusInWindow();
            }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                UiHelper.warn(this, "A bundle named \"" + name + "\" already exists.");
            } else {
                UiHelper.error(this, e);
            }
        }
    }

    // Removes the selected record while enforcing the applicable rules.
    private void deleteBundle() {
        if (current.getId() == 0) {
            UiHelper.warn(this, "Choose a saved bundle first.");
            return;
        }
        if (!UiHelper.confirm(this, "Delete the bundle \"" + current.getName() + "\"?")) {
            return;
        }
        try {
            new BundleDAO().delete(current.getId());
            current = new Bundle(0, "");
            refresh();
        } catch (SecurityException e) {
            UiHelper.warn(this, "Only an Admin can delete bundles. Log in using an Admin account.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JToggleButton jToggleButton1;
    // End of variables declaration//GEN-END:variables
}
