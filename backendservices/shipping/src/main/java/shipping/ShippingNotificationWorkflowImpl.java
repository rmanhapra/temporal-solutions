package shipping;

import io.temporal.activity.Activity;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;
import utilities.PaymentResponse;

import java.time.Duration;

public class ShippingNotificationWorkflowImpl implements ShippingNotificationWorkflow {

    ActivityOptions options = ActivityOptions.newBuilder()
            .setRetryOptions(RetryOptions
                    .newBuilder().setMaximumAttempts(1).build())
                    .setStartToCloseTimeout(Duration.ofSeconds(30))
                    .build();
    private RegisterShippingActivity registerShippingActivity = Workflow.newActivityStub(RegisterShippingActivity.class, options);
    private SendNotificationActivity sendNotificationActivity = Workflow.newActivityStub(SendNotificationActivity.class, options);


    @Override
    public void shipAndNotify(PaymentResponse orderRecord) {

        //Register Shipping Record - currently does nothing
        registerShippingActivity.registerShippingRecord();

        //Send Notifications - currently does nothing
        sendNotificationActivity.notifyCustomer();



    }
}
