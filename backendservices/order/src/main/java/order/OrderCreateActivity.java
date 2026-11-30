package order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface OrderCreateActivity {
    @ActivityMethod
    OrderCreate createOrderActivity(OrderCreate orderCreate);

    @ActivityMethod
    boolean reverseCreateOrderActivity(String orderId);
}
