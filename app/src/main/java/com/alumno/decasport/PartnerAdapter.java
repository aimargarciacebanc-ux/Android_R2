package com.alumno.decasport;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class PartnerAdapter extends ListAdapter<Partner, PartnerAdapter.VH> {

    // Lo que pasa al pulsar un partner (abrir su ficha). Lo pone la Activity
    public interface OnPartnerPulsado { void alPulsar(Partner partner); }
    private OnPartnerPulsado alPulsar;

    public void setOnPartnerPulsado(OnPartnerPulsado listener) {
        this.alPulsar = listener;
    }

    public PartnerAdapter() {
        super(new DiffUtil.ItemCallback<Partner>() {
            @Override public boolean areItemsTheSame(@NonNull Partner a, @NonNull Partner b) {
                return a.id == b.id;
            }
            @Override public boolean areContentsTheSame(@NonNull Partner a, @NonNull Partner b) {
                return a.toString().equals(b.toString())
                        && java.util.Objects.equals(a.telefono, b.telefono)
                        && java.util.Objects.equals(a.email, b.email)
                        && java.util.Objects.equals(a.direccion, b.direccion);
            }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_partner, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Partner p = getItem(position);
        h.tvNombre.setText(p.nombre);
        h.tvDetalle.setText(p.telefono + " · " + p.email + "\n" + p.direccion);
        h.itemView.setOnClickListener(v -> {
            if (alPulsar != null) alPulsar.alPulsar(p);
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNombre, tvDetalle;
        VH(View v) {
            super(v);
            tvNombre = v.findViewById(R.id.tvNombre);
            tvDetalle = v.findViewById(R.id.tvDetalle);
        }
    }
}