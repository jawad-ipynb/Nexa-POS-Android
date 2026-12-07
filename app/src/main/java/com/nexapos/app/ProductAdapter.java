package com.nexapos.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ProductAdapter extends ArrayAdapter<Product> {
    public ProductAdapter(Context context, ArrayList<Product> products) {
        super(context, 0, products);
    }


    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_product, parent, false);
        }
        Product item = getItem(position);
        if (item == null) {
            return convertView;
        }

        TextView name = convertView.findViewById(R.id.rowProductName);
        TextView details = convertView.findViewById(R.id.rowProductDetails);
        TextView stock = convertView.findViewById(R.id.rowProductQty);
        name.setText(item.getName());
        String price = getContext().getString(R.string.money_format, item.getSalePrice());
        details.setText(getContext().getString(R.string.product_details_format, item.getCategory(), price));
        stock.setText(getContext().getString(R.string.product_quantity_format, item.getQuantity()));
        boolean low = item.getQuantity() < Stats.LOW_STOCK_LIMIT;
        stock.setTextColor(getContext().getColor(low ? R.color.danger : R.color.success));
        stock.setBackgroundResource(low ? R.drawable.bg_pill_low : R.drawable.bg_pill_ok);
        return convertView;
    }
}
