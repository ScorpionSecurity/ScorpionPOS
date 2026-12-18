package Controllers;

import Models.CatalogDao;
import Utils.Dialogs;
import Utils.TableUtil;
import Utils.Validator;
import Views.CustomersPanel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class CustomersController implements Refreshable {

    private final CustomersPanel v;
    private final CatalogDao dao = new CatalogDao();
    private final Map<Integer, String> addresses = new HashMap<>();
    private int currentId = 0;

    public CustomersController(CustomersPanel v) {
        this.v = v;
        TableUtil.style(v.tbl_customers, 5);
        TableUtil.widths(v.tbl_customers, 45, 300, 130, 250, 140, 80);
        v.btn_cus_save.addActionListener(e -> save());
        v.btn_cus_delete.addActionListener(e -> delete());
        v.btn_cus_clear.addActionListener(e -> clear());
        v.txt_cus_search.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                load();
            }
        });
        v.tbl_customers.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = v.tbl_customers.getSelectedRow();
                if (r < 0) {
                    return;
                }
                currentId = Integer.parseInt(v.tbl_customers.getValueAt(r, 0).toString());
                v.txt_cus_id.setText(String.valueOf(currentId));
                v.txt_cus_name.setText(SuppliersController.s(v.tbl_customers.getValueAt(r, 1)));
                v.txt_cus_phone.setText(SuppliersController.s(v.tbl_customers.getValueAt(r, 2)));
                v.txt_cus_email.setText(SuppliersController.s(v.tbl_customers.getValueAt(r, 3)));
                v.txt_cus_rfc.setText(SuppliersController.s(v.tbl_customers.getValueAt(r, 4)));
                v.txt_cus_address.setText(addresses.getOrDefault(currentId, ""));
            }
        });
    }

    @Override
    public void refresh() {
        clear();
        load();
    }

    private void load() {
        DefaultTableModel m = TableUtil.clear(v.tbl_customers);
        addresses.clear();
        for (Object[] r : dao.customers(v.txt_cus_search.getText())) {
            addresses.put(((Number) r[0]).intValue(), SuppliersController.s(r[6]));
            m.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5]});
        }
    }

    private void clear() {
        currentId = 0;
        v.txt_cus_id.setText("Nuevo");
        v.txt_cus_name.setText("");
        v.txt_cus_phone.setText("");
        v.txt_cus_email.setText("");
        v.txt_cus_rfc.setText("");
        v.txt_cus_address.setText("");
        v.tbl_customers.clearSelection();
    }

    private void save() {
        String name = Validator.text(v.txt_cus_name);
        String email = Validator.text(v.txt_cus_email);
        String phone = Validator.text(v.txt_cus_phone);
        String rfc = Validator.text(v.txt_cus_rfc).toUpperCase();
        if (name.isEmpty()) {
            Dialogs.warning("El nombre del cliente es obligatorio.");
            return;
        }
        if (currentId == 1) {
            Dialogs.warning("El cliente \"Público en general\" no se puede modificar.");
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
        if (!rfc.isEmpty() && !rfc.matches("^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$")) {
            Dialogs.warning("El RFC no tiene un formato válido (12 o 13 caracteres).");
            return;
        }
        if (dao.saveCustomer(currentId, name, phone, email, rfc, Validator.text(v.txt_cus_address))) {
            Dialogs.info("Cliente guardado.");
            clear();
            load();
        }
    }

    private void delete() {
        if (currentId == 0) {
            Dialogs.warning("Seleccione un cliente de la tabla.");
            return;
        }
        if (currentId == 1) {
            Dialogs.warning("El cliente \"Público en general\" no se puede eliminar.");
            return;
        }
        if (Dialogs.confirm("¿Eliminar al cliente \"" + v.txt_cus_name.getText() + "\"?") && dao.deleteCustomer(currentId)) {
            clear();
            load();
        }
    }
}
