package rnd.statemachine.orderworkflow;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import rnd.statemachine.core.WorkflowState;
import rnd.statemachine.core.WorkflowEvent;
import rnd.statemachine.core.WorkflowEventProcessorRegistry;
import rnd.statemachine.core.WorkflowEventType;
import rnd.statemachine.core.WorkflowProcessor;
import rnd.statemachine.orderworkflow.repository.OrderStateEntityRepository;
import rnd.statemachine.orderworkflow.state.OrderData;
import rnd.statemachine.orderworkflow.state.OrderEventType;
import rnd.statemachine.orderworkflow.processor.CheckoutProcessor;
import rnd.statemachine.orderworkflow.processor.PaymentProcessor;
import rnd.statemachine.web.error.OrderWorkflowException;

/**
 * DEFAULT -> CHECKOUT -> orderProcessor() -> ORDERCREATED -> PAYMENTPENDING
 * PAYMENTPENDING -> PAY -> paymentProcessor() -> PAYMENTERROR -> PAYMENTPENDING
 * PAYMENTPENDING -> PAY -> paymentProcessor() -> PAYMENTSUCCESS ->
 * PAYMENTSUCCESS
 */
@RequiredArgsConstructor
@Service
public class OrderEventProcessorRegistry implements WorkflowEventProcessorRegistry {

    private final CheckoutProcessor orderProcessor;
    private final PaymentProcessor paymentProcessor;
    private final OrderStateEntityRepository orderStateEntityRepository;

    @Override
    public List<WorkflowState> requiredWorkflowStates(WorkflowEventType eventType) {
        return switch ((OrderEventType) eventType) {
            case CHECKOUT -> List.of(OrderState.UNKNOWN);
            case PAY -> List.of(OrderState.PAYMENTPENDING, OrderState.PAYMENTERROR);
            default ->
                throw new OrderWorkflowException("Unknown event type: " + ((OrderEventType) eventType).toString());
        };
    }

    @Override
    public WorkflowProcessor getNextProcessor(WorkflowEvent event) {
        if(!requiredWorkflowStates(event.getwWorkflowEventType()).contains(
            getCurrentState(((OrderData)(event.getWorkflowData())).getOrderId())
            )) {
            throw new OrderWorkflowException("Unknown event state");
        }
        return switch ((OrderEventType)event.getwWorkflowEventType()) {
            case CHECKOUT -> orderProcessor;
            case PAY -> paymentProcessor;        
            default -> null;
        };
    }

    private OrderState getCurrentState(UUID orderId) {
        if (orderId == null) {
            return OrderState.UNKNOWN;
        }
        return orderStateEntityRepository.findFirstByOrderIdOrderByCreatedAtDescIdDesc(orderId)
            .map(entity -> entity.getState())
            .orElse(OrderState.UNKNOWN);
    }

    @Override
    public WorkflowState getNextState(WorkflowEventType eventType) {
        return switch ((OrderEventType) eventType) {
            case ORDERCREATED, PAYMENTERROR -> OrderState.PAYMENTPENDING;
            case PAYMENTSUCCESS -> OrderState.PAYMENTSUCCESS;
            default -> null;
        };
    }
}
