package com.example.myapplication;

import java.util.ArrayList;
import java.util.Collections;

public class PlaceSorter {

    public static void sortByRating(
            ArrayList<Place> places) {

        Collections.sort(
                places,
                (a, b) -> {

                    if (b.rating != a.rating) {

                        return Double.compare(
                                b.rating,
                                a.rating
                        );
                    }

                    return Integer.compare(
                            b.reviewCount,
                            a.reviewCount
                    );
                }
        );
    }
}