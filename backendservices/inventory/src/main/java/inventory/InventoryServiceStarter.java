package inventory;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;

import java.util.function.BiConsumer;

public class InventoryServiceStarter {

    private static final int PORT = 8081;

    private static final Inventory INVENTORY = initializeInventory();

    public static void main(String[] args) {
        Handler reserve = ctx -> apply(ctx, "Reserved", INVENTORY::reserve);
        Handler restock = ctx -> apply(ctx, "Restocked", INVENTORY::restock);

        Javalin.create()
                .get("/reserve", reserve)
                .post("/reserve", reserve)
                .get("/restock", restock)
                .post("/restock", restock)
                .start(PORT);

        System.out.println("Inventory service running on http://localhost:" + PORT);
    }

    /** Handles ?item=Books&quantity=2 and applies the operation to the inventory. */
    private static void apply(Context ctx, String action, BiConsumer<String, Integer> operation) {
        String item = ctx.queryParam("item");
        String rawQuantity = ctx.queryParam("quantity");

        if (item == null || rawQuantity == null) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Usage: ?item=Books&quantity=2");
            return;
        }

        try {
            int quantity = Integer.parseInt(rawQuantity);
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive, got " + quantity);
            }
            operation.accept(item, quantity);
            ctx.result(action + " " + quantity + " " + item);

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("quantity must be an integer, got '" + rawQuantity + "'");
        } catch (IllegalArgumentException e) {   // unknown item / bad quantity
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        } catch (IllegalStateException e) {      // insufficient stock
            ctx.status(HttpStatus.CONFLICT).result(e.getMessage());
        }
    }

    private static Inventory initializeInventory() {
        Inventory inventory = new Inventory();
        inventory.addItem("Books", 2);
        inventory.addItem("Furniture", 5);
        inventory.addItem("Sports", 3);
        return inventory;
    }
}
