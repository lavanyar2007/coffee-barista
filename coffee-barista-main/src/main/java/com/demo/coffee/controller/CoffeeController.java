
package com.demo.coffee.controller;

import com.demo.coffee.entity.CoffeeRecommendation;
import com.demo.coffee.service.CoffeeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coffee")
public class CoffeeController {

    private final CoffeeService coffeeService;

    public CoffeeController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    // Generate coffee using AI and save it to MySQL
    @GetMapping
    public CoffeeRecommendation recommend(
            @RequestParam(defaultValue = "sleepy") String mood,
            @RequestParam(defaultValue = "any") String temperature,
            @RequestParam(defaultValue = "medium") String sweetness,
            @RequestParam(defaultValue = "regular") String milk,
            @RequestParam(defaultValue = "regular") String caffeine) {

        return coffeeService.generateCoffee(
                mood, temperature, sweetness, milk, caffeine
        );
    }

    // Get all coffee recommendations
    @GetMapping("/history")
    public List<CoffeeRecommendation> getHistory() {
        return coffeeService.getHistory();
    }

    // Get favourite coffees
    @GetMapping("/favorites")
    public List<CoffeeRecommendation> getFavorites() {
        return coffeeService.getFavorites();
    }

    // Filter coffee by mood
    @GetMapping("/mood/{mood}")
    public List<CoffeeRecommendation> getByMood(
            @PathVariable String mood) {
        return coffeeService.getByMood(mood);
    }

    // Add or remove a favourite
    @PutMapping("/{id}/favorite")
    public CoffeeRecommendation toggleFavorite(
            @PathVariable Long id) {
        return coffeeService.toggleFavorite(id);
    }

    // Delete a coffee recommendation
    @DeleteMapping("/{id}")
    public String deleteCoffee(@PathVariable Long id) {
        coffeeService.deleteCoffee(id);
        return "Coffee recommendation deleted successfully";
    }
}
