package ru.promoit.weather;

import java.util.ArrayList;
import java.util.List;

public final class ForecastJson {

    private ForecastJson() {
    }

    public static WeatherFacts parse(String responseBody, int limitDays) {
        Object root = Json.parse(responseBody);

        double factTemp = Json.path(root, "fact", "temp").flatMap(Json::asDouble)
                .orElseThrow(() -> new IllegalArgumentException(
                        "в ответе сервиса нет числового поля fact.temp"));

        List<Object> forecasts = Json.path(root, "forecasts").map(Json::asArray).orElseGet(List::of);
        List<Double> dayTempAvgs = new ArrayList<>();
        for (int i = 0; i < limitDays && i < forecasts.size(); i++) {
            Json.path(forecasts.get(i), "parts", "day", "temp_avg").flatMap(Json::asDouble)
                    .ifPresent(dayTempAvgs::add);
        }
        return new WeatherFacts(factTemp, dayTempAvgs);
    }
}
