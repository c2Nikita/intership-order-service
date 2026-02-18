package com.innowise.order.client;

import com.innowise.order.config.FeignSecurityConfig;
import com.innowise.order.dto.UserDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service",
        url = "${SERVICES.USER-SERVICE.URL}",
        configuration = FeignSecurityConfig.class)
public interface UserClient {

    String FIRST_NAME = "Service";

    String LAST_NAME = "Unavailable";

    @GetMapping("/api/users/{id}")
    @CircuitBreaker(name = "userServiceBreaker", fallbackMethod = "getUserFallback")
    UserDto getUserById(@PathVariable("id") Long id);

    default UserDto getUserFallback(Long id, Throwable t) {
        UserDto fallback = new UserDto();
        fallback.setId(id);
        fallback.setFirstName(FIRST_NAME);
        fallback.setLastName(LAST_NAME);
        return fallback;
    }

}
