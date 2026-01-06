package goldenhour;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;

public class AttendancePanel extends JPanel {
    private Models.Employee currentUser;

    public AttendancePanel(Models.Employee user) {
        this.currentUser = user;
        setLayout(new GridBagLayout());
        refresh(); // Load initial state
    }

    public void refresh() {
        removeAll(); // Clear old components
        JLabel lbl = new JLabel("Checking status...");
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        JButton inBtn = new JButton("Clock In"), outBtn = new JButton("Clock Out");
        
        Models.AttendanceLog log = DataManager.getTodayAttendance(currentUser.id());
        
        if(log == null) { 
            lbl.setText("Status: Not Clocked In"); 
            outBtn.setEnabled(false); 
        } else if(log.clockOut == null) { 
            lbl.setText("Status: Clocked In at " + log.clockIn); 
            inBtn.setEnabled(false); 
        } else { 
            lbl.setText("Status: Shift Ended. Duration: " + log.getDuration()); 
            inBtn.setEnabled(false); outBtn.setEnabled(false); 
        }

        inBtn.addActionListener(e -> {
            DataManager.saveAttendance(currentUser.id(), LocalTime.now(), null);
            refresh(); revalidate(); repaint();
        });
        outBtn.addActionListener(e -> {
            DataManager.saveAttendance(currentUser.id(), log.clockIn, LocalTime.now());
            refresh(); revalidate(); repaint();
        });
        
        GridBagConstraints g = new GridBagConstraints(); g.insets=new Insets(10,10,10,10);
        g.gridx=0; g.gridy=0; add(lbl,g); g.gridy=1; add(inBtn,g); g.gridy=2; add(outBtn,g);
    }
}