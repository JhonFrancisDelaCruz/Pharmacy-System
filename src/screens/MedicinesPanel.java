package screens;

import util.Theme;
import dao.BatchDAO;
import dao.ProductDAO;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Batch;
import model.Product;
import util.Refreshable;
import util.UiHelper;

public class MedicinesPanel extends javax.swing.JPanel implements Refreshable {

    
    // Creates medicines panel with the supplied values and prepares its required state.
    public MedicinesPanel() {
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    // Builds the form controls managed by the NetBeans Swing Form Editor.
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(882, 616));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Medicines");

        jButton1.setBackground(new java.awt.Color(0, 153, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Add Medicine");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setBackground(new java.awt.Color(102, 102, 102));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Edit");

        jButton3.setBackground(new java.awt.Color(204, 51, 0));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Delete");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Category", "Stock", "Price", "Reorder At"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            // Returns whether is cell editable is true.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 847, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jTextField1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(19, 19, 19))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 1, Short.MAX_VALUE))
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(149, 149, 149))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Handles the j button1 action performed operation for this screen.
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        openForm(null, null);
    }//GEN-LAST:event_jButton1ActionPerformed

    private DefaultTableModel model;
    private List<Product> products = new ArrayList<>();

// Updates p with the supplied value.
private void setup() {
        model = UiHelper.setupTable(jTable1, "ID", "Name", "Category", "Stock", "Price", "Reorder At", "Location");
        Theme.searchTable(jTextField1, "Search medicines: type any words, e.g. pain A2", jTable1);
        Theme.primary(jButton1).setText("Add Medicine");
        Theme.secondary(jButton2);
        Theme.danger(jButton3);

        javax.swing.JPanel searchBar = Theme.clear(new java.awt.BorderLayout(8, 0));
        searchBar.add(jTextField1);

        javax.swing.JPanel body = Theme.clear(new java.awt.BorderLayout(0, 14));
        body.add(searchBar, java.awt.BorderLayout.NORTH);
        body.add(Theme.table(jTable1, jScrollPane1));
        jTable1.getColumnModel().getColumn(1).setPreferredWidth(220);
        Theme.page(this, jLabel1, "Add, update and remove medicines",
                UiHelper.row(UiHelper.button("Show Info", this::showInfo),
                        UiHelper.button("Show on shelf map", this::showOnMap),
                        UiHelper.button("Add Stock", this::fastAddStock), jButton2, jButton3, jButton1), body, null);

        jButton2.addActionListener(e -> edit());
        jButton3.addActionListener(e -> delete());
    }

    private void fastAddStock() {
        // The dialog can open without a table selection; a selected row is preselected.
        Product product = selectedOrNull();
        FastAddStockDialog dialog = new FastAddStockDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), product);
        dialog.setVisible(true);
        refresh();
    }

    // Reloads the latest data and refreshes the displayed controls.
    @Override
    public void refresh() {
        try {
            products = new ProductDAO().search("");
            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{p.getCode(), p.getName(), p.getCategory(), p.getStock(),
                    "₱" + p.getPrice(), p.getReorderLevel(), p.getLocation()});
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    private java.util.function.Consumer<Product> shelfOpener;

    /** Lets the main window open the shelf map for a medicine. */

    public void setShelfOpener(java.util.function.Consumer<Product> opener) {
        this.shelfOpener = opener;
    }

    /** Opens a read-only view of the selected medicine and its stock batches. */
    private void showInfo() {
        Product product = selected();
        if (product == null) {
            return;
        }
        try {
            List<Batch> batches = new BatchDAO().findByProduct(product.getId());

            JPanel details = Theme.clear(new BorderLayout(0, 12));
            JPanel summary = Theme.card(new java.awt.GridLayout(0, 2, 12, 8));
            summary.add(infoLabel("Medicine"));
            summary.add(infoValue(product.getName()));
            summary.add(infoLabel("Medicine code"));
            summary.add(infoValue(product.getCode()));
            summary.add(infoLabel("Category"));
            summary.add(infoValue(product.getCategory()));
            summary.add(infoLabel("Selling price"));
            summary.add(infoValue("₱" + product.getPrice()));
            summary.add(infoLabel("Available stock"));
            summary.add(infoValue(String.valueOf(product.getStock())));
            summary.add(infoLabel("Reorder level"));
            summary.add(infoValue(String.valueOf(product.getReorderLevel())));
            summary.add(infoLabel("Shelf location"));
            summary.add(infoValue(product.getLocation().equals("-") ? "Not assigned" : product.getLocation()));
            details.add(summary, BorderLayout.NORTH);

            String[] columns = {"Batch number", "Supplier ID", "Quantity", "Expiry date", "Status"};
            DefaultTableModel batchModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (Batch batch : batches) {
                String expiry = batch.getExpiryDate() == null ? "Does not expire" : batch.getExpiryDate().toString();
                String status;
                if (batch.getQuantity() <= 0) {
                    status = "Depleted";
                } else if (batch.isExpired()) {
                    status = "Expired";
                } else if (batch.isNearExpiry()) {
                    status = "Near expiry";
                } else {
                    status = "Available";
                }
                batchModel.addRow(new Object[]{batch.getBatchNumber(), batch.getSupplierId(),
                    batch.getQuantity(), expiry, status});
            }
            if (batches.isEmpty()) {
                batchModel.addRow(new Object[]{"No batch records", "-", "-", "-", "-"});
            }

            javax.swing.JTable batchTable = new javax.swing.JTable(batchModel);
            javax.swing.JScrollPane batchScroll = new javax.swing.JScrollPane(batchTable);
            JPanel batchCard = Theme.card(new BorderLayout(0, 8));
            javax.swing.JLabel batchHeading = new javax.swing.JLabel("Stock batches");
            batchHeading.setFont(Theme.font(java.awt.Font.BOLD, 13));
            batchHeading.setForeground(Theme.TEXT);
            batchCard.add(batchHeading, BorderLayout.NORTH);
            batchCard.add(Theme.table(batchTable, batchScroll), BorderLayout.CENTER);
            details.add(batchCard, BorderLayout.CENTER);
            details.setPreferredSize(new java.awt.Dimension(650, 390));
            Theme.restyleTree(details);
            JOptionPane.showMessageDialog(this, details, "Medicine information",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    private javax.swing.JLabel infoLabel(String text) {
        javax.swing.JLabel label = new javax.swing.JLabel(text);
        label.setForeground(Theme.MUTED);
        label.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        return label;
    }

    private javax.swing.JLabel infoValue(String text) {
        javax.swing.JLabel label = new javax.swing.JLabel(text == null || text.isBlank() ? "-" : text);
        label.setForeground(Theme.TEXT);
        label.setFont(Theme.font(java.awt.Font.BOLD, 12));
        return label;
    }

    // Displays the requested information to the user.
    private void showOnMap() {
        Product product = selected();
        if (product != null && shelfOpener != null) {
            shelfOpener.accept(product);
        }
    }

    // Returns the selected medicine without showing a warning.
    private Product selectedOrNull() {
        int viewRow = jTable1.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = jTable1.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= products.size()) {
            return null;
        }
        return products.get(modelRow);
    }

    // Handles the selected operation for this screen.
    private Product selected() {
        int viewRow = UiHelper.selectedRow(jTable1);
        if (viewRow < 0) {
            UiHelper.warn(this, "Select a medicine in the table first.");
            return null;
        }
        // Search applies a view filter/sorter, so map the visible row back
        // to the model row before reading the matching product.
        int modelRow = jTable1.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= products.size()) {
            return null;
        }
        return products.get(modelRow);
    }

    // Handles the edit operation for this screen.
    private void edit() {
        Product product = selected();
        if (product == null) {
            return;
        }
        try {
            List<Batch> batches = new BatchDAO().findByProduct(product.getId());
            Batch batch = batches.isEmpty() ? null : batches.get(0);
            if (batches.size() > 1) {
                batch = (Batch) JOptionPane.showInputDialog(this, "Which batch do you want to edit?",
                        "Choose batch", JOptionPane.QUESTION_MESSAGE, null, batches.toArray(), batch);
                if (batch == null) {
                    return;
                }
            }
            openForm(product, batch);
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Displays the requested information to the user.
    private void openForm(Product product, Batch batch) {
        MedicineFormDialog dialog = new MedicineFormDialog((JFrame) SwingUtilities.getWindowAncestor(this), true);
        if (product != null) {
            dialog.edit(product, batch);
        }
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refresh();
    }

    // Removes one or more selected medicines while preserving historical sales.
    private void delete() {
        int[] selectedRows = UiHelper.selectedRows(jTable1);
        if (selectedRows.length == 0) {
            UiHelper.warn(this, "Select one or more medicines first. Hold Ctrl to select separate rows, or Shift to select a range.");
            return;
        }
        List<Product> selectedProducts = new ArrayList<>();
        List<Integer> selectedProductIds = new ArrayList<>();
        for (int row : selectedRows) {
            if (row >= 0 && row < products.size()) {
                Product product = products.get(row);
                selectedProducts.add(product);
                selectedProductIds.add(product.getId());
            }
        }
        if (selectedProducts.isEmpty()) return;
        String names = selectedProducts.size() == 1
                ? selectedProducts.get(0).getName()
                : selectedProducts.size() + " selected medicines";
        if (!UiHelper.confirm(this, "Remove " + names + " and set their remaining stock to zero? Historical sales will be kept.")) {
            return;
        }
        try {
            new ProductDAO().deleteMany(selectedProductIds);
            UiHelper.info(this, selectedProducts.size() + " medicine(s) removed from active inventory.");
            refresh();
        } catch (SecurityException e) {
            UiHelper.warn(this, "Only an Admin can delete medicines. Log in using an Admin account.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
