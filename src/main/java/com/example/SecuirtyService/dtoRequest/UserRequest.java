package com.example.SecuirtyService.dtoRequest;

import java.util.Set;

public record UserRequest(
        String username,
        String password,
        Set<String> roles) {
}
