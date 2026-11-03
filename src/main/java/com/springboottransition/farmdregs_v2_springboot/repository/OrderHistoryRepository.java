package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.OrderHistory;

import com.springboottransition.farmdregs_v2_springboot.entity.OrderHistoryId;

import com.springboottransition.farmdregs_v2_springboot.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, OrderHistoryId> {

    @Query(value = "select * from orderhistory where buyerid = :buyerId order by Date desc", nativeQuery = true)
    List<OrderHistory> findByBuyerIdOrderByDateDesc(@Param("buyerId") String buyerId);
    //List<OrderHistory> findByIdOrderByDateAsc(String sellerId);
    @Query(value = "select * from orderhistory where sellerid = :sellerId order by Date asc", nativeQuery = true)
    List<OrderHistory> findBySellerIdOrderByDateAsc(@Param("sellerId") String sellerId);

    //there is no need to create an insert statement, because we are using repo.saveAllAndFlush() method

    //used for updating the status from accepted -> delivered and placed -> rejected
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value="UPDATE orderhistory o SET o.status = :status, o.paymentStatus = :paymentStatus WHERE o.orderid = :orderId AND o.sellerid = :userId AND o.cropid = :cropId and status not in ('rejected', 'delivered')", nativeQuery = true)
    int updateOrderStatus(@Param("status") OrderStatus status, @Param("paymentStatus") String paymentStatus, @Param("orderId") String orderId, @Param("userId") String userId, @Param("cropId") String cropId);

    //used for updating the status from placed -> cancelled and accepted -> cancelled
    //Hibernate's default for a native-query enum parameter is EnumType.ORDINAL, not the field's @Enumerated(STRING) annotation
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value="UPDATE orderhistory o SET o.status = 'cancelled', o.cancelledby = :cancelledby, o.reason = :reason, o.paymentstatus = 'denied' WHERE o.orderid = :orderId and status in ('placed', 'accepted')", nativeQuery = true)
    int cancelWholeOrder(@Param("cancelledby") String cancelledby, @Param("reason") String reason, @Param("orderId") String orderId);//orderId will be unique, even if the crop name, seller name, and quantity are same

    //only a single item from a single farmer will be cancelled
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE orderhistory SET status = 'cancelled', cancelledby = :cancelledby, reason = :reason, o.paymentstatus = 'denied' WHERE orderid = :orderId AND sellerid = :sellerId AND cropid = :cropId AND status IN ('placed','accepted')", nativeQuery = true)
    int cancelOrderLine(@Param("cancelledby") String cancelledby,
                        @Param("reason")     String reason,
                        @Param("orderId")    String orderId,
                        @Param("sellerId")   String sellerId,
                        @Param("cropId")     String cropId);

    List<OrderHistory> findAllByIdOrderId(String orderId);//there will be multiple rows for multiple product Ids placed in a single order/batch

    List<OrderHistory> findAllById(OrderHistoryId id);
}