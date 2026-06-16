package com.example.myapplication;

import okhttp3.OkHttpClient;
import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.Request;
import okhttp3.Response;
import java.net.URLEncoder;


public class PlacesApiHelper {

    private static final String API_KEY =
            "AIzaSyCUXnxCtTMLeIlLhCF_uH86fZitF4trPv0";

    private static final OkHttpClient client =
            new OkHttpClient();

    public static JSONArray searchPlaces(
            double midLat,
            double midLng,
            String type)
            throws Exception {

        String url =
                "https://maps.googleapis.com/maps/api/place/nearbysearch/json"
                        + "?location="
                        + midLat
                        + ","
                        + midLng
                        + "&radius=5000"
                        + "&type="
                        + type
                        + "&key="
                        + API_KEY;

        Request request =
                new Request.Builder()
                        .url(url)
                        .build();

        Response response =
                client.newCall(request)
                        .execute();

        if (response.body() == null) {
            return null;
        }

        String json =
                response.body().string();

        JSONObject object =
                new JSONObject(json);

        return object.getJSONArray("results");
    }
    public static JSONArray searchKeyword(
            double midLat,
            double midLng,
            String keyword)
            throws Exception {

        String url =
                "https://maps.googleapis.com/maps/api/place/nearbysearch/json"
                        + "?location="
                        + midLat
                        + ","
                        + midLng
                        + "&radius=5000"
                        + "&keyword="
                        + URLEncoder.encode(
                        keyword,
                        "UTF-8"
                )
                        + "&key="
                        + API_KEY;

        Request request =
                new Request.Builder()
                        .url(url)
                        .build();

        Response response =
                client.newCall(request)
                        .execute();

        if (response.body() == null) {
            return null;
        }

        String json =
                response.body().string();

        JSONObject object =
                new JSONObject(json);

        return object.getJSONArray("results");
    }
}