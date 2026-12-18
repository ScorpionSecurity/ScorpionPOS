package Controllers;

import Models.BusinessException;
import Models.CatalogDao;
import Models.ComboItem;
import Models.LineItem;
import Models.Product;
import Models.ProductsDao;
import Models.PurchasesDao;
import Models.Session;
import Utils.Dialogs;
import Utils.Money;
import Utils.TableUtil;
import Utils.Validator;
import Views.PurchasesPanel;
import Views.ReceiptDialog;
import Views.SearchDialog;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class PurchasesController implements Refreshable {

    private final PurchasesPanel v;
    private final ProductsDao products = new ProductsDao();
    private final CatalogDao catalog = new CatalogDao();
    private final PurchasesDao dao = new PurchasesDao();
    private Product current;

    public PurchasesController(PurchasesPanel v) {
        this.v = v;
        TableUtil.style(v.tbl_purchase, 3, 4, 5);
        TableUtil.widths(v.tbl_purchase, 0, 140, 330, 90, 100, 110);
        v.tbl_purchase.getColumnModel().removeColumn(v.tbl_purchase.getColumnModel().getColumn(0));
        v.txt_pur_code.addActionListener(e -> findByCode());
        v.btn_pur_search.addActionListener(e -> search());
        v.txt_pur_qty.addActionListener(e -> v.txt_pur_cost.requestFocusInWindow());
        v.txt_pur_cost.addActionListener(e -> add());
        v.btn_pur_add.addActionListener(e -> add());
        v.btn_pur_remove.addActionListener(e -> {
            int r = v.tbl_purchase.getSelectedRow();
            if (r < 0) {
                Dialogs.warning("Seleccione el renglón que desea quitar.");
                return;
            }
            ((DefaultTableModel) v.tbl_purchase.getModel()).removeRow(r);
            total();
        });
        v.btn_pur_save.addActionListener(e -> save());
        v.btn_pur_clear.addActionListener(e -> {
            if (v.tbl_purchase.getRowCount() == 0 || Dialogs.confirm("¿Descartar la entrada en curso?")) {
                clear();
            }
        });
    }

    @Override
    public void refresh() {
        Object sel = v.cmb_pur_supplier.getSelectedItem();
        v.cmb_pur_supplier.removeAllItems();
        for (ComboItem c : catalog.supplierItems()) {
            v.cmb_pur_supplier.addItem(c);
        }
        if (sel != null) {
            v.cmb_pur_supplier.setSelectedItem(sel);
        }
        v.txt_pur_code.requestFocusInWindow();
    }

    private void findByCode() {
        String code = v.txt_pur_code.getText().trim();
        if (code.isEmpty()) {
            return;
        }
        Product p = products.findByBarcode(code);
        if (p == null) {
            search();
        } else {
            choose(p);
        }
    }

    private void search() {
        Object[] row = SearchDialog.show(SwingUtilities.getWindowAncestor(v), "Buscar producto",
                new String[]{"Id", "Código", "Producto", "Precio", "Existencia"}, products::searchRows,
                v.txt_pur_code.getText().trim());
        if (row != null) {
            choose(products.find(Integer.parseInt(row[0].toString())));
        }
    }

    private void choose(Product p) {
        if (p == null) {
            return;
        }
        current = p;
        v.txt_pur_code.setText(p.barcode);
        v.lbl_pur_product.setText(p.name + "  (existencia " + p.stock + ")");
        v.txt_pur_cost.setText(Money.format(p.costPrice));
        v.txt_pur_qty.setText("");
        v.txt_pur_qty.requestFocusInWindow();
    }

    private void add() {
        if (current == null) {
            Dialogs.warning("Escriba el código del producto y presione Enter.");
            v.txt_pur_code.requestFocusInWindow();
            return;
        }
        Integer qty = Validator.positiveInt(v.txt_pur_qty.getText());
        BigDecimal cost = Validator.positiveMoney(v.txt_pur_cost.getText());
        if (qty == null) {
            Dialogs.warning("La cantidad debe ser un número entero mayor que 0.");
            v.txt_pur_qty.requestFocusInWindow();
            return;
        }
        if (cost == null) {
            Dialogs.warning("El costo debe ser mayor que 0 con máximo 2 decimales.");
            v.txt_pur_cost.requestFocusInWindow();
            return;
        }
        DefaultTableModel m = (DefaultTableModel) v.tbl_purchase.getModel();
        for (int r = 0; r < m.getRowCount(); r++) {
            if (Integer.parseInt(m.getValueAt(r, 0).toString()) == current.id) {
                Dialogs.warning("El producto ya está en la lista. Quítelo para cambiar la cantidad.");
                return;
            }
        }
        m.addRow(new Object[]{current.id, current.barcode, current.name, qty, Money.format(cost),
            Money.format(Money.subtotal(cost, qty))});
        current = null;
        v.txt_pur_code.setText("");
        v.txt_pur_qty.setText("");
        v.txt_pur_cost.setText("");
        v.lbl_pur_product.setText("-");
        v.cmb_pur_supplier.setEnabled(false);
        total();
        v.txt_pur_code.requestFocusInWindow();
    }

    private BigDecimal total() {
        BigDecimal t = BigDecimal.ZERO;
        DefaultTableModel m = (DefaultTableModel) v.tbl_purchase.getModel();
        for (int r = 0; r < m.getRowCount(); r++) {
            t = t.add(Money.of(m.getValueAt(r, 5)));
        }
        v.lbl_pur_total.setText("$" + Money.format(t));
        if (m.getRowCount() == 0) {
            v.cmb_pur_supplier.setEnabled(true);
        }
        return t;
    }

    private void clear() {
        TableUtil.clear(v.tbl_purchase);
        current = null;
        v.txt_pur_code.setText("");
        v.txt_pur_qty.setText("");
        v.txt_pur_cost.setText("");
        v.lbl_pur_product.setText("-");
        total();
    }

    private void save() {
        DefaultTableModel m = (DefaultTableModel) v.tbl_purchase.getModel();
        ComboItem sup = (ComboItem) v.cmb_pur_supplier.getSelectedItem();
        if (sup == null) {
            Dialogs.warning("Registre primero un proveedor en el módulo Proveedores.");
            return;
        }
        if (m.getRowCount() == 0) {
            Dialogs.warning("Agregue al menos un producto.");
            return;
        }
        List<LineItem> items = new ArrayList<>();
        for (int r = 0; r < m.getRowCount(); r++) {
            items.add(new LineItem(Integer.parseInt(m.getValueAt(r, 0).toString()), String.valueOf(m.getValueAt(r, 2)),
                    Integer.parseInt(m.getValueAt(r, 3).toString()), Money.of(m.getValueAt(r, 4))));
        }
        if (!Dialogs.confirm("¿Registrar la entrada de " + sup.getName() + " por $" + Money.format(total()) + "?")) {
            return;
        }
        try {
            int folio = dao.register(sup.getId(), Session.getId(), items, v.chk_pur_update_cost.isSelected());
            clear();
            ReceiptDialog.show(SwingUtilities.getWindowAncestor(v), dao.receipt(folio));
        } catch (BusinessException e) {
            Dialogs.warning(e.getMessage());
        } catch (SQLException e) {
            Dialogs.dbError("registrar la entrada", e);
        }
    }
}
