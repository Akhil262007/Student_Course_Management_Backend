
package com.example.course.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/auth/instructors/{id}/validate")
    Boolean validateInstructor(
            @PathVariable("id") Long id,
            @RequestHeader("Authorization") String authorizationHeader
    );
}
