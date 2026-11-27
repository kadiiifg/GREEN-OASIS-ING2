package fr.greenoasis.controller.dto;

public record HealthDto(String status, String environment, String database, String timestamp) {
}
