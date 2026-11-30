package order;

import java.util.HashMap;
import java.util.Map;

public class OrderCreateActivitlyImpl implements OrderCreateActivity {

    private static final Map<String, OrderCreate> orders = new HashMap<>();

    /** Creates the order, or returns the existing one if this orderId was already created (safe on Temporal retries). */
    @Override
    public OrderCreate createOrderActivity(OrderCreate orderCreate) {

            OrderCreate existing = orders.get(orderCreate.extOrderId);
            if (existing != null) {
                return existing;
            }

            orders.put(orderCreate.extOrderId, orderCreate);
            return orders.get(orderCreate.extOrderId);

    }

    /**
     * removes the order. The key is the same one used by OrderCreate
     *
     *
     * @return true if an order was removed, false if there was nothing to remove
     */
    @Override
    public boolean reverseCreateOrderActivity(String orderId) {
        return orders.remove(orderId) != null;
    }
}
