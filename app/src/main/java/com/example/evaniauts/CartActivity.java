package com.example.evaniauts;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.evaniauts.adapter.CartAdapter;
import com.example.evaniauts.model.CartItem;
import com.example.evaniauts.network.ApiHandler;
import com.example.evaniauts.network.ApiURL;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView tvTotal;
    private Button btnCheckout;
    private List<CartItem> cartList = new ArrayList<>();
    private CartAdapter adapter;
    private double total = 0;
    private int user_id = 1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerCart = findViewById(R.id.recyclerCart);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);

        recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, cartList);
        recyclerCart.setAdapter(adapter);

        loadCart();

        btnCheckout.setOnClickListener(v -> checkout());
    }

    private void loadCart() {
        String url = ApiURL.GET_CART + "?user_id=" + user_id;

        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        if (response == null || response.isEmpty()) {
                            Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        JSONArray arr = new JSONArray(response);
                        cartList.clear();
                        total = 0;

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            int id = o.optInt("id", 0);
                            String name = o.optString("name", "Tidak diketahui");
                            double price = o.optDouble("price", 0);
                            int qty = o.optInt("quantity", 1);
                            String image = o.optString("image_url", "");

                            total += price * qty;
                            cartList.add(new CartItem(id, name, price, qty, image));
                        }

                        adapter.notifyDataSetChanged();
                        updateTotal(total);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal parsing data cart", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal memuat cart", Toast.LENGTH_SHORT).show());

        ApiHandler.getInstance(this).add(req);
    }

    public void updateTotal(double newTotal) {
        total = newTotal;
        tvTotal.setText("Total: Rp " + total);
    }

    private void checkout() {
        StringRequest req = new StringRequest(Request.Method.POST, ApiURL.CHECKOUT,
                response -> {
                    Toast.makeText(this, "Checkout berhasil!", Toast.LENGTH_SHORT).show();
                    cartList.clear();
                    adapter.notifyDataSetChanged();
                    updateTotal(0);
                },
                error -> Toast.makeText(this, "Checkout gagal", Toast.LENGTH_SHORT).show()) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("user_id", String.valueOf(user_id));
                return p;
            }
        };

        ApiHandler.getInstance(this).add(req);
    }
}
