package cl.francisco.campofresco;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import cl.francisco.campofresco.data.ProductoDao;
import cl.francisco.campofresco.security.SessionManager;
import cl.francisco.campofresco.ui.LoginActivity;

/**
 * Activity principal de Campo Fresco.
 * Recibe los datos del cliente autenticado desde LoginActivity y consulta el catálogo en SQLite.
 */
public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private ProductoDao productoDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.estaLogueado()) {
            volverALogin();
            return;
        }

        setContentView(R.layout.activity_main);
        productoDao = new ProductoDao(this);

        String nombreUsuario = getIntent().getStringExtra(LoginActivity.EXTRA_USUARIO_NOMBRE);
        if (nombreUsuario == null || nombreUsuario.isEmpty()) {
            nombreUsuario = sessionManager.obtenerNombre();
        }
        String correoUsuario = getIntent().getStringExtra(LoginActivity.EXTRA_USUARIO_CORREO);
        if (correoUsuario == null || correoUsuario.isEmpty()) {
            correoUsuario = sessionManager.obtenerCorreo();
        }

        int totalProductos = productoDao.contarTodos();
        int totalOfertas = productoDao.contarOfertas();

        TextView tvUsuarioActivo = findViewById(R.id.tvUsuarioActivo);
        TextView tvResumenDb = findViewById(R.id.tvResumenDb);
        MaterialButton btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        tvUsuarioActivo.setText("Hola, " + nombreUsuario + "\n" + correoUsuario);
        tvResumenDb.setText(
                "Catálogo SQLite activo: " + totalProductos + " productos disponibles ("
                        + totalOfertas + " ofertas del día)"
        );

        btnCerrarSesion.setOnClickListener(v -> {
            sessionManager.cerrarSesion();
            volverALogin();
        });
    }

    private void volverALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
