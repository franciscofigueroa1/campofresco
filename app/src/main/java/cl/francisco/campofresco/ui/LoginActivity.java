package cl.francisco.campofresco.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import cl.francisco.campofresco.MainActivity;
import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.UsuarioDao;
import cl.francisco.campofresco.model.Usuario;
import cl.francisco.campofresco.security.SessionManager;

/**
 * Pantalla de acceso y registro de clientes con validación de seguridad y gestión de sesión.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_USUARIO_ID = "extra_usuario_id";
    public static final String EXTRA_USUARIO_NOMBRE = "extra_usuario_nombre";
    public static final String EXTRA_USUARIO_CORREO = "extra_usuario_correo";

    private boolean modoRegistro = false;

    private UsuarioDao usuarioDao;
    private SessionManager sessionManager;

    private TextView tvTituloLogin;
    private TextView tvSubtituloLogin;
    private TextView tvErrorAuth;
    private TextInputLayout tilNombre;
    private TextInputLayout tilConfirmarPassword;
    private TextInputEditText etNombre;
    private TextInputEditText etCorreo;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmarPassword;
    private MaterialButton btnAccionAuth;
    private MaterialButton btnCambiarModo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        usuarioDao = new UsuarioDao(this);

        if (sessionManager.estaLogueado()) {
            Usuario activo = usuarioDao.obtenerPorId(sessionManager.obtenerUsuarioId());
            if (activo != null) {
                abrirPantallaPrincipal(activo);
                return;
            }
            sessionManager.cerrarSesion();
        }

        setContentView(R.layout.activity_login);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));

        tvTituloLogin = findViewById(R.id.tvTituloLogin);
        tvSubtituloLogin = findViewById(R.id.tvSubtituloLogin);
        tvErrorAuth = findViewById(R.id.tvErrorAuth);
        tilNombre = findViewById(R.id.tilNombre);
        tilConfirmarPassword = findViewById(R.id.tilConfirmarPassword);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);
        btnAccionAuth = findViewById(R.id.btnAccionAuth);
        btnCambiarModo = findViewById(R.id.btnCambiarModo);

        MaterialButton btnAutocompletarDemo = findViewById(R.id.btnAutocompletarDemo);

        btnAccionAuth.setOnClickListener(v -> procesarFormulario());
        btnCambiarModo.setOnClickListener(v -> alternarModo());
        btnAutocompletarDemo.setOnClickListener(v -> {
            if (modoRegistro) {
                alternarModo();
            }
            etCorreo.setText("cliente@campofresco.cl");
            etPassword.setText("Campo2026");
            limpiarError();
        });
    }

    private void alternarModo() {
        modoRegistro = !modoRegistro;
        limpiarError();

        if (modoRegistro) {
            tvTituloLogin.setText(R.string.registro_titulo);
            tvSubtituloLogin.setText(R.string.registro_subtitulo);
            tilNombre.setVisibility(View.VISIBLE);
            tilConfirmarPassword.setVisibility(View.VISIBLE);
            btnAccionAuth.setText(R.string.btn_registrar);
            btnCambiarModo.setText(R.string.btn_cambiar_a_login);
        } else {
            tvTituloLogin.setText(R.string.login_titulo);
            tvSubtituloLogin.setText(R.string.login_subtitulo);
            tilNombre.setVisibility(View.GONE);
            tilConfirmarPassword.setVisibility(View.GONE);
            btnAccionAuth.setText(R.string.btn_ingresar);
            btnCambiarModo.setText(R.string.btn_cambiar_a_registro);
        }
    }

    private void procesarFormulario() {
        limpiarError();

        long segundosBloqueo = sessionManager.segundosBloqueoRestantes();
        if (!modoRegistro && segundosBloqueo > 0) {
            mostrarError("Demasiados intentos fallidos. Espera " + segundosBloqueo + " segundos.");
            return;
        }

        String correo = obtenerTexto(etCorreo);
        String password = obtenerTexto(etPassword);

        btnAccionAuth.setEnabled(false);
        try {
            if (modoRegistro) {
                String nombre = obtenerTexto(etNombre);
                String confirmar = obtenerTexto(etConfirmarPassword);
                if (!password.equals(confirmar)) {
                    mostrarError("Las contraseñas no coinciden.");
                    return;
                }
                UsuarioDao.ResultadoAuth res = usuarioDao.registrar(nombre, correo, password);
                if (!res.ok) {
                    mostrarError(res.mensajeError);
                    return;
                }
                sessionManager.iniciarSesion(res.usuario);
                Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show();
                abrirPantallaPrincipal(res.usuario);
            } else {
                UsuarioDao.ResultadoAuth res = usuarioDao.autenticar(correo, password);
                if (!res.ok) {
                    int intentos = sessionManager.registrarIntentoFallido();
                    long bloqueo = sessionManager.segundosBloqueoRestantes();
                    if (bloqueo > 0) {
                        mostrarError("Acceso bloqueado por " + bloqueo + " segundos tras múltiples fallos.");
                    } else {
                        int restantes = SessionManager.MAX_INTENTOS_FALLIDOS - intentos;
                        mostrarError(res.mensajeError + " (Intentos restantes: " + restantes + ")");
                    }
                    return;
                }
                sessionManager.reiniciarIntentosFallidos();
                sessionManager.iniciarSesion(res.usuario);
                abrirPantallaPrincipal(res.usuario);
            }
        } finally {
            btnAccionAuth.setEnabled(true);
        }
    }

    private void abrirPantallaPrincipal(Usuario usuario) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(EXTRA_USUARIO_ID, usuario.getId());
        intent.putExtra(EXTRA_USUARIO_NOMBRE, usuario.getNombre());
        intent.putExtra(EXTRA_USUARIO_CORREO, usuario.getCorreo());
        startActivity(intent);
        finish();
    }

    private String obtenerTexto(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }

    private void mostrarError(String mensaje) {
        tvErrorAuth.setText(mensaje);
        tvErrorAuth.setVisibility(View.VISIBLE);
    }

    private void limpiarError() {
        tvErrorAuth.setText("");
        tvErrorAuth.setVisibility(View.GONE);
    }
}
