package rnd.statemachine.orderworkflow.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rnd.statemachine.orderworkflow.entity.OrderStateEntity;

public interface OrderStateEntityRepository extends JpaRepository<OrderStateEntity, Long> {
    Optional<OrderStateEntity> findFirstByOrderIdOrderByCreatedAtDescIdDesc(UUID orderId);

    List<OrderStateEntity> findAllByOrderIdOrderByCreatedAtAscIdAsc(UUID orderId);
}
