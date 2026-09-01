package com.example.demo.controller;
import jakarta.validation.Valid;
import com.example.demo.entity.Resource;
import com.example.demo.service.ResourceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public ResponseEntity<List<Resource>> getAllResources() {
        return ResponseEntity.ok(resourceService.getAllResources());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getResourceById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                resourceService.getResourceById(id)
        );
    }
    @PostMapping
public ResponseEntity<Resource> createResource(
        @Valid @RequestBody Resource resource) {

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(resourceService.createResource(resource));
}


@PutMapping("/{id}")
public ResponseEntity<Resource> updateResource(
        @PathVariable Long id,
        @Valid @RequestBody Resource resource) {

    return ResponseEntity.ok(
            resourceService.updateResource(id, resource)
    );
}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(
            @PathVariable Long id) {

        resourceService.deleteResource(id);

        return ResponseEntity.noContent().build();
    }
}