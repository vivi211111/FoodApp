package com.example.evaniauts;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView; // <-- Pastikan import ini benar

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.evaniauts.adapter.ProductAdapter;
import com.example.evaniauts.model.Product;
import com.example.evaniauts.network.ApiHandler;
import com.example.evaniauts.network.ApiURL;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ProductAdapter adapter;
    List<Product> productList = new ArrayList<>();
    List<Product> filteredList = new ArrayList<>();
    ImageView ivCart;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        recyclerView = findViewById(R.id.foodRecycler);
        ivCart = findViewById(R.id.cartBtn);
        searchView = findViewById(R.id.searchView);

        int spanCount = 2;
        recyclerView.setLayoutManager(new GridLayoutManager(this, spanCount));

        customizeSearchView();

        adapter = new ProductAdapter(this, filteredList);
        recyclerView.setAdapter(adapter);

        ivCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));

        loadProducts();

        setupSearch();

        searchView.clearFocus();
    }

    private void customizeSearchView() {
        int id = getResources().getIdentifier("search_src_text", "id", getPackageName());
        if (id != 0) {
            TextView searchText = searchView.findViewById(id);
            if (searchText != null) {
                searchText.setTextColor(Color.parseColor("#333333"));
                searchText.setHintTextColor(Color.parseColor("#999999"));
            }
        }
    }

    private void loadProducts() {
        StringRequest req = new StringRequest(Request.Method.GET, ApiURL.PRODUCTS,
                response -> {
                    try {
                        if (response == null || response.trim().isEmpty()) {
                            Toast.makeText(this, "Server tidak merespon", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        JSONArray arr = new JSONArray(response);
                        productList.clear();

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            int id = o.optInt("id", 0);
                            String name = o.optString("name", "Tanpa Nama");
                            double price = o.optDouble("price", 0.0);
                            String imageUrl = o.optString("image_url", "");
                            imageUrl = imageUrl.replace("10.0.2.2", "192.168.1.14");
                            productList.add(new Product(id, name, price, imageUrl));
                        }

                        filteredList.clear();

                        filteredList.addAll(productList);
                        adapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memuat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show();
                });

        ApiHandler.getInstance(this).add(req);
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                hideKeyboard(DashboardActivity.this);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return true;
            }
        });

        ImageView closeButton = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        if (closeButton != null) {
            closeButton.setOnClickListener(v -> {
                searchView.setQuery("", false);
                searchView.clearFocus();
            });
        }
    }

    private void filterProducts(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(productList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (Product p : productList) {
                if (p.getName().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(p);
                }
            }
        }
        if(adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        View view = activity.getCurrentFocus();
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
