package screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;
import model.Receipt;
import util.Theme;

/** Displays a saved receipt in a compact thermal-paper preview and allows printing. */
public final class ReceiptDialog {
    private static final int RECEIPT_WIDTH = 32;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReceiptDialog() { }

    public static void show(Component parent, Receipt receipt) {
        if (receipt == null) {
            JOptionPane.showMessageDialog(parent, "The saved receipt could not be loaded.",
                    "Receipt unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JTextArea preview = createReceiptText(format(receipt));
        preview.setBackground(new Color(248, 250, 252));
        preview.setForeground(new Color(30, 41, 59));
        preview.setSelectionColor(new Color(219, 234, 254));
        preview.setSelectedTextColor(new Color(30, 41, 59));
        preview.setCaretPosition(0);

        JPanel paper = new JPanel(new BorderLayout());
        paper.setBackground(new Color(248, 250, 252));
        paper.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        paper.add(preview, BorderLayout.CENTER);

        int lineHeight = preview.getFontMetrics(preview.getFont()).getHeight();
        int contentHeight = Math.max(lineHeight * preview.getLineCount() + 28, 120);
        int visibleHeight = Math.min(contentHeight, 620);
        JScrollPane receiptScroll = new JScrollPane(paper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        receiptScroll.setBorder(BorderFactory.createEmptyBorder());
        receiptScroll.getViewport().setBackground(new Color(248, 250, 252));
        receiptScroll.setPreferredSize(new Dimension(342, visibleHeight));

        JButton print = Theme.primary(new JButton("Print receipt"));
        print.setPreferredSize(new Dimension(142, 40));
        print.addActionListener(e -> {
            try {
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
        close.setPreferredSize(new Dimension(94, 40));
        close.addActionListener(e -> dialog.dispose());

        JPanel actions = Theme.clear(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        actions.add(print);
        actions.add(close);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.PAGE);
        content.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.LINE, 1, true),
                BorderFactory.createEmptyBorder(24, 24, 20, 24)));
        content.add(receiptScroll, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(390, Math.min(dialog.getHeight(), 240)));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static JTextArea createReceiptText(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(false);
        area.setWrapStyleWord(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setMargin(new Insets(0, 0, 0, 0));
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setOpaque(true);
        return area;
    }

    /** Sends a newly completed receipt directly to the default printer. */
    public static void printAutomatically(Component parent, Receipt receipt) {
        if (receipt == null) {
            JOptionPane.showMessageDialog(parent, "The sale was saved, but its receipt could not be loaded.",
                    "Receipt unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextArea document = createReceiptText(format(receipt));
        document.setMargin(new Insets(12, 12, 12, 12));
        try {
            document.print(null, null, false, null, null, false);
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(parent, "The sale was saved, but automatic printing failed: "
                    + ex.getMessage()
                    + "\nCheck that a physical printer is installed, online, and set as the Windows default printer. "
                    + "You can still reprint this receipt from Receipts.",
                    "Automatic print failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static String format(Receipt receipt) {
        StringBuilder out = new StringBuilder();

        out.append(center("RECEIPT #" + receipt.getSaleId(), RECEIPT_WIDTH)).append("\n");
        out.append(center(receipt.getSaleDate() == null ? ""
                : receipt.getSaleDate().format(DATE_FORMAT), RECEIPT_WIDTH)).append("\n");
        out.append(center("Cashier: " + receipt.getCashier(), RECEIPT_WIDTH)).append("\n");
        out.append(line(RECEIPT_WIDTH, '-')).append("\n");
        out.append(String.format("%-16s %4s %10s%n", "ITEM", "QTY", "AMOUNT"));
        out.append(line(RECEIPT_WIDTH, '-')).append("\n");

        for (Receipt.Line item : receipt.getItems()) {
            String name = item.getMedicine() == null ? "" : item.getMedicine().trim();
            String firstLine = name.length() > 16 ? name.substring(0, 16) : name;
            out.append(String.format("%-16s %4d %10s%n",
                    firstLine, item.getQuantity(), money(item.getAmount())));
            if (name.length() > 16) {
                appendWrapped(out, name.substring(16).trim(), 16, "                ");
            }
            String batch = "Batch: " + (item.getBatch() == null ? "" : item.getBatch())
                    + " | Unit: " + money(item.getUnitPrice());
            appendWrapped(out, batch, RECEIPT_WIDTH - 2, "  ");
        }

        out.append(line(RECEIPT_WIDTH, '-')).append("\n");
        out.append(String.format("%-20s %12s%n", "TOTAL", money(receipt.getTotal())));
        out.append(String.format("%-20s %12s%n", "CASH", money(receipt.getCash())));
        out.append(String.format("%-20s %12s%n", "CHANGE", money(receipt.getChange())));
        out.append(line(RECEIPT_WIDTH, '=')).append("\n");
        out.append("\n").append(center("Thank you for your purchase!", RECEIPT_WIDTH)).append("\n");
        out.append(center("Please keep this receipt.", RECEIPT_WIDTH)).append("\n");
        return out.toString();
    }

    private static String line(int width, char ch) {
        return String.valueOf(ch).repeat(width);
    }

    private static void appendWrapped(StringBuilder out, String value, int width, String indent) {
        if (value == null || value.isBlank()) return;
        String remaining = value.trim();
        while (!remaining.isEmpty()) {
            int available = Math.max(1, width);
            int split = remaining.length() > available
                    ? remaining.lastIndexOf(' ', available) : remaining.length();
            if (split <= 0) split = Math.min(available, remaining.length());
            out.append(indent).append(remaining, 0, split).append("\n");
            remaining = remaining.substring(split).trim();
        }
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
