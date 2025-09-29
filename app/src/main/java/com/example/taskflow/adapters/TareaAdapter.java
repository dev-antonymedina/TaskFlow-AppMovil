package com.example.taskflow.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskflow.EditarTareaActivity;
import com.example.taskflow.R;
import com.example.taskflow.models.Tarea;
import com.example.taskflow.utils.TareaDB;

import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private List<Tarea> listaTareas;
    private Context context;
    private boolean mostrarEditar; // 👈 Flag para mostrar/ocultar botón editar

    public TareaAdapter(List<Tarea> listaTareas, Context context, boolean mostrarEditar) {
        this.listaTareas = listaTareas;
        this.context = context;
        this.mostrarEditar = mostrarEditar;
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

        // limpiar listener previo
        holder.chkCompletada.setOnCheckedChangeListener(null);
        holder.chkCompletada.setChecked(tarea.isCompletada());

        // ✅ Manejo del checkbox
        holder.chkCompletada.setOnCheckedChangeListener((buttonView, isChecked) -> {
            tarea.setCompletada(isChecked);

            new Thread(() -> {
                TareaDB.getDatabase(context).tareaDao().actualizarTarea(tarea);

                ((Activity) context).runOnUiThread(() -> {
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        if ((mostrarEditar && isChecked) || (!mostrarEditar && !isChecked)) {
                            // 👆 en Home: si se marca -> quitar
                            // 👆 en Completadas: si se desmarca -> quitar
                            listaTareas.remove(pos);
                            notifyItemRemoved(pos);
                        } else {
                            notifyItemChanged(pos);
                        }
                    }
                });
            }).start();
        });

        // ✅ Mostrar/ocultar botón editar
        if (mostrarEditar) {
            holder.btnEditar.setVisibility(View.VISIBLE);
            holder.btnEditar.setOnClickListener(v -> {
                Intent intent = new Intent(context, EditarTareaActivity.class);
                intent.putExtra("tarea_id", tarea.getId());
                context.startActivity(intent);
            });
        } else {
            holder.btnEditar.setVisibility(View.GONE);
        }

        // ✅ Botón eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            new Thread(() -> {
                TareaDB.getDatabase(context).tareaDao().eliminarTarea(tarea);

                ((Activity) context).runOnUiThread(() -> {
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listaTareas.remove(pos);
                        notifyItemRemoved(pos);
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
        Button btnEditar, btnEliminar;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtDescripcion = itemView.findViewById(R.id.txtDescripcion);
            chkCompletada = itemView.findViewById(R.id.chkCompletada);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
