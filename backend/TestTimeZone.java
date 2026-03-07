public class TestTimeZone {
    public static void main(String[] args) {
        System.out.println("Current time zone: " + java.util.TimeZone.getDefault().getID());
        System.out.println("Current time: " + new java.util.Date());
        System.out.println("Asia/Shanghai time zone exists: " + (java.util.TimeZone.getTimeZone("Asia/Shanghai") != null));
    }
}