
package com.cineverse.backend.theatre.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public class CreateTheatreDefaultPriceRequest {

    @NotNull(message = "Price is required")
    @DecimalMin(
        value = "0.00",
        message = "Price cannot be negative"
    )
    @Digits(
        integer = 8,
        fraction = 2,
        message = "Price must have up to 8 integer digits and 2 decimal places"
    )
    private BigDecimal price;

    @Pattern(
        regexp = "^[A-Z]{3}$",
        message = "Currency must be a valid three-letter uppercase code"
    )
    private String currency = "INR";

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}

