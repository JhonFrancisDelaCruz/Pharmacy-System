package screens;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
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
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        preview.setMargin(new Insets(12, 12, 12, 12));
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
                        + "\nCheck that a physical printer is installed, online, and set as the Windows default printer.",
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
        dialog.setSize(370, 570);
        dialog.setMinimumSize(new java.awt.Dimension(340, 480));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /** Sends a newly completed receipt directly to the default printer. */
    public static void printAutomatically(Component parent, Receipt receipt) {
        if (receipt == null) {
            JOptionPane.showMessageDialog(parent, "The sale was saved, but its receipt could not be loaded.",
                    "Receipt unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextArea document = new JTextArea(format(receipt));
        document.setEditable(false);
        document.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        document.setMargin(new Insets(12, 12, 12, 12));
        try {
            document.print(null, null, false, null, null, false);
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(parent, "The sale was saved, but automatic printing failed: "
                    + ex.getMessage()
                    + "\\nCheck that a physical printer is installed, online, and set as the Windows default printer. "
                    + "You can still reprint this receipt from Receipts.",
                    "Automatic print failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static String format(Receipt receipt) {
        final int width = 32; // compact layout suitable for common 58 mm receipt paper
        StringBuilder out = new StringBuilder();

        out.append(center("RECEIPT #" + receipt.getSaleId(), width)).append("\n");
        out.append(center(String.valueOf(receipt.getSaleDate()), width)).append("\n");
        out.append(center("Cashier: " + receipt.getCashier(), width)).append("\n");
        out.append(line(width, '-')).append("\n");
        out.append(String.format("%-18s %4s %8s%n", "ITEM", "QTY", "AMOUNT"));
        out.append(line(width, '-')).append("\n");

        for (Receipt.Line item : receipt.getItems()) {
            String name = item.getMedicine() == null ? "" : item.getMedicine();
            appendWrapped(out, name, 18);
            out.append(String.format("%-18s %4d %8s%n", "", item.getQuantity(),
                    money(item.getAmount())));
            String batch = "Batch: " + (item.getBatch() == null ? "" : item.getBatch())
                    + " | Unit: " + money(item.getUnitPrice());
            appendWrapped(out, batch, width);
        }

        out.append(line(width, '-')).append("\n");
        out.append(String.format("%-20s %11s%n", "TOTAL", money(receipt.getTotal())));
        out.append(String.format("%-20s %11s%n", "CASH", money(receipt.getCash())));
        out.append(String.format("%-20s %11s%n", "CHANGE", money(receipt.getChange())));
        out.append(line(width, '=')).append("\n");
        out.append("\n").append(center("Thank you for your purchase!", width)).append("\n");
        out.append(center("Please keep this receipt.", width)).append("\n");
        return out.toString();
    }

    private static String line(int width, char ch) {
        return String.valueOf(ch).repeat(width);
    }

    private static void appendWrapped(StringBuilder out, String value, int width) {
        if (value == null || value.isBlank()) {
            out.append("\n");
            return;
        }
        String remaining = value.trim();
        while (remaining.length() > width) {
            int split = remaining.lastIndexOf(' ', width);
            if (split <= 0) split = width;
            out.append(remaining, 0, split).append("\n");
            remaining = remaining.substring(split).trim();
        }
        out.append(remaining).append("\n");
    }

    private static String money(java.math.BigDecimal value) {
        return "₱" + value.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private static String center(String value, int width) {
        if (value == null) return "";
        if (value.length() >= width) return value;
        return " ".repeat((width - value.length()) / 2) + value;
    }
}
