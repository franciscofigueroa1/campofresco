package cl.francisco.campofresco.ui;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Aplica márgenes seguros de barras del sistema (status bar y barra de navegación)
 * para compatibilidad edge-to-edge en Android 15+ (targetSdk 37).
 */
public final class UiInsetsHelper {

    private UiInsetsHelper() {
    }

    public static void aplicarInsets(View rootView) {
        if (rootView == null) {
            return;
        }
        final int padLeft = rootView.getPaddingLeft();
        final int padTop = rootView.getPaddingTop();
        final int padRight = rootView.getPaddingRight();
        final int padBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets sysBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    padLeft + sysBars.left,
                    padTop + sysBars.top,
                    padRight + sysBars.right,
                    padBottom + sysBars.bottom
            );
            return windowInsets;
        });
    }
}
