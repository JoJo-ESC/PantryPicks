package com.pantrypicks.foodpost;

import org.springframework.data.jpa.repository.JpaRepository;

/** Queries for browsing and "my posts" arrive with the features that need them. */
public interface FoodPostRepository extends JpaRepository<FoodPost, Long> {
}
