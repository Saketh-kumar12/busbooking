package com.tripnest.service;

import com.fasterxml.jackson.databind.JsonNode;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripnest.dto.payment.RazorpayOrderResponse;
import com.tripnest.entity.Booking;
import com.tripnest.entity.Payment;
import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.PaymentStatus;
import com.tripnest.exception.BusinessException;
import com.tripnest.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Service
public class RazorpayService {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    private final boolean enabled;
    private final String keyId;
    private final String keySecret;
    private final String webhookSecret;

    public RazorpayService(
            PaymentRepository paymentRepository,
            PaymentService paymentService,
            ObjectMapper objectMapper,
            @Value("${tripnest.payment.razorpay.enabled:false}") boolean enabled,
            @Value("${tripnest.payment.razorpay.key-id:}") String keyId,
            @Value("${tripnest.payment.razorpay.key-secret:}") String keySecret,
            @Value("${tripnest.payment.razorpay.webhook-secret:}") String webhookSecret,
            @Value("${tripnest.payment.razorpay.base-url:https://api.razorpay.com/v1}") String baseUrl) {
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.webhookSecret = webhookSecret;
        this.restClient = RestClient.builder().baseUrl(baseUrl).defaultHeaders(h -> {
            h.setBasicAuth(keyId, keySecret);
            h.setContentType(MediaType.APPLICATION_JSON);
            h.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        }).build();
    }

    @Transactional
    public RazorpayOrderResponse createOrReuseOrder(Booking booking) {
        requireConfigured();

        Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
        if (payment == null) {
            payment = paymentService.createPayment(booking.getId(), PaymentMethod.RAZORPAY);
        } else if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new BusinessException("This booking has already been paid.");
        } else if (payment.getPaymentStatus() == PaymentStatus.FAILED) {
            // A failed checkout may be retried while the booking is still pending.
            // Reset the local attempt and create a new Razorpay order.
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setFailureReason(null);
            payment.setTransactionId(null);
            payment.setGatewayOrderId(null);
            payment.setGatewayMethod(null);
            paymentRepository.save(payment);
        }

        if (payment.getGatewayOrderId() == null || payment.getGatewayOrderId().isBlank()) {
            long amountSubunits = payment.getAmount().movePointRight(2).longValueExact();
            Map<String, Object> request = Map.of(
                    "amount", amountSubunits,
                    "currency", "INR",
                    "receipt", booking.getBookingCode(),
                    "notes", Map.of(
                            "booking_id", String.valueOf(booking.getId()),
                            "booking_code", booking.getBookingCode()
                    )
            );

            JsonNode response = restClient.post()
                    .uri("/orders")
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || response.get("id") == null) {
                throw new BusinessException("Razorpay did not return an order ID.");
            }

            payment.setGatewayOrderId(response.get("id").asText());
            paymentRepository.save(payment);
        }

        return toResponse(payment, booking);
    }

    public void verifyCheckoutSignature(String orderId, String paymentId, String signature) {
        requireConfigured();
        Payment payment = paymentRepository.findByGatewayOrderId(orderId)
                .orElseThrow(() -> new BusinessException("Razorpay order is not associated with a TripNest payment."));

        String expected = hmacSha256(orderId + "|" + paymentId, keySecret);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException("Razorpay payment signature verification failed.");
        }

        JsonNode gatewayPayment = fetchPayment(paymentId);
        String gatewayOrderId = text(gatewayPayment, "order_id");
        String status = text(gatewayPayment, "status");

        if (!orderId.equals(gatewayOrderId)) {
            throw new BusinessException("Payment/order mismatch detected.");
        }
        if (!"captured".equalsIgnoreCase(status)) {
            throw new BusinessException("Payment is not captured yet. Current gateway status: " + status);
        }

        String method = text(gatewayPayment, "method");
        payment.setGatewayMethod(method);
        paymentRepository.save(payment);
        paymentService.markPaymentSuccess(payment.getId(), paymentId);
    }

    public void handleWebhook(String rawBody, String signature) {
        requireWebhookConfigured();
        String expected = hmacSha256(rawBody, webhookSecret);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException("Invalid Razorpay webhook signature.");
        }

        try {
            JsonNode root = objectMapper.readTree(rawBody);
            String event = text(root, "event");
            JsonNode entity = root.path("payload").path("payment").path("entity");

            if ("payment.captured".equals(event)) {
                processCaptured(entity);
            } else if ("payment.failed".equals(event)) {
                processFailed(entity);
            } else if ("order.paid".equals(event)) {
                JsonNode order = root.path("payload").path("order").path("entity");
                String orderId = text(order, "id");
                Payment payment = paymentRepository.findByGatewayOrderId(orderId).orElse(null);
                if (payment != null && payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
                    JsonNode payments = fetchPaymentsForOrder(orderId);
                    if (payments.isArray() && payments.size() > 0) {
                        JsonNode first = payments.get(0);
                        if ("captured".equalsIgnoreCase(text(first, "status"))) {
                            String gatewayPaymentId = text(first, "id");
                            payment.setGatewayMethod(text(first, "method"));
                            paymentRepository.save(payment);
                            paymentService.markPaymentSuccess(payment.getId(), gatewayPaymentId);
                        }
                    }
                }
            }
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("Unable to process Razorpay webhook.");
        }
    }

    private void processCaptured(JsonNode entity) {
        String paymentId = text(entity, "id");
        String orderId = text(entity, "order_id");
        Payment payment = paymentRepository.findByGatewayOrderId(orderId).orElse(null);
        if (payment == null || payment.getPaymentStatus() == PaymentStatus.SUCCESS) return;
        payment.setGatewayMethod(text(entity, "method"));
        paymentRepository.save(payment);
        paymentService.markPaymentSuccess(payment.getId(), paymentId);
    }

    private void processFailed(JsonNode entity) {
        String paymentId = text(entity, "id");
        String orderId = text(entity, "order_id");
        Payment payment = paymentRepository.findByGatewayOrderId(orderId).orElse(null);
        if (payment == null || payment.getPaymentStatus() == PaymentStatus.SUCCESS) return;
        String reason = entity.path("error_description").asText("Razorpay payment failed");
        paymentService.markPaymentFailed(payment.getId(), reason + " [" + paymentId + "]");
    }

    private JsonNode fetchPayment(String paymentId) {
        JsonNode response = restClient.get().uri("/payments/{id}", paymentId).retrieve().body(JsonNode.class);
        if (response == null) throw new BusinessException("Razorpay payment lookup failed.");
        return response;
    }

    private JsonNode fetchPaymentsForOrder(String orderId) {
        JsonNode response = restClient.get().uri("/orders/{id}/payments", orderId).retrieve().body(JsonNode.class);
        return response == null ? objectMapper.createArrayNode() : response.path("items");
    }

    private RazorpayOrderResponse toResponse(Payment payment, Booking booking) {
        RazorpayOrderResponse response = new RazorpayOrderResponse();
        response.setPaymentId(payment.getId());
        response.setInternalPaymentId(payment.getPaymentId());
        response.setOrderId(payment.getGatewayOrderId());
        response.setAmount(payment.getAmount());
        response.setAmountSubunits(payment.getAmount().movePointRight(2).longValueExact());
        response.setCurrency("INR");
        response.setKeyId(keyId);
        response.setBookingCode(booking.getBookingCode());
        return response;
    }

    private void requireConfigured() {
        if (!enabled || keyId.isBlank() || keySecret.isBlank()) {
            throw new BusinessException("Razorpay is not configured. Set RAZORPAY_ENABLED=true, RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.");
        }
    }

    private void requireWebhookConfigured() {
        requireConfigured();
        if (webhookSecret.isBlank()) {
            throw new BusinessException("Razorpay webhook secret is not configured.");
        }
    }

    private static String text(JsonNode node, String field) {
        return node == null || node.get(field) == null ? "" : node.get(field).asText();
    }

    private static String hmacSha256(String message, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(message.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate HMAC signature.", ex);
        }
    }
}
