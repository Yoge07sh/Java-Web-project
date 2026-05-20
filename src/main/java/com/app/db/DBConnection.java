package com.app.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

	private static final String URL = "jdbc:mysql://localhost:3306/webapp";
	private static final String USER = "root";
	private static final String PASSWORD = "admin";

	public static Connection getConnection() throws Exception {

		// Load driver (optional in new versions, but safe)
		Class.forName("com.mysql.cj.jdbc.Driver");

		// Return connection
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}
}