package screens;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.Window;
import java.awt.print.PrinterException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.Receipt;
import util.AppSettings;
import util.Theme;

/** Displays a saved receipt and allows it to be printed. */
public final class ReceiptDialog {
    private ReceiptDialog() { }

    public static void show(Component parent, Receipt receipt) {
        if (receipt == null) {
            JOptionPane.showMessageDialog(parent, "The saved receipt could not be loaded.",
                    "Receipt unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Receipt #" + receipt.getSaleId(),
                JDialog.ModalityType.APPLICATION_MODAL);
        JTextArea preview = new JTextArea(format(receipt));
        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        preview.setBackground(Theme.SURFACE);
        preview.setForeground(Theme.TEXT);
        preview.setCaretPosition(0);

        JButton print = Theme.primary(new JButton("Print receipt"));
        print.addActionListener(e -> {
            try {
                // Send directly to the Windows default printer. Do not show the
                // print dialog, which may offer "Print to PDF" and ask for a file name.
                preview.print(null, null, false, null, null, false);
                JOptionPane.showMessageDialog(dialog, "Receipt sent to the default printer.",
                        "Print receipt", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dialog, "Could not print receipt: " + ex.getMessage()
                        + "\\nCheck that a physical printer is installed, online, and set as the Windows default printer.",
                        "Print error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton close = Theme.secondary(new JButton("Close"));
        close.addActionListener(e -> dialog.dispose());
        JPanel actions = Theme.clear(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        actions.add(print);
        actions.add(close);

        dialog.setLayout(new BorderLayout(10, 10));
        dialog.add(new JScrollPane(preview), BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setSize(430, 620);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public static String format(Receipt receipt) {
        StringBuilder out = new StringBuilder();
        String store = AppSettings.get().getStoreName();
        out.append(center(store)).append("\n");
        String address = AppSettings.get().getStoreAddress();
        String contact = AppSettings.get().getStoreContact();
        if (!address.isBlank()) out.append(center(address)).append("\n");
        if (!contact.isBlank()) out.append(center(contact)).append("\n");
        out.append("========================================\n");
        out.append("RECEIPT #: ").append(receipt.getSaleId()).append("\n");
        out.append("Date: ").append(receipt.getSaleDate()).append("\n");
        out.append("Cashier: ").append(receipt.getCashier()).append("\n");
        out.append("----------------------------------------\n");
        out.append(String.format("%-22s %4s %10s%n", "ITEM", "QTY", "AMOUNT"));
        out.append("----------------------------------------\n");
        for (Receipt.Line item : receipt.getItems()) {
            String name = item.getMedicine();
            if (name.length() > 22) name = name.substring(0, 22);
            out.append(String.format("%-22s %4d %10s%n", name, item.getQuantity(),
                    "₱" + item.getAmount().setScale(2, java.math.RoundingMode.HALF_UP)));
            out.append("  Batch: ").append(item.getBatch())
                    .append("  @ ₱").append(item.getUnitPrice().setScale(2,
                            java.math.RoundingMode.HALF_UP)).append("\n");
        }
        out.append("----------------------------------------\n");
        out.append(String.format("%-27s %12s%n", "TOTAL", money(receipt.getTotal())));
        out.append(String.format("%-27s %12s%n", "CASH", money(receipt.getCash())));
        out.append(String.format("%-27s %12s%n", "CHANGE", money(receipt.getChange())));
        out.append("========================================\n");
        out.append(center("Thank you for your purchase!")).append("\n");
        out.append(center("Please keep this receipt.")).append("\n");
        return out.toString();
    }

    private static String money(java.math.BigDecimal value) {
        return "₱" + value.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private static String center(String value) {
        if (value == null) return "";
        if (value.length() >= 40) return value;
        return " ".repeat((40 - value.length()) / 2) + value;
    }
}
