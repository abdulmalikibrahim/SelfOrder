package com.example.selforder;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

	TextView textView;
	FusedLocationProviderClient fusedLocationClient;
	private static final int LOCATION_REQUEST_CODE = 1000;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		textView = findViewById(R.id.textView);
		fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

		getLocation();
	}

	private void getLocation() {
		if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
			!= PackageManager.PERMISSION_GRANTED) {
			ActivityCompat.requestPermissions(this,
				new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST_CODE);
			return;
		}

		if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
			!= PackageManager.PERMISSION_GRANTED) {
			ActivityCompat.requestPermissions(this,
				new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
			return;
		}

		fusedLocationClient.getCurrentLocation(
			LocationRequest.PRIORITY_HIGH_ACCURACY,
			null
		).addOnSuccessListener(location -> {
			if (location != null) {
				showLocation(location);
			} else {
				textView.setText("Lokasi tidak ditemukan 😅");
			}
		});
	}

	private void showLocation(Location location) {
		double lat = location.getLatitude();
		double lon = location.getLongitude();
		Log.d("TestGPS", "Latitude: "+lat+" Longitude: "+lon);

		Geocoder geocoder = new Geocoder(this, Locale.getDefault());
		try {
			List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
			if (!addresses.isEmpty()) {
				String city = addresses.get(0).getLocality();
				String subAdmin = addresses.get(0).getSubAdminArea();
				String text = "Hello World\n" + subAdmin + ", " + city;
				textView.setText(text);
			} else {
				textView.setText("Hello World — Lokasi tidak ditemukan");
			}
		} catch (IOException e) {
			e.printStackTrace();
			textView.setText("Hello World\nLatitude : "+lat+"\nLongitude : "+lon+"\n\nAlamat : Maaf tidak bisa temukan alamat.");
		}
	}

	@Override
	public void onRequestPermissionsResult(int requestCode,
										   @NonNull String[] permissions,
										   @NonNull int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == LOCATION_REQUEST_CODE && grantResults.length > 0
			&& grantResults[0] == PackageManager.PERMISSION_GRANTED) {
			getLocation();
		} else {
			textView.setText("Izin lokasi ditolak 😅");
		}
	}
}
