
package screens;

import util.Theme;
import dao.SupplierDAO;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Supplier;
import util.Refreshable;
import util.UiHelper;

public class SuppliersPanel extends javax.swing.JPanel implements Refreshable {

    
    // Creates suppliers panel with the supplied values and prepares its required state.
    public SuppliersPanel() {
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Supplier", "Contact person", "Phone", "Address"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, false, false, false
            };

            // Returns whether is cell editable is true.
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(0).setResizable(false);
            jTable1.getColumnModel().getColumn(0).setPreferredWidth(20);
            jTable1.getColumnModel().getColumn(1).setResizable(false);
            jTable1.getColumnModel().getColumn(1).setPreferredWidth(150);
            jTable1.getColumnModel().getColumn(4).setResizable(false);
        }

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Suppliers");

        jButton1.setBackground(new java.awt.Color(0, 153, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Add Supplier");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setBackground(new java.awt.Color(102, 102, 102));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Edit");

        jButton3.setBackground(new java.awt.Color(204, 51, 0));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Delete");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 847, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jTextField1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(19, 19, 19))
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
                        .addGap(0, 0, Short.MAX_VALUE))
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
        openForm(null);
    }//GEN-LAST:event_jButton1ActionPerformed

    private DefaultTableModel model;
    private List<Supplier> suppliers = new ArrayList<>();

// Updates p with the supplied value.
private void setup() {
        model = UiHelper.setupTable(jTable1, "ID", "Supplier", "Contact person", "Phone", "Address");
        Theme.searchTable(jTextField1, "Search suppliers: name, contact, phone or address", jTable1);
        Theme.primary(jButton1);
        Theme.secondary(jButton2);
        Theme.danger(jButton3);

        javax.swing.JPanel searchBar = Theme.clear(new java.awt.BorderLayout(8, 0));
        searchBar.add(jTextField1);

        javax.swing.JPanel body = Theme.clear(new java.awt.BorderLayout(0, 14));
        body.add(searchBar, java.awt.BorderLayout.NORTH);
        body.add(Theme.table(jTable1, jScrollPane1));
        Theme.page(this, jLabel1, "Companies that deliver your stock",
                UiHelper.row(jButton2, jButton3, jButton1), body, null);

        jButton2.addActionListener(e -> {
            Supplier supplier = selected();
            if (supplier != null) {
                openForm(supplier);
            }
        });
        jButton3.addActionListener(e -> delete());
    }

    @Override

    // Reloads the latest data and refreshes the displayed controls.
    public void refresh() {
        try {
            suppliers = new SupplierDAO().search("");
            model.setRowCount(0);
            for (Supplier s : suppliers) {
                model.addRow(new Object[]{s.getCode(), s.getName(), s.getContactPerson(), s.getPhone(), s.getAddress()});
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Handles the selected operation for this screen.
    private Supplier selected() {
        int row = UiHelper.selectedRow(jTable1);
        if (row < 0) {
            UiHelper.warn(this, "Select a supplier in the table first.");
            return null;
        }
        return suppliers.get(row);
    }

    // Displays the requested information to the user.
    private void openForm(Supplier supplier) {
        SupplierForm form = new SupplierForm((JFrame) SwingUtilities.getWindowAncestor(this), true);
        if (supplier != null) {
            form.edit(supplier);
        }
        form.setLocationRelativeTo(this);
        form.setVisible(true);
        refresh();
    }

    // Deletes selected suppliers that are not referenced by stock records.
    private void delete() {
        int[] selectedRows = UiHelper.selectedRows(jTable1);
        if (selectedRows.length == 0) {
            UiHelper.warn(this, "Select one or more suppliers first. Hold Ctrl to select separate rows, or Shift to select a range.");
            return;
        }
        List<Supplier> selectedSuppliers = new ArrayList<>();
        for (int row : selectedRows) {
            if (row >= 0 && row < suppliers.size()) selectedSuppliers.add(suppliers.get(row));
        }
        if (selectedSuppliers.isEmpty()) return;
        if (!UiHelper.confirm(this, "Delete " + selectedSuppliers.size()
                + " selected supplier(s)? Suppliers linked to stock records will be kept.")) {
            return;
        }
        int deleted = 0;
        int linked = 0;
        try {
            SupplierDAO dao = new SupplierDAO();
            for (Supplier supplier : selectedSuppliers) {
                try {
                    dao.delete(supplier.getId());
                    deleted++;
                } catch (SQLIntegrityConstraintViolationException e) {
                    linked++;
                }
            }
            String message = deleted + " supplier(s) deleted.";
            if (linked > 0) {
                message += "\n" + linked + " supplier(s) were kept because existing stock records refer to them.";
            }
            UiHelper.info(this, message);
            refresh();
        } catch (SecurityException e) {
            UiHelper.warn(this, "Only an Admin can delete suppliers. Log in using an Admin account.");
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
