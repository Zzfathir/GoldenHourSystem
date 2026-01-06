package goldenhour;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataManager {
    
    private static final String DATA_DIR = "data/";
    private static final String RECEIPT_DIR = "receipts/";
    private static final String CURRENT_STORE_CODE = "C60";
    
    static { new File(DATA_DIR).mkdirs(); new File(RECEIPT_DIR).mkdirs(); }

    // --- LOADERS ---
    public static List<Models.Employee> loadEmployees() {
        List<Models.Employee> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "employee.csv"))) {
            String line; br.readLine(); 
            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");
                if (v.length >= 4) list.add(new Models.Employee(v[0], v[1], v[2], v[3]));
            }
        } catch (IOException e) { System.out.println("Employee file missing."); }
        return list;
    }

    public static List<Models.WatchModel> loadModels() {
        List<Models.WatchModel> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "model.csv"))) {
            String header = br.readLine();
            if (header == null) return list;
            String[] cols = header.split(",");
            Map<String, Integer> map = new HashMap<>();
            for(int i=2; i<cols.length; i++) map.put(cols[i].trim(), i);

            String line;
            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");
                if (v.length < 2) continue;
                String name = v[0]; double price = Double.parseDouble(v[1]);
                int myStock = 0; Map<String, Integer> others = new HashMap<>();
                
                for(String code : map.keySet()) {
                    int idx = map.get(code);
                    int qty = (idx < v.length && !v[idx].isEmpty()) ? Integer.parseInt(v[idx].trim()) : 0;
                    if(code.equals(CURRENT_STORE_CODE)) myStock = qty; else others.put(code, qty);
                }
                list.add(new Models.WatchModel(name, price, myStock, others));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 1. UPDATED LOAD SALES
    public static List<Models.SalesRecord> loadSales() {
        List<Models.SalesRecord> list = new ArrayList<>();
        File f = new File(DATA_DIR + "sales.csv");
        if(!f.exists()) return list;
        
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line; br.readLine(); // Skip Header
            while((line = br.readLine()) != null) {
                String[] v = line.split(",");
                // Now expecting 9 columns (added Status)
                if(v.length >= 9) {
                    list.add(new Models.SalesRecord(v[0], v[1], v[2], v[3], v[4], 
                             Integer.parseInt(v[5]), Double.parseDouble(v[6]), v[7], v[8]));
                }
            }
        } catch(IOException e) { e.printStackTrace(); }
        return list;
    }

    // 2. UPDATED SAVE SINGLE SALE
    public static void saveSale(Models.SalesRecord s) {
        boolean exists = new File(DATA_DIR + "sales.csv").exists();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_DIR + "sales.csv", true))) {
            if(!exists) { bw.write("ID,Date,EmpID,Customer,Model,Qty,Total,Method,Status"); bw.newLine(); }
            // Added s.status at the end
            bw.write(String.format("%s,%s,%s,%s,%s,%d,%.2f,%s,%s%n", 
                s.id, s.date, s.empId, s.customerName, s.modelName, s.quantity, s.total, s.method, s.status));
        } catch (IOException e) { e.printStackTrace(); }
        
        // Save Receipt (Text File)
        String rFile = RECEIPT_DIR + "receipts_" + s.date + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rFile, true))) {
            bw.write(String.format("[%s] ID:%s | Emp:%s | Status:%s | Cust:%s | Item:%s(x%d) | Total:RM%.2f%n", 
                LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")), s.id, s.empId, s.status, s.customerName, s.modelName, s.quantity, s.total));
        } catch (IOException e) { e.printStackTrace(); }
    }

    // 3. UPDATED UPDATE DATABASE (FOR EDITS)
    public static void updateSalesDatabase(List<Models.SalesRecord> sales) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_DIR + "sales.csv"))) {
            bw.write("ID,Date,EmpID,Customer,Model,Qty,Total,Method,Status"); bw.newLine();
            for(Models.SalesRecord s : sales) {
                bw.write(String.format("%s,%s,%s,%s,%s,%d,%.2f,%s,%s%n", 
                    s.id, s.date, s.empId, s.customerName, s.modelName, s.quantity, s.total, s.method, s.status));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    // --- SAVERS ---
    public static void saveModels(List<Models.WatchModel> models) {
    // Print the exact path to the console so you can see where it saves
    File file = new File(DATA_DIR + "model.csv");
    System.out.println("SAVING TO: " + file.getAbsolutePath()); 

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
        // Write Header
        bw.write("Model,Price,C60,C61,C62,C63,C64,C65,C66,C67,C68,C69");
        bw.newLine();
        
        for (Models.WatchModel m : models) {
            StringBuilder sb = new StringBuilder();
            sb.append(m.name()).append(",").append(m.price()).append(",");
            sb.append(m.currentStoreStock()); 
            
            String[] others = {"C61","C62","C63","C64","C65","C66","C67","C68","C69"};
            for(String code : others) {
                sb.append(",").append(m.otherOutletStock().getOrDefault(code, 0));
            }
            bw.write(sb.toString());
            bw.newLine();
        }
        System.out.println("Save Successful!"); // Confirm save happened
    } catch (IOException e) { 
        System.out.println("SAVE FAILED: " + e.getMessage()); // Print error if any
        e.printStackTrace(); 
    }
}
    
    

    // --- ATTENDANCE ---
    public static Models.AttendanceLog getTodayAttendance(String empId) {
        File f = new File(DATA_DIR + "attendance.csv");
        if(!f.exists()) return null;
        String today = LocalDate.now().toString();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] v = line.split(",");
                if(v.length >= 3 && v[0].equals(empId) && v[1].equals(today)) {
                    return new Models.AttendanceLog(empId, today, LocalTime.parse(v[2]), 
                        (v.length>3 && !v[3].equals("null")) ? LocalTime.parse(v[3]) : null);
                }
            }
        } catch (IOException e) {}
        return null;
    }

    public static void saveAttendance(String empId, LocalTime in, LocalTime out) {
        List<String> lines = new ArrayList<>();
        File f = new File(DATA_DIR + "attendance.csv");
        String today = LocalDate.now().toString();
        boolean found = false;
        if(f.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String line;
                while((line = br.readLine()) != null) {
                    if(line.startsWith(empId + "," + today)) {
                        lines.add(empId + "," + today + "," + in + "," + out); found = true;
                    } else lines.add(line);
                }
            } catch(IOException e){}
        }
        if(!found) lines.add(empId + "," + today + "," + in + "," + out);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            for(String l : lines) { bw.write(l); bw.newLine(); }
        } catch(IOException e){}
    }
}