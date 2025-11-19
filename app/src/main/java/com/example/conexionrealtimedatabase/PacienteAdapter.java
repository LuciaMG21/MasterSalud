package com.example.conexionrealtimedatabase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/*
    Adapter que sirve como puente entre los datos (ArrayList<Paciente>) y el RecyclerView.
    Infla item_paciente.xml y asigna los valores de cada Paciente a los TextViews correspondientes.
*/
public class PacienteAdapter extends RecyclerView.Adapter<PacienteAdapter.PacienteViewHolder> {

    // Lista de pacientes a mostrar en el RecyclerView
    private ArrayList<Paciente> pacientes;

    // Listener para detectar clics en los items del RecyclerView
    private OnItemClickListener listener;

    /*
        Interfaz que permite que la Activity reciba notificaciones
        cuando un item del RecyclerView es seleccionado.
    */
    public interface OnItemClickListener {
        void onItemClick(Paciente paciente);
    }

    // Método para asignar el listener desde la Activity
    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    // Constructor: inicializa la lista, evita NullPointerException
    public PacienteAdapter(ArrayList<Paciente> pacientes) {
        this.pacientes = pacientes != null ? pacientes : new ArrayList<>();
    }

    /*
        ViewHolder: clase interna que mantiene referencias a los TextViews de cada item.
        Mejora el rendimiento evitando llamadas repetidas a findViewById.
        Cada ViewHolder representa un item visible del RecyclerView.
    */
    public static class PacienteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvApellidos, tvGrupo, tvNuhsa;

        public PacienteViewHolder(@NonNull View itemView, final OnItemClickListener listener) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreItem);
            tvApellidos = itemView.findViewById(R.id.tvApellidosItem);
            tvGrupo = itemView.findViewById(R.id.tvGrupoItem);
            tvNuhsa = itemView.findViewById(R.id.tvNuhsaItem);

            // Detecta clic en todo el item del RecyclerView
            itemView.setOnClickListener(v -> {
                // Comprueba que hay listener y que la posición es válida
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    // Llama al listener pasando el Paciente guardado en setTag
                    listener.onItemClick((Paciente) v.getTag());
                }
            });
        }
    }

    /*
        Se llama cuando RecyclerView necesita crear un nuevo ViewHolder.
        Inflamos item_paciente.xml y creamos el ViewHolder.
    */
    @NonNull
    @Override
    public PacienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_paciente, parent, false);
        return new PacienteViewHolder(view, listener);
    }

    /*
        Se llama cada vez que un item entra en pantalla o se recicla.
        Asignamos los valores del Paciente a los TextViews.
        Guardamos el objeto Paciente en itemView.setTag para poder usarlo en el clic.
    */
    @Override
    public void onBindViewHolder(@NonNull PacienteViewHolder holder, int position) {
        Paciente paciente = pacientes.get(position);
        // Asignamos valores a los TextViews, evitando nulls
        holder.tvNombre.setText(paciente.getNombre() != null ? paciente.getNombre() : "");
        holder.tvApellidos.setText(paciente.getApellidos() != null ? paciente.getApellidos() : "");
        holder.tvGrupo.setText(paciente.getGrupoSanguineo() != null ? paciente.getGrupoSanguineo() : "");
        holder.tvNuhsa.setText(paciente.getNuhsa() != null ? paciente.getNuhsa() : "");

        // Guardamos el paciente en la vista para recuperarlo en el clic
        holder.itemView.setTag(paciente);
    }

    /*
        Devuelve el número total de items que debe mostrar el RecyclerView.
    */
    @Override
    public int getItemCount() {
        return pacientes.size();
    }

    /*
        Añade un nuevo paciente a la lista y notifica al RecyclerView
        para que actualice solo el nuevo item.
    */
    public void addPaciente(Paciente paciente) {
        pacientes.add(paciente);
        notifyItemInserted(pacientes.size() - 1); // Refresca solo la última posición
    }

    /*
        Actualiza un paciente existente buscando por nuhsa.
        Notifica al RecyclerView para que refresque solo el item modificado.
    */
    public void updatePacienteByNuhsa(Paciente paciente) {
        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getNuhsa().equals(paciente.getNuhsa())) {
                pacientes.set(i, paciente);
                notifyItemChanged(i); // Refresca solo la posición modificada
                return;
            }
        }
    }

    /*
        Elimina un paciente buscando por nuhsa.
        Notifica al RecyclerView para que elimine solo el item correspondiente.
    */
    public void removePacienteByNuhsa(String nuhsa) {
        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getNuhsa().equals(nuhsa)) {
                pacientes.remove(i);
                notifyItemRemoved(i); // Refresca solo la posición eliminada
                return;
            }
        }
    }
}
