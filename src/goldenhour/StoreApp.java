package goldenhour;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StoreApp extends JFrame {
    
    // Shared Data
    private List<Models.Employee> employees;
    private List<Models.WatchModel> watches;
    private List<Models.SalesRecord> salesHistory;
    private Models.Employee currentUser;
    
    // The UI Panels
    private JTabbedPane mainTabs;
    private StockPanel stockPanel;
    private SalesPanel salesPanel;
    private HistoryPanel historyPanel;
    private AttendancePanel attendancePanel;

    public StoreApp() {
        employees = DataManager.loadEmployees();
        watches = DataManager.loadModels();
        salesHistory = DataManager.loadSales();

        setTitle("GoldenHour Management System (Structured)");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initLoginScreen();
    }

    private void initLoginScreen() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(10,10,10,10);
        
        JTextField uF = new JTextField(15);
        JPasswordField pF = new JPasswordField(15);
        JButton btn = new JButton("Login");

        btn.addActionListener(e -> {
            String uid = uF.getText(); String pwd = new String(pF.getPassword());
            for (Models.Employee emp : employees) {
                if (emp.id().equalsIgnoreCase(uid) && emp.password().equals(pwd)) {
                    currentUser = emp;
                    initDashboard();
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid Login");
        });

        g.gridx=0;g.gridy=0; p.add(new JLabel("User ID:"),g); g.gridx=1; p.add(uF,g);
        g.gridx=0;g.gridy=1; p.add(new JLabel("Password:"),g); g.gridx=1; p.add(pF,g);
        g.gridx=1;g.gridy=2; p.add(btn,g);
        setContentPane(p); revalidate();
    }

    private void initDashboard() {
        // Initialize Panels with shared data
        attendancePanel = new AttendancePanel(currentUser);
        stockPanel = new StockPanel(watches);
        salesPanel = new SalesPanel(watches, salesHistory, currentUser);
        historyPanel = new HistoryPanel(salesHistory);
        
        // Setup Tabs
        mainTabs = new JTabbedPane();
        mainTabs.addTab("Attendance", attendancePanel);
        mainTabs.addTab("Stock Inventory", stockPanel);
        mainTabs.addTab("Sales Terminal", salesPanel);
        mainTabs.addTab("Search History", historyPanel);
        mainTabs.addTab("Logout", new JPanel());

        // Add Listener to Refresh Data when switching tabs
        mainTabs.addChangeListener(e -> {
            String title = mainTabs.getTitleAt(mainTabs.getSelectedIndex());
            if(title.equals("Stock Inventory")) stockPanel.refresh();
            if(title.equals("Search History")) historyPanel.refresh();
            if(title.equals("Sales Terminal")) salesPanel.refresh();
            if(title.equals("Logout")) { currentUser = null; initLoginScreen(); }
        });

        setContentPane(mainTabs); revalidate();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StoreApp().setVisible(true));
    }
}