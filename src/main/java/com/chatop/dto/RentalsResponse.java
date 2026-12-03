package com.chatop.dto;

import java.util.List;

public record RentalsResponse(
    List<RentalResponse> rentals
) {
}
