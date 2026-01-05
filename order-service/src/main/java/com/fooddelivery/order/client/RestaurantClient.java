package com.fooddelivery.order.client;

import com.fooddelivery.order.dto.external.RestaurantDTO;
import com.fooddelivery.order.dto.external.MenuItemDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "RESTAURANT-SERVICE", path = "/api/restaurants")
public interface RestaurantClient {

    @GetMapping("/{id}")
    RestaurantDTO getRestaurantById(@PathVariable("id") Long id);

    @GetMapping("/{id}/menu")
    List<MenuItemDTO> getMenu(@PathVariable("id") Long id);
}
