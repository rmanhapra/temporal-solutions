package order.temporalworkflow;

import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import order.CreateOrderWorkflowImpl;
import order.OrderCreateActivitlyImpl;
import order.PaymentServiceActivityImpl;
import order.ReserveInventoryActivityImpl;

public class OrderPaymentWorker {
    public static void main(String[] args) {
        WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient client = WorkflowClient.newInstance(service);
        WorkerFactory factory = WorkerFactory.newInstance(client);

        Worker worker = factory.newWorker("OrderPayment");
        worker.registerWorkflowImplementationTypes(CreateOrderWorkflowImpl.class);
        worker.registerActivitiesImplementations(
                new OrderCreateActivitlyImpl(),
                new ReserveInventoryActivityImpl(),
                new PaymentServiceActivityImpl());

        factory.start();
    }
}
