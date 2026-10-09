package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.OrderHistory;

import com.springboottransition.farmdregs_v2_springboot.entity.OrderHistoryId;

import com.springboottransition.farmdregs_v2_springboot.entity.OrderStatus;
import com.springboottransition.farmdregs_v2_springboot.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, OrderHistoryId> {
    List<OrderHistory> findByBuyerIdOrderByDateDesc(String buyerId);
    //List<OrderHistory> findByIdOrderByDateAsc(String sellerId);
    List<OrderHistory> findBySellerIdOrderByDateAsc(String sellerId);

    //there is no need to create an insert statement, because we are using repo.saveAllAndFlush() method

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE OrderHistory o SET o.status = :status WHERE o.id.orderId = :orderId AND o.id.sellerId = :sellerId AND o.id.cropId = :cropId")
    int updateOrderStatus(@Param("orderId") String orderId, @Param("sellerId") String sellerId, @Param("cropId") String cropId, @Param("status") OrderStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE OrderHistory o SET o.status = :status, o.cancelledby = :cancelledby, o.reason = :reason WHERE o.id.orderId = :orderId")
    int cancelOrder(@Param("orderId") String orderId, @Param("status") OrderStatus status, @Param("cancelledby") Role cancelledby, @Param("reason") String reason);//orderId will be unique, even if the crop name, seller name, and quantity are same

    List<OrderHistory> findAllByIdOrderId(String orderId);//there will be multiple rows for multiple product Ids placed in a single order/batch
}