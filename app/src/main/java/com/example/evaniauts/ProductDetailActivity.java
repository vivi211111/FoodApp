package com.example.evaniauts;

import androidx.appcompat.app.AppCompatActivity;import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.evaniauts.model.Product;
import com.example.evaniauts.network.ApiHandler;
import com.example.evaniauts.network.ApiURL;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class ProductDetailActivity extends AppCompatActivity {

    ImageView ivDetailImage;
    TextView tvDetailName, tvDetailPrice, tvDetailDescription;
    Button btnDetailAddToCart;
    Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        ivDetailImage = findViewById(R.id.ivDetailImage);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailPrice = findViewById(R.id.tvDetailPrice);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        btnDetailAddToCart = findViewById(R.id.btnDetailAddToCart);

        product = (Product) getIntent().getSerializableExtra("PRODUCT_DATA");

        if (product != null) {
            displayProductDetails();
        } else {
            Toast.makeText(this, "Gagal memuat detail produk", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnDetailAddToCart.setOnClickListener(v -> {
            addToCart();
        });
    }

    private void displayProductDetails() {
        tvDetailName.setText(product.getName());
        tvDetailPrice.setText("Rp " + product.getPrice());

        tvDetailDescription.setText("Nikmati kelezatan dari " + product.getName() + " yang dibuat dengan bahan-bahan pilihan terbaik.");

        String imageUrl = product.getImage_url();
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            Picasso.get()
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(ivDetailImage);
        } else {
            ivDetailImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    private void addToCart() {
        if (product == null) return;

        StringRequest req = new StringRequest(Request.Method.POST, ApiURL.ADD_TO_CART,
                response -> {
                    Toast.makeText(ProductDetailActivity.this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(ProductDetailActivity.this, "Gagal menambahkan ke keranjang", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", "1");
                params.put("product_id", String.valueOf(product.getId()));
                params.put("quantity", "1");
                return params;
            }
        };

        ApiHandler.getInstance(this).add(req);
    }
}
