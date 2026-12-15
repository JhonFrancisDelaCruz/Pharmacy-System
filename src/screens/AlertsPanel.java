
package screens;

import util.Theme;
import dao.BatchDAO;
import dao.ProductDAO;
import dao.StockDAO;
import java.util.Map;
import java.util.Set;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Batch;
import model.Product;
import util.Refreshable;
import util.UiHelper;

public class AlertsPanel extends javax.swing.JPanel implements Refreshable {

    
    public AlertsPanel() {
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
        // Builds the form controls managed by the NetBeans Swing Form Editor.

    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Expiry and stock alerts");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Medicine", "Batch", "Qty", "Expiry", "Status", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true
            };

            // Checks is cell editable and returns whether the condition is satisfied.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jButton1.setBackground(new java.awt.Color(0, 153, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("All");

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setText("Expired");

        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setText("Near Expiry");

        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton4.setText("Low Stock");

        jLabel1.setText("Near expiry means " + util.AppSettings.get().getNearExpiryDays() + " days or less. Expired batches cannot be sold.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 834, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addContainerGap(71, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private DefaultTableModel model;
    private final List<Batch> rows = new ArrayList<>(); // null = low stock row
    private String filter = "All";

// Saves or updates up using the supplied values.
private void setup() {
        model = UiHelper.setupTable(jTable1, "Medicine", "Batch", "Qty", "Expiry", "Status", "Suggested action");
        javax.swing.JButton slow = new javax.swing.JButton("Slow-moving");
        javax.swing.JButton[] buttons = {jButton1, jButton2, jButton3, jButton4, slow};
        String[] filters = {"All", "Expired", "Near expiry", "Low stock", "Slow-moving"};
        for (int i = 0; i < buttons.length; i++) {
            String choice = filters[i];
            javax.swing.JButton button = buttons[i];
            Theme.secondary(button);
            button.addActionListener(e -> {
                filter = choice;
                for (javax.swing.JButton other : buttons) {
                    Theme.secondary(other);
                }
                Theme.primary(button);
                refresh();
            });
        }
        Theme.primary(jButton1);

        javax.swing.JPanel body = Theme.clear(new java.awt.BorderLayout(0, 14));
        body.add(UiHelper.row(buttons), java.awt.BorderLayout.NORTH);
        body.add(Theme.table(jTable1, jScrollPane1));

        jLabel1.setForeground(Theme.MUTED);
        jLabel1.setText("<html>Near expiry means " + util.AppSettings.get().getNearExpiryDays() + " days or less. Slow-moving means no sale in 90 days and "
                + "expiry within 6 months. Expired batches cannot be sold.</html>");
        javax.swing.JPanel actions = UiHelper.row(UiHelper.button("Mark as discounted", this::discount),
                UiHelper.button("Request supplier swap", this::swap),
                Theme.danger(UiHelper.button("Remove expired batch", this::remove)));
        javax.swing.JPanel footer = Theme.clear(new java.awt.BorderLayout(0, 8));
        footer.add(jLabel1, java.awt.BorderLayout.NORTH);
        footer.add(actions, java.awt.BorderLayout.EAST);
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(200);
        jTable1.getColumnModel().getColumn(4).setPreferredWidth(110);
        jTable1.getColumnModel().getColumn(5).setPreferredWidth(190);
        Theme.page(this, jLabel2, "Items that need action", null, body, footer);
    }

    @Override
    // Updates  so the latest state is displayed.
    public void refresh() {
        try {
            model.setRowCount(0);
            rows.clear();
            Set<Integer> quiet = new StockDAO().productsWithoutRecentSales();
            Map<Integer, String> done = new StockDAO().latestActions();
            for (Batch b : new BatchDAO().findInStock()) {
                if (b.isExpired()) {
                    addRow(b, b.getProductName(), b.getBatchNumber(), b.getQuantity(), b.getExpiryDate(),
                            "Expired", "Remove from stock");
                } else if (b.isSlowMoving(quiet.contains(b.getProductId()))) {
                    addRow(b, b.getProductName(), b.getBatchNumber(), b.getQuantity(), b.getExpiryDate(),
                            "Slow-moving", done.getOrDefault(b.getId(), "Discount 30% or bundle"));
                } else if (b.isNearExpiry()) {
                    addRow(b, b.getProductName(), b.getBatchNumber(), b.getQuantity(), b.getExpiryDate(),
                            "Near expiry", "Sell first");
                }
            }
            for (Product p : new ProductDAO().search("")) {
                if (p.isLowStock()) {
                    addRow(null, p.getName(), "-", p.getStock(), "-", "Low stock", "Reorder");
                }
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs add row as part of this class's responsibility.
    private void addRow(Batch batch, Object... cells) {
        if (filter.equals("All") || filter.equals(cells[4])) {
            rows.add(batch);
            model.addRow(cells);
        }
    }

    /** The selected batch if the row is a slow-moving one, otherwise null. */
    // Performs selected slow as part of this class's responsibility.
    private Batch selectedSlow() {
        int row = UiHelper.selectedRow(jTable1);
        if (row < 0 || rows.get(row) == null || !"Slow-moving".equals(model.getValueAt(row, 4))) {
            UiHelper.warn(this, "Select a slow-moving row first.");
            return null;
        }
        return rows.get(row);
    }

    // Performs discount as part of this class's responsibility.
    private void discount() {
        Batch batch = selectedSlow();
        if (batch == null) {
            return;
        }
        String answer = javax.swing.JOptionPane.showInputDialog(this,
                "Discount percent for " + batch.getProductName() + " (1 to 90):", "30");
        if (answer == null) {
            return;
        }
        try {
            int percent = Integer.parseInt(answer.trim());
            if (percent < 1 || percent > 90) {
                throw new NumberFormatException();
            }
            new StockDAO().logAction(batch.getId(), "Discounted " + percent + "%");
            refresh();
        } catch (NumberFormatException e) {
            UiHelper.warn(this, "Enter a whole number from 1 to 90.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Performs swap as part of this class's responsibility.
    private void swap() {
        Batch batch = selectedSlow();
        if (batch == null) {
            return;
        }
        try {
            new StockDAO().logAction(batch.getId(), "Swap requested");
            refresh();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Removes the requested  while preserving related data rules.
    private void remove() {
        int row = UiHelper.selectedRow(jTable1);
        if (row < 0 || rows.get(row) == null || !rows.get(row).isExpired()) {
            UiHelper.warn(this, "Select an expired batch first.");
            return;
        }
        Batch batch = rows.get(row);
        if (!UiHelper.confirm(this, "Remove " + batch.getQuantity() + " expired " + batch.getProductName()
                + " (batch " + batch.getBatchNumber() + ") from stock?")) {
            return;
        }
        try {
            new BatchDAO().dispose(batch.getId());
            UiHelper.info(this, "Expired batch removed.");
            refresh();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
