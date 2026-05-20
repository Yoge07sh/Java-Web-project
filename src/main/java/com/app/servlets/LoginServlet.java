package com.app.servlets;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.app.db.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String loginEmail = request.getParameter("email");
		String loginPassword = request.getParameter("password");

		if (loginEmail == null || loginEmail.trim().isEmpty() || loginPassword == null
				|| loginPassword.trim().isEmpty()) {
			response.getWriter().println("All fields are required.");
			return;
		}
		if (!loginEmail.contains("@")) {
			response.getWriter().println("invalidEmail");
		}
		try {

			Connection con = DBConnection.getConnection();
			PreparedStatement ps = con
					.prepareStatement("select * from users where email=? and password=? and status='verified'");
			ps.setString(1, loginEmail);
			ps.setString(2, loginPassword);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				// login success
				HttpSession session = request.getSession();
				session.setAttribute("user", loginEmail);
				response.sendRedirect("home.html");
			} else {
				response.getWriter().print("Not exist");
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}

	}

}
