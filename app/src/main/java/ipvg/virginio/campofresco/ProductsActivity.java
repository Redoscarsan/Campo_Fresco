package ipvg.virginio.campofresco;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class ProductsActivity extends AppCompatActivity {

    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> displayedProducts = new ArrayList<>();
    private ProductAdapter adapter;
    private Spinner spinnerCategories;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        db = FirebaseFirestore.getInstance();
        spinnerCategories = findViewById(R.id.spinner_categories);
        RecyclerView rvProducts = findViewById(R.id.rv_products);
        Button btnGoToCart = findViewById(R.id.btn_go_to_cart);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(displayedProducts, product -> {
            CartManager.getInstance().addProduct(product);
            Toast.makeText(this, product.getName() + " agregado", Toast.LENGTH_SHORT).show();
        });
        rvProducts.setAdapter(adapter);

        setupCategorySpinner();
        loadProductsFromFirestore();

        btnGoToCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
    }

    private void setupCategorySpinner() {
        String[] categories = {"Todos", "Frutas", "Verduras", "Lácteos"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategories.setAdapter(spinnerAdapter);

        spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterByCategory(categories[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadProductsFromFirestore() {
        db.collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allProducts.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Product product = doc.toObject(Product.class);
                        if (product != null) {
                            product.setId(doc.getId());
                            allProducts.add(product);
                        }
                    }
                    Object selected = spinnerCategories.getSelectedItem();
                    filterByCategory(selected != null ? selected.toString() : "Todos");
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("CampoFrescoFirestore", "Failed to load products", e);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void filterByCategory(String category) {
        displayedProducts.clear();
        for (Product p : allProducts) {
            if ("Todos".equalsIgnoreCase(category) || category.equalsIgnoreCase(p.getCategory())) {
                displayedProducts.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }
}