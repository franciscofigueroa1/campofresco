package cl.francisco.campofresco.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import cl.francisco.campofresco.security.SeguridadUtils;

/**
 * Base de datos SQLite local para la verdulería Campo Fresco.
 * Crea tablas normalizadas con llaves foráneas y carga datos iniciales en la primera ejecución.
 */
public class CampoFrescoDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "campofresco.db";
    public static final int DB_VERSION = 1;

    public static final String TABLA_USUARIOS = "usuarios";
    public static final String TABLA_PRODUCTOS = "productos";
    public static final String TABLA_PEDIDOS = "pedidos";
    public static final String TABLA_DETALLE_PEDIDO = "detalle_pedido";

    private static CampoFrescoDbHelper instancia;

    public static synchronized CampoFrescoDbHelper obtenerInstancia(Context context) {
        if (instancia == null) {
            instancia = new CampoFrescoDbHelper(context.getApplicationContext());
        }
        return instancia;
    }

    private CampoFrescoDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLA_USUARIOS + " ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "nombre TEXT NOT NULL, "
                        + "correo TEXT NOT NULL UNIQUE, "
                        + "password_hash TEXT NOT NULL, "
                        + "password_salt TEXT NOT NULL, "
                        + "creado_en TEXT NOT NULL"
                        + ")"
        );

        db.execSQL(
                "CREATE TABLE " + TABLA_PRODUCTOS + " ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "nombre TEXT NOT NULL, "
                        + "categoria TEXT NOT NULL, "
                        + "descripcion TEXT NOT NULL, "
                        + "precio_normal INTEGER NOT NULL, "
                        + "precio_oferta INTEGER NOT NULL, "
                        + "en_oferta INTEGER NOT NULL DEFAULT 0, "
                        + "unidad TEXT NOT NULL, "
                        + "imagen_res TEXT NOT NULL, "
                        + "stock INTEGER NOT NULL DEFAULT 0"
                        + ")"
        );

        db.execSQL(
                "CREATE TABLE " + TABLA_PEDIDOS + " ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "usuario_id INTEGER NOT NULL, "
                        + "fecha TEXT NOT NULL, "
                        + "horario_retiro TEXT NOT NULL, "
                        + "total INTEGER NOT NULL, "
                        + "estado TEXT NOT NULL, "
                        + "latitud REAL NOT NULL, "
                        + "longitud REAL NOT NULL, "
                        + "direccion_retiro TEXT NOT NULL, "
                        + "notas TEXT NOT NULL DEFAULT '', "
                        + "FOREIGN KEY(usuario_id) REFERENCES " + TABLA_USUARIOS + "(id) ON DELETE CASCADE"
                        + ")"
        );

        db.execSQL(
                "CREATE TABLE " + TABLA_DETALLE_PEDIDO + " ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "pedido_id INTEGER NOT NULL, "
                        + "producto_id INTEGER NOT NULL, "
                        + "nombre_producto TEXT NOT NULL, "
                        + "cantidad INTEGER NOT NULL, "
                        + "precio_unitario INTEGER NOT NULL, "
                        + "subtotal INTEGER NOT NULL, "
                        + "FOREIGN KEY(pedido_id) REFERENCES " + TABLA_PEDIDOS + "(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY(producto_id) REFERENCES " + TABLA_PRODUCTOS + "(id)"
                        + ")"
        );

        poblarDatosIniciales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_DETALLE_PEDIDO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_PEDIDOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_PRODUCTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_USUARIOS);
        onCreate(db);
    }

    private void poblarDatosIniciales(SQLiteDatabase db) {
        String fechaActual = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        // Cuenta demo precargada con salt aleatorio y hash PBKDF2
        String saltDemo = SeguridadUtils.generarSalt();
        String hashDemo = SeguridadUtils.hashPassword("Campo2026", saltDemo);
        ContentValues userDemo = new ContentValues();
        userDemo.put("nombre", "Cliente Campo Fresco");
        userDemo.put("correo", "cliente@campofresco.cl");
        userDemo.put("password_hash", hashDemo);
        userDemo.put("password_salt", saltDemo);
        userDemo.put("creado_en", fechaActual);
        db.insert(TABLA_USUARIOS, null, userDemo);

        // Catálogo inicial de productos agrícolas de Campo Fresco
        insertarProducto(db, "Palta Hass Primera", "Frutas",
                "Palta Hass cremosa de cosecha semanal, seleccionada lista para consumir.",
                4800, 3890, 1, "kg", "img_palta", 35);
        insertarProducto(db, "Tomate Limachino", "Verduras",
                "Tomate fresco de temporada, dulce y firme, ideal para ensaladas.",
                2200, 1590, 1, "kg", "img_tomate", 50);
        insertarProducto(db, "Lechuga Costina", "Verduras",
                "Lechuga crujiente recién cosechada y lavada de campo.",
                1200, 890, 1, "unidad", "img_lechuga", 40);
        insertarProducto(db, "Frutillas del Sur", "Frutas",
                "Bandeja de frutillas dulces seleccionadas a mano cada mañana.",
                3600, 2790, 1, "bandeja 500g", "img_frutilla", 25);
        insertarProducto(db, "Manzana Fuji Roja", "Frutas",
                "Manzana jugosa y crocante de huerto nacional.",
                1990, 1990, 0, "kg", "img_manzana", 45);
        insertarProducto(db, "Papa Chilota", "Tubérculos",
                "Papa firme especial para cocer, horno o puré casero.",
                1500, 1150, 1, "kg", "img_papa", 80);
        insertarProducto(db, "Zanahoria Orgánica", "Verduras",
                "Manojo de zanahorias tiernas sin químicos añadidos.",
                1100, 1100, 0, "kg", "img_zanahoria", 60);
        insertarProducto(db, "Limón Sutil", "Frutas",
                "Limón aromático de cáscara fina y alto jugo.",
                1900, 1490, 1, "kg", "img_limon", 55);
        insertarProducto(db, "Zapallo Camote", "Verduras",
                "Trozo de zapallo dulce de pulpa naranja intensa para cazuelas y cremas.",
                1400, 1400, 0, "kg", "img_zapallo", 30);
        insertarProducto(db, "Cebolla Morada", "Tubérculos",
                "Cebolla morada fresca de sabor suave para ensaladas y ceviche.",
                1600, 1600, 0, "kg", "img_cebolla", 45);
    }

    private void insertarProducto(
            SQLiteDatabase db,
            String nombre,
            String categoria,
            String descripcion,
            int precioNormal,
            int precioOferta,
            int enOferta,
            String unidad,
            String imagenRes,
            int stock
    ) {
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("categoria", categoria);
        cv.put("descripcion", descripcion);
        cv.put("precio_normal", precioNormal);
        cv.put("precio_oferta", precioOferta);
        cv.put("en_oferta", enOferta);
        cv.put("unidad", unidad);
        cv.put("imagen_res", imagenRes);
        cv.put("stock", stock);
        db.insert(TABLA_PRODUCTOS, null, cv);
    }
}
