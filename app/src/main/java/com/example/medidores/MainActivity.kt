package com.example.medidores

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.location.LocationListenerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Pantalla única: formulario del medidor (izquierda/arriba) y lista Código/Fecha (derecha/abajo).
class MainActivity : AppCompatActivity() {

    private lateinit var db: DbHelper
    private lateinit var adapter: LecturaAdapter

    private lateinit var etCodigo: TextInputEditText
    private lateinit var etNumero: TextInputEditText
    private lateinit var etBarrio: TextInputEditText
    private lateinit var etLatitud: TextInputEditText
    private lateinit var etLongitud: TextInputEditText
    private lateinit var tvVacio: TextView
    private lateinit var btnUbicacion: Button

    // GPS
    private lateinit var gps: LocationManager
    private val escuchaGps = LocationListenerCompat { ubicacion -> ponerUbicacion(ubicacion) }

    // Respuesta de la ventana de permiso de ubicación
    private val pedirPermiso = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuesta ->
        if (respuesta.values.any { it }) buscarUbicacion()
        else Toast.makeText(this, "Sin permiso de ubicación", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val b = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }

        db = DbHelper(this)
        gps = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        etCodigo = findViewById(R.id.etCodigo)
        etNumero = findViewById(R.id.etNumero)
        etBarrio = findViewById(R.id.etBarrio)
        etLatitud = findViewById(R.id.etLatitud)
        etLongitud = findViewById(R.id.etLongitud)
        tvVacio = findViewById(R.id.tvVacio)
        btnUbicacion = findViewById(R.id.btnUbicacion)

        adapter = LecturaAdapter(emptyList(), ::verDetalle, ::confirmarEliminar)
        findViewById<RecyclerView>(R.id.rvLecturas).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        findViewById<Button>(R.id.btnGuardar).setOnClickListener { guardar() }
        btnUbicacion.setOnClickListener {
            if (tienePermiso()) buscarUbicacion()
            else pedirPermiso.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }

        cargarLista()
    }

    // ---------------- SQLite ----------------

    private fun guardar() {
        val codigo = etCodigo.text.toString().trim()
        val numero = etNumero.text.toString().trim().uppercase()
        val barrio = etBarrio.text.toString().trim()
        val lat = etLatitud.text.toString().trim().replace(',', '.').toDoubleOrNull()
        val lng = etLongitud.text.toString().trim().replace(',', '.').toDoubleOrNull()

        // Validaciones: nada vacío y coordenadas en rango
        var ok = true
        if (codigo.isEmpty()) { etCodigo.error = "Obligatorio"; ok = false }
        if (numero.isEmpty()) { etNumero.error = "Obligatorio"; ok = false }
        if (barrio.isEmpty()) { etBarrio.error = "Obligatorio"; ok = false }
        if (lat == null || lat !in -90.0..90.0) { etLatitud.error = "Entre -90 y 90"; ok = false }
        if (lng == null || lng !in -180.0..180.0) { etLongitud.error = "Entre -180 y 180"; ok = false }
        if (!ok || lat == null || lng == null) return

        // La fecha se pone sola al guardar
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val id = db.insertar(
            Lectura(
                codigoMedidor = codigo,
                numeroMedidor = numero,
                barrio = barrio,
                latitud = lat,
                longitud = lng,
                fecha = fecha
            )
        )

        if (id == -1L) {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Registro guardado", Toast.LENGTH_SHORT).show()
        limpiar()
        cargarLista()
    }

    private fun limpiar() {
        listOf(etCodigo, etNumero, etBarrio, etLatitud, etLongitud).forEach {
            it.text?.clear()
            it.error = null
        }
        etCodigo.requestFocus()
    }

    private fun cargarLista() {
        val lista = db.listar()
        adapter.actualizar(lista)
        tvVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun verDetalle(l: Lectura) {
        AlertDialog.Builder(this)
            .setTitle("Medidor ${l.codigoMedidor}")
            .setMessage(
                "# Medidor: ${l.numeroMedidor}\n" +
                "Barrio: ${l.barrio}\n" +
                "Latitud: ${l.latitud}\n" +
                "Longitud: ${l.longitud}\n" +
                "Fecha: ${l.fecha}"
            )
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun confirmarEliminar(l: Lectura) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar registro")
            .setMessage("¿Eliminar el medidor ${l.codigoMedidor} del ${LecturaAdapter.fechaCorta(l.fecha)}?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                db.eliminar(l.id)
                cargarLista()
            }
            .show()
    }

    // ---------------- GPS ----------------

    private fun tienePermiso(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // se revisa con tienePermiso()
    private fun buscarUbicacion() {
        if (!tienePermiso()) return
        val proveedores = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { gps.isProviderEnabled(it) }
        if (proveedores.isEmpty()) {
            Toast.makeText(this, "Activa la ubicación del teléfono", Toast.LENGTH_SHORT).show()
            return
        }

        // 1) Si ya hay una ubicación reciente guardada, se usa de una vez
        proveedores.mapNotNull { gps.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
            ?.let { ponerUbicacion(it) }

        // 2) Se pide una lectura nueva; al llegar, se llena y se apaga el GPS
        btnUbicacion.isEnabled = false
        btnUbicacion.text = "Buscando ubicación..."
        proveedores.forEach { gps.requestLocationUpdates(it, 1000L, 0f, escuchaGps) }
    }

    private fun ponerUbicacion(u: Location) {
        etLatitud.setText(String.format(Locale.US, "%.6f", u.latitude))
        etLongitud.setText(String.format(Locale.US, "%.6f", u.longitude))
        etLatitud.error = null
        etLongitud.error = null
        detenerGps()
    }

    private fun detenerGps() {
        gps.removeUpdates(escuchaGps)
        btnUbicacion.isEnabled = true
        btnUbicacion.text = "Usar mi ubicación (GPS)"
    }

    override fun onPause() {
        super.onPause()
        detenerGps() // no gastar batería con la app en segundo plano
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
