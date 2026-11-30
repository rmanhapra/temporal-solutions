package shipping;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface RegisterShippingActivity {

    @ActivityMethod
    void registerShippingRecord();
}
