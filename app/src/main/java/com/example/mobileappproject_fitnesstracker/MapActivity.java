package com.example.mobileappproject_fitnesstracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MapActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    GoogleMap mMap;

    EditText etLocation;
    Button btnSearch, btnMapType, btnMyLocation;
    ImageView btnBack;

    private static final int LOCATION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        etLocation = findViewById(R.id.etLocation);
        btnSearch = findViewById(R.id.btnSearch);
        btnBack = findViewById(R.id.btnBack);
        btnMapType = findViewById(R.id.btnMapType);
        btnMyLocation = findViewById(R.id.btnMyLocation);

        // Initialize map fragment
        SupportMapFragment mapFragment =
                (SupportMapFragment)
                        getSupportFragmentManager()
                                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Search button
        btnSearch.setOnClickListener(v -> searchLocation());

        // Change map type
        btnMapType.setOnClickListener(v -> {

            if (mMap == null) return;

            if (mMap.getMapType() == GoogleMap.MAP_TYPE_NORMAL) {
                mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
            } else {
                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            }
        });

        // My location
        btnMyLocation.setOnClickListener(v -> enableLocation());
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        // Default location: Dammam
        LatLng dammam = new LatLng(26.4207, 50.0888);

        mMap.addMarker(new MarkerOptions()
                .position(dammam)
                .title("Dammam")
                .snippet("Explore workout locations"));

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(dammam, 12));

        mMap.getUiSettings().setZoomControlsEnabled(true);

        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
    }

    private void searchLocation() {

        if (mMap == null) return;

        String location =
                etLocation.getText().toString().trim();

        if (location.isEmpty()) {

            Toast.makeText(this,
                    "Please enter a location",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Background thread
        new Thread(() -> {

            try {

                Geocoder geocoder = new Geocoder(this);

                List<Address> addresses =
                        geocoder.getFromLocationName(location, 1);

                // Update UI
                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (addresses != null && !addresses.isEmpty()) {

                        Address address = addresses.get(0);

                        LatLng position = new LatLng(
                                address.getLatitude(),
                                address.getLongitude());

                        mMap.addMarker(new MarkerOptions()
                                .position(position)
                                .title(location));

                        mMap.animateCamera(
                                CameraUpdateFactory
                                        .newLatLngZoom(position, 15));

                    } else {

                        Toast.makeText(this,
                                "Location not found",
                                Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this,
                                "Unable to find location",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }

        }).start();
    }

    private void enableLocation() {

        if (mMap == null) return;

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED

                || ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);

            mMap.getUiSettings()
                    .setMyLocationButtonEnabled(true);

        } else {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, LOCATION_REQUEST);
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == LOCATION_REQUEST) {

            boolean granted = false;

            for (int result : grantResults) {
                if (result == PackageManager.PERMISSION_GRANTED) {
                    granted = true;
                }
            }

            if (granted) {
                enableLocation();
            } else {
                Toast.makeText(this,
                        "Location permission denied",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}