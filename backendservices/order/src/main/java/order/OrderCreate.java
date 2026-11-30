package order;

import java.util.UUID;

public class OrderCreate {
    public OrderCreate() {

    }

    public OrderCreate(String extOrderID, String item, int quantity) {
        this.extOrderId = extOrderID;
        this.item = item;
        this.quantity = quantity;
    }

    public OrderCreate(String extOrderId, String item, int quantity, String orderId) {
        this.extOrderId = extOrderId;
        this.item = item;
        this.quantity = quantity;
        this.orderId = orderId;
    }


   public String extOrderId;

    public String item;

    public  int  quantity;

    public String orderId;




}
