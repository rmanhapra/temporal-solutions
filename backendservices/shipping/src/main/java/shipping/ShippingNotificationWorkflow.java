package shipping;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import utilities.PaymentResponse;

@WorkflowInterface
public interface ShippingNotificationWorkflow {

    /** Ships the paid order and notifies the customer. Returns a summary message. */
    @WorkflowMethod
    void shipAndNotify(PaymentResponse orderRecord);
}
