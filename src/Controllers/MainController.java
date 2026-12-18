package Controllers;

import Models.AppInfo;
import Models.Session;
import Utils.Dialogs;
import Utils.Settings;
import Utils.Theme;
import Views.*;
import java.awt.CardLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Ventana principal: menu lateral y cambio de pantallas.
 */
public class MainController {

    private static MainController current;

    private final MainView view;
    private final CardLayout cards = new CardLayout();
    private final Map<JButton, Screen> screens = new LinkedHashMap<>();
    private JButton selected;

    private static final class Screen {

        final String key;
        final String title;
        final JPanel panel;
        final Refreshable controller;
        final boolean adminOnly;

        Screen(String key, String title, JPanel panel, Refreshable controller, boolean adminOnly) {
            this.key = key;
            this.title = title;
            this.panel = panel;
            this.controller = controller;
            this.adminOnly = adminOnly;
        }
    }

    public static void open() {
        current = new MainController();
    }

    public static void setIcons(Window w) {
        List<Image> icons = new ArrayList<>();
        for (String s : new String[]{"/Images/app_icon_32.png", "/Images/app_icon_64.png"}) {
            java.net.URL url = MainController.class.getResource(s);
            if (url != null) {
                icons.add(new ImageIcon(url).getImage());
            }
        }
        w.setIconImages(icons);
    }

    public static void refreshBranding() {
        if (current != null) {
            current.view.setTitle(AppInfo.NAME + " - " + Settings.businessName());
        }
    }

    private MainController() {
        view = new MainView();
        setIcons(view);
        view.pnl_content.setLayout(cards);
        Theme.button(view.btn_logout, Theme.MUTED);

        SalesPanel sales = new SalesPanel();
        ProductsPanel products = new ProductsPanel();
        CategoriesPanel categories = new CategoriesPanel();
        PurchasesPanel purchases = new PurchasesPanel();
        SuppliersPanel suppliers = new SuppliersPanel();
        CustomersPanel customers = new CustomersPanel();
        CashCutPanel cashcut = new CashCutPanel();
        ReportsPanel reports = new ReportsPanel();
        UsersPanel users = new UsersPanel();
        SettingsPanel settings = new SettingsPanel();
        ProfilePanel profile = new ProfilePanel();

        Map<String, javax.swing.JTextField> extra = new LinkedHashMap<>();
        extra.put(Settings.MIN_STOCK, settings.txt_set_minstock);
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put(Settings.MIN_STOCK, "5");

        add(view.btn_menu_sales, "sales", "Punto de venta", sales, new SalesController(sales), false);
        add(view.btn_menu_products, "products", "Productos", products, new ProductsController(products), false);
        add(view.btn_menu_categories, "categories", "Categorías", categories, new CategoriesController(categories), true);
        add(view.btn_menu_purchases, "purchases", "Entradas de mercancía", purchases, new PurchasesController(purchases), true);
        add(view.btn_menu_suppliers, "suppliers", "Proveedores", suppliers, new SuppliersController(suppliers), true);
        add(view.btn_menu_customers, "customers", "Clientes", customers, new CustomersController(customers), false);
        add(view.btn_menu_cashcut, "cashcut", "Corte de caja", cashcut, new CashCutController(cashcut), false);
        add(view.btn_menu_reports, "reports", "Reportes", reports, new ReportsController(reports), true);
        add(view.btn_menu_users, "users", "Usuarios", users, new UsersController(users), true);
        add(view.btn_menu_settings, "settings", "Configuración", settings,
                new SettingsController(settings, extra, defaults), true);
        add(view.btn_menu_profile, "profile", "Mi perfil", profile, new ProfileController(profile), false);

        view.lbl_user.setText(Session.getFullName());
        view.lbl_role.setText(Session.getRole());
        view.btn_logout.addActionListener(e -> logout());
        shortcut(KeyEvent.VK_F1, view.btn_menu_sales);
        view.setTitle(AppInfo.NAME + " - " + Settings.businessName());
        compactMenu();
        Utils.ScreenFit.fit(view, view.pnl_content);
        view.setLocationRelativeTo(null);
        view.setVisible(true);
        show(view.btn_menu_sales);
    }

    private void add(JButton button, String key, String title, JPanel panel, Refreshable controller, boolean adminOnly) {
        screens.put(button, new Screen(key, title, panel, controller, adminOnly));
        view.pnl_content.add(panel, key);
        if (adminOnly && !Session.isAdmin()) {
            button.setVisible(false);
            return;
        }
        button.addActionListener(e -> show(button));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != selected) {
                    button.setBackground(Theme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button != selected) {
                    button.setBackground(Theme.SIDEBAR);
                }
            }
        });
    }

    /** Recorre los botones visibles hacia arriba para no dejar huecos. */
    private void compactMenu() {
        int y = 100;
        for (JButton b : screens.keySet()) {
            if (b.isVisible()) {
                view.pnl_sidebar.remove(b);
                view.pnl_sidebar.add(b, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, y, 230, 44));
                y += 46;
            }
        }
        view.pnl_sidebar.revalidate();
    }

    private void shortcut(int key, JButton target) {
        view.getRootPane().registerKeyboardAction(e -> show(target), KeyStroke.getKeyStroke(key, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void show(JButton button) {
        Screen s = screens.get(button);
        if (s == null || (s.adminOnly && !Session.isAdmin())) {
            return;
        }
        if (selected != null) {
            selected.setBackground(Theme.SIDEBAR);
        }
        selected = button;
        button.setBackground(Theme.ACCENT);
        view.lbl_section.setText(s.title);
        cards.show(view.pnl_content, s.key);
        s.controller.refresh();
    }

    private void logout() {
        if (!Dialogs.confirm(view, "¿Cerrar la sesión de " + Session.getFullName() + "?")) {
            return;
        }
        Session.clear();
        view.dispose();
        current = null;
        new LoginController(new LoginView()).show();
    }
}
