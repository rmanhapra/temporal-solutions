package order;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.PaymentRequest;
import utilities.PaymentResponse;

import java.time.Duration;
import java.util.UUID;

public class CreateOrderWorkflowImpl implements CreateOrderWorkflow {

    public static Logger logger = Workflow.getLogger(CreateOrderWorkflowImpl.class);

    ActivityOptions options = ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(30))
            .setRetryOptions(RetryOptions.newBuilder().setMaximumAttempts(3).build())
            .build();

    //PaymentActivity options retries for retriable error
    ActivityOptions paymentOptions = ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(30))
            .setRetryOptions(RetryOptions.newBuilder().setMaximumAttempts(5).build())
            .build();

    private final OrderCreateActivity orderActivity
            = Workflow.newActivityStub(OrderCreateActivity.class, options);

    private final ReserveInventoryActivity inventoryActivity
            = Workflow.newActivityStub(ReserveInventoryActivity.class, options);

    private final PaymentServiceActivity paymentActivity
            = Workflow.newActivityStub(PaymentServiceActivity.class, paymentOptions);

    private final PublishToMessageBusActivity publishActivity
            = Workflow.newActivityStub(PublishToMessageBusActivity.class, options);




    @Override
    public String CreateOrderAndMakePayment(OrderCreate orderCreate) {

        //Reserve Items first
        inventoryActivity.reserveIteminInventory(orderCreate.item,orderCreate.quantity);
        String inventoryMessage = "Item "+orderCreate.item + "reserved successfully";
        logger.info(inventoryMessage);

        // Register Order First - create a randomUUID from temporal workflow
        String orderId = Workflow.randomUUID().toString();

        OrderCreate orderRecord = new OrderCreate(orderCreate.extOrderId,orderCreate.item,orderCreate.quantity,orderId);
        orderActivity.createOrderActivity(orderRecord);
        String orderCreationMessage = "Order Created successfully for Order "+orderRecord.extOrderId + "tracking orderid "+orderRecord.orderId;
        logger.info(orderCreationMessage);


        //Make Payment
        PaymentRequest req = new PaymentRequest(orderRecord.orderId,orderRecord.item,orderRecord.quantity);
        PaymentResponse resp =  paymentActivity.makePayment(req);
        String paymentMessage = "Order creation and Payment successfully for Order "+resp.getOrderId()
                 + " PaymentId "+resp.getPaymentId();
        logger.info(paymentMessage);

        //Publish record for further processing like shipping and notification
        publishActivity.publishToMessageBus(resp);
        logger.info("Order Sent succesfully to message bus for further processing");

        return paymentMessage;
    }
}
