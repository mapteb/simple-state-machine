package rnd.statemachine.orderworkflow;

import java.sql.Timestamp;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rnd.statemachine.core.WorkflowEvent;
import rnd.statemachine.core.WorkflowManager;
import rnd.statemachine.orderworkflow.entity.OrderStateEntity;
import rnd.statemachine.orderworkflow.repository.OrderStateEntityRepository;
import rnd.statemachine.orderworkflow.state.OrderEventProcessorRegistry;
import rnd.statemachine.orderworkflow.state.OrderState;
import rnd.statemachine.orderworkflow.state.OrderEvent;
import rnd.statemachine.orderworkflow.state.OrderData;

@Service
@RequiredArgsConstructor
public class OrderWorkflowManager implements WorkflowManager {
    private final OrderEventProcessorRegistry eventProcessorRegistry;
    private final OrderStateEntityRepository orderStateEntityRepository;

    @Override
    @Transactional
    public WorkflowEvent process(WorkflowEvent workflowEvent) {
        OrderEvent orderEvent =(OrderEvent) eventProcessorRegistry
            .getNextProcessor(workflowEvent)
            .process(workflowEvent.getWorkflowData());   

        OrderState orderState = (OrderState)eventProcessorRegistry.getNextState(orderEvent.getwWorkflowEventType());
        OrderData orderData = (OrderData)orderEvent.getWorkflowData();
        orderStateEntityRepository.save(new OrderStateEntity(
            orderData.getOrderId(),
            orderState,
            Timestamp.from(Instant.now())
        ));
        return orderEvent;
     }
}
