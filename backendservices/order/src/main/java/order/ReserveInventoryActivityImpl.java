package order;

import io.temporal.failure.ApplicationFailure;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ReserveInventoryActivityImpl implements ReserveInventoryActivity {

    private static final String INVENTORY_URL = "http://localhost:8081";

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    /** Calls the inventory service: GET http://localhost:8081/reserve?item=Books&quantity=2 */
    @Override
    public void reserveIteminInventory(String item, int quantity) {
        String url = INVENTORY_URL + "/reserve?item=" + URLEncoder.encode(item, StandardCharsets.UTF_8)
                + "&quantity=" + quantity;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();

        HttpResponse<String> response;
        try {
            response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            // Inventory down / network issue: plain exception, so Temporal retries the activity.
            throw new RuntimeException("Could not reach inventory service: " + e.getMessage(), e);
        }

        int status = response.statusCode();
        if (status == 200) {
            return;
        }
        if (status == 400 || status == 409) {
            // Unknown item / not enough stock: retrying won't help, so fail without retry.
            throw ApplicationFailure.newNonRetryableFailure(response.body(), "InventoryReserveFailed");
        }
        // Any other error (e.g. 500): let Temporal retry.
        throw new RuntimeException("Inventory reserve failed (" + status + "): " + response.body());
    }

    /** Compensation for reserveIteminInventory: GET http://localhost:8081/restock?item=Books&quantity=2 */
    @Override
    public void restockIteminInventory(String item, int quantity) {
        String url = INVENTORY_URL + "/restock?item=" + URLEncoder.encode(item, StandardCharsets.UTF_8)
                + "&quantity=" + quantity;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();

        HttpResponse<String> response;
        try {
            response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            // Inventory down / network issue: plain exception, so Temporal retries the activity.
            throw new RuntimeException("Could not reach inventory service: " + e.getMessage(), e);
        }

        int status = response.statusCode();
        if (status == 200) {
            return;
        }
        if (status == 400) {
            // Unknown item / bad quantity: retrying won't help, so fail without retry.
            throw ApplicationFailure.newNonRetryableFailure(response.body(), "InventoryRestockFailed");
        }
        // Any other error (e.g. 500): let Temporal retry.
        throw new RuntimeException("Inventory restock failed (" + status + "): " + response.body());
    }
}
