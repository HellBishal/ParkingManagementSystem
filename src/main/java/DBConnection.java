import java.sql.*;
public class DBConnection {
    public static Connection getConnection()throws Exception {
        Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/parking_db", "root", ""
        );
        return con;
    }
     public static void main(String[] args)throws Exception{
        Connection con=getConnection();
         System.out.println("Connected successfully!");
        con.close();
    }
}
