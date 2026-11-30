package order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;
import utilities.PaymentResponse;

@ActivityInterface
public interface PublishToMessageBusActivity {
    @ActivityMethod
    public void publishToMessageBus(PaymentResponse paymentOrder);
}
