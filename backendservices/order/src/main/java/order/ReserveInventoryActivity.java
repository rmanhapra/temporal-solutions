package order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface ReserveInventoryActivity {
    @ActivityMethod
    void reserveIteminInventory(String item, int quantity);

    @ActivityMethod
    void restockIteminInventory(String item, int quantity);
}
