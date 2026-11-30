package order.temporalworkflow;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowStub;
import io.temporal.serviceclient.WorkflowServiceStubs;
import order.CreateOrderWorkflow;
import order.OrderCreate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OrderPaymentWorkflowStarter {

public static Logger logger = LoggerFactory.getLogger(OrderPaymentWorkflowStarter.class);

    public static void main(String[] args) throws Exception {

        OrderCreate orderCreate = new OrderCreate("Order123","Books",2);

        WorkflowServiceStubs serviceClient = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient workflowClient = WorkflowClient.newInstance(serviceClient);
        WorkflowOptions workflowOptions = WorkflowOptions.newBuilder().setWorkflowId("workflow-"+orderCreate.extOrderId)
                .setTaskQueue("OrderPayment").build();


        CreateOrderWorkflow workflow = workflowClient.newWorkflowStub(CreateOrderWorkflow.class, workflowOptions);
        logger.info("Starting Workflow CreateOrderWorkflow");
        String output =  workflow.CreateOrderAndMakePayment(orderCreate);
        String workflowId = WorkflowStub.fromTyped(workflow).getExecution().getWorkflowId();
        System.out.println("Workflow completed for " + workflowId + " and response "+ output);


    }






}
