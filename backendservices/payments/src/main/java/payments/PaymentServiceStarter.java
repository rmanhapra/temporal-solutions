package payments;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import utilities.PaymentRequest;
import utilities.PaymentResponse;

public class PaymentServiceStarter {

    private static final int PORT = 8082;

    private static final Payment PAYMENT = new Payment();

    public static void main(String[] args) {
        Javalin.create()
                .get("/pay", PaymentServiceStarter::pay)
                .post("/pay", PaymentServiceStarter::payPost)
                .get("/refund", PaymentServiceStarter::refund)
                .post("/refund", PaymentServiceStarter::refundPost)
                .start(PORT);

        System.out.println("Payment service running on http://localhost:" + PORT);
    }

    /** POST /pay with JSON body: {"orderId":"O1","item":"Books","quantity":2} */
    private static void payPost(Context ctx) {
        PaymentRequest request = ctx.bodyAsClass(PaymentRequest.class);
        if (request.getOrderId() == null || request.getItem() == null || request.getQuantity() <= 0) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Body needs orderId, item and a positive quantity");
            return;
        }
        ctx.json(PAYMENT.makePayment(request));
    }

    /** POST /refund with JSON body: {"orderId":"O1"} (other PaymentRequest fields are ignored) */
    private static void refundPost(Context ctx) {
        PaymentRequest request = ctx.bodyAsClass(PaymentRequest.class);
        if (request.getOrderId() == null) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Body needs orderId");
            return;
        }
        try {
            ctx.json(PAYMENT.refundPayment(request.getOrderId()));
        } catch (IllegalArgumentException e) {   // no payment for this order
            ctx.status(HttpStatus.NOT_FOUND).result(e.getMessage());
        }
    }

    /** /pay?orderId=O1&item=Books&quantity=2 */
    private static void pay(Context ctx) {
        String orderId = ctx.queryParam("orderId");
        String item = ctx.queryParam("item");
        String rawQuantity = ctx.queryParam("quantity");

        if (orderId == null || item == null || rawQuantity == null) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Usage: /pay?orderId=O1&item=Books&quantity=2");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(rawQuantity);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("quantity must be an integer, got '" + rawQuantity + "'");
            return;
        }

        PaymentResponse response = PAYMENT.makePayment(new PaymentRequest(orderId, item, quantity));
        ctx.result(response.toString());
    }

    /** /refund?orderId=O1 */
    private static void refund(Context ctx) {
        String orderId = ctx.queryParam("orderId");
        if (orderId == null) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Usage: /refund?orderId=O1");
            return;
        }

        try {
            PaymentResponse response = PAYMENT.refundPayment(orderId);
            ctx.result(response.toString());
        } catch (IllegalArgumentException e) {   // no payment for this order
            ctx.status(HttpStatus.NOT_FOUND).result(e.getMessage());
        }
    }
}
