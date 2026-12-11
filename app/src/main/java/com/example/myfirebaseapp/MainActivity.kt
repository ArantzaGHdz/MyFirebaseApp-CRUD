package com.example.myfirebaseapp

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myfirebaseapp.model.Persona
import com.example.myfirebaseapp.ui.theme.MyFirebaseAppTheme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirebaseAppTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var personasList by remember { mutableStateOf(listOf<Persona>()) }
    var selectedPersona by remember { mutableStateOf<Persona?>(null) }

    val context = LocalContext.current

    // Firebase Realtime Database reference
    val database = FirebaseDatabase.getInstance()
    val personasRef = database.getReference("personas")

    // Listen for data changes in Firebase Realtime Database
    DisposableEffect(Unit) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Persona>()
                for (childSnapshot in snapshot.children) {
                    val persona = childSnapshot.getValue(Persona::class.java)
                    if (persona != null) {
                        list.add(persona)
                    }
                }
                personasList = list
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle possible errors
            }
        }
        personasRef.addValueEventListener(listener)
        onDispose {
            personasRef.removeEventListener(listener)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("MyFirebaseApp") },
                actions = {
                    // Botón Añadir: guarda una nueva persona
                    IconButton(onClick = {
                        agregarPersona(
                            nombre = nombre,
                            apellidos = apellidos,
                            correo = correo,
                            password = password,
                            personasRef = personasRef,
                            context = context,
                            onSuccess = {
                                selectedPersona = null
                                nombre = ""
                                apellidos = ""
                                correo = ""
                                password = ""
                            }
                        )
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir")
                    }
                    // Botón Guardar: actualiza la persona seleccionada
                    IconButton(onClick = {
                        guardarPersona(
                            selectedPersona = selectedPersona,
                            nombre = nombre,
                            apellidos = apellidos,
                            correo = correo,
                            password = password,
                            personasRef = personasRef,
                            context = context,
                            onSuccess = {
                                selectedPersona = null
                                nombre = ""
                                apellidos = ""
                                correo = ""
                                password = ""
                            }
                        )
                    }) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Guardar")
                    }
                    // Botón Borrar: elimina la persona seleccionada (o limpia si no hay selección)
                    IconButton(onClick = {
                        if (selectedPersona != null) {
                            eliminarPersona(
                                selectedPersona = selectedPersona,
                                personasRef = personasRef,
                                context = context,
                                onSuccess = {
                                    selectedPersona = null
                                    nombre = ""
                                    apellidos = ""
                                    correo = ""
                                    password = ""
                                }
                            )
                        } else {
                            nombre = ""
                            apellidos = ""
                            correo = ""
                            password = ""
                            Toast.makeText(context, "Campos limpiados", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Borrar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = apellidos,
                onValueChange = { apellidos = it },
                label = { Text("Apellidos") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Lista de Personas (Selecciona para editar/eliminar)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .align(Alignment.CenterHorizontally)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(personasList) { persona ->
                    val isSelected = selectedPersona?.uid == persona.uid
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedPersona = persona
                                nombre = persona.nombre ?: ""
                                apellidos = persona.apellidos ?: ""
                                correo = persona.correo ?: ""
                                password = persona.password ?: ""
                            },
                        colors = if (isSelected) {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        } else {
                            CardDefaults.cardColors()
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Nombre: ${persona.nombre} ${persona.apellidos}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Correo: ${persona.correo}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Función para agregar una nueva Persona a Firebase Realtime Database.
 */
fun agregarPersona(
    nombre: String,
    apellidos: String,
    correo: String,
    password: String,
    personasRef: DatabaseReference,
    context: Context,
    onSuccess: () -> Unit
) {
    if (nombre.isNotBlank() && apellidos.isNotBlank() && correo.isNotBlank() && password.isNotBlank()) {
        val key = personasRef.push().key
        if (key != null) {
            val persona = Persona().apply {
                this.uid = key
                this.nombre = nombre
                this.apellidos = apellidos
                this.correo = correo
                this.password = password
            }
            personasRef.child(key).setValue(persona)
                .addOnSuccessListener {
                    Toast.makeText(context, "Agregado", Toast.LENGTH_SHORT).show()
                    onSuccess()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Error al agregar", Toast.LENGTH_SHORT).show()
                }
        }
    } else {
        Toast.makeText(context, "Rellena todos los campos de información", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Función para guardar/actualizar los cambios de una Persona existente en Firebase Realtime Database.
 */
fun guardarPersona(
    selectedPersona: Persona?,
    nombre: String,
    apellidos: String,
    correo: String,
    password: String,
    personasRef: DatabaseReference,
    context: Context,
    onSuccess: () -> Unit
) {
    if (selectedPersona != null && selectedPersona.uid != null) {
        if (nombre.isNotBlank() && apellidos.isNotBlank() && correo.isNotBlank() && password.isNotBlank()) {
            val updatedPersona = Persona().apply {
                this.uid = selectedPersona.uid
                this.nombre = nombre
                this.apellidos = apellidos
                this.correo = correo
                this.password = password
            }
            personasRef.child(selectedPersona.uid).setValue(updatedPersona)
                .addOnSuccessListener {
                    Toast.makeText(context, "Actualizado", Toast.LENGTH_SHORT).show()
                    onSuccess()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(context, "Rellena todos los campos para actualizar", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "Selecciona una persona de la lista para editar", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Función para eliminar una Persona de Firebase Realtime Database.
 */
fun eliminarPersona(
    selectedPersona: Persona?,
    personasRef: DatabaseReference,
    context: Context,
    onSuccess: () -> Unit
) {
    if (selectedPersona != null && selectedPersona.uid != null) {
        personasRef.child(selectedPersona.uid).removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Eliminado", Toast.LENGTH_SHORT).show()
                onSuccess()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Error al eliminar", Toast.LENGTH_SHORT).show()
            }
    } else {
        Toast.makeText(context, "Selecciona una persona de la lista para eliminar", Toast.LENGTH_SHORT).show()
    }
}
