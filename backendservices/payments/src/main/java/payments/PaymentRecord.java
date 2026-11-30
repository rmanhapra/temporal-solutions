package payments;

import utilities.PaymentResponse;

import java.util.HashMap;
import java.util.Map;

/** Simple in-memory store of payments, keyed by orderId. Use it statically: PaymentRecord.addPaymentRecord(...). */
public class PaymentRecord {

    private static final Map<String, PaymentResponse> records = new HashMap<>();

    /** Adds a payment. If the order already has one, keeps and returns the existing one. */
    public static PaymentResponse addPaymentRecord(String orderId, String paymentId, String status) {
        if (records.containsKey(orderId)) {
            return records.get(orderId);
        }
        PaymentResponse payment = new PaymentResponse(orderId, paymentId, status);
        records.put(orderId, payment);
        return payment;
    }

    /** Changes the status of an existing payment, e.g. SUCCESS -> REFUNDED. */
    public static PaymentResponse updatePaymentRecord(String orderId, String status) {
        PaymentResponse payment = records.get(orderId);
        if (payment == null) {
            throw new IllegalArgumentException("No payment found for order '" + orderId + "'");
        }
        payment.setStatus(status);
        return payment;
    }

    /** Returns the payment for an order, or null if there is none. */
    public static PaymentResponse getPaymentRecord(String orderId) {
        return records.get(orderId);
    }
}
