package cl.francisco.campofresco.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.io.File;
import java.util.Arrays;

import cl.francisco.campofresco.R;
import cl.francisco.campofresco.security.SeguridadUtils;
import cl.francisco.campofresco.util.UbicacionUtils;

/**
 * Pantalla interactiva de GPS y Mapa para seleccionar el punto de retiro del pedido.
 * Solicita permisos de ubicación en tiempo de ejecución, obtiene coordenadas con FusedLocationProviderClient
 * y renderiza OpenStreetMap mediante osmdroid sin depender de llaves privadas expuestas.
 */
public class MapaRetiroActivity extends AppCompatActivity {

    public static final String EXTRA_LATITUD = "extra_latitud";
    public static final String EXTRA_LONGITUD = "extra_longitud";
    public static final String EXTRA_DIRECCION = "extra_direccion";

    private MapView mapView;
    private Marker marcadorLocal;
    private Marker marcadorRetiro;
    private Polyline lineaRuta;

    private TextView tvEstadoGps;
    private TextView tvCoordenadas;
    private TextView tvTiempoEstimado;
    private TextInputEditText etReferencia;

    private FusedLocationProviderClient fusedLocationClient;
    private CancellationTokenSource cancellationTokenSource;

    private double latActual = PedidoActivity.LAT_LOCAL_DEFAULT;
    private double lngActual = PedidoActivity.LNG_LOCAL_DEFAULT;

    private final ActivityResultLauncher<String[]> permisoUbicacionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), resultados -> {
                boolean fine = Boolean.TRUE.equals(resultados.get(Manifest.permission.ACCESS_FINE_LOCATION));
                boolean coarse = Boolean.TRUE.equals(resultados.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (fine || coarse) {
                    obtenerUbicacionGpsActual();
                } else {
                    tvEstadoGps.setText(R.string.gps_permiso_denegado);
                    Toast.makeText(this, R.string.gps_permiso_denegado, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        configurarOsmdroid();
        setContentView(R.layout.activity_mapa_retiro);
        UiInsetsHelper.aplicarInsets(findViewById(android.R.id.content));

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        TextView tvBarraTitulo = findViewById(R.id.tvBarraTitulo);
        TextView tvBarraSubtitulo = findViewById(R.id.tvBarraSubtitulo);
        MaterialButton btnBarraAccion = findViewById(R.id.btnBarraAccion);
        tvBarraTitulo.setText(R.string.titulo_mapa_retiro);
        tvBarraSubtitulo.setText(R.string.subtitulo_mapa_retiro);
        btnBarraAccion.setText(R.string.btn_volver);
        btnBarraAccion.setIconResource(R.drawable.ic_back);
        btnBarraAccion.setOnClickListener(v -> finish());

        mapView = findViewById(R.id.mapViewRetiro);
        tvEstadoGps = findViewById(R.id.tvMapaEstadoGps);
        tvCoordenadas = findViewById(R.id.tvMapaCoordenadas);
        tvTiempoEstimado = findViewById(R.id.tvMapaTiempoEstimado);
        etReferencia = findViewById(R.id.etReferenciaRetiro);

        double latIntent = getIntent().getDoubleExtra(EXTRA_LATITUD, PedidoActivity.LAT_LOCAL_DEFAULT);
        double lngIntent = getIntent().getDoubleExtra(EXTRA_LONGITUD, PedidoActivity.LNG_LOCAL_DEFAULT);
        String dirIntent = getIntent().getStringExtra(EXTRA_DIRECCION);

        if (UbicacionUtils.esCoordenadaValida(latIntent, lngIntent)) {
            latActual = latIntent;
            lngActual = lngIntent;
        }
        etReferencia.setText(dirIntent != null && !dirIntent.trim().isEmpty()
                ? dirIntent
                : PedidoActivity.DIRECCION_LOCAL_DEFAULT);

        inicializarMapa();

        MaterialButton btnUsarGps = findViewById(R.id.btnUsarMiGps);
        MaterialButton btnRetiroLocal = findViewById(R.id.btnRetiroLocal);
        MaterialButton btnConfirmar = findViewById(R.id.btnConfirmarUbicacion);

        btnUsarGps.setOnClickListener(v -> solicitarPermisoYConsultarGps());

        btnRetiroLocal.setOnClickListener(v -> {
            actualizarPuntoSeleccionado(
                    PedidoActivity.LAT_LOCAL_DEFAULT,
                    PedidoActivity.LNG_LOCAL_DEFAULT,
                    PedidoActivity.DIRECCION_LOCAL_DEFAULT,
                    true
            );
            tvEstadoGps.setText(R.string.mapa_punto_local_fijado);
        });

        btnConfirmar.setOnClickListener(v -> confirmarSeleccion());
    }

    private void configurarOsmdroid() {
        File osmBase = new File(getCacheDir(), "osmdroid");
        File osmTiles = new File(osmBase, "tiles");
        if (!osmTiles.exists()) {
            //noinspection ResultOfMethodCallIgnored
            osmTiles.mkdirs();
        }
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(osmBase);
        Configuration.getInstance().setOsmdroidTileCache(osmTiles);
    }

    private void inicializarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.5);

        GeoPoint puntoLocal = new GeoPoint(PedidoActivity.LAT_LOCAL_DEFAULT, PedidoActivity.LNG_LOCAL_DEFAULT);
        GeoPoint puntoInicial = new GeoPoint(latActual, lngActual);

        marcadorLocal = new Marker(mapView);
        marcadorLocal.setPosition(puntoLocal);
        marcadorLocal.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorLocal.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_pin_store));
        marcadorLocal.setTitle("Verdulería Campo Fresco (Local Central)");
        marcadorLocal.setSnippet("Retiro directo en tienda");
        mapView.getOverlays().add(marcadorLocal);

        marcadorRetiro = new Marker(mapView);
        marcadorRetiro.setPosition(puntoInicial);
        marcadorRetiro.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorRetiro.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_pin_client));
        marcadorRetiro.setTitle("Punto de retiro seleccionado");
        mapView.getOverlays().add(marcadorRetiro);

        lineaRuta = new Polyline(mapView);
        lineaRuta.getOutlinePaint().setColor(ContextCompat.getColor(this, R.color.cf_green_primary));
        lineaRuta.getOutlinePaint().setStrokeWidth(6f);
        mapView.getOverlays().add(lineaRuta);

        MapEventsOverlay eventosMapa = new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                actualizarPuntoSeleccionado(
                        p.getLatitude(),
                        p.getLongitude(),
                        "Punto marcado en mapa (" + UbicacionUtils.formatearCoordenadas(p.getLatitude(), p.getLongitude()) + ")",
                        false
                );
                tvEstadoGps.setText(R.string.mapa_punto_manual_fijado);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        });
        mapView.getOverlays().add(0, eventosMapa);

        mapView.getController().setCenter(puntoInicial);
        actualizarPuntoSeleccionado(latActual, lngActual, null, false);
    }

    private void solicitarPermisoYConsultarGps() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (fine || coarse) {
            obtenerUbicacionGpsActual();
        } else {
            permisoUbicacionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")
    private void obtenerUbicacionGpsActual() {
        tvEstadoGps.setText(R.string.gps_buscando);

        if (cancellationTokenSource != null) {
            cancellationTokenSource.cancel();
        }
        cancellationTokenSource = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.getToken())
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        aplicarUbicacionGps(location.getLatitude(), location.getLongitude());
                    } else {
                        consultarUltimaUbicacionConocida();
                    }
                })
                .addOnFailureListener(this, e -> consultarUltimaUbicacionConocida());
    }

    @SuppressLint("MissingPermission")
    private void consultarUltimaUbicacionConocida() {
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        aplicarUbicacionGps(location.getLatitude(), location.getLongitude());
                    } else {
                        intentarLocationManagerNativo();
                    }
                })
                .addOnFailureListener(this, e -> intentarLocationManagerNativo());
    }

    @SuppressLint("MissingPermission")
    private void intentarLocationManagerNativo() {
        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        Location loc = null;
        if (lm != null) {
            try {
                loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (loc == null) {
                    loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
            } catch (SecurityException | IllegalArgumentException ignored) {
                loc = null;
            }
        }
        if (loc != null) {
            aplicarUbicacionGps(loc.getLatitude(), loc.getLongitude());
        } else {
            tvEstadoGps.setText(R.string.gps_no_disponible);
            Toast.makeText(this, R.string.gps_no_disponible, Toast.LENGTH_LONG).show();
        }
    }

    private void aplicarUbicacionGps(double lat, double lng) {
        if (!UbicacionUtils.esCoordenadaValida(lat, lng)) {
            tvEstadoGps.setText(R.string.gps_no_disponible);
            return;
        }
        actualizarPuntoSeleccionado(
                lat,
                lng,
                "Ubicación GPS actual (" + UbicacionUtils.formatearCoordenadas(lat, lng) + ")",
                true
        );
        tvEstadoGps.setText(R.string.gps_ubicacion_obtenida);
    }

    private void actualizarPuntoSeleccionado(double lat, double lng, String nuevaReferencia, boolean centrar) {
        this.latActual = lat;
        this.lngActual = lng;

        GeoPoint puntoLocal = new GeoPoint(PedidoActivity.LAT_LOCAL_DEFAULT, PedidoActivity.LNG_LOCAL_DEFAULT);
        GeoPoint puntoCliente = new GeoPoint(lat, lng);

        marcadorRetiro.setPosition(puntoCliente);
        marcadorRetiro.setSnippet(UbicacionUtils.formatearCoordenadas(lat, lng));
        lineaRuta.setPoints(Arrays.asList(puntoLocal, puntoCliente));

        if (centrar) {
            mapView.getController().animateTo(puntoCliente);
        }
        mapView.invalidate();

        double distanciaKm = UbicacionUtils.calcularDistanciaKm(
                PedidoActivity.LAT_LOCAL_DEFAULT,
                PedidoActivity.LNG_LOCAL_DEFAULT,
                lat,
                lng
        );
        tvCoordenadas.setText(
                "GPS: " + UbicacionUtils.formatearCoordenadas(lat, lng)
                        + " | " + UbicacionUtils.formatearDistancia(distanciaKm)
        );
        tvTiempoEstimado.setText(UbicacionUtils.estimarTiempoTraslado(distanciaKm));

        if (nuevaReferencia != null) {
            etReferencia.setText(nuevaReferencia);
        }
    }

    private void confirmarSeleccion() {
        String ref = etReferencia.getText() == null
                ? ""
                : SeguridadUtils.sanitizarTexto(etReferencia.getText().toString(), 140);
        if (ref.isEmpty()) {
            ref = "Punto de retiro (" + UbicacionUtils.formatearCoordenadas(latActual, lngActual) + ")";
        }

        Intent data = new Intent();
        data.putExtra(EXTRA_LATITUD, latActual);
        data.putExtra(EXTRA_LONGITUD, lngActual);
        data.putExtra(EXTRA_DIRECCION, ref);
        setResult(RESULT_OK, data);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (mapView != null) {
            mapView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (cancellationTokenSource != null) {
            cancellationTokenSource.cancel();
        }
        super.onDestroy();
    }
}
