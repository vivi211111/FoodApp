package com.example.evaniauts.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.evaniauts.CartActivity;
import com.example.evaniauts.R;
import com.example.evaniauts.model.CartItem;
import com.example.evaniauts.network.ApiHandler;
import com.example.evaniauts.network.ApiURL;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartList;

    public CartAdapter(Context context, List<CartItem> cartList) {
        this.context = context;
        this.cartList = cartList;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartList.get(position);

        holder.tvName.setText(item.getName());
        holder.tvQty.setText("x" + item.getQuantity());
        holder.tvPrice.setText("Rp " + item.getPrice());
        Picasso.get().load(item.getImage_url()).into(holder.ivImage);

        holder.btnDelete.setOnClickListener(v -> {
            int cartId = item.getId();
            String url = ApiURL.DELETE_CART + "?cart_id=" + cartId;

            StringRequest req = new StringRequest(Request.Method.GET, url,
                    response -> {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (obj.optString("status").equals("success")) {

                                cartList.remove(position);
                                notifyItemRemoved(position);

                                double newTotal = 0;
                                for (CartItem i : cartList) {
                                    newTotal += i.getPrice() * i.getQuantity();
                                }

                                if (context instanceof CartActivity) {
                                    ((CartActivity) context).updateTotal(newTotal);
                                }

                                Toast.makeText(context, "Produk dihapus", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Gagal hapus di server", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Error parsing server", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(context, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            );

            ApiHandler.getInstance(context).add(req);
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvQty;
        ImageView ivImage, btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQty = itemView.findViewById(R.id.tvQty);
            ivImage = itemView.findViewById(R.id.ivImage);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
