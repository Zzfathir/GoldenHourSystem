package goldenhour;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class SalesPanel extends JPanel {
    private List<Models.WatchModel> watches;
    private List<Models.SalesRecord> history;
    private Models.Employee user;

    public SalesPanel(List<Models.WatchModel> watches, List<Models.SalesRecord> history, Models.Employee user) {
        this.watches = watches; this.history = history; this.user = user;
        setLayout(new GridBagLayout());
        refresh();
    }

    public void refresh() {
        removeAll();
        GridBagConstraints g = new GridBagConstraints(); g.insets=new Insets(5,5,5,5);
        
        JComboBox<String> mBox = new JComboBox<>(); 
        watches.forEach(w->mBox.addItem(w.name()));
        
        JTextField qF = new JTextField("1", 5);
        JTextField cF = new JTextField(15);
        JComboBox<String> payBox = new JComboBox<>(new String[]{"Cash", "Card", "E-Wallet"});
        JButton payBtn = new JButton("Complete Sale");

        payBtn.addActionListener(e -> {
            String mName = (String)mBox.getSelectedItem();
            int qty = Integer.parseInt(qF.getText());
            Models.WatchModel wm = watches.stream().filter(w->w.name().equals(mName)).findFirst().orElse(null);
            
            if(wm!=null && wm.currentStoreStock() >= qty) {
                double total = wm.price() * qty;
                watches.set(watches.indexOf(wm), wm.withStock(wm.currentStoreStock()-qty));
                DataManager.saveModels(watches);
                
                Models.SalesRecord rec = new Models.SalesRecord(
                    UUID.randomUUID().toString().substring(0,6), LocalDate.now().toString(),
                    user.id(), cF.getText(), mName, qty, total, (String)payBox.getSelectedItem(), "Verified"
                );
                history.add(rec);
                DataManager.saveSale(rec);
                JOptionPane.showMessageDialog(this, "Sale Recorded!");
                cF.setText(""); qF.setText("1");
            } else { JOptionPane.showMessageDialog(this, "Insufficient Stock!"); }
        });

        g.gridx=0;g.gridy=0; add(new JLabel("Customer:"),g); g.gridx=1; add(cF,g);
        g.gridx=0;g.gridy=1; add(new JLabel("Model:"),g); g.gridx=1; add(mBox,g);
        g.gridx=0;g.gridy=2; add(new JLabel("Qty:"),g); g.gridx=1; add(qF,g);
        g.gridx=0;g.gridy=3; add(new JLabel("Method:"),g); g.gridx=1; add(payBox,g);
        g.gridx=1;g.gridy=4; add(payBtn,g);
        revalidate(); repaint();
    }
}