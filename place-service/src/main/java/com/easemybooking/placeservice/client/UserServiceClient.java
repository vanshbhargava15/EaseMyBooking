package com.easemybooking.placeservice.client;

import com.easemybooking.placeservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * "userservice" is resolved through Eureka — it matches spring.application.name
 * in user-service's application.properties. No host or port is hardcoded here;
 * Eureka tells the underlying load balancer where userservice actually lives.
 */
@FeignClient(name = "userservice")
public interface UserServiceClient {

    @GetMapping("/api/users/{userId}")
    UserDTO getUserById(@PathVariable("userId") Long userId);
}
