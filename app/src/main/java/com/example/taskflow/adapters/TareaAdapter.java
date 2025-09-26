package com.example.taskflow.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskflow.R;
import com.example.taskflow.models.Tarea;
import com.example.taskflow.utils.TareaDB;

import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private List<Tarea> listaTareas;
    private Context context;

    public TareaAdapter(List<Tarea> listaTareas, Context context) {
        this.listaTareas = listaTareas;
        this.context = context;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = listaTareas.get(position);

        holder.txtTitulo.setText(tarea.getTitulo());
        holder.txtDescripcion.setText(tarea.getDescripcion());

        // limpiar listener previo para que no dispare en reciclado
        holder.chkCompletada.setOnCheckedChangeListener(null);
        holder.chkCompletada.setChecked(tarea.isCompletada());

        // manejar cambios
        holder.chkCompletada.setOnCheckedChangeListener((buttonView, isChecked) -> {
            tarea.setCompletada(isChecked);

            new Thread(() -> {
                TareaDB.getDatabase(context).tareaDao().actualizarTarea(tarea);

                ((Activity) context).runOnUiThread(() -> {
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        if (isChecked) {
                            // si se marca como completada, se elimina de la lista actual
                            listaTareas.remove(pos);
                            notifyItemRemoved(pos);
                        } else {
                            // si se desmarca, solo actualizamos la vista
                            notifyItemChanged(pos);
                        }
                    }
                });
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return listaTareas == null ? 0 : listaTareas.size();
    }

    static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtDescripcion;
        CheckBox chkCompletada;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtDescripcion = itemView.findViewById(R.id.txtDescripcion);
            chkCompletada = itemView.findViewById(R.id.chkCompletada);
        }
    }
}
