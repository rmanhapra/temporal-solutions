package shipping.temporalworkflow;

import io.temporal.api.workflowservice.v1.WorkflowServiceGrpc;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import shipping.RegisterShippingActivityImpl;
import shipping.SendNotficationActivityImpl;
import shipping.ShippingNotificationWorkflowImpl;

public class ShippingNotificationWorker {
    public static   void main(String[] args) {
        WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient client = WorkflowClient.newInstance(service);
        WorkerFactory factory = WorkerFactory.newInstance(client);

        Worker worker = factory.newWorker("order-shipping");
        worker.registerWorkflowImplementationTypes(ShippingNotificationWorkflowImpl.class);
        worker.registerActivitiesImplementations(new RegisterShippingActivityImpl(),
                new SendNotficationActivityImpl());

        factory.start();

    }
}
