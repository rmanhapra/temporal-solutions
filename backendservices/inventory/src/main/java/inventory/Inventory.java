package inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class Inventory {
    private HashMap<String, Integer> inventory;

    public Inventory() {
        inventory = new HashMap<>();
    }

    public void addItem(String item, int quantity) {
        inventory.put(item, quantity);
    }

       /**
     * Removes the requested quantities. All-or-nothing: if any item is unknown
     * or has insufficient stock, nothing is changed.
     */
    public void reserve(String item, int quantity) {

            requireKnown(item);
            int available = inventory.get(item);
            if (available < quantity) {
                throw new IllegalStateException("Insufficient stock for '" + item
                        + "': requested " + quantity + ", available " + available);
            }

        inventory.put(item, inventory.get(item) - quantity);
    }

    /** Adds the requested quantities back. All-or-nothing on unknown items. */
    public  void restock(String item, int quantity) {
        requireKnown(item);
        inventory.put(item, inventory.get(item) + quantity);

    }



    private void requireKnown(String item) {
        if (!inventory.containsKey(item)) {
            throw new IllegalArgumentException("Unknown item '" + item + "'. Known items: " + inventory.keySet());
        }
    }
}
