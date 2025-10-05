// ApiClient.java
package weatherriskapp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import org.json.*;

/**
 * Handles all NASA POWER API communication and parsing.
 */
public class ApiClient {

    /**
     * Fetches weather forecast data from NASA POWER API.
     *
     * @param latitude Latitude in decimal degrees
     * @param longitude Longitude in decimal degrees
     * @param startDate Start date (YYYY-MM-DD)
     * @param endDate End date (YYYY-MM-DD) - max 7 days from start
     * @return JSON string of forecast data or null on failure
     */
    public static String getForecastData(double latitude, double longitude, String startDate, String endDate) {
        try {
            String baseUrl = "https://power.larc.nasa.gov/api/temporal/daily/point";
            String parameters = "T2M,T2M_MAX,T2M_MIN,WS2M,PRECTOT";
            String apiUrl = baseUrl + "?parameters=" + parameters +
                    "&community=RE&longitude=" + longitude +
                    "&latitude=" + latitude +
                    "&start=" + startDate.replace("-", "") +
                    "&end=" + endDate.replace("-", "") +
                    "&format=JSON";

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            int status = conn.getResponseCode();
            if (status != 200) {
                System.err.println("NASA API returned HTTP error: " + status);
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            conn.disconnect();

            return response.toString();

        } catch (Exception e) {
            System.err.println("Error fetching NASA data: " + e.getMessage());
            return null;
        }
    }

    /**
     * Safely parses NASA JSON data, even if some parameters are missing.
     */
    public static ForecastData parseForecast(String jsonResponse) {
        try {
            JSONObject json = new JSONObject(jsonResponse);
            if (!json.has("properties") || !json.getJSONObject("properties").has("parameter")) {
                System.err.println("Invalid NASA response: missing 'parameter'");
                return null;
            }

            JSONObject params = json.getJSONObject("properties").getJSONObject("parameter");

            // Collect all available date keys (from any parameter)
            Set<String> dateKeys = new HashSet<>();
            for (String param : new String[]{"T2M", "T2M_MAX", "T2M_MIN", "WS2M", "PRECTOT"}) {
                if (params.has(param)) {
                    dateKeys.addAll(params.getJSONObject(param).keySet());
                }
            }

            List<String> sortedDates = new ArrayList<>(dateKeys);
            Collections.sort(sortedDates);

            int n = sortedDates.size();
            double[] t2m = new double[n];
            double[] t2mMax = new double[n];
            double[] t2mMin = new double[n];
            double[] ws2m = new double[n];
            double[] prectot = new double[n];

            for (int i = 0; i < n; i++) {
                String key = sortedDates.get(i);
                t2m[i] = getValue(params, "T2M", key);
                t2mMax[i] = getValue(params, "T2M_MAX", key);
                t2mMin[i] = getValue(params, "T2M_MIN", key);
                ws2m[i] = getValue(params, "WS2M", key);
                prectot[i] = getValue(params, "PRECTOT", key);
            }

            return new ForecastData(sortedDates.toArray(new String[0]), t2m, t2mMax, t2mMin, ws2m, prectot);

        } catch (JSONException e) {
            System.err.println("JSON Parsing Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Helper safely returns parameter values or NaN if missing.
     */
    private static double getValue(JSONObject params, String paramName, String dateKey) {
        if (!params.has(paramName)) return Double.NaN;
        JSONObject paramObj = params.getJSONObject(paramName);
        if (!paramObj.has(dateKey)) return Double.NaN;
        return paramObj.optDouble(dateKey, Double.NaN);
    }

    /**
     * Forecast data model.
     */
    public static class ForecastData {
        public String[] dates;
        public double[] t2m;
        public double[] t2mMax;
        public double[] t2mMin;
        public double[] ws2m;
        public double[] prectot;

        public ForecastData(String[] dates, double[] t2m, double[] t2mMax, double[] t2mMin,
                            double[] ws2m, double[] prectot) {
            this.dates = dates;
            this.t2m = t2m;
            this.t2mMax = t2mMax;
            this.t2mMin = t2mMin;
            this.ws2m = ws2m;
            this.prectot = prectot;
        }
    }
}
