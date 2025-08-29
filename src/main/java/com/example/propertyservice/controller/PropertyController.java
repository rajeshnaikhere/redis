package com.example.propertyservice.controller;

import com.example.propertyservice.dto.PropertyRequest;
import com.example.propertyservice.model.Property;
import com.example.propertyservice.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;




import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    // ---------------- Upload Property ----------------
    @PostMapping("/upload")
    public ResponseEntity<Property> uploadProperty(@ModelAttribute PropertyRequest request) throws IOException {
        Property savedProperty = propertyService.saveProperty(request);
        return ResponseEntity.ok(savedProperty);
    }

    // ---------------- Fetch Property by ID ----------------
    @GetMapping("/{id}")
    public ResponseEntity<Property> getProperty(@PathVariable Long id) {
        Optional<Property> property = propertyService.getPropertyById(id);
        return property.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------------- Update Property ----------------
    @PutMapping("/{id}")
    public ResponseEntity<Property> updateProperty(
            @PathVariable Long id,
            @ModelAttribute PropertyRequest request) throws IOException {

        Optional<Property> existing = propertyService.getPropertyById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Property propertyToUpdate = existing.get();
        propertyToUpdate.setTitle(request.getTitle());
        propertyToUpdate.setDescription(request.getDescription());
        propertyToUpdate.setLocation(request.getLocation());
        propertyToUpdate.setPrice(request.getPrice());

        MultipartFile file = request.getImage();
        if (file != null && !file.isEmpty()) {
            propertyToUpdate.setImage(file.getBytes()); // replace image
        }

        Property updated = propertyService.updateProperty(propertyToUpdate);
        return ResponseEntity.ok(updated);
    }

    // ---------------- Delete Property ----------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProperty(@PathVariable Long id) {
        Optional<Property> existing = propertyService.getPropertyById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        propertyService.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }
}
