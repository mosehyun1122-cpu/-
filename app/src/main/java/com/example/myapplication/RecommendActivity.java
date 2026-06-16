package com.example.myapplication;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;

public class RecommendActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    Button btnFood;
    Button btnCafe;
    Button btnTour;
    Button btnHotel;
    Button btnCulture;
    Button btnShopping;
    SeekBar zoomSeekBar;

    TextView txtPlaceName;
    TextView txtPlaceRating;

    ListView listViewPlaces;
    ArrayList<Place> currentPlaces = new ArrayList<>();

    ArrayList<LatLng> startPoints = new ArrayList<>();

    String[] locations;

    GoogleMap mMap;

    double midLat;
    double midLng;

    boolean isShowingAll = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommend);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


        btnFood = findViewById(R.id.btnFood);
        btnCafe = findViewById(R.id.btnCafe);
        btnTour = findViewById(R.id.btnTour);
        btnHotel = findViewById(R.id.btnHotel);
        btnCulture = findViewById(R.id.btnCulture);
        btnShopping = findViewById(R.id.btnShopping);

        txtPlaceName =
                findViewById(R.id.txtPlaceName);

        txtPlaceRating =
                findViewById(R.id.txtPlaceRating);

        txtPlaceName.setVisibility(View.GONE);
        txtPlaceRating.setVisibility(View.GONE);

        findViewById(R.id.map)
                .setVisibility(View.GONE);


        listViewPlaces =
                findViewById(R.id.listViewPlaces);

        listViewPlaces.setNestedScrollingEnabled(true);

        zoomSeekBar =
                findViewById(R.id.zoomSeekBar);

        zoomSeekBar.setVisibility(View.GONE);

        midLat = getIntent().getDoubleExtra("midLat", 0);
        midLng = getIntent().getDoubleExtra("midLng", 0);

        String locationString =
                getIntent().getStringExtra("locations");

        if(locationString != null){
            locations = locationString.split(",");
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment)
                        getSupportFragmentManager()
                                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // 음식점
        btnFood.setOnClickListener(v ->
                searchPlaces("restaurant"));

        // 카페
        btnCafe.setOnClickListener(v ->
                searchPlaces("cafe"));

        // 관광지
        btnTour.setOnClickListener(v ->
                searchPlaces("tourist_attraction"));

        // 숙소
        btnHotel.setOnClickListener(v ->
                searchPlaces("lodging"));

        // 문화생활
        btnCulture.setOnClickListener(v -> {

            String[] items = {
                    "노래방",
                    "PC방",
                    "보드게임카페",
                    "방탈출카페"
            };

            new AlertDialog.Builder(this)
                    .setTitle("문화생활 선택")
                    .setItems(items, (dialog, which) ->
                            searchKeyword(items[which]))
                    .show();
        });

        // 쇼핑
        btnShopping.setOnClickListener(v ->
                searchPlaces("shopping_mall"));

        listViewPlaces.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Place p =
                            currentPlaces.get(position);

                    txtPlaceName.setText(p.name);

                    txtPlaceRating.setText(
                            "⭐ 평점 : "
                                    + p.rating
                                    + " (리뷰 "
                                    + p.reviewCount
                                    + "개)"
                    );

                    txtPlaceName.setVisibility(View.VISIBLE);
                    txtPlaceRating.setVisibility(View.VISIBLE);

                    findViewById(R.id.map)
                            .setVisibility(View.VISIBLE);

                    zoomSeekBar.setVisibility(View.VISIBLE);

                    showPlaceOnMap(
                            p.lat,
                            p.lng,
                            p.name
                    );
                }
        );
    }

    private void searchKeyword(String keyword) {

        new Thread(() -> {

            try {

                JSONArray results =
                        PlacesApiHelper.searchKeyword(
                                midLat,
                                midLng,
                                keyword
                        );

                if(results != null){
                    showResults(
                            results,
                            keyword
                    );
                }

            } catch (Exception e) {

                e.printStackTrace();

            }

        }).start();
    }

    private void searchPlaces(String type) {

        new Thread(() -> {

            try {

                JSONArray results =
                        PlacesApiHelper.searchPlaces(
                                midLat,
                                midLng,
                                type
                        );

                if(results != null){
                    showResults(results, "");
                }

            } catch (Exception e) {

                e.printStackTrace();

            }

        }).start();
    }

    private void showResults(JSONArray results,
                             String title) {

        try {


            ArrayList<Place> places =
                    ResultHelper.parsePlaces(results);


            PlaceSorter.sortByRating(places);

            ArrayList<Place> displayPlaces =
                    new ArrayList<>(
                            places.subList(
                                    0,
                                    Math.min(8, places.size())
                            )
                    );


            currentPlaces = displayPlaces;

            ArrayList<String> names =
                    new ArrayList<>();

            for (Place p : displayPlaces) {

                names.add(
                        p.name
                                + "\n⭐"
                                + p.rating
                                + " | 계산중..."
                );
            }


            runOnUiThread(() -> {

                android.widget.ArrayAdapter<String> adapter =
                        new android.widget.ArrayAdapter<>(
                                RecommendActivity.this,
                                android.R.layout.simple_list_item_1,
                                names
                        );

                listViewPlaces.setAdapter(adapter);

                final ArrayList<Place> finalPlaces = displayPlaces;

                new Thread(() -> {

                    try {

                        for (Place p : finalPlaces) {

                            ArrayList<Integer> times =
                                    TravelTimeHelper.getTravelTimes(
                                            locations,
                                            p.lat,
                                            p.lng
                                    );

                            if(times.size() == 0){
                                continue;
                            }

                            if(times.contains(9999)){
                                continue;
                            }

                            int min =
                                    Collections.min(times);

                            int max =
                                    Collections.max(times);

                            int sum = 0;

                            for(int t : times){
                                sum += t;
                            }

                            p.minTime = min;
                            p.maxTime = max;
                            p.avgTime = sum / times.size();
                            p.timeGap = max - min;
                        }

                        Collections.sort(
                                finalPlaces,
                                (a, b) -> {

                                    if(a.avgTime != b.avgTime){

                                        return Integer.compare(
                                                a.avgTime,
                                                b.avgTime
                                        );
                                    }

                                    if(a.timeGap != b.timeGap){

                                        return Integer.compare(
                                                a.timeGap,
                                                b.timeGap
                                        );
                                    }

                                    return Double.compare(
                                            b.rating,
                                            a.rating
                                    );
                                }
                        );

                        ArrayList<String> updated =
                                new ArrayList<>();

                        for (Place p : finalPlaces) {

                            updated.add(
                                    p.name
                                            + "\n⭐"
                                            + p.rating
                                            + " | 평균 "
                                            + p.avgTime
                                            + "분 | 최단 "
                                            + p.minTime
                                            + "분 | 최장 "
                                            + p.maxTime
                                            + "분"
                            );
                        }

                        runOnUiThread(() -> {

                            android.widget.ArrayAdapter<String> newAdapter =
                                    new android.widget.ArrayAdapter<>(
                                            RecommendActivity.this,
                                            android.R.layout.simple_list_item_1,
                                            updated
                                    );

                            listViewPlaces.setAdapter(newAdapter);
                        });

                    } catch (Exception e) {

                        e.printStackTrace();
                    }

                }).start();

            });

        } catch (Exception e) {

            e.printStackTrace();
        }

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        LatLng mid =
                new LatLng(midLat, midLng);

        mMap.addMarker(
                new MarkerOptions()
                        .position(mid)
                        .title("중간지점")
                        .icon(
                                BitmapDescriptorFactory
                                        .defaultMarker(
                                                BitmapDescriptorFactory.HUE_RED
                                        )
                        )
        );

        mMap.moveCamera(
                CameraUpdateFactory
                        .newLatLngZoom(mid, 13)
        );
    }

    private void showPlaceOnMap(
            double placeLat,
            double placeLng,
            String name) {

        isShowingAll = false;

        if (mMap == null) {
            return;
        }


        mMap.clear();

        LatLng mid =
                new LatLng(midLat, midLng);

        LatLng place =
                new LatLng(placeLat, placeLng);

        mMap.addMarker(
                new MarkerOptions()
                        .position(mid)
                        .title("중간지점")
                        .icon(
                                BitmapDescriptorFactory
                                        .defaultMarker(
                                                BitmapDescriptorFactory.HUE_RED
                                        )
                        )
        );



        mMap.addMarker(
                new MarkerOptions()
                        .position(place)
                        .title(name)
                        .icon(
                                BitmapDescriptorFactory
                                        .defaultMarker(
                                                BitmapDescriptorFactory.HUE_GREEN
                                        )
                        )
        );

        mMap.animateCamera(
                CameraUpdateFactory
                        .newLatLngZoom(place, 15)
        );

        new Thread(() -> {

            try {

                startPoints.clear();

                if(locations != null){

                    for(String address : locations){

                        LatLng point =
                                GeocodingHelper
                                        .getLatLngFromAddress(address);

                        if(point != null){

                            startPoints.add(point);

                            runOnUiThread(() ->

                                    mMap.addMarker(
                                            new MarkerOptions()
                                                    .position(point)
                                                    .title(address)
                                                    .icon(
                                                            BitmapDescriptorFactory
                                                                    .defaultMarker(
                                                                            BitmapDescriptorFactory.HUE_BLUE
                                                                    )
                                                    )
                                    )
                            );
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).start();

        zoomSeekBar.setProgress(0);

        zoomSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if(progress < 90){

                            float zoom =
                                    18f - (progress * 0.08f);

                            mMap.animateCamera(
                                    CameraUpdateFactory
                                            .newLatLngZoom(
                                                    place,
                                                    zoom
                                            )
                            );

                        } else {

                            LatLngBounds.Builder builder =
                                    new LatLngBounds.Builder();

                            builder.include(place);
                            builder.include(mid);

                            for(LatLng p : startPoints){
                                builder.include(p);
                            }

                            try {

                                LatLngBounds bounds =
                                        builder.build();

                                mMap.animateCamera(
                                        CameraUpdateFactory
                                                .newLatLngBounds(
                                                        bounds,
                                                        200
                                                )
                                );

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                });
    }


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

}