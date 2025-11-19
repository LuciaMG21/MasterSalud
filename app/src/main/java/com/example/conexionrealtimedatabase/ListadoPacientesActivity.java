package com.example.conexionrealtimedatabase;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class ListadoPacientesActivity extends AppCompatActivity {

    // RecyclerView donde se muestran los pacientes
    private RecyclerView rvPacientes;
    // Adaptador que conecta la lista de pacientes con el RecyclerView
    private PacienteAdapter adapter;
    // Lista que almacena los pacientes obtenidos de Firebase
    private ArrayList<Paciente> lista = new ArrayList<>();
    // Referencia a la rama "pacientes" en Firebase
    private DatabaseReference refPacientes;
    // Listener para detectar cambios en tiempo real en Firebase
    private ChildEventListener cel;
    // Barra de progreso para indicar que se están cargando los datos
    private ProgressBar progressBar;
    // Paciente seleccionado por el usuario en la lista
    private Paciente pacienteSeleccionado;

    // Botones para actualizar o borrar el paciente seleccionado
    private Button btnActualizar, btnBorrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado_pacientes);

        // Obtenemos referencias a las vistas del layout
        rvPacientes = findViewById(R.id.rvPacientes);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE); // Mostramos la barra de carga mientras se cargan los datos

        btnActualizar = findViewById(R.id.btnActualizar);
        btnBorrar = findViewById(R.id.btnBorrar);

        // Configuración del RecyclerView
        adapter = new PacienteAdapter(lista); // Creamos el adaptador con la lista de pacientes
        rvPacientes.setLayoutManager(new LinearLayoutManager(this)); // Layout vertical
        rvPacientes.setAdapter(adapter); // Asignamos el adaptador al RecyclerView

        // Configuramos el click en cada item del RecyclerView
        adapter.setOnItemClickListener(paciente -> {
            pacienteSeleccionado = paciente; // Guardamos el paciente seleccionado
            Toast.makeText(this, "Seleccionado: " + paciente.getNombre(), Toast.LENGTH_SHORT).show();
        });

        // Configuramos el botón de actualizar
        btnActualizar.setOnClickListener(v -> {
            if (pacienteSeleccionado != null) {
                // Abrimos BuscaActivity para modificar el paciente seleccionado
                Intent intent = new Intent(ListadoPacientesActivity.this, BuscaActivity.class);
                // Pasamos el nuhsa del paciente a la otra activity
                intent.putExtra(Constantes.nuhsa, pacienteSeleccionado.getNuhsa());
                startActivity(intent);
            } else {
                // Si no hay paciente seleccionado, mostramos un mensaje
                Toast.makeText(this, "Selecciona un paciente primero", Toast.LENGTH_SHORT).show();
            }
        });

        // Configuramos el botón de borrar paciente
        btnBorrar.setOnClickListener(v -> {
            if (pacienteSeleccionado != null) {
                // Eliminamos el paciente de Firebase
                refPacientes.child(pacienteSeleccionado.getNuhsa()).removeValue();
                Toast.makeText(this, "Paciente borrado", Toast.LENGTH_SHORT).show();
                pacienteSeleccionado = null; // Limpiamos la selección
            } else {
                // Si no hay paciente seleccionado, mostramos un mensaje
                Toast.makeText(this, "Selecciona un paciente primero", Toast.LENGTH_SHORT).show();
            }
        });

        // Obtenemos la referencia a la rama "pacientes" de Firebase
        refPacientes = FirebaseDatabase.getInstance().getReference(Constantes.pacientes);

        // Creamos el listener para escuchar cambios en tiempo real en Firebase
        cel = new ChildEventListener() {
            // Cuando se añade un nuevo paciente
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Paciente p = snapshot.getValue(Paciente.class);
                if (p != null) {
                    adapter.addPaciente(p); // Lo añadimos al adaptador
                    progressBar.setVisibility(View.GONE); // Ocultamos la barra de progreso
                }
            }

            // Cuando se modifica un paciente existente
            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Paciente p = snapshot.getValue(Paciente.class);
                if (p != null) {
                    adapter.updatePacienteByNuhsa(p); // Actualizamos los datos del paciente en la lista
                }
            }

            // Cuando se elimina un paciente
            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                Paciente p = snapshot.getValue(Paciente.class);
                if (p != null) {
                    adapter.removePacienteByNuhsa(p.getNuhsa()); // Eliminamos del adaptador
                    // Si el paciente borrado estaba seleccionado, limpiamos la selección
                    if (pacienteSeleccionado != null && pacienteSeleccionado.getNuhsa().equals(p.getNuhsa())) {
                        pacienteSeleccionado = null;
                    }
                }
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                // No necesitamos manejar este caso
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Se llama si ocurre algún error al leer de Firebase
                Log.w("Firebase", "ListadoPacientesActivity:onCancelled", error.toException());
            }
        };

        // Asociamos el listener a la referencia de Firebase
        refPacientes.addChildEventListener(cel);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Eliminamos el listener de Firebase cuando la activity se destruye
        if (refPacientes != null && cel != null) {
            refPacientes.removeEventListener(cel);
        }
    }

    // Método asignado al botón "Volver a página principal"
    public void volverAMainActivity(View view) {
        Intent intent = new Intent(ListadoPacientesActivity.this, MainActivity.class);
        startActivity(intent);
    }
}
