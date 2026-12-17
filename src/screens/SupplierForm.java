package screens;

import dao.SupplierDAO;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Supplier;
import util.Theme;
import util.UiHelper;
import util.Validator;

public class SupplierForm extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(SupplierForm.class.getName());

    
    // Creates supplier form with the supplied values and prepares its required state.
    public SupplierForm(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    // Builds the form controls managed by the NetBeans Swing Form Editor.
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            // Handles the run operation for this screen.
            @Override
            public void run() {
                SupplierForm dialog = new SupplierForm(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    // Handles the window closing operation for this screen.
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    private final JTextField name = new JTextField(22);
    private final JTextField contact = new JTextField(22);
    private final JTextField phone = new JTextField(22);
    private final JTextField address = new JTextField(22);
    private final JButton save = new JButton("Save");
    private int supplierId; // 0 when adding

    // Updates p with the supplied value.
    private void setup() {
        setTitle("Add supplier");
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 4));
        String[] labels = {"Supplier name", "Contact person", "Phone", "Address"};
        JTextField[] inputs = {name, contact, phone, address};
        for (int i = 0; i < inputs.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setFont(Theme.font(java.awt.Font.BOLD, 13));
            fields.add(label);
            Theme.field(inputs[i], null);
            inputs[i].setFont(Theme.font(java.awt.Font.PLAIN, 14));
            inputs[i].setMargin(new java.awt.Insets(8, 12, 8, 12));
            inputs[i].setPreferredSize(new java.awt.Dimension(440, 46));
            fields.add(inputs[i]);
        }
        fields.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 2, 4, 2));
        Theme.primary(save);
        save.addActionListener(e -> save());
        JPanel buttons = UiHelper.row(save, UiHelper.button("Clear", () -> {
            for (JTextField input : inputs) {
                input.setText("");
            }
        }), UiHelper.button("Cancel", this::dispose));

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 28, 22, 28));
        body.add(fields, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        setContentPane(body);
        getRootPane().setDefaultButton(save);
        setSize(600, 500);
        setMinimumSize(new java.awt.Dimension(560, 460));
        setResizable(true);
        setLocationRelativeTo(getOwner());
    }

    /** Fills the form with an existing supplier. */

    public void edit(Supplier s) {
        supplierId = s.getId();
        setTitle("Edit supplier");
        save.setText("Update");
        name.setText(s.getName());
        contact.setText(s.getContactPerson());
        phone.setText(s.getPhone());
        address.setText(s.getAddress());
    }

    // Saves the supplied values to the configured data store.
    private void save() {
        try {
            Supplier supplier = new Supplier(supplierId,
                    Validator.required(name.getText(), "Supplier name"),
                    Validator.required(contact.getText(), "Contact person"),
                    Validator.phone(phone.getText()),
                    Validator.required(address.getText(), "Address"));
            new SupplierDAO().save(supplier);
            UiHelper.info(this, "Saved successfully.");
            dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            UiHelper.warn(this, "That supplier already exists.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
