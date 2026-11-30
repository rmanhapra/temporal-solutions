package order;

import utilities.PaymentResponse;

public class PublishToMessageBusActivityImpl implements PublishToMessageBusActivity {
    @Override
    public void publishToMessageBus(PaymentResponse paymentOrder) {
        //Sending to message bus like kafka or Message queues are not shown here
        //These messages would be used by downstream systems
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
