package ru.promoit.weather;

import java.util.List;
import java.util.Optional;

public record WeatherFacts(double factTemp, List<Double> dayTempAvgs) {

    public WeatherFacts {
        dayTempAvgs = List.copyOf(dayTempAvgs);
    }

    public Optional<Double> averageForecastTemp() {
        if (dayTempAvgs.isEmpty()) {
            return Optional.empty();
        }
        double sum = 0;
        for (double temp : dayTempAvgs) {
            sum += temp;
        }
        return Optional.of(sum / dayTempAvgs.size());
    }
}
