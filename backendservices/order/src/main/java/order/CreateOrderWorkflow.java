package order;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface CreateOrderWorkflow {

    @WorkflowMethod
    public String CreateOrderAndMakePayment(OrderCreate orderCreate);
}
