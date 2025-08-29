//package com.example.propertyservice.service;
//
//import com.example.propertyservice.dto.PropertyRequest;
//import com.example.propertyservice.model.Property;
//import com.example.propertyservice.repository.PropertyRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.cache.annotation.CacheEvict;
//import org.springframework.cache.annotation.CachePut;
//import org.springframework.cache.annotation.Cacheable;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.util.Optional;
//
//@Service
//public class PropertyService {
//
//    @Autowired
//    private PropertyRepository propertyRepository;
//
//    @Cacheable(value = "properties", key = "#id")
//    public Optional<Property> getPropertyById(Long id) {
//        return propertyRepository.findById(id);
//    }
//
//    @CachePut(value = "properties", key = "#property.id")
//    public Property updateProperty(Property property) {
//        return propertyRepository.save(property);
//    }
//
//    @CacheEvict(value = "properties", key = "#id")
//    public void deleteProperty(Long id) {
//        propertyRepository.deleteById(id);
//    }
//
//    // Save property with image into DB
//    public Property saveProperty(PropertyRequest request) throws IOException {
//        MultipartFile file = request.getImage();
//        if (file == null || file.isEmpty()) {
//            throw new RuntimeException("Image file is required");
//        }
//
//        Property property = new Property();
//        property.setTitle(request.getTitle());
//        property.setDescription(request.getDescription());
//        property.setLocation(request.getLocation());
//        property.setPrice(request.getPrice());
//        property.setImage(file.getBytes());  // Convert image to byte array
//
//        return propertyRepository.save(property);
//    }
//}
package com.example.propertyservice.service;

import com.example.propertyservice.dto.PropertyRequest;
import com.example.propertyservice.model.Property;
import com.example.propertyservice.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    // ---------------- CREATE ----------------
    @CacheEvict(value = "properties", allEntries = true) // clear cache after new insert
    public Property saveProperty(PropertyRequest request) throws IOException {
        MultipartFile file = request.getImage();
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Image file is required");
        }

        Property property = new Property();
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setLocation(request.getLocation());
        property.setPrice(request.getPrice());
        property.setImage(file.getBytes());  // Convert image to byte array

        return propertyRepository.save(property);
    }

    // ---------------- READ ----------------
    @Cacheable(value = "properties", key = "#id")
    public Optional<Property> getPropertyById(Long id) {
        return propertyRepository.findById(id);
    }

    @Cacheable(value = "properties", key = "'all:' + #pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<Property> getAllProperties(Pageable pageable) {
        return propertyRepository.findAll(pageable);
    }

    public List<Property> searchByLocation(String location) {
        return propertyRepository.findByLocationContainingIgnoreCase(location);
    }

    public List<Property> searchByTitle(String title) {
        return propertyRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Property> filterByPrice(Double min, Double max) {
        return propertyRepository.findByPriceBetween(min, max);
    }

    public byte[] getPropertyImage(Long id) {
        return propertyRepository.findById(id)
                .map(Property::getImage)
                .orElseThrow(() -> new RuntimeException("Image not found for property id: " + id));
    }

    // ---------------- UPDATE ----------------
    @CachePut(value = "properties", key = "#property.id")
    @CacheEvict(value = "properties", key = "'all'", allEntries = true) // refresh list cache
    public Property updateProperty(Property property) {
        return propertyRepository.save(property);
    }

    // ---------------- DELETE ----------------
    @Caching(evict = {
            @CacheEvict(value = "properties", key = "#id"),
            @CacheEvict(value = "properties", key = "'all'", allEntries = true)
    })
    public void deleteProperty(Long id) {
        propertyRepository.deleteById(id);
    }
}

