package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.UserShoppingCart;
import com.springboottransition.farmdregs_v2_springboot.entity.UserShoppingCartId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserShoppingCartRepository extends JpaRepository<UserShoppingCart, UserShoppingCartId> {
    List<UserShoppingCart> findByIdBuyerId(UserShoppingCartId userShoppingCartId);//this is an EmbeddableId
    void deleteByIdBuyerId(String buyerId);

    //currently we are not using the UserShoppingCart entity to process user cart, the client side JS code is handling this step
}
