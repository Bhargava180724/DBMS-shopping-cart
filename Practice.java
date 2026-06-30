import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;

public class Practice{
    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL = "jdbc:mysql://localhost:3306/companydb"; // change database name here.
    // change credentials here
    static final String USER = "abhiram";
    static final String PASSWORD = "170506";

    static Connection conn;
    static Statement stmt;

    public static void start_connection() throws Exception{
        conn = null; stmt = null;
        Class.forName("com.mysql.cj.jdbc.Driver");
        conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
        stmt = conn.createStatement();
    }
    public static void exec2() throws Exception{
        try{
            conn.setAutoCommit(false);
            String query = "SELECT fname FROM employee WHERE dno = ? ORDER BY fname";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1,5);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                String name = rs.getString("fname");
                System.out.println("fname: " + name);
            }
            if(rs != null) rs.close();
            ps.close();
            conn.commit();
        }
        catch(Exception e){
            conn.rollback();
        }
        finally{
            conn.setAutoCommit(true);
        }
    }
    public static void exec() throws Exception{
        try{
            conn.setAutoCommit(false);
            int dnum = 5;
            String query = "SELECT fname FROM employee WHERE dno ='" + dnum + "' ORDER BY fname";
            ResultSet rs = stmt.executeQuery(query);
            while(rs.next()){
                String dname = rs.getString("dname");
                int dno = rs.getInt("dnumber");
                System.out.println("Dept. Number: " + dno + ", Dept. Name: " + dname);
            }
            if(rs != null) rs.close();
            
            conn.commit();
        }
        catch(Exception e){
            conn.rollback();
        }
        finally{
            conn.setAutoCommit(true);
        }
    }
    public static void stop_connection() throws Exception{
        if(conn != null) conn.close();
        if(stmt != null) stmt.close();
    }
    public static void main(String[] args){
        try{
            start_connection();
            exec2();
            stop_connection();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
/*
    if you are executing any insert, delete kind of operations where no table is returned
    then replace the functionality of ResultSet completely with 
    
    ps.executeUpdate();
    ( or ) 
    stmt.executeUpdate(query);
*/