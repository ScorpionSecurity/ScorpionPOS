package Controllers;

import Models.PurchasesDao;
import Models.SalesDao;
import Models.Session;
import Utils.CsvExport;
import Utils.Dates;
import Utils.Dialogs;
import Utils.Money;
import Utils.TableUtil;
import Utils.Theme;
import Views.ReceiptDialog;
import Views.ReportsPanel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ReportsController implements Refreshable {

    private static final int SALES = 0, TOP = 1, LOW = 2, PURCHASES = 3, CASHIER = 4;

    private final ReportsPanel v;
    private final SalesDao sales = new SalesDao();
    private final PurchasesDao purchases = new PurchasesDao();
    private int shown = -1;

    public ReportsController(ReportsPanel v) {
        this.v = v;
        v.btn_rep_query.addActionListener(e -> query());
        v.btn_rep_export.addActionListener(e -> CsvExport.export(v, v.tbl_report,
                String.valueOf(v.cmb_rep_type.getSelectedItem()) + " " + v.txt_rep_from.getText().replace('/', '-')));
        v.btn_rep_reprint.addActionListener(e -> reprint());
        v.btn_rep_cancel.addActionListener(e -> cancel());
        v.cmb_rep_type.addActionListener(e -> query());
        v.tbl_report.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    reprint();
                }
            }
        });
    }

    @Override
    public void refresh() {
        if (v.txt_rep_from.getText().trim().isEmpty()) {
            v.txt_rep_from.setText(Dates.format(LocalDate.now().withDayOfMonth(1)));
            v.txt_rep_to.setText(Dates.today());
        }
        query();
    }

    private void setColumns(String... cols) {
        DefaultTableModel m = new DefaultTableModel(cols, 0);
        v.tbl_report.setModel(m);
    }

    private void query() {
        LocalDate from = Dates.parse(v.txt_rep_from.getText());
        LocalDate to = Dates.parse(v.txt_rep_to.getText());
        if (from == null || to == null || to.isBefore(from)) {
            Dialogs.warning("Revise las fechas (dd/mm/aaaa). La fecha final no puede ser anterior a la inicial.");
            return;
        }
        int type = v.cmb_rep_type.getSelectedIndex();
        shown = type;
        BigDecimal sum = BigDecimal.ZERO;
        int rows = 0;
        switch (type) {
            case SALES: {
                setColumns("Folio", "Fecha", "Cliente", "Cajero", "Forma de pago", "Total", "Estado");
                DefaultTableModel m = (DefaultTableModel) v.tbl_report.getModel();
                for (Object[] r : sales.salesBetween(from, to)) {
                    if ("Pagada".equals(r[6])) {
                        sum = sum.add((BigDecimal) r[5]);
                    }
                    r[5] = Money.format((BigDecimal) r[5]);
                    m.addRow(r);
                    rows++;
                }
                TableUtil.styleWith(v.tbl_report, (t, r) -> "Cancelada".equals(t.getValueAt(r, 6)) ? Theme.ROW_DANGER : null, 5);
                TableUtil.widths(v.tbl_report, 60, 130, 230, 170, 110, 100, 90);
                v.lbl_rep_summary.setText(rows + " ventas  ·  Total cobrado: $" + Money.format(sum));
                break;
            }
            case TOP: {
                setColumns("Código", "Producto", "Unidades", "Importe", "Ganancia");
                DefaultTableModel m = (DefaultTableModel) v.tbl_report.getModel();
                BigDecimal gain = BigDecimal.ZERO;
                for (Object[] r : sales.topProducts(from, to)) {
                    sum = sum.add((BigDecimal) r[3]);
                    gain = gain.add((BigDecimal) r[4]);
                    m.addRow(new Object[]{r[0], r[1], r[2], Money.format((BigDecimal) r[3]),
                        Session.isAdmin() ? Money.format((BigDecimal) r[4]) : "—"});
                    rows++;
                }
                TableUtil.style(v.tbl_report, 2, 3, 4);
                TableUtil.widths(v.tbl_report, 140, 420, 100, 120, 120);
                v.lbl_rep_summary.setText(rows + " productos  ·  Vendido: $" + Money.format(sum) + "  ·  Ganancia: $"
                        + Money.format(gain));
                break;
            }
            case LOW: {
                setColumns("Código", "Producto", "Categoría", "Existencia", "Mínimo");
                DefaultTableModel m = (DefaultTableModel) v.tbl_report.getModel();
                for (Object[] r : sales.lowStock()) {
                    m.addRow(r);
                    rows++;
                }
                TableUtil.styleWith(v.tbl_report, (t, r) -> Theme.ROW_DANGER, 3, 4);
                TableUtil.widths(v.tbl_report, 140, 420, 180, 100, 100);
                v.lbl_rep_summary.setText(rows + " productos por surtir (no depende de las fechas)");
                break;
            }
            case PURCHASES: {
                setColumns("Folio", "Fecha", "Proveedor", "Recibió", "Piezas", "Total");
                DefaultTableModel m = (DefaultTableModel) v.tbl_report.getModel();
                for (Object[] r : purchases.between(from, to)) {
                    sum = sum.add((BigDecimal) r[5]);
                    r[5] = Money.format((BigDecimal) r[5]);
                    m.addRow(r);
                    rows++;
                }
                TableUtil.style(v.tbl_report, 4, 5);
                TableUtil.widths(v.tbl_report, 60, 140, 300, 200, 90, 120);
                v.lbl_rep_summary.setText(rows + " entradas  ·  Total comprado: $" + Money.format(sum));
                break;
            }
            default: {
                setColumns("Cajero", "Ventas", "Total");
                DefaultTableModel m = (DefaultTableModel) v.tbl_report.getModel();
                for (Object[] r : sales.byCashier(from, to)) {
                    sum = sum.add((BigDecimal) r[2]);
                    m.addRow(new Object[]{r[0], r[1], Money.format((BigDecimal) r[2])});
                    rows++;
                }
                TableUtil.style(v.tbl_report, 1, 2);
                v.lbl_rep_summary.setText("Total: $" + Money.format(sum));
            }
        }
        boolean docs = type == SALES || type == PURCHASES;
        v.btn_rep_reprint.setEnabled(docs);
        v.btn_rep_cancel.setEnabled(type == SALES && Session.isAdmin());
    }

    private void reprint() {
        Integer id = TableUtil.selectedId(v.tbl_report);
        if (id == null || (shown != SALES && shown != PURCHASES)) {
            if (shown == SALES || shown == PURCHASES) {
                Dialogs.warning("Seleccione un renglón de la tabla.");
            }
            return;
        }
        ReceiptDialog.show(SwingUtilities.getWindowAncestor(v), shown == SALES ? sales.receipt(id) : purchases.receipt(id));
    }

    private void cancel() {
        Integer id = TableUtil.selectedId(v.tbl_report);
        if (shown != SALES || id == null) {
            Dialogs.warning("Seleccione una venta del reporte de Ventas.");
            return;
        }
        if (!Session.isAdmin()) {
            Dialogs.warning("Solo un Administrador puede cancelar ventas.");
            return;
        }
        if (Dialogs.confirm("¿Cancelar la venta con folio " + id + "?\nLas piezas regresarán al inventario.")
                && sales.cancel(id, Session.getId())) {
            Dialogs.info("Venta cancelada.");
            query();
        }
    }
}
