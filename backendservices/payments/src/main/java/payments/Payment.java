package payments;

import utilities.PaymentRequest;
import utilities.PaymentResponse;

import java.util.UUID;

public class Payment {
    public Payment() {}

    public PaymentResponse makePayment(PaymentRequest request) {

        PaymentResponse existing = PaymentRecord.getPaymentRecord(request.getOrderId());
        if (existing != null) {
            return existing;
        }

        // Simulate a slow payment provider.
        sleep(30000);

        String paymentId = UUID.randomUUID().toString();
        return PaymentRecord.addPaymentRecord(request.getOrderId(), paymentId, "SUCCESS");


    }

    /** Compensation: marks the order's payment as refunded. */
    public PaymentResponse refundPayment(String orderId) {
        return PaymentRecord.updatePaymentRecord(orderId, "REFUNDED");
    }


    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
