package shipping.temporalworkflow;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowExecutionAlreadyStarted;
import io.temporal.client.WorkflowOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import shipping.ShippingNotificationWorkflow;
import utilities.PaymentResponse;

import java.util.logging.Logger;

public class ShippingNotificationWorkflowStarter {
    public static Logger logger = Logger.getLogger(ShippingNotificationWorkflowStarter.class.getName());

    public static void main(String[] args) {
        //Assume record is read from message bus and payment response is populated
        PaymentResponse paymentResponse = new PaymentResponse("orderId","shippingId","success");


        WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient client = WorkflowClient.newInstance(service);

        //OrderId from the message record from queue and ShippingId created
        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(paymentResponse.getOrderId()+"-workflowId")
                .setTaskQueue("order-shipping").build();

        ShippingNotificationWorkflow workflow = client.newWorkflowStub(ShippingNotificationWorkflow.class, options);
        logger.info("Consumed mesage from message bus and starting workflow");

        //Use a fire and forget mechanism so that workflow start asynchronously and you continue other order processing
        try {
            WorkflowClient.start(workflow::shipAndNotify, paymentResponse);
        } catch (WorkflowExecutionAlreadyStarted e) {
            // Do Nothing - Ignore
        }



        System.out.println("Shipping workflow completed and Notfication sent");


    }
}
