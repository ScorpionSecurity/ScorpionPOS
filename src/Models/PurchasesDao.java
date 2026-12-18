package Models;

import Utils.Dates;
import Utils.Dialogs;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchasesDao {

    /** Registra la entrada y aumenta las existencias en una transaccion. */
    public int register(int supplierId, int userId, List<LineItem> items, boolean updateCost)
            throws SQLException, BusinessException {
        if (items.isEmpty()) {
            throw new BusinessException("La entrada no tiene productos.");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (LineItem i : items) {
            total = total.add(i.getSubtotal());
        }
        final BigDecimal fTotal = total;
        return Db.transaction(conn -> {
            int id = Db.insert(conn, "INSERT INTO purchases (supplier_id, user_id, total, created) VALUES (?,?,?,?)",
                    supplierId, userId, fTotal, Db.now());
            for (LineItem i : items) {
                Db.update(conn, "INSERT INTO purchase_details (purchase_id, product_id, quantity, cost, subtotal) "
                        + "VALUES (?,?,?,?,?)", id, i.getProductId(), i.getQuantity(), i.getPrice(), i.getSubtotal());
                int n = updateCost
                        ? Db.update(conn, "UPDATE products SET stock = stock + ?, cost_price = ? WHERE id = ?", i.getQuantity(), i.getPrice(), i.getProductId())
                        : Db.update(conn, "UPDATE products SET stock = stock + ? WHERE id = ?", i.getQuantity(),
                                i.getProductId());
                if (n == 0) {
                    throw new BusinessException("El producto \"" + i.getProductName() + "\" ya no existe.");
                }
            }
            return id;
        });
    }

    public Receipt receipt(int id) {
        Receipt r = new Receipt();
        try {
            Object[] h = Db.one("SELECT pu.id, pu.created, su.name, u.full_name FROM purchases pu "
                    + "JOIN suppliers su ON su.id = pu.supplier_id JOIN users u ON u.id = pu.user_id WHERE pu.id = ?", id);
            if (h == null) {
                return r;
            }
            r.setTitle("ENTRADA DE MERCANCÍA");
            r.setFolio(((Number) h[0]).intValue());
            r.setDate(Dates.format(SalesDao.toTs(h[1])));
            r.setPartyLabel("Proveedor:");
            r.setPartyName(String.valueOf(h[2]));
            r.setEmployeeLabel("Recibió:");
            r.setEmployee(String.valueOf(h[3]));
            r.setSignature(true);
            r.setShowTax(false);
            for (Object[] d : Db.query("SELECT d.product_id, p.name, d.quantity, d.cost FROM purchase_details d "
                    + "JOIN products p ON p.id = d.product_id WHERE d.purchase_id = ? ORDER BY d.id", id)) {
                r.getItems().add(new LineItem(((Number) d[0]).intValue(), String.valueOf(d[1]),
                        ((Number) d[2]).intValue(), (BigDecimal) d[3]));
            }
        } catch (SQLException e) {
            Dialogs.dbError("consultar la entrada", e);
        }
        return r;
    }

    /** Folio, Fecha, Proveedor, Recibio, Articulos, Total. */
    public List<Object[]> between(LocalDate from, LocalDate to) {
        List<Object[]> out = new ArrayList<>();
        try {
            for (Object[] r : Db.query("SELECT pu.id, pu.created, su.name, u.full_name, "
                    + "(SELECT SUM(quantity) FROM purchase_details d WHERE d.purchase_id = pu.id), pu.total "
                    + "FROM purchases pu JOIN suppliers su ON su.id = pu.supplier_id JOIN users u ON u.id = pu.user_id "
                    + "WHERE pu.created >= ? AND pu.created < ? ORDER BY pu.id DESC",
                    Timestamp.valueOf(from.atStartOfDay()), Timestamp.valueOf(to.plusDays(1).atStartOfDay()))) {
                out.add(new Object[]{r[0], Dates.format(SalesDao.toTs(r[1])), r[2], r[3], r[4], r[5]});
            }
        } catch (SQLException e) {
            Dialogs.dbError("consultar las entradas", e);
        }
        return out;
    }
}
