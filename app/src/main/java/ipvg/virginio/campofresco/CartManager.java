package ipvg.virginio.campofresco;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    public static class CartItem {
        private final Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getSubtotal() {
            return product.getPrice() * quantity;
        }
    }

    private static CartManager instance;
    private final List<CartItem> items = new ArrayList<>();

    private CartManager() {
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void addProduct(Product product) {
        if (product == null) return;
        for (CartItem item : items) {
            if (item.getProduct().getName() != null &&
                    item.getProduct().getName().equals(product.getName())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        items.add(new CartItem(product, 1));
    }

    public void incrementQuantity(int position) {
        if (position >= 0 && position < items.size()) {
            CartItem item = items.get(position);
            item.setQuantity(item.getQuantity() + 1);
        }
    }

    public void decrementOrRemove(int position) {
        if (position >= 0 && position < items.size()) {
            CartItem item = items.get(position);
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
            } else {
                items.remove(position);
            }
        }
    }

    public double getTotal() {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void clearCart() {
        items.clear();
    }
}