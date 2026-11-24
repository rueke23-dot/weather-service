package ru.promoit.weather;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class YandexWeatherClient {

    private static final String FORECAST_URL = "https://api.weather.yandex.ru/v2/forecast";
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final HttpClient httpClient;
    private final String apiKey;

    public YandexWeatherClient(String apiKey) {
        this.httpClient = HttpClient.newHttpClient();
        this.apiKey = apiKey;
    }

    public String fetchForecast(double lat, double lon, int limitDays) throws IOException, InterruptedException {
        URI uri = URI.create(FORECAST_URL + "?lat=" + lat + "&lon=" + lon + "&limit=" + limitDays);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(TIMEOUT)
                .header("X-Yandex-Weather-Key", apiKey)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("сервис ответил HTTP " + response.statusCode() + ": " + response.body());
        }
        return response.body();
    }
}
