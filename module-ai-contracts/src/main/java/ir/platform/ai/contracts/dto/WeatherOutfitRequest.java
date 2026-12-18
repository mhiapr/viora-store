package ir.platform.ai.contracts.dto;

public record WeatherOutfitRequest(
        int temperatureC,
        String condition,
        String gender
) {
}
