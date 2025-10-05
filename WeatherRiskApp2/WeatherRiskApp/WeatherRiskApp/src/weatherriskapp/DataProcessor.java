// DataProcessor.java
package weatherriskapp;

import org.json.JSONObject;
import java.util.*;

/**
 * Processes and analyzes NASA POWER weather data.
 * Provides daily weather condition analysis and
 * basic future prediction using a moving average.
 */
public class DataProcessor {

    /**
     * Analyzes weather for a specific date from NASA JSON data.
     */
    public static String analyzeWeather(String jsonData, String date) {
        try {
            if (jsonData == null || jsonData.isEmpty()) return "No data available";

            JSONObject obj = new JSONObject(jsonData);
            JSONObject data = obj.getJSONObject("properties").getJSONObject("parameter");

            String key = date.replace("-", "");
            double temp = getValue(data, "T2M", key);
            double wind = getValue(data, "WS2M", key);
            double rain = getValue(data, "PRECTOT", key);

            // Simple rules for qualitative result
            if (Double.isNaN(temp)) return "No temperature data";
            if (temp > 35) return "Very Hot";
            if (temp < 5) return "Very Cold";
            if (!Double.isNaN(wind) && wind > 10) return "Very Windy";
            if (!Double.isNaN(rain) && rain > 5) return "Very Wet";

            return "Comfortable";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error analyzing data";
        }
    }

    /**
     * Generates a summary of all available weather days in the NASA JSON.
     */
    public static Map<String, String> analyzeAllDays(String jsonData) {
        Map<String, String> summary = new LinkedHashMap<>();
        try {
            if (jsonData == null || jsonData.isEmpty()) return summary;

            JSONObject obj = new JSONObject(jsonData);
            JSONObject data = obj.getJSONObject("properties").getJSONObject("parameter");

            Set<String> allDates = new HashSet<>();
            for (String param : new String[]{"T2M", "WS2M", "PRECTOT"}) {
                if (data.has(param)) {
                    allDates.addAll(data.getJSONObject(param).keySet());
                }
            }

            List<String> sortedDates = new ArrayList<>(allDates);
            Collections.sort(sortedDates);

            for (String dateKey : sortedDates) {
                String dateFormatted = formatDate(dateKey);
                summary.put(dateFormatted, analyzeWeather(jsonData, dateFormatted));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return summary;
    }

    /**
     * Predicts future average temperature, wind, and rain using
     * a simple moving average model.
     * @param forecast NASA forecast data
     * @param futureDays number of future days to predict (1–7)
     */
    public static Map<String, Double> predictFuture(ApiClient.ForecastData forecast, int futureDays) {
        Map<String, Double> predictions = new LinkedHashMap<>();

        if (forecast == null || forecast.dates.length == 0) return predictions;

        // Calculate moving averages for each parameter
        double avgTemp = average(forecast.t2m);
        double avgWind = average(forecast.ws2m);
        double avgRain = average(forecast.prectot);

        for (int i = 1; i <= futureDays; i++) {
            predictions.put("Day +" + i + " (predicted temp °C)", avgTemp);
            predictions.put("Day +" + i + " (predicted wind m/s)", avgWind);
            predictions.put("Day +" + i + " (predicted rain mm)", avgRain);
        }

        return predictions;
    }

    // Helper: safely fetch parameter value or NaN
    private static double getValue(JSONObject data, String param, String key) {
        if (!data.has(param)) return Double.NaN;
        JSONObject obj = data.getJSONObject(param);
        if (!obj.has(key)) return Double.NaN;
        return obj.optDouble(key, Double.NaN);
    }

    // Helper: convert "20251004" → "2025-10-04"
    private static String formatDate(String rawDate) {
        if (rawDate.length() == 8) {
            return rawDate.substring(0, 4) + "-" + rawDate.substring(4, 6) + "-" + rawDate.substring(6);
        }
        return rawDate;
    }

    // Helper: average ignoring NaN
    private static double average(double[] arr) {
        double sum = 0;
        int count = 0;
        for (double v : arr) {
            if (!Double.isNaN(v)) {
                sum += v;
                count++;
            }
        }
        return count > 0 ? sum / count : Double.NaN;
    }
}
