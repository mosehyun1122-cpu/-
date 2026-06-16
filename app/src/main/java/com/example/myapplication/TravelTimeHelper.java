package com.example.myapplication;

import org.json.JSONObject;
import org.json.JSONArray;

import java.net.URLEncoder;
import java.util.ArrayList;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


public class TravelTimeHelper {

    public static int getTravelTime(
            String origin,
            double destLat,
            double destLng)
            throws Exception {

        String apiKey =
                "AIzaSyCUXnxCtTMLeIlLhCF_uH86fZitF4trPv0";

        String url =
                "https://maps.googleapis.com/maps/api/distancematrix/json"
                        + "?origins="
                        + URLEncoder.encode(origin, "UTF-8")
                        + "&destinations="
                        + destLat
                        + ","
                        + destLng
                        + "&mode=transit"
                        + "&key="
                        + apiKey;

        OkHttpClient client =
                new OkHttpClient();

        Request request =
                new Request.Builder()
                        .url(url)
                        .build();

        Response response =
                client.newCall(request)
                        .execute();

        if (response.body() == null) {
            return 9999;
        }

        String json =
                response.body().string();

        JSONObject object =
                new JSONObject(json);

        JSONObject element =
                object.getJSONArray("rows")
                        .getJSONObject(0)
                        .getJSONArray("elements")
                        .getJSONObject(0);

        android.util.Log.d(
                "TIME_API",
                element.toString()
        );

        return element
                .getJSONObject("duration")
                .getInt("value") / 60;
    }

    public static ArrayList<Integer> getTravelTimes(
            String[] origins,
            double destLat,
            double destLng)
            throws Exception {

        StringBuilder originBuilder =
                new StringBuilder();

        for (int i = 0; i < origins.length; i++) {

            if (i > 0) {
                originBuilder.append("|");
            }

            originBuilder.append(
                    URLEncoder.encode(
                            origins[i],
                            "UTF-8"
                    )
            );
        }

        String url =
                "https://maps.googleapis.com/maps/api/distancematrix/json"
                        + "?origins="
                        + originBuilder
                        + "&destinations="
                        + destLat
                        + ","
                        + destLng
                        + "&mode=transit"
                        + "&key="
                        + "AIzaSyCUXnxCtTMLeIlLhCF_uH86fZitF4trPv0";

        OkHttpClient client =
                new OkHttpClient();

        Request request =
                new Request.Builder()
                        .url(url)
                        .build();

        Response response =
                client.newCall(request)
                        .execute();

        ArrayList<Integer> times =
                new ArrayList<>();

        if (response.body() == null) {
            return times;
        }

        String json =
                response.body().string();

        JSONObject object =
                new JSONObject(json);

        JSONArray rows =
                object.getJSONArray("rows");

        for (int i = 0; i < rows.length(); i++) {

            JSONObject element =
                    rows.getJSONObject(i)
                            .getJSONArray("elements")
                            .getJSONObject(0);

            if(element.has("duration")){

                times.add(
                        element
                                .getJSONObject("duration")
                                .getInt("value")
                                / 60
                );

            }else{

                times.add(9999);
            }
        }

        return times;
    }

}