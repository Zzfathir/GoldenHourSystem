package goldenhour;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class Models {
    
    public record Employee(String id, String name, String role, String password) {}

    public record WatchModel(String name, double price, int currentStoreStock, Map<String, Integer> otherOutletStock) {
        public String getFormattedPrice() { return String.format("RM %.2f", price); }
        public WatchModel withStock(int newStock) { return new WatchModel(name, price, newStock, otherOutletStock); }
    }

    public static class AttendanceLog {
        String empId, date;
        LocalTime clockIn, clockOut;
        public AttendanceLog(String empId, String date, LocalTime in, LocalTime out) {
            this.empId=empId; this.date=date; this.clockIn=in; this.clockOut=out;
        }
        public String getDuration() {
            if (clockIn!=null && clockOut!=null) {
                long m = ChronoUnit.MINUTES.between(clockIn, clockOut);
                return (m/60)+"h "+(m%60)+"m";
            }
            return "Active";
        }
    }

    public static class SalesRecord {
        public String id, date, empId, customerName, modelName, method, status;
        public int quantity; public double total;
        public SalesRecord(String id, String date, String empId, String cust, String model, int qty, double total, String method, String status) {
            this.id=id; this.date=date; this.empId=empId; this.customerName=cust; this.modelName=model;
            this.quantity=qty; this.total=total; this.method=method; this.status=status;
        }
    }
}