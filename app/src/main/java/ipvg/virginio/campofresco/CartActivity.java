package ipvg.virginio.campofresco;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems;
    private TextView tvEmptyCart, tvCartTotal;
    private Button btnClearCart, btnCheckout;
    private CartAdapter adapter;
    private List<CartManager.CartItem> cartItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        rvCartItems = findViewById(R.id.rv_cart_items);
        tvEmptyCart = findViewById(R.id.tv_empty_cart);
        tvCartTotal = findViewById(R.id.tv_cart_total);
        btnClearCart = findViewById(R.id.btn_clear_cart);
        btnCheckout = findViewById(R.id.btn_checkout);

        cartItems = CartManager.getInstance().getItems();
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CartAdapter(cartItems, this::refreshSummary);
        rvCartItems.setAdapter(adapter);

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
            CartManager.getInstance().clearCart();
            adapter.notifyDataSetChanged();
            refreshSummary();
            Toast.makeText(this, "¡Pedido confirmado en Campo Fresco!", Toast.LENGTH_LONG).show();
        });

        refreshSummary();
    }

    private void refreshSummary() {
        double total = CartManager.getInstance().getTotal();
        tvCartTotal.setText(String.format(Locale.getDefault(), "$%.0f", total));

        boolean isEmpty = cartItems.isEmpty();
        tvEmptyCart.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvCartItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}