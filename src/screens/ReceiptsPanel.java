package screens;

import dao.ReceiptDAO;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Receipt;
import util.Refreshable;
import util.Theme;
import util.UiHelper;

/** Searchable recent completed sales with receipt preview and reprint. */
public class ReceiptsPanel extends JPanel implements Refreshable {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Receipt #", "Date", "Cashier", "Total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private java.util.List<Receipt> receipts = java.util.List.of();

    public ReceiptsPanel() {
        table.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        JButton view = Theme.primary(new JButton("View / Print receipt"));
        view.addActionListener(e -> viewSelected());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) viewSelected();
            }
        });
        JPanel actions = Theme.clear(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        actions.add(view);
        Theme.page(this, new JLabel("Receipts"),
                "View and reprint the latest 200 completed sales",
                actions, Theme.table(table, scroll), null);
        refresh();
    }

    private void viewSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= receipts.size()) {
            UiHelper.warn(this, "Select a receipt first.");
            return;
        }
        try {
            Receipt receipt = new ReceiptDAO().findById(receipts.get(row).getSaleId());
            ReceiptDialog.show(this, receipt);
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    @Override
    public void refresh() {
        try {
            receipts = new ReceiptDAO().recentReceipts();
            model.setRowCount(0);
            for (Receipt receipt : receipts) {
                model.addRow(new Object[]{receipt.getSaleId(), receipt.getSaleDate(),
                    receipt.getCashier(), "₱" + receipt.getTotal().setScale(2,
                            java.math.RoundingMode.HALF_UP)});
            }
        } catch (SQLException e) {
            // Avoid interrupting the user every five seconds if the server is briefly offline.
            if (isShowing()) {
                setToolTipText("Receipts could not refresh: " + e.getMessage());
            }
        }
    }
}
