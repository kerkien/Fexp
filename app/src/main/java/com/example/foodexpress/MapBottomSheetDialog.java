package com.example.foodexpress;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

public class MapBottomSheetDialog extends BottomSheetDialog {

    private final OnLocationSelectedListener listener;
    private final FusedLocationProviderClient fusedLocationClient;
    private MapView mapView;
    private GeoPoint selectedPoint = null; // Save the last selected point
    private Button confirmLocationButton;

    public MapBottomSheetDialog(@NonNull Context context, OnLocationSelectedListener listener) {
        super(context);
        this.listener = listener;

        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context));
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_map_bottom_sheet, new FrameLayout(context), false);
        setContentView(view);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);

        mapView = view.findViewById(R.id.bottomSheetMapView);
        confirmLocationButton = view.findViewById(R.id.confirmLocationButton);

        mapView.setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        setupMap(context);
        setupButton(context);
    }

    private void setupMap(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            GeoPoint userLocation = new GeoPoint(location.getLatitude(), location.getLongitude());
                            mapView.getController().setZoom(15.0);
                            mapView.getController().setCenter(userLocation);
                        } else {
                            Toast.makeText(context, "Unable to get current location", Toast.LENGTH_SHORT).show();
                        }
                    });
        }

        MapEventsReceiver mapEventsReceiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                selectedPoint = p;

                mapView.getOverlays().clear(); // Remove previous markers
                Marker marker = new Marker(mapView);
                marker.setPosition(p);
                marker.setIcon(context.getDrawable(R.drawable.marker_icon));
                mapView.getOverlays().add(marker);
                mapView.invalidate();
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };

        MapEventsOverlay mapEventsOverlay = new MapEventsOverlay(context, mapEventsReceiver);
        mapView.getOverlays().add(mapEventsOverlay);
    }

    private void setupButton(Context context) {
        confirmLocationButton.setOnClickListener(v -> {
            if (selectedPoint != null) {
                listener.onLocationSelected(selectedPoint);
                dismiss(); // Close the BottomSheet
            } else {
                Toast.makeText(context, "Please tap on the map to select a location first.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public interface OnLocationSelectedListener {
        void onLocationSelected(GeoPoint point);
    }
}
