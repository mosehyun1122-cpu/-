package com.example.myapplication;

public class Place {

    String name;
    double rating;
    int reviewCount;

    double lat;
    double lng;

    int minTime;
    int maxTime;
    int avgTime;
    int timeGap;

    public Place(
            String name,
            double rating,
            int reviewCount,
            double lat,
            double lng) {

        this.name = name;
        this.rating = rating;
        this.reviewCount = reviewCount;

        this.lat = lat;
        this.lng = lng;

        this.minTime = 0;
        this.maxTime = 0;
        this.avgTime = 0;
        this.timeGap = 0;
    }
}