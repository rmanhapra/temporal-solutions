package order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface OrderCreateActivity {
    @ActivityMethod
    OrderCreate createOrderActivity(OrderCreate orderCreate);
}
