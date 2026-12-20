package screens;

import dao.BatchDAO;
import dao.ProductDAO;
import dao.SupplierDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.BorderFactory;
import model.Batch;
import model.Product;
import model.Supplier;
import util.Theme;
import util.UiHelper;

/** Quick receiving form for adding stock to an existing medicine. */
public class FastAddStockDialog extends JDialog {

    private final JComboBox<Product> medicine = new JComboBox<>();
    private final JComboBox<Supplier> supplier = new JComboBox<>();
    private final JTextField batchNumber = new JTextField();
    private final JTextField quantity = new JTextField();
    private final JSpinner expiry = new JSpinner(new SpinnerDateModel());
    private final JCheckBox noExpiry = new JCheckBox("No expiry (non-medicine only)");
    private final List<Product> products = new ArrayList<>();
    private final List<Supplier> suppliers = new ArrayList<>();

    public FastAddStockDialog(java.awt.Frame parent, Product selectedProduct) {
        super(parent, "Add Stock", true);
        buildUi();
        loadOptions(selectedProduct);
    }

    private void buildUi() {
        JSpinner.DateEditor expiryEditor = new JSpinner.DateEditor(expiry, "yyyy-MM-dd");
        expiry.setEditor(expiryEditor);

        java.awt.Font inputFont = Theme.font(java.awt.Font.PLAIN, 14);
        medicine.setFont(inputFont);
        supplier.setFont(inputFont);
        batchNumber.setFont(inputFont);
        quantity.setFont(inputFont);
        expiryEditor.getTextField().setFont(inputFont);
        expiryEditor.getTextField().setColumns(10);
        expiryEditor.getTextField().setForeground(Theme.TEXT);
        expiryEditor.getTextField().setCaretColor(Theme.TEXT);
        expiryEditor.getTextField().setHorizontalAlignment(javax.swing.JTextField.CENTER);
        batchNumber.setMargin(new java.awt.Insets(7, 10, 7, 10));
        quantity.setMargin(new java.awt.Insets(7, 10, 7, 10));

        Theme.combo(medicine);
        Theme.combo(supplier);
        Theme.field(batchNumber, "Enter batch number");
        Theme.field(quantity, "Enter quantity");
        Theme.spinner(expiry);

        // Explicitly cap control dimensions. GridLayout cells are wider than the
        // controls, so fieldGroup keeps these preferred sizes instead of stretching them.
        Dimension inputSize = new Dimension(190, 30);
        Dimension expirySize = new Dimension(230, 40);
        medicine.setPreferredSize(inputSize);
        medicine.setMinimumSize(inputSize);
        supplier.setPreferredSize(inputSize);
        supplier.setMinimumSize(inputSize);
        batchNumber.setPreferredSize(inputSize);
        batchNumber.setMinimumSize(inputSize);
        quantity.setPreferredSize(inputSize);
        quantity.setMinimumSize(inputSize);
        expiryEditor.getTextField().setPreferredSize(new Dimension(165, 34));
        expiryEditor.getTextField().setMinimumSize(new Dimension(165, 34));
        expiry.setPreferredSize(expirySize);
        expiry.setMinimumSize(expirySize);

        JPanel expiryGroup = Theme.clear(new BorderLayout(0, 0));
        expiryGroup.setPreferredSize(new Dimension(230, 48));
        expiryGroup.add(expiry, BorderLayout.CENTER);
        noExpiry.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        expiryGroup.add(noExpiry, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridLayout(0, 2, 2, 1));
        fields.setBackground(Theme.SURFACE);
        fields.setBorder(BorderFactory.createEmptyBorder(1, 0, 1, 0));
        fields.add(fieldGroup("Medicine", medicine));
        fields.add(fieldGroup("Supplier", supplier));
        fields.add(fieldGroup("Batch number", batchNumber));
        fields.add(fieldGroup("Quantity to add", quantity));
        fields.add(fieldGroup("Expiry date", expiryGroup));

        JButton cancel = Theme.secondary(new JButton("Cancel"));
        JButton save = Theme.primary(new JButton("Add Stock"));
        cancel.setPreferredSize(new Dimension(110, 40));
        save.setPreferredSize(new Dimension(130, 40));
        JPanel actions = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(cancel);
        actions.add(save);

        JPanel content = new JPanel(new BorderLayout(0, 2));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        JLabel heading = new JLabel("Receive stock for an existing medicine");
        heading.setFont(Theme.font(java.awt.Font.BOLD, 19));
        content.add(heading, BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        medicine.addActionListener(e -> updateExpiryOption());
        noExpiry.addActionListener(e -> expiry.setEnabled(!noExpiry.isSelected()));
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> saveStock());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(610, 350);
        setMinimumSize(new Dimension(590, 340));
        setResizable(true);
        setLocationRelativeTo(getOwner());
    }

    /** Creates a labelled input group with the label above the control. */
    private JPanel fieldGroup(String labelText, java.awt.Component input) {
        JPanel group = Theme.clear(new BorderLayout(0, 1));
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.font(java.awt.Font.BOLD, 13));
        label.setForeground(Theme.TEXT);
        group.add(label, BorderLayout.NORTH);

        // A left-aligned wrapper prevents the parent GridLayout from expanding
        // combo boxes and text fields to the full width of each grid cell.
        JPanel controlHolder = Theme.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        controlHolder.add(input);
        group.add(controlHolder, BorderLayout.CENTER);
        return group;
    }

    private void loadOptions(Product selectedProduct) {
        try {
            products.clear();
            products.addAll(new ProductDAO().search(""));
            medicine.removeAllItems();
            for (Product product : products) {
                medicine.addItem(product);
            }

            suppliers.clear();
            suppliers.addAll(new SupplierDAO().search(""));
            supplier.removeAllItems();
            for (Supplier item : suppliers) {
                supplier.addItem(item);
            }
            // Keep the flexible Add Stock workflow: users may choose a medicine
            // directly in the dialog. If a table row was selected, preselect it.
            if (selectedProduct != null) {
                int selectedIndex = -1;
                for (int i = 0; i < medicine.getItemCount(); i++) {
                    Product option = medicine.getItemAt(i);
                    if (option.getId() == selectedProduct.getId()) {
                        selectedIndex = i;
                        break;
                    }
                }
                if (selectedIndex < 0) {
                    UiHelper.warn(this, "The selected medicine is no longer available. Refresh the table and try again.");
                    dispose();
                    return;
                }
                medicine.setSelectedIndex(selectedIndex);
            }
            medicine.setEnabled(true);

            if (products.isEmpty()) {
                UiHelper.warn(this, "There are no active medicines. Add a medicine first.");
                dispose();
            } else if (suppliers.isEmpty()) {
                UiHelper.warn(this, "Add a supplier first in the Suppliers screen.");
                dispose();
            }
            updateExpiryOption();
        } catch (SQLException e) {
            UiHelper.error(this, e);
            dispose();
        }
    }

    private void updateExpiryOption() {
        Product selected = (Product) medicine.getSelectedItem();
        boolean optional = selected != null && !selected.requiresExpiry();
        noExpiry.setEnabled(optional);
        if (!optional) {
            noExpiry.setSelected(false);
        }
        expiry.setEnabled(!noExpiry.isSelected());
    }

    private void saveStock() {
        try {
            Product selectedProduct = (Product) medicine.getSelectedItem();
            Supplier selectedSupplier = (Supplier) supplier.getSelectedItem();
            if (selectedProduct == null || selectedSupplier == null) {
                UiHelper.warn(this, "Select a medicine and supplier.");
                return;
            }

            String number = util.Validator.required(batchNumber.getText(), "Batch number");
            int amount = util.Validator.wholeNumber(quantity.getText(), "Quantity");
            if (amount <= 0) {
                UiHelper.warn(this, "Quantity must be at least 1.");
                return;
            }

            LocalDate expiryDate = noExpiry.isSelected() ? null
                    : ((Date) expiry.getValue()).toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDate();
            if (!selectedProduct.canSell(expiryDate, LocalDate.now())) {
                UiHelper.warn(this, selectedProduct.requiresExpiry()
                        ? "A medicine must have a valid, non-expired expiry date."
                        : "The expiry date cannot be in the past.");
                return;
            }

            Batch incoming = new Batch(0, selectedProduct.getId(), selectedSupplier.getId(),
                    number, amount, expiryDate);
            new BatchDAO().receiveStock(incoming);
            UiHelper.info(this, amount + " unit(s) added to " + selectedProduct.getName() + ".");
            dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }
}
