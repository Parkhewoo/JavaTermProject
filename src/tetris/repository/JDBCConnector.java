package tetris.repository;

import java.sql.Connection;
import java.sql.DriverManager;

public class JDBCConnector {
    private static final String DRIVER = "oracle.jdbc.driver.OracleDriver";
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USER = "parkheewoo";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() throws Exception {
        Class.forName(DRIVER);
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}