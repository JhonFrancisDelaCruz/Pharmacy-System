package screens;

import dao.BatchDAO;
import dao.ProductDAO;
import dao.SupplierDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import javax.swing.border.LineBorder;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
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

        batchNumber.setMargin(new Insets(8, 11, 8, 11));
        quantity.setMargin(new Insets(8, 11, 8, 11));
        Theme.combo(medicine);
        Theme.combo(supplier);
        Theme.field(batchNumber, "Enter batch number");
        Theme.field(quantity, "Enter quantity");
        Theme.spinner(expiry);

        Dimension standardInput = new Dimension(250, 42);
        medicine.setPreferredSize(standardInput);
        supplier.setPreferredSize(standardInput);
        batchNumber.setPreferredSize(standardInput);
        quantity.setPreferredSize(standardInput);
        expiryEditor.getTextField().setPreferredSize(new Dimension(190, 38));
        expiryEditor.getTextField().setMinimumSize(new Dimension(150, 38));
        expiryEditor.getTextField().setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        expiry.setPreferredSize(new Dimension(250, 44));
        expiry.setMinimumSize(new Dimension(150, 44));

        // Use the same rounded outline for both dropdowns and text inputs.
        // Focus changes only the outer border; the selected item stays neutral.
        installComboFocusStyle(medicine);
        installComboFocusStyle(supplier);

        JPanel expiryGroup = Theme.clear(new BorderLayout(0, 8));
        expiryGroup.add(expiry, BorderLayout.CENTER);
        noExpiry.setFont(Theme.font(java.awt.Font.PLAIN, 12));
        noExpiry.setForeground(Theme.TEXT);
        JPanel checkboxRow = Theme.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checkboxRow.add(noExpiry);
        expiryGroup.add(checkboxRow, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        fields.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        addField(fields, "Medicine", medicine, 0, 0);
        addField(fields, "Supplier", supplier, 1, 0);
        addField(fields, "Batch number", batchNumber, 0, 1);
        addField(fields, "Quantity to add", quantity, 1, 1);
        addField(fields, "Expiry date", expiryGroup, 0, 2);

        JButton cancel = Theme.secondary(new JButton("Cancel"));
        JButton save = Theme.primary(new JButton("Add Stock"));
        cancel.setPreferredSize(new Dimension(112, 40));
        save.setPreferredSize(new Dimension(132, 40));
        JPanel actions = Theme.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(cancel);
        actions.add(save);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JLabel heading = new JLabel("Receive stock for an existing medicine");
        heading.setFont(Theme.font(java.awt.Font.BOLD, 19));
        heading.setForeground(Theme.TEXT);
        content.add(heading, BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        medicine.addActionListener(e -> updateExpiryOption());
        noExpiry.addActionListener(e -> expiry.setEnabled(!noExpiry.isSelected()));
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> saveStock());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 430);
        setMinimumSize(new Dimension(700, 410));
        setResizable(true);
        setLocationRelativeTo(getOwner());
    }

    /** Adds one field to a two-column grid with uniform gutters. */
    private void addField(JPanel grid, String label, java.awt.Component input, int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(8, column == 0 ? 0 : 12, 8, column == 0 ? 12 : 0);
        grid.add(fieldGroup(label, input), constraints);
    }

    /** Gives dropdowns a subtle outer focus ring without highlighting selected text. */
    private void installComboFocusStyle(JComboBox<?> combo) {
        Runnable updateBorder = () -> {
            java.awt.Color color = combo.hasFocus() ? Theme.GREEN : Theme.LINE;
            combo.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(color, 1, true),
                    BorderFactory.createEmptyBorder(0, 8, 0, 6)));
            combo.repaint();
        };
        combo.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent event) { updateBorder.run(); }
            @Override public void focusLost(FocusEvent event) { updateBorder.run(); }
        });
        updateBorder.run();
    }

    /** Creates a labelled input group with a consistent label-to-control gap. */
    private JPanel fieldGroup(String labelText, java.awt.Component input) {
        JPanel group = Theme.clear(new BorderLayout(0, 7));
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.font(java.awt.Font.BOLD, 13));
        label.setForeground(Theme.TEXT);
        group.add(label, BorderLayout.NORTH);
        group.add(input, BorderLayout.CENTER);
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
