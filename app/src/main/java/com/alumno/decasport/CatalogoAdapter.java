/**
 * Adaptador de la lista del catálogo: pinta cada producto con su foto,
 * su nombre, su precio y su stock, usando el diseño item_catalogo.xml.
 * Autor: Aimar (Reto 2)
 */
package com.alumno.decasport;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Locale;

public class CatalogoAdapter extends ArrayAdapter<Producto> {

    private final LayoutInflater inflater;

    public CatalogoAdapter(Context context, List<Producto> productos) {
        super(context, 0, productos);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // Reutilizamos la fila si ya existe; si no, la creamos desde item_catalogo.xml
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_catalogo, parent, false);
        }

        ImageView imgFila = convertView.findViewById(R.id.imgFila);
        TextView txtNombreFila = convertView.findViewById(R.id.txtNombreFila);
        TextView txtDatosFila = convertView.findViewById(R.id.txtDatosFila);

        Producto p = getItem(position);
        if (p == null) {
            return convertView;
        }

        txtNombreFila.setText(p.getNombre());
        txtDatosFila.setText(String.format(Locale.getDefault(), "%.2f €", p.getPrecio())
                + " · Stock: " + p.getExistencias());

        // Foto: se busca en res/drawable por su nombre. Si no está, se pone el icono genérico
        int idImagen = 0;
        if (p.getImagen() != null) {
            idImagen = getContext().getResources().getIdentifier(
                    p.getImagen(), "drawable", getContext().getPackageName());
        }
        if (idImagen != 0) {
            imgFila.setImageResource(idImagen);
        } else {
            imgFila.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        return convertView;
    }
}