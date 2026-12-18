package Controllers;

import Models.CatalogDao;
import Utils.Dialogs;
import Utils.TableUtil;
import Utils.Validator;
import Views.CategoriesPanel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.table.DefaultTableModel;

public class CategoriesController implements Refreshable {

    private final CategoriesPanel v;
    private final CatalogDao dao = new CatalogDao();
    private int currentId = 0;

    public CategoriesController(CategoriesPanel v) {
        this.v = v;
        TableUtil.style(v.tbl_categories, 2);
        TableUtil.widths(v.tbl_categories, 60, 600, 120);
        v.btn_cat_save.addActionListener(e -> save());
        v.btn_cat_delete.addActionListener(e -> delete());
        v.btn_cat_clear.addActionListener(e -> clear());
        v.txt_cat_name.addActionListener(e -> save());
        v.txt_cat_search.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                load();
            }
        });
        v.tbl_categories.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Integer id = TableUtil.selectedId(v.tbl_categories);
                if (id != null) {
                    currentId = id;
                    v.txt_cat_id.setText(String.valueOf(id));
                    v.txt_cat_name.setText(TableUtil.selectedText(v.tbl_categories, 1));
                }
            }
        });
    }

    @Override
    public void refresh() {
        clear();
        load();
    }

    private void load() {
        DefaultTableModel m = TableUtil.clear(v.tbl_categories);
        for (Object[] r : dao.categories(v.txt_cat_search.getText())) {
            m.addRow(r);
        }
    }

    private void clear() {
        currentId = 0;
        v.txt_cat_id.setText("Nuevo");
        v.txt_cat_name.setText("");
        v.tbl_categories.clearSelection();
        v.txt_cat_name.requestFocusInWindow();
    }

    private void save() {
        String name = Validator.text(v.txt_cat_name);
        if (name.isEmpty()) {
            Dialogs.warning("Escriba el nombre de la categoría.");
            return;
        }
        if (dao.saveCategory(currentId, name)) {
            clear();
            load();
        }
    }

    private void delete() {
        if (currentId == 0) {
            Dialogs.warning("Seleccione una categoría de la tabla.");
            return;
        }
        if (Dialogs.confirm("¿Eliminar la categoría \"" + v.txt_cat_name.getText() + "\"?\n"
                + "Sus productos quedarán sin categoría.") && dao.deleteCategory(currentId)) {
            clear();
            load();
        }
    }
}
