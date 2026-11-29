package com.pacosotelo.coro.tools;

import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.navigation.NavigationView;

/**
 * Centraliza la configuración de Edge-to-Edge y el manejo dinámico de WindowInsets
 * para respetar barras de estado, barras de navegación, muescas y teclado en todas
 * las versiones de Android.
 */
public final class EdgeToEdgeHelper {

    private EdgeToEdgeHelper() {
    }

    private static SystemBarStyle autoNavBarStyle() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT);
        }
        return SystemBarStyle.dark(Color.argb(0x80, 0x1b, 0x1b, 0x1b));
    }

    /**
     * Activa Edge-to-Edge con barra de estado oscura (íconos blancos) y barra de navegación
     * adaptable al modo claro/oscuro.
     */
    public static void enableForDarkToolbar(@NonNull ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                autoNavBarStyle()
        );
    }

    /**
     * Activa Edge-to-Edge con íconos blancos tanto en la barra de estado como en la de navegación.
     */
    public static void enableForDarkBars(@NonNull ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT)
        );
    }

    /**
     * Activa Edge-to-Edge con estilo automático según el tema claro/oscuro en ambas barras.
     */
    public static void enableAuto(@NonNull ComponentActivity activity) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
                autoNavBarStyle()
        );
    }

    /**
     * Aplica el inset superior al AppBarLayout (para que su color cubra la barra de estado)
     * y los insets laterales e inferiores al contenido raíz.
     */
    public static void applyToolbarInsets(
            @NonNull ComponentActivity activity,
            int appBarLayoutId,
            boolean includeIme
    ) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;

        final View rootView = content.getChildAt(0);
        final View appBar = activity.findViewById(appBarLayoutId);

        final int rootLeft = rootView.getPaddingLeft();
        final int rootTop = rootView.getPaddingTop();
        final int rootRight = rootView.getPaddingRight();
        final int rootBottom = rootView.getPaddingBottom();

        final int appBarLeft = appBar != null ? appBar.getPaddingLeft() : 0;
        final int appBarTop = appBar != null ? appBar.getPaddingTop() : 0;
        final int appBarRight = appBar != null ? appBar.getPaddingRight() : 0;
        final int appBarBottom = appBar != null ? appBar.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            int bottomInset = bars.bottom;
            if (includeIme) {
                bottomInset = Math.max(
                        bottomInset,
                        windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                );
            }

            if (appBar != null) {
                appBar.setPadding(appBarLeft, appBarTop + bars.top, appBarRight, appBarBottom);
                v.setPadding(
                        rootLeft + bars.left,
                        rootTop,
                        rootRight + bars.right,
                        rootBottom + bottomInset
                );
            } else {
                v.setPadding(
                        rootLeft + bars.left,
                        rootTop + bars.top,
                        rootRight + bars.right,
                        rootBottom + bottomInset
                );
            }
            return windowInsets;
        });

        ViewCompat.requestApplyInsets(rootView);
    }

    /**
     * Aplica todos los insets del sistema (y teclado si aplica) directamente a la vista raíz.
     */
    public static void applyRootInsets(@NonNull ComponentActivity activity, boolean includeIme) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;

        final View rootView = content.getChildAt(0);
        final int rootLeft = rootView.getPaddingLeft();
        final int rootTop = rootView.getPaddingTop();
        final int rootRight = rootView.getPaddingRight();
        final int rootBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            int bottomInset = bars.bottom;
            if (includeIme) {
                bottomInset = Math.max(
                        bottomInset,
                        windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                );
            }

            v.setPadding(
                    rootLeft + bars.left,
                    rootTop + bars.top,
                    rootRight + bars.right,
                    rootBottom + bottomInset
            );
            return windowInsets;
        });

        ViewCompat.requestApplyInsets(rootView);
    }

    /**
     * Distribuye los insets dinámicos para DrawerLayout: AppBar arriba, contenido principal
     * abajo/lados y NavigationView con su cabecera.
     */
    public static void applyDrawerInsets(
            @NonNull View drawerLayout,
            @Nullable View appBarLayout,
            @Nullable View contentView,
            @Nullable NavigationView navView
    ) {
        final View headerView = (navView != null && navView.getHeaderCount() > 0)
                ? navView.getHeaderView(0)
                : null;

        final int appBarLeft = appBarLayout != null ? appBarLayout.getPaddingLeft() : 0;
        final int appBarTop = appBarLayout != null ? appBarLayout.getPaddingTop() : 0;
        final int appBarRight = appBarLayout != null ? appBarLayout.getPaddingRight() : 0;
        final int appBarBottom = appBarLayout != null ? appBarLayout.getPaddingBottom() : 0;

        final int contentLeft = contentView != null ? contentView.getPaddingLeft() : 0;
        final int contentTop = contentView != null ? contentView.getPaddingTop() : 0;
        final int contentRight = contentView != null ? contentView.getPaddingRight() : 0;
        final int contentBottom = contentView != null ? contentView.getPaddingBottom() : 0;

        final int headerLeft = headerView != null ? headerView.getPaddingLeft() : 0;
        final int headerTop = headerView != null ? headerView.getPaddingTop() : 0;
        final int headerRight = headerView != null ? headerView.getPaddingRight() : 0;
        final int headerBottom = headerView != null ? headerView.getPaddingBottom() : 0;

        final int navLeft = navView != null ? navView.getPaddingLeft() : 0;
        final int navTop = navView != null ? navView.getPaddingTop() : 0;
        final int navRight = navView != null ? navView.getPaddingRight() : 0;
        final int navBottom = navView != null ? navView.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            int bottomInset = Math.max(
                    bars.bottom,
                    windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            );

            if (appBarLayout != null) {
                appBarLayout.setPadding(
                        appBarLeft + bars.left,
                        appBarTop + bars.top,
                        appBarRight + bars.right,
                        appBarBottom
                );
            }
            if (contentView != null) {
                contentView.setPadding(
                        contentLeft + bars.left,
                        contentTop,
                        contentRight + bars.right,
                        contentBottom + bottomInset
                );
            }
            if (headerView != null) {
                headerView.setPadding(
                        headerLeft,
                        headerTop + bars.top,
                        headerRight,
                        headerBottom
                );
            }
            if (navView != null) {
                navView.setPadding(
                        navLeft,
                        navTop,
                        navRight,
                        navBottom + bars.bottom
                );
            }
            return windowInsets;
        });

        ViewCompat.requestApplyInsets(drawerLayout);
    }
}
