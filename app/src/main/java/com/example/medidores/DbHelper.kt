package com.example.medidores

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Crea la base de datos SQLite y tiene las operaciones CRUD. */
class DbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NOMBRE, null, DB_VERSION) {

    companion object {
        private const val DB_NOMBRE = "medidores.db"
        private const val DB_VERSION = 2 // subir la versión vuelve a crear la tabla con los datos de ejemplo

        const val TABLA = "lecturas"
        const val COL_ID = "id"
        const val COL_CODIGO = "codigo_medidor"
        const val COL_NUMERO = "numero_medidor"
        const val COL_BARRIO = "barrio"
        const val COL_LAT = "latitud"
        const val COL_LNG = "longitud"
        const val COL_FECHA = "fecha"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA (
                $COL_ID     INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CODIGO TEXT NOT NULL,
                $COL_NUMERO TEXT NOT NULL,
                $COL_BARRIO TEXT NOT NULL,
                $COL_LAT    REAL NOT NULL,
                $COL_LNG    REAL NOT NULL,
                $COL_FECHA  TEXT NOT NULL
            )
            """.trimIndent()
        )
        insertarDatosEjemplo(db)
    }

    /**
     * 10 registros de prueba de medidores de Loja, con fechas distintas.
     * Se insertan una sola vez, cuando se crea la base de datos.
     * (El 007 aparece dos veces: un mismo medidor puede tener varios registros.)
     */
    private fun insertarDatosEjemplo(db: SQLiteDatabase) {
        val datos = listOf(
            Lectura(codigoMedidor = "007", numeroMedidor = "35G", barrio = "San Sebastián", latitud = -4.003210, longitud = -79.201540, fecha = "2026-12-12 09:15:00"),
            Lectura(codigoMedidor = "007", numeroMedidor = "35G", barrio = "San Sebastián", latitud = -4.003210, longitud = -79.201540, fecha = "2026-12-11 10:40:00"),
            Lectura(codigoMedidor = "008", numeroMedidor = "36G", barrio = "El Valle", latitud = -3.981450, longitud = -79.198320, fecha = "2026-12-12 11:05:00"),
            Lectura(codigoMedidor = "009", numeroMedidor = "12A", barrio = "La Tebaida", latitud = -4.012870, longitud = -79.208910, fecha = "2026-12-10 08:30:00"),
            Lectura(codigoMedidor = "010", numeroMedidor = "48B", barrio = "Punzara", latitud = -4.024560, longitud = -79.212340, fecha = "2026-12-09 14:20:00"),
            Lectura(codigoMedidor = "011", numeroMedidor = "07C", barrio = "Época", latitud = -3.996780, longitud = -79.192110, fecha = "2026-12-05 16:45:00"),
            Lectura(codigoMedidor = "012", numeroMedidor = "21D", barrio = "Zamora Huayco", latitud = -4.006340, longitud = -79.188750, fecha = "2026-12-01 09:00:00"),
            Lectura(codigoMedidor = "013", numeroMedidor = "53E", barrio = "Jipiro", latitud = -3.976120, longitud = -79.203670, fecha = "2026-11-28 13:10:00"),
            Lectura(codigoMedidor = "014", numeroMedidor = "16F", barrio = "Sucre", latitud = -3.991240, longitud = -79.209580, fecha = "2026-11-20 10:25:00"),
            Lectura(codigoMedidor = "015", numeroMedidor = "29H", barrio = "Esteban Godoy", latitud = -3.968890, longitud = -79.207430, fecha = "2026-11-15 15:50:00")
        )
        datos.forEach { l ->
            db.insert(TABLA, null, ContentValues().apply {
                put(COL_CODIGO, l.codigoMedidor)
                put(COL_NUMERO, l.numeroMedidor)
                put(COL_BARRIO, l.barrio)
                put(COL_LAT, l.latitud)
                put(COL_LNG, l.longitud)
                put(COL_FECHA, l.fecha)
            })
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }

    /** Inserta y devuelve el id generado (-1 si falló). */
    fun insertar(l: Lectura): Long {
        val valores = ContentValues().apply {
            put(COL_CODIGO, l.codigoMedidor)
            put(COL_NUMERO, l.numeroMedidor)
            put(COL_BARRIO, l.barrio)
            put(COL_LAT, l.latitud)
            put(COL_LNG, l.longitud)
            put(COL_FECHA, l.fecha)
        }
        return writableDatabase.insert(TABLA, null, valores)
    }

    /** Todos los registros, del más reciente al más antiguo. */
    fun listar(): List<Lectura> {
        val lista = mutableListOf<Lectura>()
        val cursor = readableDatabase.query(
            TABLA, null, null, null, null, null, "$COL_FECHA DESC, $COL_ID DESC"
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                lista.add(
                    Lectura(
                        id = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        codigoMedidor = c.getString(c.getColumnIndexOrThrow(COL_CODIGO)),
                        numeroMedidor = c.getString(c.getColumnIndexOrThrow(COL_NUMERO)),
                        barrio = c.getString(c.getColumnIndexOrThrow(COL_BARRIO)),
                        latitud = c.getDouble(c.getColumnIndexOrThrow(COL_LAT)),
                        longitud = c.getDouble(c.getColumnIndexOrThrow(COL_LNG)),
                        fecha = c.getString(c.getColumnIndexOrThrow(COL_FECHA))
                    )
                )
            }
        }
        return lista
    }

    fun eliminar(id: Long): Int =
        writableDatabase.delete(TABLA, "$COL_ID = ?", arrayOf(id.toString()))
}
