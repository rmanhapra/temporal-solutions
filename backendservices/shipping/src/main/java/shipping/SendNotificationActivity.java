package shipping;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface SendNotificationActivity {
    @ActivityMethod
    void notifyCustomer();
}
