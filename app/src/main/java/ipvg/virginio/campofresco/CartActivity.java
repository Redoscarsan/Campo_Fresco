package ipvg.virginio.campofresco;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems;
    private TextView tvEmptyCart, tvCartTotal;
    private EditText etDeliveryAddress;
    private Button btnClearCart, btnCheckout, btnGetLocation;
    private CartAdapter adapter;
    private List<CartManager.CartItem> cartItems;

    private FusedLocationProviderClient fusedLocationClient;
    private CancellationTokenSource locationCancellationSource;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    fetchCurrentDropOffLocation();
                } else {
                    Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        rvCartItems = findViewById(R.id.rv_cart_items);
        tvEmptyCart = findViewById(R.id.tv_empty_cart);
        tvCartTotal = findViewById(R.id.tv_cart_total);
        etDeliveryAddress = findViewById(R.id.et_delivery_address);
        btnGetLocation = findViewById(R.id.btn_get_location);
        btnClearCart = findViewById(R.id.btn_clear_cart);
        btnCheckout = findViewById(R.id.btn_checkout);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        cartItems = CartManager.getInstance().getItems();
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CartAdapter(cartItems, this::refreshSummary);
        rvCartItems.setAdapter(adapter);

        btnGetLocation.setOnClickListener(v -> checkLocationPermissionAndFetch());

        btnClearCart.setOnClickListener(v -> {
            CartManager.getInstance().clearCart();
            adapter.notifyDataSetChanged();
            refreshSummary();
        });

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Agrega productos antes de confirmar", Toast.LENGTH_SHORT).show();
                return;
            }

            String dropOffLocation = etDeliveryAddress.getText().toString().trim();
            if (dropOffLocation.isEmpty()) {
                Toast.makeText(this, "Ingresa una dirección o usa el GPS para indicar dónde entregar", Toast.LENGTH_SHORT).show();
                return;
            }

            String summaryMessage = "Pedido confirmado para entrega en: " + dropOffLocation;
            CartManager.getInstance().clearCart();
            etDeliveryAddress.setText("");
            adapter.notifyDataSetChanged();
            refreshSummary();
            Toast.makeText(this, summaryMessage, Toast.LENGTH_LONG).show();
        });

        refreshSummary();
    }

    private void checkLocationPermissionAndFetch() {
        boolean hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean hasCoarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (hasFine || hasCoarse) {
            fetchCurrentDropOffLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void fetchCurrentDropOffLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        etDeliveryAddress.setHint("Buscando ubicación GPS...");
        locationCancellationSource = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, locationCancellationSource.getToken())
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        etDeliveryAddress.setText(formatLocation(location));
                    } else {
                        etDeliveryAddress.setHint("Escribe tu dirección exacta o usa el GPS");
                        Toast.makeText(this, "No se pudo obtener GPS (activa la ubicación del dispositivo)", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(this, e -> {
                    etDeliveryAddress.setHint("Escribe tu dirección exacta o usa el GPS");
                    Toast.makeText(this, "Error de GPS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String formatLocation(Location location) {
        double lat = location.getLatitude();
        double lng = location.getLongitude();
        String coords = String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng);

        if (!Geocoder.isPresent()) {
            return coords;
        }

        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address addr = addresses.get(0);
                String line = addr.getAddressLine(0);
                if (line != null && !line.isEmpty()) {
                    return line + " (" + coords + ")";
                }
            }
        } catch (IOException ignored) {
            // Fall back to raw coordinates if reverse geocoding is unavailable
        }
        return coords;
    }

    private void refreshSummary() {
        double total = CartManager.getInstance().getTotal();
        tvCartTotal.setText(String.format(Locale.getDefault(), "$%.0f", total));

        boolean isEmpty = cartItems.isEmpty();
        tvEmptyCart.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvCartItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationCancellationSource != null) {
            locationCancellationSource.cancel();
        }
    }
}