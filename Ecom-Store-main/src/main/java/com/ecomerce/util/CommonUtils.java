package com.ecomerce.util;

import java.io.ByteArrayOutputStream;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.ecomerce.model.ProductOrder;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtils {

	@Autowired
	private JavaMailSender mailSender;

	public Boolean sendMail(String recipientEmail, String resetToken, HttpServletRequest request) {
		try {
			String resetLink = generateUrl(request) + "?token=" + resetToken;
			System.out.println(">>> DEBUG - Password reset link for " + recipientEmail + " : " + resetLink);

			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

			helper.setFrom("unknownok001@gmail.com", "Shopping Cart");
			helper.setTo(recipientEmail);

			String content = """
					<!DOCTYPE html>
					<html>
					  <head>
					    <meta charset="UTF-8">
					    <title>Password Reset</title>
					  </head>
					  <body style="font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f6fa; margin: 0; padding: 0;">
					    <div style="max-width: 600px; margin: 40px auto; background-color: #ffffff; border-radius: 12px;
					                box-shadow: 0 4px 15px rgba(0,0,0,0.1); padding: 30px;">
					      <h2 style="color: #3e64ff; text-align: center;">Password Reset Request</h2>
					      <p style="font-size: 16px; color: #333;">Hello,</p>
					      <p style="font-size: 15px; color: #555; line-height: 1.6;">
					        We received a request to reset your password. Click the button below to change your password:
					      </p>
					      <div style="text-align: center; margin: 35px 0;">
					        <a href="%s"
					           style="background-color: #3e64ff; color: #ffffff; text-decoration: none;
					                  padding: 12px 25px; border-radius: 8px; font-weight: 600;
					                  display: inline-block; font-size: 15px;">
					          Change My Password
					        </a>
					      </div>
					      <p style="font-size: 14px; color: #777; line-height: 1.6;">
					        This link will expire shortly for security reasons. If you did not request a password reset,
					        you can safely ignore this email.
					      </p>
					      <hr style="border: none; height: 1px; background-color: #eee; margin: 25px 0;">
					      <p style="font-size: 12px; color: #aaa; text-align: center;">
					        &copy; 2025 Shopping Cart. All rights reserved.
					      </p>
					    </div>
					  </body>
					</html>
					"""
					.formatted(resetLink);

			helper.setSubject("Password Reset Request - Shopping Cart");
			helper.setText(content, true);
			mailSender.send(message);

			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}



	public Boolean sendMailForProductOrder(ProductOrder order, String status) throws Exception {
	    MimeMessage message = mailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

	    helper.setFrom("daspabitra55@gmail.com", "Shopping Cart");
	    helper.setTo(order.getOrderAddress().getEmail());
	    helper.setSubject("🛒 Your Product Order Status");

	    String msg = """
	    		<html>
	    		  <body style="font-family: 'Segoe UI', Arial, sans-serif; background-color:#f5f6fa; padding:40px 0; color:#333;">
	    		    <div style="max-width:650px; margin:auto; background:#fff; border-radius:12px; box-shadow:0 4px 20px rgba(0,0,0,0.08); overflow:hidden;">

	    		      <!-- Header -->
	    		      <div style="background:linear-gradient(90deg, #2874f0, #0039cb); color:#fff; padding:20px 30px;">
	    		        <h2 style="margin:0; font-size:22px;">🛍️ Shopping Cart</h2>
	    		        <p style="margin:5px 0 0; font-size:14px;">Order Confirmation</p>
	    		      </div>

	    		      <!-- Greeting -->
	    		      <div style="padding:25px 30px;">
	    		        <h3 style="color:#2874f0; margin-bottom:10px;">Hello [[name]],</h3>
	    		        <p style="font-size:16px;">Thank you for shopping with us! Your order status is now 
	    		          <b style="color:#388e3c;">[[orderStatus]]</b>.
	    		        </p>

	    		        <!-- Product Card -->
	    		        <div style="display:flex; align-items:center; gap:20px; background:#f9fafc; border:1px solid #eee; border-radius:10px; padding:15px; margin:25px 0;">
	    		          <img src="cid:productImage" alt="Product Image" width="120" height="120" 
	    		               style="border-radius:10px; object-fit:cover; border:1px solid #ddd;">
	    		          <div style="flex:1;">
	    		            <h4 style="margin:0 0 8px 0; font-size:18px; color:#222;">[[productName]]</h4>
	    		            <p style="margin:3px 0; font-size:14px;"><b>Category:</b> [[category]]</p>
	    		            <p style="margin:3px 0; font-size:14px;"><b>Quantity:</b> [[quantity]]</p>
	    		            <p style="margin:3px 0; font-size:14px;"><b>Price:</b> ₹[[price]]</p>
	    		            <p style="margin:3px 0; font-size:14px;"><b>Payment Type:</b> [[paymentType]]</p>
	    		          </div>
	    		        </div>

	    		        <!-- Summary Box -->
	    		        <div style="background:#f1f5ff; border-left:4px solid #2874f0; padding:15px 20px; border-radius:8px;">
	    		          <p style="margin:0; font-size:15px;">We’ll notify you once your product has been shipped. You can track your order from your <b>Shopping Cart</b> account.</p>
	    		        </div>

	    		        <!-- Footer -->
	    		        <div style="margin-top:30px; border-top:1px solid #eee; padding-top:15px; text-align:center; font-size:13px; color:#888;">
	    		          <p style="margin:0;">Need help? Visit our <a href="#" style="color:#2874f0; text-decoration:none;">Help Center</a>.</p>
	    		          <p style="margin-top:5px;">Thank you for shopping with <b style="color:#2874f0;">Shopping Cart</b> 💙</p>
	    		        </div>
	    		      </div>
	    		    </div>
	    		  </body>
	    		</html>
	    		""";


	    // Replace placeholders
	    msg = msg.replace("[[name]]", order.getOrderAddress().getFirstName() + " " + order.getOrderAddress().getLastName());
	    msg = msg.replace("[[orderStatus]]", status);
	    msg = msg.replace("[[productName]]", order.getProduct().getTitle());
	    msg = msg.replace("[[category]]", order.getProduct().getCategory());
	    msg = msg.replace("[[quantity]]", order.getQuantity().toString());
	    msg = msg.replace("[[price]]", order.getPrice().toString());
	    msg = msg.replace("[[paymentType]]", order.getPaymentType());

	    helper.setText(msg, true);

	    // ✅ Correct way to load product image from resources
	    try {
	        String imageFile = "static/img/product_img/" + order.getProduct().getImage();
	        Resource resource = new ClassPathResource(imageFile);

	        if (resource.exists()) {
	            helper.addInline("productImage", resource);
	        } else {
	            System.out.println("⚠️ Image not found in resources: " + imageFile);
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    mailSender.send(message);
	    return true;
	}

	public static String generateUrl(HttpServletRequest request) 
	{
		StringBuffer url = request.getRequestURL();
		String servletPath = request.getServletPath();
		if (servletPath != null && !servletPath.isEmpty()) 
		{
			int idx = url.lastIndexOf(servletPath);
			if (idx != -1) 
			{
				url.replace(idx, idx + servletPath.length(), "/reset-password");
			} else {
				url.append("/reset-password");
			}
		} else {
			url.append("/reset-password");
		}
		return url.toString();
	}
	
	// ✅ Send General HTML Emails (for Admin Create/Deactivate/Delete)
	public Boolean sendHtmlMail(String to, String subject, String htmlContent) {
	    try {
	        MimeMessage message = mailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
	        helper.setFrom("unknownok001@gmail.com", "Shopping Cart");
	        helper.setTo(to);
	        helper.setSubject(subject);
	        helper.setText(htmlContent, true);
	        mailSender.send(message);
	        return true;
	    } catch (Exception e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	
	public Boolean sendInvoiceMail(ProductOrder order, boolean isPaymentSuccess) {
	    try {
	        MimeMessage message = mailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

	        String subject = isPaymentSuccess
	                ? "🧾 Payment Invoice - Shopping Cart"
	                : "💸 Refund Processed - Shopping Cart";

	        helper.setFrom("unknownok001@gmail.com", "Shopping Cart");
	        helper.setTo(order.getOrderAddress().getEmail());
	        helper.setSubject(subject);

	        String statusText = isPaymentSuccess ? "PAID" : "REFUNDED";
	        String color = isPaymentSuccess ? "#2ecc71" : "#e74c3c";

	        String html = """
	        <html><body style='font-family:Arial,sans-serif;background:#f4f6f8;padding:20px;'>
	          <div style='max-width:650px;margin:auto;background:#fff;padding:30px;border-radius:10px;box-shadow:0 5px 15px rgba(0,0,0,0.1);'>
	            <h2 style='text-align:center;color:#0072ff;'>%s</h2>
	            <p>Hello <b>%s</b>,</p>
	            <p>Thank you for shopping with us!</p>
	            <table style='width:100%%;border-collapse:collapse;margin-top:20px;'>
	              <tr><th align='left'>Order ID:</th><td>%s</td></tr>
	              <tr><th align='left'>Product:</th><td>%s</td></tr>
	              <tr><th align='left'>Quantity:</th><td>%d</td></tr>
	              <tr><th align='left'>Total Amount:</th><td>₹%.2f</td></tr>
	              <tr><th align='left'>Payment Type:</th><td>%s</td></tr>
	              <tr><th align='left'>Payment Status:</th><td style='color:%s;font-weight:bold;'>%s</td></tr>
	              <tr><th align='left'>Date:</th><td>%s</td></tr>
	            </table>
	            <p style='margin-top:25px;'>For any issues, contact our support team.</p>
	            <hr><p style='font-size:12px;color:#888;text-align:center;'>© 2025 Shopping Cart</p>
	          </div>
	        </body></html>
	        """.formatted(
	                isPaymentSuccess ? "Invoice" : "Refund Invoice",
	                order.getOrderAddress().getFirstName(),
	                order.getOrderId(),
	                order.getProduct().getTitle(),
	                order.getQuantity(),
	                order.getPrice() * order.getQuantity(),
	                order.getPaymentType(),
	                color,
	                statusText,
	                order.getOrderDate().toString()
	        );

	        helper.setText(html, true);
	        mailSender.send(message);
	        return true;
	    } catch (Exception e) {
	        e.printStackTrace();
	        return false;
	    }
	
	}
//	public Boolean sendPdfInvoice(ProductOrder order, boolean isRefund) {
//	    try {
//	        Document document = new Document();
//	        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//	        PdfWriter.getInstance(document, baos);
//	        document.open();
//
//	        // Header
//	        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLUE);
//	        Paragraph title = new Paragraph(isRefund ? "Refund Invoice" : "Payment Invoice", titleFont);
//	        title.setAlignment(Element.ALIGN_CENTER);
//	        document.add(title);
//	        document.add(new Paragraph("Date: " + order.getOrderDate().toString()));
//	        document.add(new Paragraph("Order ID: " + order.getOrderId()));
//	        document.add(Chunk.NEWLINE);
//
//	        // User Info
//	        Font userFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
//	        document.add(new Paragraph("Customer: " + order.getOrderAddress().getFirstName() + " " + order.getOrderAddress().getLastName(), userFont));
//	        document.add(new Paragraph("Email: " + order.getOrderAddress().getEmail()));
//	        document.add(new Paragraph("Phone: " + order.getOrderAddress().getMobileNo()));
//	        document.add(new Paragraph("Address: " + order.getOrderAddress().getAddress() + ", " + order.getOrderAddress().getCity() + ", " + order.getOrderAddress().getState() + " - " + order.getOrderAddress().getPincode()));
//	        document.add(Chunk.NEWLINE);
//
//	        // Product Table
//	        PdfPTable table = new PdfPTable(5);
//	        table.setWidthPercentage(100);
//	        table.setWidths(new float[]{2, 1, 1, 1, 1});
//
//	        Stream.of("Product", "Qty", "Price", "Total", "Payment Mode")
//	                .forEach(header -> {
//	                    PdfPCell cell = new PdfPCell(new Phrase(header, new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
//	                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
//	                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//	                    table.addCell(cell);
//	                });
//
//	        table.addCell(order.getProduct().getTitle());
//	        table.addCell(order.getQuantity().toString());
//	        table.addCell("₹" + order.getPrice());
//	        table.addCell("₹" + (order.getPrice() * order.getQuantity()));
//	        table.addCell(order.getPaymentMode());
//
//	        document.add(table);
//	        document.add(Chunk.NEWLINE);
//
//	        // Payment Summary
//	        document.add(new Paragraph("Payment Type: " + order.getPaymentType()));
//	        document.add(new Paragraph("Payment Status: " + order.getPaymentStatus()));
//	        document.add(new Paragraph(isRefund ? "Refund Processed Successfully." : "Payment Received Successfully."));
//	        document.close();
//
//	        // Send email with PDF attached
//	        MimeMessage message = mailSender.createMimeMessage();
//	        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
//	        helper.setTo(order.getOrderAddress().getEmail());
//	        helper.setFrom("unknownok001@gmail.com", "Shopping Cart");
//	        helper.setSubject(isRefund ? "Refund Invoice - Shopping Cart" : "Payment Invoice - Shopping Cart");
//	        helper.setText("Dear " + order.getOrderAddress().getFirstName() + ",<br><br>"
//	                + "Please find your " + (isRefund ? "refund" : "payment") + " invoice attached.<br><br>Regards,<br>Shopping Cart Team", true);
//
//	        helper.addAttachment("Invoice_" + order.getOrderId() + ".pdf",
//	                new ByteArrayResource(baos.toByteArray()));
//
//	        mailSender.send(message);
//	        return true;
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	        return false;
//	    }
//	}
	
	 // 🧾 Generate PDF invoice and send via mail
    public Boolean sendPdfInvoice(ProductOrder order, boolean isRefund) {
        try {
            if (order == null || order.getOrderAddress() == null) {
                System.err.println("⚠️ Skipping invoice generation: Order or address is null");
                return false;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLUE);
            Paragraph title = new Paragraph(isRefund ? "Refund Invoice" : "Payment Invoice", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Date: " + order.getOrderDate()));
            document.add(new Paragraph("Order ID: " + order.getOrderId()));
            document.add(new Paragraph(" "));

            Font bold = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            // Customer Info
            document.add(new Paragraph("Customer Details:", bold));
            document.add(new Paragraph(order.getOrderAddress().getFirstName() + " " + order.getOrderAddress().getLastName(), normal));
            document.add(new Paragraph("Email: " + order.getOrderAddress().getEmail(), normal));
            document.add(new Paragraph("Phone: " + order.getOrderAddress().getMobileNo(), normal));
            document.add(new Paragraph("Address: " + order.getOrderAddress().getAddress() + ", "
                    + order.getOrderAddress().getCity() + ", " + order.getOrderAddress().getState() + " - "
                    + order.getOrderAddress().getPincode(), normal));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Order Summary:", bold));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 1, 1, 1, 1, 1});

            Stream.of("Product", "Qty", "Price", "Total", "Mode", "Status")
                    .forEach(header -> {
                        PdfPCell cell = new PdfPCell(new Phrase(header, bold));
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                        table.addCell(cell);
                    });

            table.addCell(order.getProduct().getTitle());
            table.addCell(order.getQuantity().toString());
            table.addCell("₹" + order.getPrice());
            table.addCell("₹" + (order.getPrice() * order.getQuantity()));
            table.addCell(order.getPaymentMode());
            table.addCell(order.getPaymentStatus());
            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Payment Type: " + order.getPaymentType(), normal));
            document.add(new Paragraph(isRefund ? "Refund Status: Successful" : "Payment Status: Completed", normal));
            document.add(new Paragraph("Thank you for shopping with Shopping Cart!", bold));

            document.close();

            // 📨 Send Mail with PDF Attachment
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(order.getOrderAddress().getEmail());
            helper.setFrom("unknownok001@gmail.com", "Shopping Cart");
            helper.setSubject(isRefund ? "Refund Invoice - Shopping Cart" : "Payment Invoice - Shopping Cart");

            String htmlContent = """
                    <p>Hello %s,</p>
                    <p>Your %s invoice is attached below.</p>
                    <p>Thank you for shopping with us!</p>
                    <p><b>Order ID:</b> %s</p>
                    <p><b>Total:</b> ₹%.2f</p>
                    """.formatted(order.getOrderAddress().getFirstName(),
                            isRefund ? "refund" : "payment",
                            order.getOrderId(),
                            (order.getPrice() * order.getQuantity()));

            helper.setText(htmlContent, true);
            helper.addAttachment("Invoice_" + order.getOrderId() + ".pdf",
                    new ByteArrayResource(baos.toByteArray()));

            mailSender.send(message);
            System.out.println("✅ PDF Invoice sent to " + order.getOrderAddress().getEmail());
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}