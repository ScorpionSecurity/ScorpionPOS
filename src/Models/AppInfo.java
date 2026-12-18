package Models;

import java.awt.Color;

/** Identidad del sistema. Cambie aqui el nombre o los colores principales. */
public final class AppInfo {

    public static final String NAME = "Scorpion POS";
    public static final String DESCRIPTION = "Punto de venta para tienda";
    public static final String VERSION = "1.0";
    public static final String DATABASE = "scorpion_pos";
    public static final String DEFAULT_BUSINESS = "Mi Tienda";

    public static final Color ACCENT = new Color(37, 99, 235);
    public static final Color ACCENT_DARK = new Color(29, 78, 216);
    public static final Color SIDEBAR = new Color(17, 24, 39);
    public static final Color SIDEBAR_HOVER = new Color(31, 41, 55);

    private AppInfo() {
    }
}
