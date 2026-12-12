
package com.demo.coffee.repository;

import com.demo.coffee.entity.CoffeeRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoffeeRepository
        extends JpaRepository<CoffeeRecommendation, Long> {

    List<CoffeeRecommendation> findAllByOrderByCreatedAtDesc();

    List<CoffeeRecommendation> findByFavoriteTrueOrderByCreatedAtDesc();

    List<CoffeeRecommendation> findByMoodIgnoreCaseOrderByCreatedAtDesc(
            String mood
    );
}
