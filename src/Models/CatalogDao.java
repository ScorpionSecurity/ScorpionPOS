package Models;

import Utils.Dialogs;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Categorias, proveedores y clientes. */
public class CatalogDao {

    private static String like(String f) {
        return "%" + (f == null ? "" : f.trim()) + "%";
    }

    // ---------------------------------------------------------- categorias
    public List<Object[]> categories(String filter) {
        try {
            return Db.query("SELECT c.id, c.name, COUNT(p.id) FROM categories c "
                    + "LEFT JOIN products p ON p.category_id = c.id WHERE c.name LIKE ? "
                    + "GROUP BY c.id, c.name ORDER BY c.name", like(filter));
        } catch (SQLException e) {
            Dialogs.dbError("consultar las categorías", e);
            return new ArrayList<>();
        }
    }

    public List<ComboItem> categoryItems() {
        List<ComboItem> items = new ArrayList<>();
        for (Object[] r : categories("")) {
            items.add(new ComboItem(((Number) r[0]).intValue(), String.valueOf(r[1])));
        }
        return items;
    }

    public boolean saveCategory(int id, String name) {
        try {
            if (id == 0) {
                Db.update("INSERT INTO categories (name) VALUES (?)", name);
            } else {
                Db.update("UPDATE categories SET name = ? WHERE id = ?", name, id);
            }
            return true;
        } catch (SQLException e) {
            Dialogs.dbError("guardar la categoría", e);
            return false;
        }
    }

    public boolean deleteCategory(int id) {
        try {
            return Db.update("DELETE FROM categories WHERE id = ?", id) > 0;
        } catch (SQLException e) {
            Dialogs.dbError("eliminar la categoría", e);
            return false;
        }
    }

    // ---------------------------------------------------------- proveedores
    public List<Object[]> suppliers(String filter) {
        try {
            return Db.query("SELECT id, name, contact, phone, email, address FROM suppliers "
                    + "WHERE name LIKE ? OR contact LIKE ? ORDER BY name", like(filter), like(filter));
        } catch (SQLException e) {
            Dialogs.dbError("consultar los proveedores", e);
            return new ArrayList<>();
        }
    }

    public List<ComboItem> supplierItems() {
        List<ComboItem> items = new ArrayList<>();
        for (Object[] r : suppliers("")) {
            items.add(new ComboItem(((Number) r[0]).intValue(), String.valueOf(r[1])));
        }
        return items;
    }

    public boolean saveSupplier(int id, String name, String contact, String phone, String email, String address) {
        try {
            if (id == 0) {
                Db.update("INSERT INTO suppliers (name, contact, phone, email, address) VALUES (?,?,?,?,?)",
                        name, contact, phone, email, address);
            } else {
                Db.update("UPDATE suppliers SET name=?, contact=?, phone=?, email=?, address=? WHERE id=?",
                        name, contact, phone, email, address, id);
            }
            return true;
        } catch (SQLException e) {
            Dialogs.dbError("guardar el proveedor", e);
            return false;
        }
    }

    public boolean deleteSupplier(int id) {
        try {
            return Db.update("DELETE FROM suppliers WHERE id = ?", id) > 0;
        } catch (SQLException e) {
            Dialogs.dbError("eliminar el proveedor", e);
            return false;
        }
    }

    // ---------------------------------------------------------- clientes
    public List<Object[]> customers(String filter) {
        try {
            return Db.query("SELECT c.id, c.full_name, c.phone, c.email, c.rfc, "
                    + "(SELECT COUNT(*) FROM sales s WHERE s.customer_id = c.id AND s.status = 'Pagada'), c.address "
                    + "FROM customers c WHERE c.full_name LIKE ? OR c.phone LIKE ? OR c.rfc LIKE ? "
                    + "ORDER BY c.id = 1 DESC, c.full_name", like(filter), like(filter), like(filter));
        } catch (SQLException e) {
            Dialogs.dbError("consultar los clientes", e);
            return new ArrayList<>();
        }
    }

    public List<ComboItem> customerItems() {
        List<ComboItem> items = new ArrayList<>();
        for (Object[] r : customers("")) {
            items.add(new ComboItem(((Number) r[0]).intValue(), String.valueOf(r[1])));
        }
        return items;
    }

    public boolean saveCustomer(int id, String name, String phone, String email, String rfc, String address) {
        try {
            if (id == 0) {
                Db.update("INSERT INTO customers (full_name, phone, email, rfc, address) VALUES (?,?,?,?,?)",
                        name, phone, email, rfc, address);
            } else {
                Db.update("UPDATE customers SET full_name=?, phone=?, email=?, rfc=?, address=? WHERE id=?",
                        name, phone, email, rfc, address, id);
            }
            return true;
        } catch (SQLException e) {
            Dialogs.dbError("guardar el cliente", e);
            return false;
        }
    }

    public boolean deleteCustomer(int id) {
        try {
            return Db.update("DELETE FROM customers WHERE id = ?", id) > 0;
        } catch (SQLException e) {
            Dialogs.dbError("eliminar el cliente", e);
            return false;
        }
    }
}
