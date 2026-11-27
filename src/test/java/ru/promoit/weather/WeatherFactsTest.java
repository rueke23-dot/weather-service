package ru.promoit.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class WeatherFactsTest {

    @Test
    void averagesArithmeticMeanOfDays() {
        WeatherFacts facts = new WeatherFacts(-5.0, List.of(-3.0, -6.0, -5.0, -7.0, -8.0));

        assertEquals(-5.8, facts.averageForecastTemp().orElseThrow(), 1e-9);
    }

    @Test
    void averagesSingleDay() {
        WeatherFacts facts = new WeatherFacts(0.0, List.of(-7.0));

        assertEquals(-7.0, facts.averageForecastTemp().orElseThrow());
    }

    @Test
    void emptyDaysHaveNoAverage() {
        boolean noAverage = new WeatherFacts(0.0, List.of()).averageForecastTemp().isEmpty();

        assertTrue(noAverage);
    }
}
