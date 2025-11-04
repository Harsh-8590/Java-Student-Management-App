package test;

import java.sql.*;

public class DBUtil 
{

	public static Connection getConnection() 
	{
		try
		{
			// 1. Load the driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
            
            // 2. Create the connection
            // !! REPLACE with your details !!
            String url = "jdbc:oracle:thin:@localhost:1521:xe"; // or :orcl
            String user = "harsh"; // Your Oracle username (e.g., "system")
            String password = "abcd"; // Your Oracle password

            Connection con = DriverManager.getConnection(url, user, password);
            return con;
		}
		catch(Exception e)
		{
			System.out.println("Database connection failed!");
            e.printStackTrace();
            return null;
		}
	}

}
