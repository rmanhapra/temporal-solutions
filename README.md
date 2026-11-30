# temporal-solutions
A set of durable, event-driven solutions built on Temporal.

# OrderPayment Workflow Services
All the services are located under `backendservices` and are run from their `main` methods.

- **PaymentService** -> A REST service that runs on port 8082. It handles payments.
- **InventoryService** -> A REST service that runs on port 8081. It handles inventory.
- **OrderService** -> Contains the Temporal worker and workflow starters. The starters trigger the workflow that
  creates a new order and processes its payment, and the worker executes that workflow and its Temporal activities.

OrderWorkflow -> Check Inventory -> Register Order -> Make Payment -> Publish a message to the message queue

# Downstream Services - Shipping and Notifications

ShippingNotificationWorkflow registers a shipping order and sends a notification to the customer.
The activity implementations are currently left blank, because they are similar to those in the OrderPayment workflow;
only the workflow logic is shown here.

Here, TemporalWorkflowStarter is assumed to listen to the message bus for the published message.
A ShippingNotificationWorkflow is then triggered asynchronously, so that it doesn't block reading messages
from the message bus.
