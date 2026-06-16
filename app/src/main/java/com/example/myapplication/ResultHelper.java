package com.example.myapplication;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class ResultHelper {

    public static ArrayList<Place> parsePlaces(
            JSONArray results) throws Exception {

        ArrayList<Place> places =
                new ArrayList<>();

        for (int i = 0;
             i < Math.min(10, results.length());
             i++){

            JSONObject place =
                    results.getJSONObject(i);

            String name =
                    place.getString("name");

            double rating =
                    place.optDouble(
                            "rating",
                            0);

            int reviews =
                    place.optInt(
                            "user_ratings_total",
                            0);

            JSONObject location =
                    place.getJSONObject("geometry")
                            .getJSONObject("location");

            double lat =
                    location.getDouble("lat");

            double lng =
                    location.getDouble("lng");

            places.add(
                    new Place(
                            name,
                            rating,
                            reviews,
                            lat,
                            lng
                    )
            );
        }

        return places;
    }
}