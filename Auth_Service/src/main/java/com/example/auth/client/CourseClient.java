
package com.example.auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/courses/instructor/{id}/exists")
    Boolean hasAssignedCourses(
            @PathVariable("id") Long instructorId,
            @RequestHeader("Authorization") String authorizationHeader
    );
}
