package cl.francisco.campofresco.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import cl.francisco.campofresco.model.ItemPedido;
import cl.francisco.campofresco.model.Pedido;

/**
 * Gestión transaccional de pedidos y su detalle en SQLite.
 */
public class PedidoDao {

    private final CampoFrescoDbHelper dbHelper;

    public PedidoDao(Context context) {
        this.dbHelper = CampoFrescoDbHelper.obtenerInstancia(context);
    }

    /**
     * Inserta el pedido, sus líneas de detalle y descuenta el stock dentro de una sola transacción.
     */
    public long crearPedidoConDetalle(Pedido pedido, List<ItemPedido> items) {
        if (items == null || items.isEmpty()) {
            return -1L;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cvPedido = new ContentValues();
            cvPedido.put("usuario_id", pedido.getUsuarioId());
            cvPedido.put("fecha", pedido.getFecha());
            cvPedido.put("horario_retiro", pedido.getHorarioRetiro());
            cvPedido.put("total", pedido.getTotal());
            cvPedido.put("estado", pedido.getEstado());
            cvPedido.put("latitud", pedido.getLatitud());
            cvPedido.put("longitud", pedido.getLongitud());
            cvPedido.put("direccion_retiro", pedido.getDireccionRetiro());
            cvPedido.put("notas", pedido.getNotas());

            long pedidoId = db.insert(CampoFrescoDbHelper.TABLA_PEDIDOS, null, cvPedido);
            if (pedidoId <= 0L) {
                return -1L;
            }

            for (ItemPedido item : items) {
                int stockActual = obtenerStockEnTransaccion(db, item.getProductoId());
                if (stockActual < item.getCantidad()) {
                    return -2L;
                }

                ContentValues cvDet = new ContentValues();
                cvDet.put("pedido_id", pedidoId);
                cvDet.put("producto_id", item.getProductoId());
                cvDet.put("nombre_producto", item.getNombreProducto());
                cvDet.put("cantidad", item.getCantidad());
                cvDet.put("precio_unitario", item.getPrecioUnitario());
                cvDet.put("subtotal", item.getSubtotal());
                long detId = db.insert(CampoFrescoDbHelper.TABLA_DETALLE_PEDIDO, null, cvDet);
                if (detId <= 0L) {
                    return -1L;
                }

                db.execSQL(
                        "UPDATE " + CampoFrescoDbHelper.TABLA_PRODUCTOS
                                + " SET stock = stock - ? WHERE id = ? AND stock >= ?",
                        new Object[]{item.getCantidad(), item.getProductoId(), item.getCantidad()}
                );
            }

            db.setTransactionSuccessful();
            pedido.setId(pedidoId);
            return pedidoId;
        } finally {
            db.endTransaction();
        }
    }

    public List<Pedido> listarPorUsuario(long usuarioId) {
        List<Pedido> pedidos = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columnas = {
                "id", "usuario_id", "fecha", "horario_retiro", "total",
                "estado", "latitud", "longitud", "direccion_retiro", "notas"
        };
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_PEDIDOS,
                columnas,
                "usuario_id = ?",
                new String[]{String.valueOf(usuarioId)},
                null,
                null,
                "id DESC"
        )) {
            while (c.moveToNext()) {
                pedidos.add(new Pedido(
                        c.getLong(0),
                        c.getLong(1),
                        c.getString(2),
                        c.getString(3),
                        c.getInt(4),
                        c.getString(5),
                        c.getDouble(6),
                        c.getDouble(7),
                        c.getString(8),
                        c.getString(9)
                ));
            }
        }
        return pedidos;
    }

    public List<ItemPedido> obtenerDetalles(long pedidoId) {
        List<ItemPedido> detalles = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columnas = {"producto_id", "nombre_producto", "cantidad", "precio_unitario"};
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_DETALLE_PEDIDO,
                columnas,
                "pedido_id = ?",
                new String[]{String.valueOf(pedidoId)},
                null,
                null,
                "id ASC"
        )) {
            while (c.moveToNext()) {
                detalles.add(new ItemPedido(
                        c.getLong(0),
                        c.getString(1),
                        c.getInt(2),
                        c.getInt(3)
                ));
            }
        }
        return detalles;
    }

    public boolean actualizarEstado(long pedidoId, String nuevoEstado) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("estado", nuevoEstado);
        int filas = db.update(
                CampoFrescoDbHelper.TABLA_PEDIDOS,
                cv,
                "id = ?",
                new String[]{String.valueOf(pedidoId)}
        );
        return filas > 0;
    }

    private int obtenerStockEnTransaccion(SQLiteDatabase db, long productoId) {
        try (Cursor c = db.query(
                CampoFrescoDbHelper.TABLA_PRODUCTOS,
                new String[]{"stock"},
                "id = ?",
                new String[]{String.valueOf(productoId)},
                null,
                null,
                null
        )) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
