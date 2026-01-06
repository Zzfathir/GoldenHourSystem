package goldenhour;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class StockPanel extends JPanel {
    private List<Models.WatchModel> watches;
    private DefaultTableModel tm;
    private JTable table;

    public StockPanel(List<Models.WatchModel> watches) {
        this.watches = watches;
        setLayout(new BorderLayout());
        
        String[] cols = {"Model Name", "Price", "KLCC Stock", "Other Outlets"};
        tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tm);
        refresh(); // Load data
        
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField sF = new JTextField(12);
        JButton sB = new JButton("Search"), uB = new JButton("Update"), vB = new JButton("View Details");
        
        top.add(new JLabel("Search:")); top.add(sF); top.add(sB); top.add(uB); top.add(vB);

        sB.addActionListener(e -> {
            TableRowSorter<DefaultTableModel> s = new TableRowSorter<>(tm);
            table.setRowSorter(s);
            String t = sF.getText().trim();
            if(t.isEmpty()) s.setRowFilter(null); else s.setRowFilter(RowFilter.regexFilter("(?i)"+t));
        });

        uB.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row==-1) return;
            int mRow = table.convertRowIndexToModel(row);
            String mName = (String)tm.getValueAt(mRow,0);
            Models.WatchModel wm = watches.stream().filter(w->w.name().equals(mName)).findFirst().orElse(null);
            
            String val = JOptionPane.showInputDialog(this, "New Stock for "+mName, wm.currentStoreStock());
            if(val!=null) {
                try {
                    int qty = Integer.parseInt(val);
                    watches.set(watches.indexOf(wm), wm.withStock(qty));
                    DataManager.saveModels(watches);
                    refresh(); // Reload table
                } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Number"); }
            }
        });

        vB.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row==-1) return;
            String mName = (String)tm.getValueAt(table.convertRowIndexToModel(row),0);
            Models.WatchModel wm = watches.stream().filter(w->w.name().equals(mName)).findFirst().orElse(null);
            StringBuilder sb = new StringBuilder("Details for " + mName + ":\n\n");
            wm.otherOutletStock().forEach((k,v) -> sb.append(k).append(": ").append(v).append("\n"));
            JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 10, 20)));
        });

        add(top, BorderLayout.NORTH); add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refresh() {
        tm.setRowCount(0);
        for(Models.WatchModel w : watches) {
            int others = w.otherOutletStock().values().stream().mapToInt(Integer::intValue).sum();
            tm.addRow(new Object[]{w.name(), w.getFormattedPrice(), w.currentStoreStock(), others});
        }
    }
}