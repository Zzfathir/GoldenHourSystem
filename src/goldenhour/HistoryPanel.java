package goldenhour;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel {
    private List<Models.SalesRecord> history;
    private DefaultTableModel tm;
    private JTable table;

    public HistoryPanel(List<Models.SalesRecord> history) {
        this.history = history;
        setLayout(new BorderLayout());
        
        String[] cols = {"ID","Date","Emp","Customer","Model","Qty","Total","Method","Status"};
        tm = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) { return (c==6||c==5)? Double.class : String.class; }
        };
        table = new JTable(tm);
        table.setAutoCreateRowSorter(true);
        refresh();

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField sF = new JTextField(8);
        JButton fBtn = new JButton("Filter"), clrBtn = new JButton("Clear"), editBtn = new JButton("Edit");
        
        top.add(new JLabel("Search:")); top.add(sF); top.add(fBtn); top.add(clrBtn); top.add(editBtn);

        fBtn.addActionListener(e -> {
            TableRowSorter<DefaultTableModel> s = new TableRowSorter<>(tm);
            table.setRowSorter(s);
            String tx = sF.getText().trim();
            if(!tx.isEmpty()) s.setRowFilter(RowFilter.regexFilter("(?i)"+tx));
        });
        
        clrBtn.addActionListener(e -> { table.setRowSorter(null); sF.setText(""); });

        editBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r==-1) return;
            String id = (String)tm.getValueAt(table.convertRowIndexToModel(r),0);
            Models.SalesRecord rec = history.stream().filter(s->s.id.equals(id)).findFirst().orElse(null);
            if(rec!=null) {
                String n = JOptionPane.showInputDialog("New Name:", rec.customerName);
                if(n!=null) { rec.customerName=n; DataManager.updateSalesDatabase(history); refresh(); }
            }
        });

        add(top, BorderLayout.NORTH); add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void refresh() {
        tm.setRowCount(0);
        for(Models.SalesRecord s : history) {
            tm.addRow(new Object[]{s.id, s.date, s.empId, s.customerName, s.modelName, s.quantity, s.total, s.method, s.status});
        }
    }
}