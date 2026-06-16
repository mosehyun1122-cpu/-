package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds; // 수정
import com.google.android.gms.maps.model.MarkerOptions;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;



public class MidPointActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    TextView txtLocation1;
    TextView txtLocation2;
    TextView txtMidPoint;

    Button btnRecommend;

    private LatLng midPoint;
    private GoogleMap mMap;

    private String[] locations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mid_point);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("MeetSpot");

        txtLocation1 = findViewById(R.id.txtLocation1);
        txtLocation2 = findViewById(R.id.txtLocation2);
        txtMidPoint = findViewById(R.id.txtMidPoint);
        btnRecommend = findViewById(R.id.btnRecommend);


        String locationString =
                getIntent().getStringExtra("locations");

        if (locationString != null) {
            locations = locationString.split(",");
            txtLocation2.setText(locationString);
        }

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }


        btnRecommend.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MidPointActivity.this,
                            RecommendActivity.class);

            intent.putExtra("midLat", midPoint.latitude);
            intent.putExtra("midLng", midPoint.longitude);

            intent.putExtra(
                    "locations",
                    getIntent().getStringExtra("locations")
            );

            startActivity(intent);

        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        new Thread(() -> {

            try {

                ArrayList<LatLng> points =
                        new ArrayList<>();

                double sumLat = 0;
                double sumLng = 0;

                for (String address : locations) {

                    LatLng latLng =
                            getLatLngFromAddress(address);

                    if (latLng == null) {

                        runOnUiThread(() ->

                                android.widget.Toast.makeText(
                                        MidPointActivity.this,
                                        "'" + address + "' 장소가 없습니다.",
                                        android.widget.Toast.LENGTH_LONG
                                ).show()
                        );

                        finish();

                        return;
                    }

                    points.add(latLng);

                    sumLat += latLng.latitude;
                    sumLng += latLng.longitude;
                }

                if (points.size() == 0) {
                    return;
                }

                double midLat =
                        sumLat / points.size();

                double midLng =
                        sumLng / points.size();

                midPoint =
                        new LatLng(midLat, midLng);

                String midAddress =
                        getAddressFromLatLng(midLat, midLng);

                runOnUiThread(() -> {

                    // 수정 : 모든 마커 범위 계산
                    LatLngBounds.Builder builder =
                            new LatLngBounds.Builder();

                    // 수정 : 출발지 마커 파란색
                    for (int i = 0; i < points.size(); i++) {

                        mMap.addMarker(
                                new MarkerOptions()
                                        .position(points.get(i))
                                        .title(locations[i])
                                        .icon(
                                                BitmapDescriptorFactory
                                                        .defaultMarker(
                                                                BitmapDescriptorFactory.HUE_BLUE
                                                        )
                                        )
                        );

                        builder.include(points.get(i));
                    }

                    // 수정 : 중간지점 빨간색
                    mMap.addMarker(
                            new MarkerOptions()
                                    .position(midPoint)
                                    .title("중간지점")
                                    .icon(
                                            BitmapDescriptorFactory
                                                    .defaultMarker(
                                                            BitmapDescriptorFactory.HUE_RED
                                                    )
                                    )
                    );

                    builder.include(midPoint);

                    // 수정 : 모든 마커가 보이도록 자동 줌
                    LatLngBounds bounds =
                            builder.build();

                    mMap.animateCamera(
                            CameraUpdateFactory
                                    .newLatLngBounds(
                                            bounds,
                                            200
                                    )
                    );

                    txtMidPoint.setText(
                            "중간지점\n" + midAddress);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).start();
    }

    private LatLng getLatLngFromAddress(String address)
            throws Exception {

        String apiKey = "AIzaSyCUXnxCtTMLeIlLhCF_uH86fZitF4trPv0";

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

        double lat =
                location.getDouble("lat");

        double lng =
                location.getDouble("lng");

        return new LatLng(lat, lng);
    }

    private String getAddressFromLatLng(
            double lat,
            double lng) throws Exception {

        String apiKey = "AIzaSyCUXnxCtTMLeIlLhCF_uH86fZitF4trPv0";

        String url =
                "https://maps.googleapis.com/maps/api/geocode/json?latlng="
                        + lat + "," + lng
                        + "&language=ko"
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
            return "주소를 찾을 수 없음";
        }

        String json =
                response.body().string();

        JSONObject object =
                new JSONObject(json);

        JSONArray results =
                object.getJSONArray("results");

        if (results.length() == 0) {
            return "주소를 찾을 수 없음";
        }

        return results
                .getJSONObject(0)
                .getString("formatted_address");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}