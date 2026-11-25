package ru.promoit.weather;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

public final class Main {

    private static final String API_KEY_ENV = "YANDEX_WEATHER_KEY";
    private static final Path DOT_ENV = Path.of(".env");

    private static final double DEFAULT_LAT = 55.75;
    private static final double DEFAULT_LON = 37.62;
    private static final int DEFAULT_LIMIT_DAYS = 5;

    public static void main(String[] args) {
        double lat = args.length > 0 ? Double.parseDouble(args[0]) : DEFAULT_LAT;
        double lon = args.length > 1 ? Double.parseDouble(args[1]) : DEFAULT_LON;
        int limitDays = args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_LIMIT_DAYS;
        if (limitDays < 1) {
            System.err.println("limit (количество суток) должен быть не меньше 1");
            System.exit(2);
        }

        String apiKey = resolveApiKey();

        String body = fetch(new YandexWeatherClient(apiKey), lat, lon, limitDays);

        System.out.println("=== Ответ сервиса Яндекс.Погода (JSON как есть) ===");
        System.out.println(body);

        printTemperatures(parse(body, limitDays), limitDays);
    }

    private static String resolveApiKey() {
        String key = System.getenv(API_KEY_ENV);
        if (key != null && !key.isBlank()) {
            return key.trim();
        }
        key = readDotEnv();
        if (!key.isBlank()) {
            return key;
        }
        System.err.println("Не найден API-ключ: задайте переменную окружения " + API_KEY_ENV
                + " или строку " + API_KEY_ENV + "=<ключ> в файле " + DOT_ENV);
        System.exit(2);
        return "";
    }

    private static String readDotEnv() {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(DOT_ENV)) {
            properties.load(reader);
        } catch (IOException e) {
            return "";
        }
        String value = properties.getProperty(API_KEY_ENV);
        return value == null ? "" : value.trim();
    }

    private static String fetch(YandexWeatherClient client, double lat, double lon, int limitDays) {
        try {
            return client.fetchForecast(lat, lon, limitDays);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Запрос прерван: " + e.getMessage());
            System.exit(1);
            return "";
        } catch (IOException e) {
            System.err.println("Не удалось получить данные: " + e.getMessage());
            System.exit(1);
            return "";
        }
    }

    private static void printTemperatures(WeatherFacts facts, int limitDays) {
        System.out.println();
        System.out.println("=== Текущая температура ===");
        System.out.println("fact.temp = " + fmt(facts.factTemp()) + " °C");

        System.out.println();
        System.out.println("=== Средняя температура по прогнозу ===");
        System.out.println("по первым " + limitDays + " суткам (forecasts[*].parts.day.temp_avg): "
                + facts.dayTempAvgs().stream().map(Main::fmt).toList());

        Optional<Double> average = facts.averageForecastTemp();
        if (average.isPresent()) {
            System.out.println("среднее арифметическое = " + fmt(average.get()) + " °C");
        } else {
            System.out.println("в прогнозе нет ни одного значения parts.day.temp_avg");
        }
    }

    private static WeatherFacts parse(String body, int limitDays) {
        try {
            return ForecastJson.parse(body, limitDays);
        } catch (IllegalArgumentException e) {
            System.err.println("Не удалось разобрать ответ сервиса: " + e.getMessage());
            System.exit(1);
            return null;
        }
    }

    private static String fmt(double value) {
        return value == Math.rint(value)
                ? String.valueOf((long) value)
                : String.format(Locale.US, "%.2f", value);
    }

    private Main() {
    }
}
