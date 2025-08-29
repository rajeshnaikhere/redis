package com.example.propertyservice.repository;



import com.example.propertyservice.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    // Additional query methods if needed

    // Search by location (case-insensitive, partial match)
    List<Property> findByLocationContainingIgnoreCase(String location);

    // Search by title (case-insensitive, partial match)
    List<Property> findByTitleContainingIgnoreCase(String title);

    // Filter by price range
    List<Property> findByPriceBetween(Double min, Double max);
}