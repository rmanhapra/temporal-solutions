package order;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.temporal.failure.ApplicationFailure;
import utilities.PaymentRequest;
import utilities.PaymentResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PaymentServiceActivityImpl implements PaymentServiceActivity {

    private static final String PAYMENT_URL = "http://localhost:8082";

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    // Jackson (comes with temporal-sdk) converts PaymentRequest -> JSON and JSON -> PaymentResponse.
    private static final ObjectMapper JSON = new ObjectMapper();

    /** Calls the payment service: POST http://localhost:8082/pay with the PaymentRequest as JSON. */
    @Override
    public PaymentResponse makePayment(PaymentRequest paymentRequest) {
        HttpResponse<String> response;
        try {
            String body = JSON.writeValueAsString(paymentRequest);
            HttpRequest request = HttpRequest.newBuilder(URI.create(PAYMENT_URL + "/pay"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            // Payment service down / network issue: plain exception, so Temporal retries the activity.
            throw new RuntimeException("Could not reach payment service: " + e.getMessage(), e);
        }

        int status = response.statusCode();
        if (status == 200) {
            try {
                return JSON.readValue(response.body(), PaymentResponse.class);
            } catch (IOException e) {
                throw new RuntimeException("Bad response from payment service: " + response.body(), e);
            }
        }
        if (status == 400) {
            // Invalid request: retrying won't help, so fail without retry.
            throw ApplicationFailure.newNonRetryableFailure(response.body(), "PaymentFailed");
        }
        // Any other error (e.g. 500): let Temporal retry.
        throw new RuntimeException("Payment failed (" + status + "): " + response.body());
    }

    /**
     * Refund Payment
     */
    @Override
    public PaymentResponse refundPayment(PaymentRequest paymentRequest) {
        HttpResponse<String> response;
        try {
            String body = JSON.writeValueAsString(paymentRequest);
            HttpRequest request = HttpRequest.newBuilder(URI.create(PAYMENT_URL + "/refund"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            // Payment service down / network issue: plain exception, so Temporal retries the activity.
            throw new RuntimeException("Could not reach payment service: " + e.getMessage(), e);
        }

        int status = response.statusCode();
        if (status == 200) {
            try {
                return JSON.readValue(response.body(), PaymentResponse.class);
            } catch (IOException e) {
                throw new RuntimeException("Bad response from payment service: " + response.body(), e);
            }
        }
        if (status == 404) {
            // No payment for this order (e.g. payment never went through): nothing to refund.
            return null;
        }
        if (status == 400) {
            // Invalid request (no orderId): retrying won't help, so fail without retry.
            throw ApplicationFailure.newNonRetryableFailure(response.body(), "RefundFailed");
        }
        // Any other error (e.g. 500): let Temporal retry.
        throw new RuntimeException("Refund failed (" + status + "): " + response.body());
    }
}
