/**
 * Adapter de la lista de selección: pinta cada producto con su selector de cantidad
 * y respeta el stock disponible (existencias). Avisa a la Activity cuando cambia algo
 * para que recalcule el total.
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PedidoAdapter extends ArrayAdapter<Producto> {

    // La Activity implementa esto para enterarse cuando cambia una cantidad
    public interface OnCantidadChangedListener {
        void onCantidadChanged();
    }

    private final Map<String, Integer> cantidades; // codigo del producto -> cantidad elegida
    private final OnCantidadChangedListener listener;
    private final LayoutInflater inflater;

    public PedidoAdapter(Context context, List<Producto> productos,
                         Map<String, Integer> cantidades, OnCantidadChangedListener listener) {
        super(context, 0, productos);
        this.cantidades = cantidades;
        this.listener = listener;
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_pedido, parent, false);
            holder = new ViewHolder();
            holder.imgProducto = convertView.findViewById(R.id.imgProducto);
            holder.txtNombre = convertView.findViewById(R.id.txtNombre);
            holder.txtPrecio = convertView.findViewById(R.id.txtPrecio);
            holder.txtCantidad = convertView.findViewById(R.id.txtCantidad);
            holder.btnMas = convertView.findViewById(R.id.btnMas);
            holder.btnMenos = convertView.findViewById(R.id.btnMenos);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Producto producto = getItem(position);
        if (producto == null) return convertView;

        // Foto: se busca en res/drawable por su nombre, como en el catálogo
        int idImagen = 0;
        if (producto.getImagen() != null) {
            idImagen = getContext().getResources().getIdentifier(
                    producto.getImagen(), "drawable", getContext().getPackageName());
        }
        holder.imgProducto.setImageResource(idImagen != 0 ? idImagen : android.R.drawable.ic_menu_gallery);

        holder.txtNombre.setText(producto.getNombre());
        holder.txtPrecio.setText(String.format(Locale.getDefault(), "%.2f €", producto.getPrecio()));

        int cantidadActual = cantidades.getOrDefault(producto.getCodigo(), 0);
        holder.txtCantidad.setText(String.valueOf(cantidadActual));

        // "+" solo deja avanzar hasta el stock disponible (existencias)
        holder.btnMas.setOnClickListener(v -> {
            int actual = cantidades.getOrDefault(producto.getCodigo(), 0);
            if (actual < producto.getExistencias()) {
                cantidades.put(producto.getCodigo(), actual + 1);
                holder.txtCantidad.setText(String.valueOf(actual + 1));
                if (listener != null) listener.onCantidadChanged();
            } else {
                Toast.makeText(getContext(), R.string.sin_stock, Toast.LENGTH_SHORT).show();
            }
        });

        // "-" nunca baja de 0
        holder.btnMenos.setOnClickListener(v -> {
            int actual = cantidades.getOrDefault(producto.getCodigo(), 0);
            if (actual > 0) {
                cantidades.put(producto.getCodigo(), actual - 1);
                holder.txtCantidad.setText(String.valueOf(actual - 1));
                if (listener != null) listener.onCantidadChanged();
            }
        });

        return convertView;
    }

    // Evita hacer findViewById repetido en cada scroll de la lista
    static class ViewHolder {
        ImageView imgProducto;
        TextView txtNombre, txtPrecio, txtCantidad;
        ImageButton btnMas, btnMenos;
    }
}