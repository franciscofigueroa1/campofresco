package cl.francisco.campofresco.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import cl.francisco.campofresco.MainActivity;
import cl.francisco.campofresco.R;
import cl.francisco.campofresco.data.UsuarioDao;
import cl.francisco.campofresco.model.Usuario;
import cl.francisco.campofresco.security.SeguridadUtils;
import cl.francisco.campofresco.security.SessionManager;

/**
 * Pantalla de acceso y registro de clientes con pestañas, indicador de fortaleza de contraseña,
 * validación segura y protección ante intentos fallidos repetidos.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_USUARIO_ID = "extra_usuario_id";
    public static final String EXTRA_USUARIO_NOMBRE = "extra_usuario_nombre";
    public static final String EXTRA_USUARIO_CORREO = "extra_usuario_correo";

    private boolean modoRegistro = false;

    private UsuarioDao usuarioDao;
    private SessionManager sessionManager;

    private TextView tvSubtituloLogin;
    private TextView tvErrorAuth;
    private TextView tabIngresar;
    private TextView tabCrearCuenta;
    private TextInputLayout tilNombre;
    private TextInputLayout tilConfirmarPassword;
    private TextInputEditText etNombre;
    private TextInputEditText etCorreo;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmarPassword;
    private LinearLayout llFortaleza;
    private ProgressBar pbFortaleza;
    private TextView tvFortaleza;
    private MaterialButton btnAccionAuth;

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

        tvSubtituloLogin = findViewById(R.id.tvSubtituloLogin);
        tvErrorAuth = findViewById(R.id.tvErrorAuth);
        tabIngresar = findViewById(R.id.tabIngresar);
        tabCrearCuenta = findViewById(R.id.tabCrearCuenta);
        tilNombre = findViewById(R.id.tilNombre);
        tilConfirmarPassword = findViewById(R.id.tilConfirmarPassword);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);
        llFortaleza = findViewById(R.id.llFortalezaPassword);
        pbFortaleza = findViewById(R.id.pbFortalezaPassword);
        tvFortaleza = findViewById(R.id.tvFortalezaPassword);
        btnAccionAuth = findViewById(R.id.btnAccionAuth);

        MaterialButton btnAutocompletarDemo = findViewById(R.id.btnAutocompletarDemo);

        tabIngresar.setOnClickListener(v -> establecerModo(false));
        tabCrearCuenta.setOnClickListener(v -> establecerModo(true));
        btnAccionAuth.setOnClickListener(v -> procesarFormulario());

        btnAutocompletarDemo.setOnClickListener(v -> {
            establecerModo(false);
            etCorreo.setText("cliente@campofresco.cl");
            etPassword.setText("Campo2026");
            limpiarError();
        });

        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (modoRegistro) {
                    actualizarIndicadorFortaleza(s == null ? "" : s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        establecerModo(false);
    }

    private void establecerModo(boolean registro) {
        modoRegistro = registro;
        limpiarError();

        if (modoRegistro) {
            tabCrearCuenta.setBackgroundResource(R.drawable.bg_chip_selected);
            tabCrearCuenta.setTextColor(ContextCompat.getColor(this, R.color.cf_surface));
            tabIngresar.setBackground(null);
            tabIngresar.setTextColor(ContextCompat.getColor(this, R.color.cf_text_secondary));

            tvSubtituloLogin.setText(R.string.registro_subtitulo);
            tilNombre.setVisibility(View.VISIBLE);
            tilConfirmarPassword.setVisibility(View.VISIBLE);
            llFortaleza.setVisibility(View.VISIBLE);
            btnAccionAuth.setText(R.string.btn_registrar);
            actualizarIndicadorFortaleza(obtenerTexto(etPassword));
        } else {
            tabIngresar.setBackgroundResource(R.drawable.bg_chip_selected);
            tabIngresar.setTextColor(ContextCompat.getColor(this, R.color.cf_surface));
            tabCrearCuenta.setBackground(null);
            tabCrearCuenta.setTextColor(ContextCompat.getColor(this, R.color.cf_text_secondary));

            tvSubtituloLogin.setText(R.string.login_subtitulo);
            tilNombre.setVisibility(View.GONE);
            tilConfirmarPassword.setVisibility(View.GONE);
            llFortaleza.setVisibility(View.GONE);
            btnAccionAuth.setText(R.string.btn_ingresar);
        }
    }

    private void actualizarIndicadorFortaleza(String clave) {
        int nivel = SeguridadUtils.evaluarFortalezaPassword(clave);
        pbFortaleza.setProgress(nivel);
        int colorRes;
        int textoRes;
        if (nivel == 0) {
            colorRes = R.color.cf_text_secondary;
            textoRes = R.string.fortaleza_vacia;
        } else if (nivel == 1) {
            colorRes = R.color.cf_error;
            textoRes = R.string.fortaleza_debil;
        } else if (nivel == 2) {
            colorRes = R.color.cf_ochre;
            textoRes = R.string.fortaleza_media;
        } else {
            colorRes = R.color.cf_green_primary;
            textoRes = R.string.fortaleza_fuerte;
        }
        int color = ContextCompat.getColor(this, colorRes);
        pbFortaleza.setProgressTintList(ColorStateList.valueOf(color));
        tvFortaleza.setTextColor(color);
        tvFortaleza.setText(textoRes);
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
