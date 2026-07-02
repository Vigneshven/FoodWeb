package com.example.demo.controller;

import com.example.demo.model.Restaurant;
import com.example.demo.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin(origins = "*")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @GetMapping
    public List<Restaurant> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public Restaurant getRestaurantById(@PathVariable int id) {
        return restaurantService.getRestaurantById(id);
    }

    @GetMapping("/search")
    public List<Restaurant> searchRestaurants(@RequestParam String keyword) {
        return restaurantService.searchRestaurants(keyword);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createRestaurantJson(@RequestBody Restaurant restaurant) {
        Restaurant created = restaurantService.createRestaurant(restaurant);
        return created != null ? ResponseEntity.status(201).body(created)
                : ResponseEntity.badRequest().body("Failed to create restaurant");
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createRestaurantMultipart(@RequestParam Map<String, String> params,
            @RequestParam(required = false) MultipartFile image) {
        try {
            Restaurant restaurant = new Restaurant();
            restaurant.setRestaurantName(params.getOrDefault("restaurantName", ""));
            restaurant.setCuisine(params.getOrDefault("cuisine", ""));
            restaurant.setAddress(params.getOrDefault("address", ""));
            restaurant.setPhone(params.getOrDefault("phone", ""));
            restaurant.setRating(0.0);
            if (image != null && !image.isEmpty()) {
                Path uploadDir = Paths.get("src", "main", "resources", "uploads");
                if (!Files.exists(uploadDir))
                    Files.createDirectories(uploadDir);
                String filename = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                Path out = uploadDir.resolve(filename);
                image.transferTo(out.toFile());
                restaurant.setImageUrl("/uploads/" + filename);
            }
            Restaurant created = restaurantService.createRestaurant(restaurant);
            return created != null ? ResponseEntity.status(201).body(created)
                    : ResponseEntity.badRequest().body("Failed to create restaurant");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("File save failed");
        }
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateRestaurantJson(@PathVariable int id, @RequestBody Restaurant restaurant) {
        boolean ok = restaurantService.updateRestaurant(id, restaurant);
        return ok ? ResponseEntity.ok().body("Updated") : ResponseEntity.status(404).body("Restaurant not found");
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateRestaurantMultipart(@PathVariable int id,
            @RequestParam Map<String, String> params,
            @RequestParam(required = false) MultipartFile image) {
        try {
            Restaurant restaurant = new Restaurant();
            restaurant.setRestaurantName(params.getOrDefault("restaurantName", ""));
            restaurant.setCuisine(params.getOrDefault("cuisine", ""));
            restaurant.setAddress(params.getOrDefault("address", ""));
            restaurant.setPhone(params.getOrDefault("phone", ""));
            restaurant.setRating(0.0);
            if (image != null && !image.isEmpty()) {
                Path uploadDir = Paths.get("src", "main", "resources", "uploads");
                if (!Files.exists(uploadDir))
                    Files.createDirectories(uploadDir);
                String filename = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                Path out = uploadDir.resolve(filename);
                image.transferTo(out.toFile());
                restaurant.setImageUrl("/uploads/" + filename);
            }
            boolean ok = restaurantService.updateRestaurant(id, restaurant);
            return ok ? ResponseEntity.ok().body("Updated") : ResponseEntity.status(404).body("Restaurant not found");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("File save failed");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRestaurant(@PathVariable int id) {
        boolean ok = restaurantService.deleteRestaurant(id);
        return ok ? ResponseEntity.ok().body("Deleted") : ResponseEntity.status(404).body("Restaurant not found");
    }
}