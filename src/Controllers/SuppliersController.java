package Controllers;

import Models.CatalogDao;
import Utils.Dialogs;
import Utils.TableUtil;
import Utils.Validator;
import Views.SuppliersPanel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.table.DefaultTableModel;

public class SuppliersController implements Refreshable {

    private final SuppliersPanel v;
    private final CatalogDao dao = new CatalogDao();
    private int currentId = 0;

    public SuppliersController(SuppliersPanel v) {
        this.v = v;
        TableUtil.style(v.tbl_suppliers);
        TableUtil.widths(v.tbl_suppliers, 45, 220, 150, 110, 190, 260);
        v.btn_sup_save.addActionListener(e -> save());
        v.btn_sup_delete.addActionListener(e -> delete());
        v.btn_sup_clear.addActionListener(e -> clear());
        v.txt_sup_search.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                load();
            }
        });
        v.tbl_suppliers.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = v.tbl_suppliers.getSelectedRow();
                if (r < 0) {
                    return;
                }
                currentId = Integer.parseInt(v.tbl_suppliers.getValueAt(r, 0).toString());
                v.txt_sup_id.setText(String.valueOf(currentId));
                v.txt_sup_name.setText(s(v.tbl_suppliers.getValueAt(r, 1)));
                v.txt_sup_contact.setText(s(v.tbl_suppliers.getValueAt(r, 2)));
                v.txt_sup_phone.setText(s(v.tbl_suppliers.getValueAt(r, 3)));
                v.txt_sup_email.setText(s(v.tbl_suppliers.getValueAt(r, 4)));
                v.txt_sup_address.setText(s(v.tbl_suppliers.getValueAt(r, 5)));
            }
        });
    }

    static String s(Object o) {
        return o == null ? "" : o.toString();
    }

    @Override
    public void refresh() {
        clear();
        load();
    }

    private void load() {
        DefaultTableModel m = TableUtil.clear(v.tbl_suppliers);
        for (Object[] r : dao.suppliers(v.txt_sup_search.getText())) {
            m.addRow(r);
        }
    }

    private void clear() {
        currentId = 0;
        v.txt_sup_id.setText("Nuevo");
        v.txt_sup_name.setText("");
        v.txt_sup_contact.setText("");
        v.txt_sup_phone.setText("");
        v.txt_sup_email.setText("");
        v.txt_sup_address.setText("");
        v.tbl_suppliers.clearSelection();
    }

    private void save() {
        String name = Validator.text(v.txt_sup_name);
        String email = Validator.text(v.txt_sup_email);
        String phone = Validator.text(v.txt_sup_phone);
        if (name.isEmpty()) {
            Dialogs.warning("El nombre del proveedor es obligatorio.");
            return;
        }
        if (!email.isEmpty() && !Validator.isEmail(email)) {
            Dialogs.warning("El correo electrónico no es válido.");
            return;
        }
        if (!phone.isEmpty() && !Validator.isPhone(phone)) {
            Dialogs.warning("El teléfono no es válido (7 a 20 dígitos).");
            return;
        }
        if (dao.saveSupplier(currentId, name, Validator.text(v.txt_sup_contact), phone, email,
                Validator.text(v.txt_sup_address))) {
            Dialogs.info("Proveedor guardado.");
            clear();
            load();
        }
    }

    private void delete() {
        if (currentId == 0) {
            Dialogs.warning("Seleccione un proveedor de la tabla.");
            return;
        }
        if (Dialogs.confirm("¿Eliminar al proveedor \"" + v.txt_sup_name.getText() + "\"?") && dao.deleteSupplier(currentId)) {
            clear();
            load();
        }
    }
}
