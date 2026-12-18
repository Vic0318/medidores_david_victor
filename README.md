# Medidores SQLite

Esta app la hicimos en Android Studio con Kotlin y XML. Sirve para registrar los medidores de agua de Loja y guardarlos en el celular con SQLite, o sea sin internet y sin Firebase.

## ¿Qué hace?

Básicamente tiene un formulario donde se llena:

- **Cod. Medidor**: el código del medidor, por ejemplo 007
- **# Medidor**: el número que viene en el medidor, por ejemplo 35G
- **Barrio**
- **Latitud** y **Longitud**: se pueden escribir a mano o con el botón del GPS

Al darle a **Guardar**, el registro se guarda en la base de datos y aparece abajo en la lista con su **código** y su **fecha**. La fecha no se escribe, se pone sola con el día en que se guardó.

Además:
- Si tocas un registro, te muestra todos sus datos.
- Si lo mantienes presionado, te pregunta si quieres borrarlo.
- Si giras el celular, el formulario queda a la izquierda y la lista a la derecha, como lo dibujó el profe en la pizarra.

## ¿Cómo está hecha?

Por encimita, el proyecto tiene 4 archivos de Kotlin:

| Archivo | Qué hace |
|---|---|
| `Lectura.kt` | Es el modelo, o sea cómo es un registro (código, número, barrio, latitud, longitud y fecha) |
| `DbHelper.kt` | Es el que maneja SQLite: crea la tabla y tiene las funciones para guardar, listar y eliminar |
| `LecturaAdapter.kt` | Arma cada fila de la lista (RecyclerView) |
| `MainActivity.kt` | Es la pantalla: valida que no haya campos vacíos, guarda, carga la lista y usa el GPS |

Y los diseños están en `res/layout` (XML).

## La tabla

Solo es una tabla llamada `lecturas`:

```sql
CREATE TABLE lecturas (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  codigo_medidor TEXT,
  numero_medidor TEXT,
  barrio TEXT,
  latitud REAL,
  longitud REAL,
  fecha TEXT
)
```

La fecha se guarda como texto (`2026-12-12 09:15:00`) porque SQLite no tiene un tipo fecha, y así se puede ordenar de la más nueva a la más vieja. En la lista se muestra corta: `12/12/26`.

## Datos de prueba

Para que no salga vacía, la app ya trae **10 registros de ejemplo** de distintos barrios de Loja y con fechas diferentes (entre noviembre y diciembre de 2026). El medidor 007 aparece dos veces a propósito, para ver que un mismo medidor puede tener varios registros en distintos días.

Estos datos se meten solos cuando se crea la base de datos (en `DbHelper`).

## ¿Cómo correrla?

1. Abrir la carpeta del proyecto en Android Studio.
2. Esperar a que termine el Gradle Sync.
3. Escoger un emulador y darle a ▶️ Run.

Si quieres ver la base de datos por dentro, con la app abierta ve a **App Inspection → Database Inspector**.
