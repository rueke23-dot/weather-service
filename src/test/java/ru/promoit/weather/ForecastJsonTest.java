package ru.promoit.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class ForecastJsonTest {

    private static String forecast(String tempAvg) {
        return tempAvg.isEmpty()
                ? "{\"date\":\"2026-12-01\",\"parts\":{\"day\":{}}}"
                : "{\"date\":\"2026-12-01\",\"parts\":{\"day\":{\"temp_avg\":" + tempAvg + "}}}";
    }

    @Test
    void extractsFactTempAndDayTempAvgs() {
        String json = "{\"fact\":{\"temp\":-5},\"forecasts\":["
                + forecast("-3") + "," + forecast("-6") + "]}";

        WeatherFacts facts = ForecastJson.parse(json, 2);

        assertEquals(-5.0, facts.factTemp());
        assertEquals(List.of(-3.0, -6.0), facts.dayTempAvgs());
    }

    @Test
    void takesOnlyFirstLimitForecasts() {
        String json = "{\"fact\":{\"temp\":0},\"forecasts\":["
                + forecast("-10") + "," + forecast("-20") + "," + forecast("30") + "]}";

        WeatherFacts facts = ForecastJson.parse(json, 2);

        assertEquals(List.of(-10.0, -20.0), facts.dayTempAvgs());
        assertEquals(-15.0, facts.averageForecastTemp().orElseThrow());
    }

    @Test
    void skipsDaysWithoutDayTempAvg() {
        String json = "{\"fact\":{\"temp\":1},\"forecasts\":["
                + forecast("") + "," + forecast("2") + "]}";

        WeatherFacts facts = ForecastJson.parse(json, 5);

        assertEquals(List.of(2.0), facts.dayTempAvgs());
    }

    @Test
    void failsWhenFactTempMissing() {
        String json = "{\"fact\":{\"condition\":\"clear\"},\"forecasts\":[]}";

        assertThrows(IllegalArgumentException.class, () -> ForecastJson.parse(json, 1));
    }

    @Test
    void failsOnNonJsonBody() {
        assertThrows(IllegalArgumentException.class, () -> ForecastJson.parse("<html>502</html>", 1));
    }

    @Test
    void parsesEscapesAndNestedArrays() {
        String json = "{\"fact\":{\"temp\":1.5,\"comment\":\"snow \\\"night\\\" \\u00b0\"},"
                + "\"forecasts\":[{\"parts\":{\"day\":{\"temp_avg\":-2},\"night\":{\"temp_avg\":99}}}]}";

        WeatherFacts facts = ForecastJson.parse(json, 1);

        assertEquals(1.5, facts.factTemp());
        assertEquals(List.of(-2.0), facts.dayTempAvgs());
    }
}
