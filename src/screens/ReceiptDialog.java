package screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.border.LineBorder;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicScrollBarUI;
import model.Receipt;
import util.Theme;
import util.AppSettings;

/** Displays a saved receipt in a compact thermal-paper preview and allows printing. */
public final class ReceiptDialog {
    private static final int RECEIPT_WIDTH = 32;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Color RECEIPT_BG = new Color(248, 250, 252);
    private static final Color RECEIPT_TEXT = new Color(30, 41, 59);
    private static final Color CARD_BORDER = new Color(226, 232, 240);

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

        JTextPane preview = createStyledReceiptText(format(receipt), receipt.getSaleId());
        preview.setBackground(RECEIPT_BG);
        preview.setForeground(RECEIPT_TEXT);
        preview.setCaretPosition(0);

        int lineHeight = preview.getFontMetrics(preview.getFont()).getHeight();
        int contentHeight = Math.max(lineHeight * preview.getDocument().getDefaultRootElement().getElementCount() + 36, 150);
        int visibleHeight = Math.min(contentHeight, 620);

        RoundedPaper paper = new RoundedPaper();
        paper.setLayout(new BorderLayout());
        paper.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        paper.add(preview, BorderLayout.CENTER);

        JScrollPane receiptScroll = new JScrollPane(paper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        receiptScroll.setBorder(BorderFactory.createEmptyBorder());
        receiptScroll.setOpaque(false);
        receiptScroll.getViewport().setOpaque(false);
        receiptScroll.getViewport().setBorder(null);
        receiptScroll.getVerticalScrollBar().setUI(new MinimalScrollBarUI());
        receiptScroll.getVerticalScrollBar().setUnitIncrement(18);
        receiptScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        receiptScroll.setPreferredSize(new Dimension(332, visibleHeight));

        JButton print = Theme.primary(new JButton("Print receipt"));
        styleActionButton(print, new Color(37, 99, 235), Color.WHITE,
                new Color(29, 78, 216), 161);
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
        styleActionButton(close, Color.WHITE, new Color(51, 65, 85),
                new Color(203, 213, 225), 161);
        close.addActionListener(e -> dialog.dispose());

        // Equal-width actions align exactly with the paper content width.
        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0));
        actions.setOpaque(false);
        styleActionButton(close, Color.WHITE, new Color(51, 65, 85),
                new Color(203, 213, 225), 124);
        styleActionButton(print, new Color(37, 99, 235), Color.WHITE,
                new Color(29, 78, 216), 124);
        actions.add(close);
        actions.add(print);
        actions.setPreferredSize(new Dimension(332, 36));

        JPanel card = new RoundedCard();
        card.setLayout(new BorderLayout(0, 2));
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        card.add(receiptScroll, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(380, Math.min(dialog.getHeight(), 260)));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static final class RoundedCard extends JPanel {
        RoundedCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // A restrained, soft ambient shadow kept inside the card's padded frame.
            for (int i = 5; i >= 1; i--) {
                int alpha = 3 + (6 - i);
                g.setColor(new Color(15, 23, 42, alpha));
                g.fillRoundRect(1, i + 2, getWidth() - 3, getHeight() - i - 4, 18, 18);
            }
            g.setColor(Color.WHITE);
            g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 4, 18, 18);
            g.setColor(CARD_BORDER);
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 4, 18, 18);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class MinimalScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(148, 163, 184, 150);
            trackColor = RECEIPT_BG;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            button.setFocusable(false);
            button.setBorder(null);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, javax.swing.JComponent c, java.awt.Rectangle bounds) {
            // Keep the scrollbar track invisible.
        }

        @Override
        protected void paintThumb(Graphics g, javax.swing.JComponent c, java.awt.Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(bounds.x + 1, bounds.y + 2,
                    Math.max(2, bounds.width - 2), Math.max(8, bounds.height - 4), 6, 6);
            g2.dispose();
        }
    }


    private static void styleActionButton(JButton button, Color background,
            Color foreground, Color borderColor, int width) {
        button.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 1, true),
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));
        button.setMargin(new Insets(0, 14, 0, 14));
        button.setPreferredSize(new Dimension(width, 36));
        button.setMinimumSize(new Dimension(width, 36));
        button.setMaximumSize(new Dimension(width, 36));
    }


    private static final class RoundedPaper extends JPanel {
        RoundedPaper() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(RECEIPT_BG);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.setColor(CARD_BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static JTextPane createStyledReceiptText(String text, int saleId) {
        JTextPane pane = new JTextPane();
        pane.setEditable(false);
        pane.setFocusable(false);
        pane.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        pane.setMargin(new Insets(0, 0, 0, 0));
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);

        StyledDocument document = pane.getStyledDocument();
        try {
            SimpleAttributeSet base = new SimpleAttributeSet();
            StyleConstants.setFontFamily(base, Font.MONOSPACED);
            StyleConstants.setFontSize(base, 13);
            StyleConstants.setForeground(base, RECEIPT_TEXT);
            StyleConstants.setLineSpacing(base, 0.12f);
            document.insertString(0, text, base);
            String heading = center("RECEIPT #" + saleId, RECEIPT_WIDTH);
            int headingStart = text.indexOf(heading);
            if (headingStart >= 0) {
                SimpleAttributeSet bold = new SimpleAttributeSet();
                StyleConstants.setBold(bold, true);
                StyleConstants.setFontSize(bold, 15);
                document.setCharacterAttributes(headingStart, heading.length(), bold, false);
            }
            int totalStart = text.indexOf("TOTAL");
            if (totalStart >= 0) {
                int totalEnd = text.indexOf("\n", totalStart);
                if (totalEnd < 0) totalEnd = text.length();
                SimpleAttributeSet boldTotal = new SimpleAttributeSet();
                StyleConstants.setBold(boldTotal, true);
                StyleConstants.setFontSize(boldTotal, 13);
                document.setCharacterAttributes(totalStart, totalEnd - totalStart, boldTotal, false);
            }
        } catch (javax.swing.text.BadLocationException ex) {
            throw new IllegalStateException("Unable to format receipt preview.", ex);
        }
        return pane;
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

        AppSettings store = AppSettings.get();
        String pharmacyName = store.getStoreName();
        if (pharmacyName != null && !pharmacyName.isBlank()) {
            appendCenteredWrapped(out, pharmacyName.trim(), RECEIPT_WIDTH);
        }
        String address = store.getStoreAddress();
        if (address != null && !address.isBlank()) {
            appendCenteredWrapped(out, address.trim(), RECEIPT_WIDTH);
        }
        String contact = store.getStoreContact();
        if (contact != null && !contact.isBlank()) {
            appendCenteredWrapped(out, contact.trim(), RECEIPT_WIDTH);
        }
        out.append(line(RECEIPT_WIDTH, '-')).append("\n");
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
        out.append(String.format("%-19s %12s%n", "TOTAL", money(receipt.getTotal())));
        out.append(String.format("%-19s %12s%n", "CASH", money(receipt.getCash())));
        out.append(String.format("%-19s %12s%n", "CHANGE", money(receipt.getChange())));
        out.append(line(RECEIPT_WIDTH, '=')).append("\n");
        out.append("\n").append(center("Thank you for your purchase!", RECEIPT_WIDTH)).append("\n");
        out.append(center("Please keep this receipt.", RECEIPT_WIDTH)).append("\n");
        return out.toString();
    }

    private static String line(int width, char ch) {
        return String.valueOf(ch).repeat(width);
    }

    private static void appendCenteredWrapped(StringBuilder out, String value, int width) {
        if (value == null || value.isBlank()) return;
        String remaining = value.trim();
        while (!remaining.isEmpty()) {
            int split = remaining.length() > width
                    ? remaining.lastIndexOf(' ', width) : remaining.length();
            if (split <= 0) split = Math.min(width, remaining.length());
            out.append(center(remaining.substring(0, split), width)).append("\n");
            remaining = remaining.substring(split).trim();
        }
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
