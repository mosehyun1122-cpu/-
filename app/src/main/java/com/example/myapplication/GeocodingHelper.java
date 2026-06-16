package com.example.myapplication;

import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class GeocodingHelper {

    public static LatLng getLatLngFromAddress(
            String address)
            throws Exception {

        String apiKey =
                "AIzaSyCUXnxCtTMLeIlLhCF_uH86fZitF4trPv0";

        String url =
                "https://maps.googleapis.com/maps/api/geocode/json?address="
                        + address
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
            return null;
        }

        String json =
                response.body().string();

        JSONObject object =
                new JSONObject(json);

        JSONArray results =
                object.getJSONArray("results");

        if (results.length() == 0) {
            return null;
        }

        JSONObject location =
                results.getJSONObject(0)
                        .getJSONObject("geometry")
                        .getJSONObject("location");

        return new LatLng(
                location.getDouble("lat"),
                location.getDouble("lng")
        );
    }
}