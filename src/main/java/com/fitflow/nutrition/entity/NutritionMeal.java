package com.fitflow.nutrition.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "nutrition_meal")
@Getter
@Setter
@NoArgsConstructor
public class NutritionMeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private NutritionPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 9)
    private MealType mealType;

    @Column(name = "food_name", nullable = false, length = 100)
    private String foodName;

    @Column(length = 50)
    private String quantity;

    @Column(name = "protein_g", precision = 5, scale = 1)
    private BigDecimal proteinGrams;

    @Column(name = "carbs_g", precision = 5, scale = 1)
    private BigDecimal carbsGrams;

    @Column(name = "fat_g", precision = 5, scale = 1)
    private BigDecimal fatGrams;

    @Column
    private Integer calories;

    public enum MealType {
        BREAKFAST,
        LUNCH,
        DINNER,
        SNACK
    }
}
