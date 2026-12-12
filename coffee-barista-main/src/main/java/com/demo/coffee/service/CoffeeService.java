
package com.demo.coffee.service;

import com.demo.coffee.entity.CoffeeRecommendation;
import com.demo.coffee.repository.CoffeeRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoffeeService {

    private final ChatClient chatClient;
    private final CoffeeRepository repository;

    public CoffeeService(
            ChatClient.Builder builder,
            CoffeeRepository repository) {

        this.chatClient = builder.build();
        this.repository = repository;
    }

    public CoffeeRecommendation generateCoffee(
            String mood,
            String temperature,
            String sweetness,
            String milk,
            String caffeine) {

        String recommendation = chatClient.prompt()
                .system("""
                    You are a friendly and professional Coffee Barista AI.

                    Recommend exactly ONE personalized coffee.

                    Consider all five customer preferences.

                    Rules:
                    - Match the coffee to the mood.
                    - Respect hot or cold preference.
                    - Respect sweetness and milk preferences.
                    - Respect caffeine preference.
                    - For decaf, use decaffeinated coffee.
                    - Use simple, accessible ingredients.
                    - Never assume the customer's location.
                    - Avoid excessive caffeine.
                    - Keep the response concise and friendly.

                    Response format:

                    ☕ Coffee Name

                    🥛 Ingredients
                    Include quantities.

                    💡 Why this coffee?
                    Explain the match.

                    👩‍🍳 Preparation
                    Give 3-4 simple steps.
                    """)
                .user("""
                    Mood: %s
                    Temperature: %s
                    Sweetness: %s
                    Milk: %s
                    Caffeine: %s
                    """.formatted(
                        mood, temperature, sweetness, milk, caffeine
                ))
                .call()
                .content();

        CoffeeRecommendation coffee = new CoffeeRecommendation();

        coffee.setMood(mood);
        coffee.setTemperature(temperature);
        coffee.setSweetness(sweetness);
        coffee.setMilk(milk);
        coffee.setCaffeine(caffeine);
        coffee.setRecommendation(recommendation);

        return repository.save(coffee);
    }

    public List<CoffeeRecommendation> getHistory() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public List<CoffeeRecommendation> getFavorites() {
        return repository.findByFavoriteTrueOrderByCreatedAtDesc();
    }

    public List<CoffeeRecommendation> getByMood(String mood) {
        return repository.findByMoodIgnoreCaseOrderByCreatedAtDesc(mood);
    }

    public CoffeeRecommendation toggleFavorite(Long id) {

        CoffeeRecommendation coffee = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Coffee recommendation not found"));

        coffee.setFavorite(!coffee.isFavorite());

        return repository.save(coffee);
    }

    public void deleteCoffee(Long id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("Coffee recommendation not found");
        }

        repository.deleteById(id);
    }
}
