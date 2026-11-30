package order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;
import utilities.PaymentRequest;
import utilities.PaymentResponse;

@ActivityInterface
public interface PaymentServiceActivity {
    @ActivityMethod
    public PaymentResponse makePayment(PaymentRequest paymentRequest);

    @ActivityMethod
    public PaymentResponse refundPayment(PaymentRequest paymentRequest);

}
