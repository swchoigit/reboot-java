import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryVsDbPerformanceTest {
    private static final String JDBC_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static void main(String[] args) throws Exception {
        Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
        Statement stmt = conn.createStatement();

        // 1. 데이터 10만 건 삽입
        stmt.execute("CREATE TABLE hotel_booking AS SELECT * FROM CSVREAD('src/hotel_bookings.csv')");

        // 2. 국가별 예약 건수 집계
        long startTime = System.currentTimeMillis();

        ResultSet rs = stmt.executeQuery("SELECT country, COUNT(*) FROM hotel_booking GROUP BY country");

        while (rs.next()) {
            String country = rs.getString(1);
            int count = rs.getInt(2);
        }

        long endTime = System.currentTimeMillis();

        System.out.println("DB Query 연산 소요 시간: " + (endTime - startTime) + " ms");

        conn.close();

        List<String[]> dataList = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("src/hotel_bookings.csv"))) {
            String line = "";
            br.readLine();

            while ((line = br.readLine()) != null) {
                dataList.add(line.split(","));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        long startTime2 = System.currentTimeMillis();

        Map<String, Integer> map = new HashMap<>();

        for (String[] row : dataList) {
            String country = row[13];
            map.put(country, map.getOrDefault(country, 0) + 1);
        }

        long endTime2 = System.currentTimeMillis();

        System.out.println("Java In-Memory 연산 시간: " + (endTime2 - startTime2) + " ms");
    }
}
