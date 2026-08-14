package com.tripnest.service;

import com.tripnest.entity.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TicketService ticketService;
    private final boolean enabled;
    private final String from;

    public EmailService(
            JavaMailSender mailSender,
            TicketService ticketService,
            @Value("${tripnest.mail.enabled:true}") boolean enabled,
            @Value("${tripnest.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.ticketService = ticketService;
        this.enabled = enabled;
        this.from = from;
    }

    public void sendBookingConfirmation(Booking booking, String ticketNumber) {
        if (!enabled) {
            System.out.println("[TripNest Mail] Disabled. Booking confirmation email skipped for "
                    + booking.getBookingCode());
            return;
        }

        String recipient = booking.getUser() != null ? booking.getUser().getEmail() : null;
        if (recipient == null || recipient.isBlank()) {
            System.err.println("[TripNest Mail] No customer email found for " + booking.getBookingCode());
            return;
        }

        try {
            byte[] pdf = ticketService.generateTicketPdf(booking);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipient);
            if (from != null && !from.isBlank()) {
                helper.setFrom(from);
            }

            helper.setSubject("TripNest Booking Confirmed - " + ticketNumber);
            helper.setText(buildHtml(booking, ticketNumber), true);
            helper.addAttachment(
                    "TripNest-E-Ticket-" + booking.getBookingCode() + ".pdf",
                    new ByteArrayResource(pdf)
            );

            mailSender.send(message);

            System.out.println("[TripNest Mail] Booking confirmation sent to " + recipient);

        } catch (MessagingException | RuntimeException ex) {
            // Email must never roll back a successful booking/payment.
            System.err.println("[TripNest Mail] Failed for "
                    + booking.getBookingCode() + ": " + ex.getMessage());
        }
    }

    public void sendPaymentFailureEmail(Booking booking, String reason) {
        if (!enabled) {
            System.out.println("[TripNest Mail] Disabled. Payment failure email skipped for "
                    + booking.getBookingCode());
            return;
        }

        String recipient = booking.getUser() != null ? booking.getUser().getEmail() : null;
        if (recipient == null || recipient.isBlank()) {
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            if (from != null && !from.isBlank()) {
                message.setFrom(from);
            }

            message.setTo(recipient);
            message.setSubject("TripNest Payment Failed - " + booking.getBookingCode());
            message.setText(
                    "Your TripNest payment failed.\n\n"
                            + "Booking Code: " + booking.getBookingCode() + "\n"
                            + "Reason: " + (reason == null ? "Unknown" : reason) + "\n\n"
                            + "You can return to TripNest and retry the payment."
            );

            mailSender.send(message);

        } catch (RuntimeException ex) {
            System.err.println("[TripNest Mail] Payment failure email failed: " + ex.getMessage());
        }
    }

    private String buildHtml(Booking booking, String ticketNumber) {
        String source = booking.getSchedule().getRoute().getSourceCity().getName();
        String destination = booking.getSchedule().getRoute().getDestinationCity().getName();

        return """
                <div style="font-family:Arial,sans-serif;max-width:680px;margin:auto;color:#172033">
                    <h2 style="color:#0f172a">TripNest Booking Confirmed 🎉</h2>
                    <p>Your bus booking has been successfully confirmed.</p>
                    <hr>
                    <p><b>Booking Code:</b> %s</p>
                    <p><b>Ticket Number:</b> %s</p>
                    <p><b>Route:</b> %s → %s</p>
                    <p><b>Departure:</b> %s %s</p>
                    <p><b>Total Paid:</b> INR %s</p>
                    <p>Your PDF e-ticket is attached to this email.</p>
                    <p>Please carry a valid photo ID while travelling.</p>
                    <hr>
                    <p style="font-size:12px;color:#667085">
                        This is an automated email from TripNest Bus Booking System.
                    </p>
                </div>
                """.formatted(
                booking.getBookingCode(),
                ticketNumber,
                source,
                destination,
                booking.getSchedule().getDepartureDate(),
                booking.getSchedule().getDepartureTime(),
                booking.getTotalAmount()
        );
    }
}
