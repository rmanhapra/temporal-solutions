package utilities;

public class PaymentResponse {
    private String orderId;
    private String paymentId;
    private String status;

    /** Needed by Temporal's JSON converter (Jackson) to rebuild the object. */
    public PaymentResponse() {}

    public PaymentResponse(String orderId, String paymentId, String status) {
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "PaymentResponse{orderId=" + orderId + ", paymentId=" + paymentId + ", status=" + status + "}";
    }
}
