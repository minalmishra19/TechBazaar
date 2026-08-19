package com.app.TechBazaar.API;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.app.TechBazaar.Model.Orders;
import com.app.TechBazaar.Model.Users;

import jakarta.mail.internet.MimeMessage;

@Service
public class SendEmailService {

	@Autowired
	private JavaMailSender mailSender;

	public void sendRegistrationOTP(Users user, String otp) {

		String subject = "Verify Your Email - TechBazaar";

		String message = "<!DOCTYPE html>" + "<html>" + "<head>" + "<meta charset='UTF-8'>"
				+ "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" + "</head>"
				+ "<body style='margin:0;padding:0;background-color:#f4f6f8;font-family:Arial,sans-serif;'>"
				// ===== MAIN CONTAINER =====
				+ "<table width='100%' cellpadding='0' cellspacing='0'>" + "<tr>" + "<td align='center'>"
				// ===== CARD =====
				+ "<table width='600' style='background:#ffffff;border-radius:10px; margin-left:6%;"
				+ "box-shadow:0 4px 10px rgba(0,0,0,0.1);padding:20px;'>"
				// ===== LOGO / HEADER =====
				+ "<tr>" + "<td align='center'>" + "<h2 style='color:#0d6efd;margin:0;'>TechBazaar</h2>"
				+ "<p style='color:#666;font-size:14px;'>Secure Account Verification</p>" + "</td>" + "</tr>"
				// ===== GREETING =====
				+ "<tr>" + "<td style='padding-top:20px;'>" + "<h3 style='color:#333;'>Hello " + user.getName()
				+ ",</h3>" + "<p style='color:#555;font-size:15px;'>"
				+ "Thank you for registering with <b>TechBazaar</b>."
				+ "<br>Please use the OTP below to verify your email address." + "</p>" + "</td>" + "</tr>"
				// ===== OTP BOX =====
				+ "<tr>" + "<td align='center' style='padding:25px;'>" + "<div style='font-size:32px;font-weight:bold;"
				+ "letter-spacing:6px;color:#0d6efd;" + "background:#f1f5ff;padding:15px 25px;"
				+ "border-radius:8px;display:inline-block;'>" + otp + "</div>" + "</td>" + "</tr>"
				// ===== INFO TEXT =====
				+ "<tr>" + "<td>" + "<p style='color:#555;font-size:14px;'>" + "This OTP is valid for <b>5 minutes</b>."
				+ "<br>Do not share this code with anyone for security reasons." + "</p>" + "</td>" + "</tr>"
				// ===== FOOTER =====
				+ "<tr>" + "<td style='padding-top:25px;border-top:1px solid #eee;'>"
				+ "<p style='font-size:12px;color:#888;'>"
				+ "If you did not request this registration, please ignore this email." + "<br><br>"
				+ "© 2026 TechBazaar. All Rights Reserved." + "</p>" + "</td>" + "</tr>" + "</table>" + "</td>"
				+ "</tr>" + "</table>" + "<br></body>" + "</html>";

		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

			helper.setTo(user.getEmail());
			helper.setSubject(subject);
			helper.setText(message, true);
			helper.setFrom("TechBazaar <no-reply@techbazaar.com>");

			mailSender.send(mimeMessage);

		} catch (Exception e) {
			throw new RuntimeException("Failed to send OTP email: " + e.getMessage());
		}
	}

	private String buildOrderEmailTemplate(Orders order, String title, String message, String highlightColor) {

		return "<!DOCTYPE html>" + "<html>" + "<body style='margin:0;background:#f4f6f8;font-family:Arial;'>"
				+ "<table width='100%' cellpadding='0' cellspacing='0'>" + "<tr><td align='center'>"
				+ "<table width='600' style='background:#ffffff;margin-top:40px;" + "border-radius:10px;padding:30px;"
				+ "box-shadow:0 4px 12px rgba(0,0,0,0.1);'>"
				// ===== HEADER =====
				+ "<tr><td align='center'>" + "<h2 style='color:#0d6efd;margin:0;'>TechBazaar</h2>"
				+ "<p style='color:#666;'>Order Notification</p>" + "</td></tr>"
				// ===== TITLE =====
				+ "<tr><td align='center' style='padding:15px;'>" + "<h2 style='color:" + highlightColor + ";'>" + title
				+ "</h2>" + "</td></tr>"
				// ===== MESSAGE =====
				+ "<tr><td>" + "<p>Hello <b>" + order.getFullName() + "</b>,</p>" + "<p>" + message + "</p>"
				+ "</td></tr>"
				// ===== ORDER DETAILS =====
				+ "<tr><td style='background:#f9fafb;padding:15px;border-radius:8px;'>" + "<h4>Order Details</h4>"
				+ "<p><b>Order ID:</b> " + order.getOrderNumber() + "</p>" + "<p><b>Product:</b> "
				+ order.getProductName() + "</p>" + "<p><b>Quantity:</b> " + order.getQuantity() + "</p>"
				+ "<p><b>Total Amount:</b> ₹" + order.getFinalAmount() + "</p>" + "<p><b>Payment Method:</b> "
				+ order.getPaymentMethod() + "</p>" + "</td></tr>"
				// ===== FOOTER =====
				+ "<tr><td style='padding-top:20px;border-top:1px solid #eee;'>"
				+ "<p style='font-size:12px;color:#888;'>" + "Thank you for shopping with TechBazaar ❤️<br>"
				+ "© 2026 TechBazaar. All Rights Reserved." + "</p>" + "</td></tr>" + "</table>" + "</td></tr>"
				+ "</table>" + "</body>" + "</html>";
	}

	private void sendEmail(String to, String subject, String content) {

		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(content, true);
			helper.setFrom("TechBazaar <no-reply@techbazaar.com>");
			mailSender.send(mimeMessage);

		} catch (Exception e) {
			throw new RuntimeException("Email sending failed");
		}
	}

	public void sendOrderConfirmedEmail(Orders order) {

		String subject = "✅ Order Confirmed - " + order.getOrderNumber();
		String message = "Your order has been successfully <b>confirmed</b>.<br>"
				+ "Seller has started preparing your order.";
		String content = buildOrderEmailTemplate(order, "Order Confirmed", message, "#198754");
		sendEmail(order.getUser().getEmail(), subject, content);
	}

	public void sendOrderDeliveredEmail(Orders order) {
		String subject = "📦 Order Delivered - " + order.getOrderNumber();
		String message = "Your order has been <b>delivered successfully</b>.<br>" + "We hope you enjoy your purchase!";
		String content = buildOrderEmailTemplate(order, "Order Delivered", message, "#0d6efd");
		sendEmail(order.getUser().getEmail(), subject, content);
	}

	public void sendOrderCancelledEmail(Orders order) {
		String subject = "❌ Order Cancelled - " + order.getOrderNumber();
		String message = "Your order has been <b>cancelled</b>.<br>"
				+ "If payment was completed, refund will be processed shortly.";
		String content = buildOrderEmailTemplate(order, "Order Cancelled", message, "#dc3545");
		sendEmail(order.getUser().getEmail(), subject, content);
	}

	public void sendOrderReturnedEmail(Orders order) {
		String subject = "↩ Return Request Approved - " + order.getOrderNumber();
		String message = "Your return request has been <b>approved</b>.<br>"
				+ "Our team will process the return and initiate refund soon.";
		String content = buildOrderEmailTemplate(order, "Return Initiated", message, "#fd7e14");
		sendEmail(order.getUser().getEmail(), subject, content);
	}
}
