package com.daysInTheCloud.canteen.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Meal {
    BREAKFAST,
    LUNCH,
    DINNER;

    @JsonCreator
    public static Meal fromString(String key) {
        return key == null ? null : Meal.valueOf(key.toUpperCase());
    }

    @JsonValue
    public String toValue() {
        return this.name().toLowerCase();
    }
}
