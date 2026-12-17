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

    public FastAddStockDialog(java.awt.Frame parent) {
        super(parent, "Fast Add Stock", true);
        buildUi();
        loadOptions();
    }

    private void buildUi() {
        JSpinner.DateEditor expiryEditor = new JSpinner.DateEditor(expiry, "yyyy-MM-dd");
        expiry.setEditor(expiryEditor);
        expiry.setPreferredSize(new Dimension(300, 46));
        expiryEditor.getTextField().setColumns(14);
        expiryEditor.getTextField().setFont(Theme.font(java.awt.Font.PLAIN, 14));

        // Give every input a consistent, comfortable height and width.
        Dimension inputSize = new Dimension(340, 46);
        medicine.setPreferredSize(inputSize);
        supplier.setPreferredSize(inputSize);
        batchNumber.setPreferredSize(inputSize);
        quantity.setPreferredSize(inputSize);
        batchNumber.setFont(Theme.font(java.awt.Font.PLAIN, 14));
        quantity.setFont(Theme.font(java.awt.Font.PLAIN, 14));
        medicine.setFont(Theme.font(java.awt.Font.PLAIN, 14));
        supplier.setFont(Theme.font(java.awt.Font.PLAIN, 14));
        batchNumber.setMargin(new java.awt.Insets(8, 12, 8, 12));
        quantity.setMargin(new java.awt.Insets(8, 12, 8, 12));

        JPanel fields = new JPanel(new GridLayout(0, 2, 18, 18));
        fields.setBackground(Theme.SURFACE);
        fields.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 4));

        JLabel medicineLabel = new JLabel("Medicine");
        JLabel supplierLabel = new JLabel("Supplier");
        JLabel batchLabel = new JLabel("Batch number");
        JLabel quantityLabel = new JLabel("Quantity to add");
        JLabel expiryLabel = new JLabel("Expiry date");
        JLabel spacer = new JLabel("");

        fields.add(medicineLabel);
        fields.add(medicine);
        fields.add(supplierLabel);
        fields.add(supplier);
        fields.add(batchLabel);
        fields.add(batchNumber);
        fields.add(quantityLabel);
        fields.add(quantity);
        fields.add(expiryLabel);
        fields.add(expiry);
        fields.add(spacer);
        fields.add(noExpiry);

        Theme.combo(medicine);
        Theme.combo(supplier);
        Theme.field(batchNumber, "Enter batch number");
        Theme.field(quantity, "Enter quantity");
        Theme.spinner(expiry);

        JButton cancel = Theme.secondary(new JButton("Cancel"));
        JButton save = Theme.primary(new JButton("Add Stock"));
        JPanel actions = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(cancel);
        actions.add(save);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));

        JLabel heading = new JLabel("Receive stock for an existing medicine");
        heading.setFont(Theme.font(java.awt.Font.BOLD, 20));
        content.add(heading, BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        medicine.addActionListener(e -> updateExpiryOption());
        noExpiry.addActionListener(e -> expiry.setEnabled(!noExpiry.isSelected()));
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> saveStock());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 560);
        setMinimumSize(new Dimension(720, 520));
        setResizable(true);
        setLocationRelativeTo(getOwner());
    }

    private void loadOptions() {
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
