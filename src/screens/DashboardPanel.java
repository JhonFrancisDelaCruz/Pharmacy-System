/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package screens;

import util.Theme;
import dao.BatchDAO;
import dao.MissedSaleDAO;
import dao.ProductDAO;
import dao.ReorderDAO;
import dao.StockDAO;
import java.time.YearMonth;
import java.util.Set;
import java.sql.SQLException;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Batch;
import model.Product;
import util.Refreshable;
import util.UiHelper;

public class DashboardPanel extends javax.swing.JPanel implements Refreshable {

    
    public DashboardPanel() {
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jRadioButton1 = new javax.swing.JRadioButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        TotalMedicines = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        NearExpiry = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        LowStock = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        Expired = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        NeedsAttentionTable = new javax.swing.JTable();

        jRadioButton1.setText("jRadioButton1");

        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Total Medicines");

        TotalMedicines.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        TotalMedicines.setText("0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(TotalMedicines, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 24, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TotalMedicines, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Near Expiry");

        NearExpiry.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        NearExpiry.setText("0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 166, Short.MAX_VALUE)
                    .addComponent(NearExpiry, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(NearExpiry, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("Low Stock");

        LowStock.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        LowStock.setText("0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(LowStock, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 8, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LowStock, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 51, 51));
        jLabel5.setText("Expired");

        Expired.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        Expired.setText("0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 166, Short.MAX_VALUE)
                    .addComponent(Expired, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Expired, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Dashboard");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Needs Attention");

        NeedsAttentionTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Medicine", "Batch", "Expiry", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            // Checks is cell editable and returns whether the condition is satisfied.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(NeedsAttentionTable);
        if (NeedsAttentionTable.getColumnModel().getColumnCount() > 0) {
            NeedsAttentionTable.getColumnModel().getColumn(0).setResizable(false);
            NeedsAttentionTable.getColumnModel().getColumn(0).setPreferredWidth(200);
            NeedsAttentionTable.getColumnModel().getColumn(1).setResizable(false);
            NeedsAttentionTable.getColumnModel().getColumn(2).setResizable(false);
            NeedsAttentionTable.getColumnModel().getColumn(3).setResizable(false);
        }

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 33, Short.MAX_VALUE)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(20, 20, 20))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 315, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(118, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private DefaultTableModel model;

// Saves or updates up using the supplied values.
private void setup() {
        model = UiHelper.setupTable(NeedsAttentionTable, "Medicine", "Batch", "Expiry", "Status");

        javax.swing.JPanel stats = Theme.clear(new java.awt.GridLayout(1, 4, 16, 0));
        stats.add(Theme.stat(jLabel2, TotalMedicines, Theme.TEXT));
        stats.add(Theme.stat(jLabel3, LowStock, Theme.AMBER));
        stats.add(Theme.stat(jLabel4, NearExpiry, Theme.AMBER));
        stats.add(Theme.stat(jLabel5, Expired, Theme.RED));

        javax.swing.JPanel links = Theme.clear(new java.awt.GridLayout(1, 3, 16, 0));
        links.add(linkCard("Items to reorder", reorderCount, Theme.GREEN, "Open reorder list", "Reorder"));
        links.add(linkCard("Missed requests this month", missedCount, Theme.RED, "See what to order", "Reports"));
        links.add(linkCard("Slow-moving stock at risk", slowCount, Theme.AMBER, "Action needed", "Alerts"));

        javax.swing.JPanel top = Theme.clear(new java.awt.GridLayout(0, 1, 0, 14));
        top.add(stats);
        top.add(links);

        jLabel10.setFont(Theme.font(java.awt.Font.BOLD, 15));
        javax.swing.JPanel list = Theme.clear(new java.awt.BorderLayout(0, 10));
        list.add(jLabel10, java.awt.BorderLayout.NORTH);
        list.add(Theme.table(NeedsAttentionTable, jScrollPane1));

        javax.swing.JPanel body = Theme.clear(new java.awt.BorderLayout(0, 18));
        body.add(top, java.awt.BorderLayout.NORTH);
        body.add(list);
        Theme.page(this, jLabel1, "Stock and expiry overview", null, body, null);
    }

    private final javax.swing.JLabel reorderCount = new javax.swing.JLabel("0");
    private final javax.swing.JLabel missedCount = new javax.swing.JLabel("0");
    private final javax.swing.JLabel slowCount = new javax.swing.JLabel("0");
    private java.util.function.Consumer<String> navigator;

    /** Lets the cards open other screens. */
    // Saves or updates navigator using the supplied values.
    public void setNavigator(java.util.function.Consumer<String> navigator) {
        this.navigator = navigator;
    }

    /** A summary card that opens another screen when clicked. */
    // Performs link card as part of this class's responsibility.
    private javax.swing.JPanel linkCard(String title, javax.swing.JLabel value, java.awt.Color color,
            String caption, String screen) {
        javax.swing.JPanel card = Theme.stat(new javax.swing.JLabel(title), value, color);
        javax.swing.JLabel link = new javax.swing.JLabel(caption);
        link.setFont(Theme.font(java.awt.Font.BOLD, 12));
        link.setForeground(Theme.GREEN);
        link.setAlignmentX(0f);
        card.add(javax.swing.Box.createVerticalStrut(4));
        card.add(link);
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            // Performs mouse clicked as part of this class's responsibility.
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (navigator != null) {
                    navigator.accept(screen);
                }
            }
        });
        return card;
    }

    @Override
    // Updates  so the latest state is displayed.
    public void refresh() {
        try {
            List<Product> products = new ProductDAO().search("");
            Set<Integer> quiet = new StockDAO().productsWithoutRecentSales();
            int low = 0;
            int near = 0;
            int expired = 0;
            int slow = 0;
            model.setRowCount(0);
            for (Batch b : new BatchDAO().findInStock()) {
                String status = null;
                if (b.isExpired()) {
                    expired++;
                    status = "Expired";
                } else if (b.isSlowMoving(quiet.contains(b.getProductId()))) {
                    slow++;
                    status = "Slow-moving";
                } else if (b.isNearExpiry()) {
                    near++;
                    status = "Near expiry";
                }
                if (status != null) {
                    model.addRow(new Object[]{b.getProductName(), b.getBatchNumber(), b.getExpiryDate(), status});
                }
            }
            for (Product p : products) {
                if (p.isLowStock()) {
                    low++;
                    model.addRow(new Object[]{p.getName(), "-", "-", "Low stock"});
                }
            }
            int reorder = 0;
            for (ReorderDAO.Suggestion s : new ReorderDAO().suggestions()) {
                if (s.quantity > 0) {
                    reorder++;
                }
            }
            TotalMedicines.setText(String.valueOf(products.size()));
            LowStock.setText(String.valueOf(low));
            NearExpiry.setText(String.valueOf(near));
            Expired.setText(String.valueOf(expired));
            reorderCount.setText(String.valueOf(reorder));
            missedCount.setText(String.valueOf(new MissedSaleDAO().count(YearMonth.now())));
            slowCount.setText(String.valueOf(slow));
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Expired;
    private javax.swing.JLabel LowStock;
    private javax.swing.JLabel NearExpiry;
    private javax.swing.JTable NeedsAttentionTable;
    private javax.swing.JLabel TotalMedicines;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
