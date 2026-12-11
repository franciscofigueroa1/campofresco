package cl.francisco.campofresco.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.FavoritoDao;
import cl.francisco.campofresco.data.PedidoDao;
import cl.francisco.campofresco.data.UsuarioDao;
import cl.francisco.campofresco.model.Pedido;
import cl.francisco.campofresco.security.SessionManager;

/**
 * Pantalla de perfil del cliente con métricas reales desde SQLite
 * y actualización segura de contraseña verificada con PBKDF2.
 */
public class PerfilActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private UsuarioDao usuarioDao;
    private PedidoDao pedidoDao;
    private FavoritoDao favoritoDao;

    private TextView tvStatPedidos;
    private TextView tvStatFavoritos;
    private TextView tvStatTotalGastado;
    private TextInputEditText etClaveActual;
    private TextInputEditText etClaveNueva;
    private TextView tvMensajeClave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));

        sessionManager = new SessionManager(this);
        if (!sessionManager.estaLogueado()) {
            finish();
            return;
        }
        usuarioDao = new UsuarioDao(this);
        pedidoDao = new PedidoDao(this);
        favoritoDao = new FavoritoDao(this);

        TextView tvBarraTitulo = findViewById(R.id.tvBarraTitulo);
        TextView tvBarraSubtitulo = findViewById(R.id.tvBarraSubtitulo);
        MaterialButton btnBarraAccion = findViewById(R.id.btnBarraAccion);
        tvBarraTitulo.setText(R.string.titulo_mi_perfil);
        tvBarraSubtitulo.setText(R.string.subtitulo_mi_perfil);
        btnBarraAccion.setText(R.string.btn_volver);
        btnBarraAccion.setIconResource(R.drawable.ic_back);
        btnBarraAccion.setOnClickListener(v -> finish());

        TextView tvNombre = findViewById(R.id.tvPerfilNombre);
        TextView tvCorreo = findViewById(R.id.tvPerfilCorreo);
        tvStatPedidos = findViewById(R.id.tvStatPedidos);
        tvStatFavoritos = findViewById(R.id.tvStatFavoritos);
        tvStatTotalGastado = findViewById(R.id.tvStatTotalGastado);
        etClaveActual = findViewById(R.id.etClaveActual);
        etClaveNueva = findViewById(R.id.etClaveNueva);
        tvMensajeClave = findViewById(R.id.tvMensajeClave);
        MaterialButton btnActualizarClave = findViewById(R.id.btnActualizarClave);

        tvNombre.setText(sessionManager.obtenerNombre());
        tvCorreo.setText(sessionManager.obtenerCorreo());

        btnActualizarClave.setOnClickListener(v -> procesarCambioClave());
        cargarEstadisticas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEstadisticas();
    }

    private void cargarEstadisticas() {
        long usuarioId = sessionManager.obtenerUsuarioId();
        List<Pedido> pedidos = pedidoDao.listarPorUsuario(usuarioId);
        int totalGastado = 0;
        for (Pedido p : pedidos) {
            totalGastado += p.getTotal();
        }
        int favs = favoritoDao.contarFavoritos(usuarioId);

        tvStatPedidos.setText(String.valueOf(pedidos.size()));
        tvStatFavoritos.setText(String.valueOf(favs));
        tvStatTotalGastado.setText(FormatoUtils.formatearClp(totalGastado));
    }

    private void procesarCambioClave() {
        String actual = etClaveActual.getText() == null ? "" : etClaveActual.getText().toString();
        String nueva = etClaveNueva.getText() == null ? "" : etClaveNueva.getText().toString();

        if (actual.isEmpty() || nueva.isEmpty()) {
            mostrarMensaje("Completa la contraseña actual y la nueva.", true);
            return;
        }
        if (actual.equals(nueva)) {
            mostrarMensaje("La nueva contraseña debe ser distinta a la actual.", true);
            return;
        }

        MaterialButton btnActualizarClave = findViewById(R.id.btnActualizarClave);
        btnActualizarClave.setEnabled(false);
        try {
            UsuarioDao.ResultadoAuth res = usuarioDao.cambiarPassword(
                    sessionManager.obtenerUsuarioId(),
                    actual,
                    nueva
            );
            if (!res.ok) {
                mostrarMensaje(res.mensajeError, true);
                return;
            }

            etClaveActual.setText("");
            etClaveNueva.setText("");
            mostrarMensaje("Contraseña actualizada con cifrado seguro.", false);
            Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show();
        } finally {
            btnActualizarClave.setEnabled(true);
        }
    }

    private void mostrarMensaje(String texto, boolean esError) {
        tvMensajeClave.setText(texto);
        tvMensajeClave.setTextColor(ContextCompat.getColor(
                this,
                esError ? R.color.cf_error : R.color.cf_green_primary
        ));
        tvMensajeClave.setVisibility(View.VISIBLE);
    }
}
