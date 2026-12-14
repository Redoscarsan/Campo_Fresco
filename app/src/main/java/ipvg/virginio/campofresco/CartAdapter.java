package ipvg.virginio.campofresco;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartChangeListener {
        void onCartUpdated();
    }

    private final List<CartManager.CartItem> items;
    private final OnCartChangeListener listener;

    public CartAdapter(List<CartManager.CartItem> items, OnCartChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart_product, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartManager.CartItem item = items.get(position);
        Product product = item.getProduct();

        holder.tvName.setText(product.getName() != null ? product.getName() : "");
        holder.tvQty.setText(String.valueOf(item.getQuantity()));
        holder.tvSubtotal.setText(String.format(Locale.getDefault(), "Subtotal: $%.0f", item.getSubtotal()));

        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .centerCrop()
                .into(holder.ivImage);

        holder.btnPlus.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                CartManager.getInstance().incrementQuantity(adapterPos);
                notifyItemChanged(adapterPos);
                if (listener != null) listener.onCartUpdated();
            }
        });

        holder.btnMinus.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                CartManager.getInstance().decrementOrRemove(adapterPos);
                notifyDataSetChanged();
                if (listener != null) listener.onCartUpdated();
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvSubtotal, tvQty;
        Button btnPlus, btnMinus;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_cart_img);
            tvName = itemView.findViewById(R.id.tv_cart_product_name);
            tvSubtotal = itemView.findViewById(R.id.tv_cart_subtotal);
            tvQty = itemView.findViewById(R.id.tv_cart_qty);
            btnPlus = itemView.findViewById(R.id.btn_plus);
            btnMinus = itemView.findViewById(R.id.btn_minus);
        }
    }
}