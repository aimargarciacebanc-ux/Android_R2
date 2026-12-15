/**
 * Adapter de solo lectura para la pantalla de resumen: pinta cada línea del pedido
 * (código, nombre, cantidad, precio y subtotal) sin botones de edición.
 * Autor: Hugo Rayo (Reto 2)
 */
package com.alumno.decasport;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Locale;

public class ResumenAdapter extends ArrayAdapter<LineaPedido> {

    private final LayoutInflater inflater;

    public ResumenAdapter(Context context, List<LineaPedido> lineas) {
        super(context, 0, lineas);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_resumen_linea, parent, false);
            holder = new ViewHolder();
            holder.txtCodigo = convertView.findViewById(R.id.txtCodigo);
            holder.txtNombre = convertView.findViewById(R.id.txtNombre);
            holder.txtCantidad = convertView.findViewById(R.id.txtCantidad);
            holder.txtPrecio = convertView.findViewById(R.id.txtPrecio);
            holder.txtSubtotal = convertView.findViewById(R.id.txtSubtotal);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        LineaPedido linea = getItem(position);
        if (linea == null) return convertView;

        holder.txtNombre.setText(linea.getProducto().getNombre());
        holder.txtCodigo.setText(linea.getProducto().getCodigo());
        holder.txtCantidad.setText(String.valueOf(linea.getCantidad()));
        holder.txtPrecio.setText(String.format(Locale.getDefault(), "%.2f €", linea.getProducto().getPrecio()));
        holder.txtSubtotal.setText(String.format(Locale.getDefault(), "%.2f €", linea.getSubtotal()));

        return convertView;
    }

    // Evita hacer findViewById repetido en cada scroll de la lista
    static class ViewHolder {
        TextView txtCodigo, txtNombre, txtCantidad, txtPrecio, txtSubtotal;
    }
}