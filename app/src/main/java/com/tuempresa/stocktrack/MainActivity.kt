package com.tuempresa.stocktrack

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tuempresa.stocktrack.ui.theme.StockTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StockTrackTheme {
                StockTrackApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockTrackApp() {

    val db = Firebase.firestore

    // STATE
    var productos by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    var nombre by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }

    // LEER FIRESTORE
    fun cargarProductos() {
        db.collection("productos")
            .get()
            .addOnSuccessListener { result ->
                val lista = result.map { doc ->
                    doc.data + mapOf("id" to doc.id)   // AÑADE ID DEL DOCUMENTO
                }
                productos = lista
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error al leer documentos", e)
            }
    }

    // Cargar productos al iniciar
    LaunchedEffect(Unit) {
        cargarProductos()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("StockTrack") }) }
    ) { padding ->

        Column(modifier = Modifier.padding(padding).padding(12.dp)) {

            // -----------------------------
            //  FORMULARIO AGREGAR PRODUCTO
            // -----------------------------
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sku,
                onValueChange = { sku = it },
                label = { Text("SKU") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            Button(
                onClick = {
                    if (nombre.isNotEmpty() && sku.isNotEmpty() && cantidad.isNotEmpty()) {

                        val nuevo = hashMapOf(
                            "nombre" to nombre,
                            "sku" to sku,
                            "cantidad" to cantidad.toInt()
                        )

                        db.collection("productos")
                            .add(nuevo)
                            .addOnSuccessListener {
                                Log.d("Firestore", "Producto agregado")
                                cargarProductos()  // ACTUALIZA LISTA
                            }
                            .addOnFailureListener {
                                Log.w("Firestore", "Error al agregar", it)
                            }

                        nombre = ""
                        sku = ""
                        cantidad = ""
                    }
                },
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Agregar Producto")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // -----------------------------
            //  LISTA DE PRODUCTOS
            // -----------------------------
            LazyColumn {
                items(productos) { producto ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp)
                    ) {
                        Column(Modifier.padding(10.dp)) {

                            Text("Nombre: ${producto["nombre"]}")
                            Text("SKU: ${producto["sku"]}")
                            Text("Cantidad: ${producto["cantidad"]}")

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                // ELIMINAR
                                Button(onClick = {
                                    val id = producto["id"].toString()

                                    db.collection("productos")
                                        .document(id)
                                        .delete()
                                        .addOnSuccessListener {
                                            Log.d("Firestore", "Eliminado")
                                            cargarProductos()
                                        }
                                }) {
                                    Text("Eliminar")
                                }

                                // EDITAR +1
                                Button(onClick = {
                                    val id = producto["id"].toString()
                                    val nuevaCantidad =
                                        ((producto["cantidad"] as Number).toInt()) + 1

                                    db.collection("productos")
                                        .document(id)
                                        .update("cantidad", nuevaCantidad)
                                        .addOnSuccessListener {
                                            Log.d("Firestore", "Actualizado")
                                            cargarProductos()
                                        }
                                }) {
                                    Text("Editar +1")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
