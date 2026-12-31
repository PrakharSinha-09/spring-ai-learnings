package com.example.springai_demo.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class TravellingTools {

    @Tool(description = "Get the current weather for a given city.")
    public String getWeather(@ToolParam(description = "The name of the city for which to get weather information.") String city) {
        return switch (city) {
            case "New York" -> "Sunny, 25°C";
            case "Los Angeles" -> "Cloudy, 22°C";
            case "Chicago" -> "Rainy, 18°C";
            default -> "Weather data not available for this city.";
        };
    }
}
