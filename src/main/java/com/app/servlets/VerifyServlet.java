package com.app.servlets;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class VerifyServlet
 */
@WebServlet("/VerifyServlet")
public class VerifyServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public VerifyServlet() {
		super();
		// TODO Auto-generated constructor stub
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String userotp = request.getParameter("Votp");
		if (userotp == null || userotp.trim().isEmpty()) {
			response.getWriter().println("OTP is required.");
			return;
		}
		int enteredOtp;
		try {
			enteredOtp = Integer.parseInt(userotp.trim());
		} catch (NumberFormatException e) {
			response.getWriter().println("Invalid OTP format.");
			return;
		}

		HttpSession session = request.getSession(false);
		if (session == null) {
			response.getWriter().println("Session expired. Please register again.");
			return;
		}
		Object otpObj = session.getAttribute("otp");
		Object emailObj = session.getAttribute("email");
		if (otpObj == null || emailObj == null) {
			response.getWriter().println("Session data missing. Please register again.");
			return;
		}
		int sentOtp = (int) otpObj;
		String email = (String) emailObj;
		if (sentOtp == enteredOtp) {
			try {
				Class.forName("com.mysql.cj.jdbc.Driver");
				Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/webapp", "root", "admin");
				PreparedStatement ps = con.prepareStatement("UPDATE users SET status = 'VERIFIED' WHERE email = ?");
				ps.setString(1, email);
				ps.executeUpdate();
				System.out.print("registration success");
				session.invalidate(); // Clear session
				response.sendRedirect("home.html");
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			response.getWriter().println("Invalid OTP. Please try again.");
		}

	}

}
