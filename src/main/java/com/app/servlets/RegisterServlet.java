package com.app.servlets;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import com.app.services.OTPservice;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public RegisterServlet() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String userName = request.getParameter("userName");
		String email = request.getParameter("email");
		String password = request.getParameter("password");

		// Input validation
		if (userName == null || userName.trim().isEmpty() ||
			email == null || email.trim().isEmpty() ||
			password == null || password.trim().isEmpty()) {
			response.getWriter().println("All fields are required.");
			return;
		}
		if (!email.contains("@")) {
			response.getWriter().println("Invalid email format.");
			return;
		}

		// generate otp
		int otp = (int) (Math.random() * 900000) + 100000;

		// Send OTP via email
		boolean emailSent = OTPservice.SendOTP(email, otp);
		if (!emailSent) {
			response.getWriter().println("Failed to send OTP. Please try again.");
			return;
		}

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/webapp", "root", "admin");

			// Check if email already exists
			PreparedStatement checkPs = con.prepareStatement("SELECT id FROM users WHERE email = ?");
			checkPs.setString(1, email);
			if (checkPs.executeQuery().next()) {
				response.getWriter().println("Email already registered.");
				return;
			}

			PreparedStatement ps = con.prepareStatement(
					"INSERT INTO users(userName, email, password, otp, status) VALUES (?, ?, ?, ?, ?)");
			ps.setString(1, userName);
			ps.setString(2, email);
			ps.setString(3, password);
			ps.setInt(4, otp);
			ps.setString(5, "UNVERIFIED");

			ps.executeUpdate();
			System.out.print(" data saved success");

			// Store OTP in session for verification
			request.getSession().setAttribute("otp", otp);
			request.getSession().setAttribute("email", email);

			response.sendRedirect("Verify.html");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
