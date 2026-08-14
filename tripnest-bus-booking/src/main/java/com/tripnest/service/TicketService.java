package com.tripnest.service;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Passenger;
import com.tripnest.entity.Payment;
import com.tripnest.repository.BookingRepository;
import com.tripnest.repository.BookingSeatRepository;
import com.tripnest.repository.PassengerRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a");
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PassengerRepository passengerRepository;
    private final String companyName;

    public TicketService(BookingRepository bookingRepository, BookingSeatRepository bookingSeatRepository,
                         PassengerRepository passengerRepository,
                         @Value("${tripnest.ticket.company-name:TripNest Bus Booking}") String companyName) {
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.passengerRepository = passengerRepository;
        this.companyName = companyName;
    }

    @Transactional
    public String generateTicket(Booking booking) {
        if (booking.getTicketNumber() != null && !booking.getTicketNumber().isBlank()) return booking.getTicketNumber();
        String ticketNumber = "TN-" + java.time.Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        booking.setTicketNumber(ticketNumber);
        bookingRepository.save(booking);
        return ticketNumber;
    }

    @Transactional(readOnly = true)
    public byte[] generateTicketPdf(Booking booking) {
        if (booking.getTicketNumber() == null || booking.getTicketNumber().isBlank()) throw new IllegalStateException("Ticket is available only after payment confirmation.");
        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
        Payment payment = booking.getPayment();
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4); document.addPage(page);
            PDPageContentStream c = new PDPageContentStream(document, page);
            float x=50, y=790, width=495;
            drawText(c,x,y,companyName,22,true); y-=32;
            drawText(c,x,y,"E-TICKET | BOOKING CONFIRMED",10,false); y-=26;
            drawText(c,x,y,"Ticket: "+booking.getTicketNumber(),14,true); y-=25; drawRule(c,x,y,width); y-=25;
            drawText(c,x,y,routeText(booking),13,true); y-=24;
            y=drawLine(c,x,y,"Booking Code",booking.getBookingCode());
            y=drawLine(c,x,y,"Departure",booking.getSchedule().getDepartureDate().format(DATE)+" "+booking.getSchedule().getDepartureTime().format(TIME));
            y=drawLine(c,x,y,"Arrival",booking.getSchedule().getArrivalDate().format(DATE)+" "+booking.getSchedule().getArrivalTime().format(TIME));
            y=drawLine(c,x,y,"Bus",booking.getSchedule().getBus().getBusName()+" ("+booking.getSchedule().getBus().getBusNumber()+")");
            y=drawLine(c,x,y,"Operator",booking.getSchedule().getBus().getOperatorName());
            y=drawLine(c,x,y,"Passengers",String.valueOf(booking.getPassengerCount()));
            y-=10; drawText(c,x,y,"Passenger & Seat Details",12,true); y-=20;
            for(Passenger p:passengers){
                String seat=p.getBookingSeat()!=null&&p.getBookingSeat().getSeat()!=null?p.getBookingSeat().getSeat().getSeatNumber():"-";
                y=drawLine(c,x,y,p.getFullName(),"Seat "+seat+" | Age "+p.getAge()+" | "+p.getGender().name());
                if(y<120){c.close(); page=new PDPage(PDRectangle.A4); document.addPage(page); c=new PDPageContentStream(document,page); y=790; drawText(c,x,y,"TripNest E-Ticket — Continued",14,true); y-=30;}
            }
            y-=10; drawText(c,x,y,"Fare Summary",12,true); y-=20;
            y=drawMoney(c,x,y,"Base Fare",booking.getBaseFare());
            y=drawMoney(c,x,y,"Convenience Fee",booking.getConvenienceFee());
            y=drawMoney(c,x,y,"Discount",booking.getDiscount()==null?BigDecimal.ZERO:booking.getDiscount().negate());
            y=drawMoney(c,x,y,"Total Paid",booking.getTotalAmount());
            if(payment!=null){y-=8; y=drawLine(c,x,y,"Payment Status",payment.getPaymentStatus().name()); y=drawLine(c,x,y,"Transaction",payment.getTransactionId()==null?"-":payment.getTransactionId()); y=drawLine(c,x,y,"Payment Method",payment.getPaymentMethod()==null?"-":payment.getPaymentMethod().name());}
            y-=12; drawRule(c,x,y,width); y-=20; drawText(c,x,y,"Carry a valid photo ID and arrive at the boarding point at least 15 minutes before departure.",8,false); y-=14; drawText(c,x,y,"Computer-generated e-ticket. Keep this document for your records.",8,false);
            c.close(); document.save(output); return output.toByteArray();
        } catch(IOException e){throw new IllegalStateException("Unable to generate PDF ticket.",e);}
    }

    @Transactional(readOnly=true)
    public String generateTicketHtml(Booking booking){
        StringBuilder h=new StringBuilder("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>TripNest Ticket</title><style>body{font-family:Arial;background:#f5f7fb;padding:30px}.ticket{max-width:760px;margin:auto;background:white;padding:32px;border-radius:14px}.row{margin-top:12px}.section{margin-top:24px;font-size:18px;font-weight:bold;border-bottom:1px solid #ddd;padding-bottom:8px}.passenger{padding:8px 0;border-bottom:1px solid #eee}.total{font-size:20px;font-weight:bold}</style></head><body><div class='ticket'>");
        h.append("<h1>").append(escape(companyName)).append("</h1><p>E-Ticket | Booking confirmed</p>");
        h.append("<div class='row'><b>Ticket:</b> ").append(escape(booking.getTicketNumber())).append("</div>");
        h.append("<div class='row'><b>Booking Code:</b> ").append(escape(booking.getBookingCode())).append("</div>");
        h.append("<div class='section'>Trip</div><div class='row'><b>Route:</b> ").append(escape(routeText(booking))).append("</div>");
        h.append("<div class='row'><b>Departure:</b> ").append(booking.getSchedule().getDepartureDate().format(DATE)).append(" ").append(booking.getSchedule().getDepartureTime().format(TIME)).append("</div>");
        h.append("<div class='row'><b>Arrival:</b> ").append(booking.getSchedule().getArrivalDate().format(DATE)).append(" ").append(booking.getSchedule().getArrivalTime().format(TIME)).append("</div>");
        h.append("<div class='row'><b>Bus:</b> ").append(escape(booking.getSchedule().getBus().getBusName())).append(" (").append(escape(booking.getSchedule().getBus().getBusNumber())).append(")</div>");
        h.append("<div class='section'>Passengers</div>");
        for(Passenger p:passengerRepository.findByBookingId(booking.getId())){String seat=p.getBookingSeat()!=null&&p.getBookingSeat().getSeat()!=null?p.getBookingSeat().getSeat().getSeatNumber():"-";h.append("<div class='passenger'><b>").append(escape(p.getFullName())).append("</b> — Seat ").append(escape(seat)).append(" — Age ").append(p.getAge()).append(" — ").append(p.getGender()).append("</div>");}
        h.append("<div class='section'>Fare</div><div class='row'>Base Fare: INR ").append(booking.getBaseFare()).append("</div><div class='row'>Convenience Fee: INR ").append(booking.getConvenienceFee()).append("</div><div class='row'>Discount: INR ").append(booking.getDiscount()==null?BigDecimal.ZERO:booking.getDiscount()).append("</div><div class='row total'>Total Paid: INR ").append(booking.getTotalAmount()).append("</div></div></body></html>");
        return h.toString();
    }
    private String routeText(Booking b){return b.getSchedule().getRoute().getSourceCity().getName()+" -> "+b.getSchedule().getRoute().getDestinationCity().getName();}
    private float drawLine(PDPageContentStream c,float x,float y,String label,String value)throws IOException{drawText(c,x,y,label+": "+value,9,false);return y-16;}
    private float drawMoney(PDPageContentStream c,float x,float y,String label,BigDecimal value)throws IOException{drawText(c,x,y,label+": INR "+value,9,false);return y-16;}
    private void drawText(PDPageContentStream c,float x,float y,String text,float size,boolean bold)throws IOException{c.setFont(new PDType1Font(bold?Standard14Fonts.FontName.HELVETICA_BOLD:Standard14Fonts.FontName.HELVETICA),size);c.beginText();c.newLineAtOffset(x,y);c.showText(safe(text));c.endText();}
    private void drawRule(PDPageContentStream c,float x,float y,float width)throws IOException{c.moveTo(x,y);c.lineTo(x+width,y);c.stroke();}
    private String safe(String v){return v==null?"":v.replace("₹","INR").replace("→","->").replace("—","-");}
    private String escape(String v){return safe(v).replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
