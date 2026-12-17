package screens;

import dao.ReorderDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import util.Theme;
import util.UiHelper;

public class ReorderPanel extends javax.swing.JPanel implements util.Refreshable {

    
    // Creates reorder panel with the supplied values and prepares its required state.
    public ReorderPanel() {
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    // Builds the form controls managed by the NetBeans Swing Form Editor.
    private void initComponents() {

        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        jButton3.setBackground(new java.awt.Color(0, 153, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI Semibold", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("All suppliers");

        jButton4.setFont(new java.awt.Font("Segoe UI Semibold", 1, 12)); // NOI18N
        jButton4.setText("MedSource Trading");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("Smart reorder list");

        jButton1.setText("HealthLine Pharma");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Medicine", "In stock", "Sells per week", "Missed asks", "Suggested qty", "Supplier", "Reason"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            // Returns whether is cell editable is true.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("Estimated cost");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("₱0.00");

        jButton2.setText("Print list");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton5.setBackground(new java.awt.Color(0, 102, 0));
        jButton5.setForeground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Create purchase order");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 275, Short.MAX_VALUE)
                .addComponent(jButton2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton5))
                .addContainerGap())
        );

        jLabel4.setText("0 item selected");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 8, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton3)
                        .addComponent(jButton4)
                        .addComponent(jButton1))
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 483, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(23, 23, 23))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Handles the j button2 action performed operation for this screen.
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // No additional action is attached to this button event.
    }//GEN-LAST:event_jButton2ActionPerformed

    private DefaultTableModel model;
    private List<ReorderDAO.Suggestion> all = new ArrayList<>();
    private final List<ReorderDAO.Suggestion> shown = new ArrayList<>(); // rows in the table
    private String supplierFilter = null; // null = all suppliers
    private final JPanel supplierRow = UiHelper.row();
    private final Set<Integer> selectedIds = new java.util.LinkedHashSet<>(); // product ids selected for order
    private boolean restoringSelection; // prevents table refresh from clearing saved selections

    // Updates p with the supplied value.
    private void setup() {
        model = new DefaultTableModel(new String[]{"Medicine", "In stock", "Sold / week",
            "Missed", "Suggested", "Supplier", "Reason"}, 0) {
            // Returns whether is cell editable is true.
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jTable1.setModel(model);
        jTable1.setAutoCreateRowSorter(false);
        jTable1.setRowSorter(null);
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        int[] widths = {200, 80, 110, 90, 110, 150, 160};
        for (int i = 0; i < widths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !restoringSelection) {
                // Keep selected product ids so filter changes can restore selection.
                selectedIds.clear();
                for (int viewRow : jTable1.getSelectedRows()) {
                    if (viewRow >= 0 && viewRow < shown.size() && shown.get(viewRow).canOrder()) {
                        selectedIds.add(shown.get(viewRow).productId);
                    }
                }
                showTotals();
            }
        });

        jLabel1.setFont(Theme.font(java.awt.Font.BOLD, 13));
        jLabel2.setFont(Theme.font(java.awt.Font.BOLD, 22));
        jLabel4.setForeground(Theme.MUTED);
        Theme.secondary(jButton2).setText("Print list");
        Theme.primary(jButton5).setText("Create purchase order");
        JButton save = Theme.secondary(new JButton("Save as file"));
        save.addActionListener(e -> saveAsFile());
        JButton selectAll = Theme.link(new JButton("Select all"));
        selectAll.addActionListener(e -> pickAll(true));
        JButton clearAll = Theme.link(new JButton("Clear"));
        clearAll.addActionListener(e -> pickAll(false));
        jButton2.addActionListener(e -> print());
        jButton5.addActionListener(e -> createOrders());

        JPanel body = Theme.clear(new java.awt.BorderLayout(0, 12));
        JPanel filterBar = Theme.clear(new java.awt.BorderLayout());
        filterBar.add(supplierRow, java.awt.BorderLayout.WEST);
        filterBar.add(UiHelper.row(selectAll, clearAll), java.awt.BorderLayout.EAST);
        body.add(filterBar, java.awt.BorderLayout.NORTH);
        body.add(Theme.table(jTable1, jScrollPane1));

        JPanel left = UiHelper.row(jLabel1, jLabel2, new javax.swing.JLabel("  "), jLabel4);
        JPanel right = UiHelper.row(jButton2, save, jButton5);
        JPanel bar = Theme.card(new java.awt.BorderLayout());
        bar.add(left, java.awt.BorderLayout.WEST);
        bar.add(right, java.awt.BorderLayout.EAST);
        javax.swing.JLabel note = new javax.swing.JLabel("Cost is estimated at 70% of the selling price. "
                + "One purchase order is made for each supplier.");
        note.setForeground(Theme.MUTED);
        JPanel footer = Theme.clear(new java.awt.BorderLayout(0, 6));
        footer.add(bar);
        footer.add(note, java.awt.BorderLayout.SOUTH);
        Theme.page(this, jLabel3, "Suggested from low stock, selling speed and missed requests. "
                + "Quantities cover about 30 days.", null, body, footer);
    }

    // Reloads the latest data and refreshes the displayed controls.
    @Override
    public void refresh() {
        try {
            all = new ReorderDAO().suggestions();
        } catch (SQLException e) {
            UiHelper.error(this, e);
            return;
        }
        Set<String> suppliers = new LinkedHashSet<>();
        for (ReorderDAO.Suggestion s : all) {
            suppliers.add(s.supplierName);
        }
        if (supplierFilter != null && !suppliers.contains(supplierFilter)) {
            supplierFilter = null;
        }
        supplierRow.removeAll();
        supplierRow.add(filterButton("All suppliers", null));
        for (String name : suppliers) {
            supplierRow.add(filterButton(name, name));
        }
        supplierRow.revalidate();
        supplierRow.repaint();
        fillTable();
    }

    // Handles the filter button operation for this screen.
    private JButton filterButton(String text, String supplier) {
        JButton button = new JButton(text);
        boolean on = (supplier == null && supplierFilter == null) || (supplier != null && supplier.equals(supplierFilter));
        if (on) {
            Theme.primary(button);
        } else {
            Theme.secondary(button);
        }
        button.addActionListener(e -> {
            supplierFilter = supplier;
            refresh();
        });
        return button;
    }

    // Handles the fill table operation for this screen.
    private void fillTable() {
        shown.clear();
        model.setRowCount(0);
        for (ReorderDAO.Suggestion s : all) {
            if (supplierFilter == null || supplierFilter.equals(s.supplierName)) {
                shown.add(s);
                model.addRow(new Object[]{s.name, s.stock,
                    String.format("%.1f", s.perWeek), s.missedAsks, s.quantity, s.supplierName, s.reason});
            }
        }
        // Restore row selection without letting clearSelection erase selectedIds.
        restoringSelection = true;
        try {
            jTable1.clearSelection();
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i).canOrder() && selectedIds.contains(shown.get(i).productId)) {
                    jTable1.addRowSelectionInterval(i, i);
                }
            }
        } finally {
            restoringSelection = false;
        }
        showTotals();
    }

    /** Rows currently selected in the table (orderable only). */

    private List<ReorderDAO.Suggestion> picked() {
        List<ReorderDAO.Suggestion> list = new ArrayList<>();
        for (int viewRow : jTable1.getSelectedRows()) {
            if (viewRow >= 0 && viewRow < shown.size() && shown.get(viewRow).canOrder()) {
                list.add(shown.get(viewRow));
            }
        }
        return list;
    }

    // Displays the requested information to the user.
    private void showTotals() {
        BigDecimal cost = BigDecimal.ZERO;
        List<ReorderDAO.Suggestion> chosen = picked();
        for (ReorderDAO.Suggestion s : chosen) {
            cost = cost.add(s.cost());
        }
        jLabel2.setText("₱" + cost.setScale(2));
        jLabel4.setText(chosen.size() + (chosen.size() == 1 ? " item selected" : " items selected"));
    }

    // Handles the pick all operation for this screen.
    private void pickAll(boolean on) {
        jTable1.clearSelection();
        selectedIds.clear();
        if (on) {
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i).canOrder()) {
                    jTable1.addRowSelectionInterval(i, i);
                    selectedIds.add(shown.get(i).productId);
                }
            }
        }
        // force selection highlight refresh
        jTable1.repaint();
        showTotals();
    }

    /** Saves the ticked items (or the whole list when none is ticked) as Word, text or CSV. */

    private void saveAsFile() {
        List<ReorderDAO.Suggestion> items = picked();
        if (items.isEmpty()) {
            items = new ArrayList<>(shown);
        }
        if (items.isEmpty()) {
            UiHelper.warn(this, "There is nothing in the list to save.");
            return;
        }
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setAcceptAllFileFilterUsed(false);
        javax.swing.filechooser.FileNameExtensionFilter word =
                new javax.swing.filechooser.FileNameExtensionFilter("Word document (*.docx)", "docx");
        chooser.addChoosableFileFilter(word);
        chooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text file (*.txt)", "txt"));
        chooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel / CSV (*.csv)", "csv"));
        chooser.setFileFilter(word);
        chooser.setSelectedFile(new java.io.File("Reorder list " + java.time.LocalDate.now()));
        if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File file = chooser.getSelectedFile();
        String ext = ((javax.swing.filechooser.FileNameExtensionFilter) chooser.getFileFilter()).getExtensions()[0];
        if (!file.getName().toLowerCase().matches(".*\\.(docx|txt|csv)$")) {
            file = new java.io.File(file.getParentFile(), file.getName() + "." + ext);
        }
        if (file.exists() && !UiHelper.confirm(this, file.getName() + " already exists. Replace it?")) {
            return;
        }
        try {
            util.ReorderExport.save(file.toPath(), items);
            UiHelper.info(this, "Saved " + items.size() + (items.size() == 1 ? " item" : " items") + " to\n" + file.getAbsolutePath());
        } catch (java.io.IOException e) {
            UiHelper.warn(this, "Could not save the file: " + e.getMessage());
        }
    }

    // Creates the requested interface component.
    private void createOrders() {
        List<ReorderDAO.Suggestion> chosen = picked();
        if (chosen.isEmpty()) {
            UiHelper.warn(this, "Tick at least one item to order.");
            return;
        }
        if (!UiHelper.confirm(this, "Create purchase orders for " + chosen.size() + " item(s)?")) {
            return;
        }
        try {
            int orders = new ReorderDAO().createOrders(chosen);
            UiHelper.info(this, orders + (orders == 1 ? " purchase order" : " purchase orders")
                    + " saved. Print the list to send it to the supplier.");
            refresh();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Handles the print operation for this screen.
    private void print() {
        try {
            jTable1.print(javax.swing.JTable.PrintMode.FIT_WIDTH,
                    new java.text.MessageFormat("PharmaStock reorder list"), null);
        } catch (java.awt.print.PrinterException | java.awt.HeadlessException e) {
            UiHelper.warn(this, "Could not print: " + e.getMessage());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
