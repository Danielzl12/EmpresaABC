package vista;

import logica.GestorEmpleados;
import modelo.Empleado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Ventana principal de la aplicación Empresa ABC.
 * Incluye botones de Modificar y Eliminar directamente en cada fila de la tabla.
 */
public class VentanaPrincipal extends JFrame {

    private GestorEmpleados   gestor;
    private JTable            tablaEmpleados;
    private DefaultTableModel modeloTabla;
    private JLabel            lblEstado;
    private JLabel            lblCantidad;

    // Paleta de colores
    private static final Color AZUL_OSCURO = new Color(25,  60,  110);
    private static final Color AZUL_MEDIO  = new Color(52,  110, 180);
    private static final Color VERDE       = new Color(40,  167,  69);
    private static final Color ROJO        = new Color(220,  53,  69);
    private static final Color NARANJA     = new Color(230, 120,  20);
    private static final Color FONDO       = new Color(245, 247, 250);
    private static final Color HEADER_BG   = new Color(34,  74,  140);

    // ─── Constructor ───────────────────────────────────────────────
    public VentanaPrincipal() {
        gestor = new GestorEmpleados();
        gestor.cargarDatosPrueba();
        inicializarVentana();
        crearComponentes();
        actualizarTabla();
    }

    // ─── Configuración base ────────────────────────────────────────
    private void inicializarVentana() {
        setTitle("Empresa ABC — Gestión de Empleados con Búsqueda HASH");
        setSize(1060, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(FONDO);
    }

    private void crearComponentes() {
        add(crearEncabezado(),    BorderLayout.NORTH);
        add(crearCentro(),        BorderLayout.CENTER);
        add(crearPanelBotones(),  BorderLayout.SOUTH);
    }

    // ═══════════════════════════════════════════════════════════════
    //   ENCABEZADO
    // ═══════════════════════════════════════════════════════════════
    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(AZUL_OSCURO);
        panel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("🏢  Empresa ABC — Sistema de Bonificaciones");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titulo.setForeground(Color.WHITE);

        JLabel sub = new JLabel(
            "Bono 5% a los 30 empleados de menor remuneración  |  Búsqueda por función HASH");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(170, 205, 240));

        textos.add(titulo);
        textos.add(sub);

        lblCantidad = new JLabel();
        lblCantidad.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCantidad.setForeground(new Color(160, 220, 160));
        lblCantidad.setHorizontalAlignment(SwingConstants.RIGHT);

        panel.add(textos,      BorderLayout.CENTER);
        panel.add(lblCantidad, BorderLayout.EAST);
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════
    //   PANEL CENTRAL — tabla con botones por fila
    // ═══════════════════════════════════════════════════════════════
    private JPanel crearCentro() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(12, 15, 6, 15));

        // Columnas de la tabla
        String[] columnas = {"RUT", "Sueldo ($)", "Bonificación 5% ($)", "Estado", "Acciones"};

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 4; // solo la columna Acciones es interactiva
            }
            @Override
            public Class<?> getColumnClass(int col) {
                return String.class;
            }
        };

        tablaEmpleados = new JTable(modeloTabla);
        tablaEmpleados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaEmpleados.setRowHeight(38);
        tablaEmpleados.setGridColor(new Color(220, 225, 232));
        tablaEmpleados.setShowVerticalLines(false);
        tablaEmpleados.setSelectionBackground(new Color(210, 230, 255));
        tablaEmpleados.setIntercellSpacing(new Dimension(0, 1));
        tablaEmpleados.setFocusable(false);

        // ── Encabezado con color fijo ───────────────────────────────
        JTableHeader header = tablaEmpleados.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));

        // Renderer propio para que el color del header no lo pise el L&F
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.CENTER);
                setOpaque(true);
            }
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setText(val == null ? "" : val.toString());
                setBackground(HEADER_BG);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setBorder(BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(80, 120, 190)));
                return this;
            }
        });

        // ── Anchos de columna ───────────────────────────────────────
        tablaEmpleados.getColumnModel().getColumn(0).setPreferredWidth(110);
        tablaEmpleados.getColumnModel().getColumn(1).setPreferredWidth(155);
        tablaEmpleados.getColumnModel().getColumn(2).setPreferredWidth(155);
        tablaEmpleados.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaEmpleados.getColumnModel().getColumn(4).setPreferredWidth(200);

        // Alineación centrada para columnas 0-3
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 4; i++) {
            tablaEmpleados.getColumnModel().getColumn(i).setCellRenderer(centrado);
        }

        // ── Renderer y Editor para la columna Acciones ─────────────
        tablaEmpleados.getColumnModel().getColumn(4).setCellRenderer(new AccionesRenderer());
        tablaEmpleados.getColumnModel().getColumn(4).setCellEditor(new AccionesEditor());

        JScrollPane scroll = new JScrollPane(tablaEmpleados);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(190, 205, 225)));
        scroll.getViewport().setBackground(Color.WHITE);

        // ── Barra de estado ─────────────────────────────────────────
        lblEstado = new JLabel(
            "  Sistema listo. Use los botones inferiores o los botones en cada fila.");
        lblEstado.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblEstado.setForeground(new Color(80, 80, 100));
        lblEstado.setBorder(new EmptyBorder(3, 5, 3, 5));

        panel.add(scroll,    BorderLayout.CENTER);
        panel.add(lblEstado, BorderLayout.SOUTH);
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════
    //   RENDERER — dibuja los botones en cada fila (solo visual)
    // ═══════════════════════════════════════════════════════════════
    class AccionesRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            return panelBotonesAccion(isSelected);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //   EDITOR — responde a los clics en los botones de cada fila
    // ═══════════════════════════════════════════════════════════════
    class AccionesEditor extends AbstractCellEditor implements TableCellEditor {

        private final JPanel  panel;
        private final JButton btnMod;
        private final JButton btnElim;
        private int filaActual;

        AccionesEditor() {
            panel  = panelBotonesAccion(false);
            btnMod  = (JButton) panel.getComponent(0);
            btnElim = (JButton) panel.getComponent(1);

            btnMod.addActionListener(e -> {
                fireEditingStopped();
                accionModificarFila(filaActual);
            });
            btnElim.addActionListener(e -> {
                fireEditingStopped();
                accionEliminarFila(filaActual);
            });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int column) {
            filaActual = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() { return null; }
    }

    // ─── Panel con los dos botones de acción ───────────────────────
    private JPanel panelBotonesAccion(boolean seleccionado) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 5));
        p.setBackground(seleccionado ? new Color(210, 230, 255) : Color.WHITE);
        p.add(botonFila(" Modificar", NARANJA));
        p.add(botonFila(" Eliminar",  ROJO));
        return p;
    }

    private JButton botonFila(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(105, 26));
        return btn;
    }

    // ─── Modificar desde la fila ───────────────────────────────────
    private void accionModificarFila(int fila) {
        if (fila < 0 || fila >= modeloTabla.getRowCount()) return;

        String rutStr    = modeloTabla.getValueAt(fila, 0).toString();
        String sueldoStr = modeloTabla.getValueAt(fila, 1).toString()
                           .replace("$", "").replace(",", "");

        int    rutInt    = Integer.parseInt(rutStr.trim());
        double sueldoAct = Double.parseDouble(sueldoStr.trim());

        String nuevoStr = JOptionPane.showInputDialog(
            this,
            "<html>Empleado RUT: <b>" + rutInt + "</b><br>"
            + "Sueldo actual: <b>$" + String.format("%,.2f", sueldoAct) + "</b><br><br>"
            + "Nuevo sueldo:</html>",
            "Modificar Sueldo", JOptionPane.PLAIN_MESSAGE);

        if (nuevoStr == null || nuevoStr.isBlank()) return;
        try {
            double nuevo = Double.parseDouble(nuevoStr.trim());
            if (nuevo <= 0) { mostrarError("El sueldo debe ser mayor a 0."); return; }
            gestor.modificarSueldo(rutInt, nuevo);
            actualizarTabla();
            mostrarEstado("✏️ RUT " + rutInt + " → nuevo sueldo $" + String.format("%,.2f", nuevo));
        } catch (NumberFormatException ex) {
            mostrarError("Ingrese un número válido.");
        }
    }

    // ─── Eliminar desde la fila ────────────────────────────────────
    private void accionEliminarFila(int fila) {
        if (fila < 0 || fila >= modeloTabla.getRowCount()) return;

        String rutStr = modeloTabla.getValueAt(fila, 0).toString();
        int    rutInt = Integer.parseInt(rutStr.trim());

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "<html>¿Eliminar al empleado con RUT <b>" + rutInt + "</b>?</html>",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            gestor.eliminarEmpleado(rutInt);
            actualizarTabla();
            mostrarEstado("🗑️ Empleado RUT " + rutInt + " eliminado.");
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //   PANEL DE BOTONES INFERIORES
    // ═══════════════════════════════════════════════════════════════
    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 4));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(4, 15, 14, 15));

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 4));
        fila1.setBackground(FONDO);
        JLabel l1 = new JLabel("CRUD: ");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fila1.add(l1);
        fila1.add(btn(" Agregar",          VERDE,                 e -> accionAgregar()));
        fila1.add(btn(" Buscar por RUT",    AZUL_MEDIO,            e -> accionBuscar()));
        fila1.add(btn(" Modificar Sueldo",  NARANJA,               e -> accionModificar()));
        fila1.add(btn(" Eliminar",          ROJO,                  e -> accionEliminar()));
        fila1.add(btn(" Actualizar",         new Color(90,90,170),  e -> actualizarTabla()));

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 4));
        fila2.setBackground(FONDO);
        JLabel l2 = new JLabel("Bonificaciones: ");
        l2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fila2.add(l2);
        fila2.add(btn(" Ver Beneficiados",  new Color(60,130,60),  e -> accionVerBeneficiados()));
        fila2.add(btn(" Mayor Bono",         new Color(120,50,150), e -> accionMayorBonificacion()));
        fila2.add(btn(" Menor Bono",         new Color(40,100,160), e -> accionMenorBonificacion()));
        fila2.add(btn(" Costo Total",        new Color(160,90,20),  e -> accionCostoTotal()));
        fila2.add(btn(" Cargar Pruebas",     new Color(70,70,70),   e -> accionCargarPruebas()));

        panel.add(fila1);
        panel.add(fila2);
        return panel;
    }

    private JButton btn(String txt, Color bg, ActionListener ac) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(165, 32));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { b.setBackground(bg); }
        });
        b.addActionListener(ac);
        return b;
    }

    // ═══════════════════════════════════════════════════════════════
    //   ACCIONES DE LOS BOTONES INFERIORES
    // ═══════════════════════════════════════════════════════════════
    private void accionAgregar() {
        JTextField fRut    = new JTextField();
        JTextField fSueldo = new JTextField();
        JPanel form = new JPanel(new GridLayout(4, 1, 5, 5));
        form.add(new JLabel("RUT del empleado:")); form.add(fRut);
        form.add(new JLabel("Sueldo:"));           form.add(fSueldo);

        int ok = JOptionPane.showConfirmDialog(
            this, form, "Agregar Empleado",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            int    rut    = Integer.parseInt(fRut.getText().trim());
            double sueldo = Double.parseDouble(fSueldo.getText().trim());
            if (sueldo <= 0) { mostrarError("El sueldo debe ser positivo."); return; }

            if (gestor.agregarEmpleado(rut, sueldo)) {
                actualizarTabla();
                mostrarEstado(" Empleado RUT " + rut + " agregado.");
            } else {
                mostrarError("El RUT ya existe o el sistema está lleno (máx. 100).");
            }
        } catch (NumberFormatException ex) { mostrarError("Ingrese números válidos."); }
    }

    private void accionBuscar() {
        String s = JOptionPane.showInputDialog(this, "RUT a buscar (búsqueda HASH):");
        if (s == null || s.isBlank()) return;
        try {
            Empleado e = gestor.buscarPorRut(Integer.parseInt(s.trim()));
            if (e != null) {
                JOptionPane.showMessageDialog(this,
                    "<html><b> Encontrado vía HASH:</b><br><br>"
                    + "RUT:     <b>" + e.getRut() + "</b><br>"
                    + "Sueldo:  $" + String.format("%,.2f", e.getSueldo()) + "<br>"
                    + "Bono 5%: $" + String.format("%,.2f", e.calcularBonificacion()) + "</html>",
                    "Búsqueda HASH", JOptionPane.INFORMATION_MESSAGE);
                mostrarEstado(" RUT " + e.getRut() + " encontrado en O(1).");
            } else {
                mostrarError("No se encontró empleado con ese RUT.");
            }
        } catch (NumberFormatException ex) { mostrarError("RUT inválido."); }
    }

    private void accionModificar() {
        JTextField fRut    = new JTextField();
        JTextField fSueldo = new JTextField();
        JPanel form = new JPanel(new GridLayout(4, 1, 5, 5));
        form.add(new JLabel("RUT del empleado:")); form.add(fRut);
        form.add(new JLabel("Nuevo sueldo:"));     form.add(fSueldo);

        int ok = JOptionPane.showConfirmDialog(
            this, form, "Modificar Sueldo",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            int    rut    = Integer.parseInt(fRut.getText().trim());
            double sueldo = Double.parseDouble(fSueldo.getText().trim());
            if (sueldo <= 0) { mostrarError("El sueldo debe ser positivo."); return; }

            if (gestor.modificarSueldo(rut, sueldo)) {
                actualizarTabla();
                mostrarEstado(" RUT " + rut + " → $" + String.format("%,.2f", sueldo));
            } else {
                mostrarError("No se encontró empleado con ese RUT.");
            }
        } catch (NumberFormatException ex) { mostrarError("Ingrese números válidos."); }
    }

    private void accionEliminar() {
        String s = JOptionPane.showInputDialog(this, "RUT del empleado a eliminar:");
        if (s == null || s.isBlank()) return;
        try {
            int rut = Integer.parseInt(s.trim());
            int c   = JOptionPane.showConfirmDialog(
                this, "¿Eliminar empleado con RUT " + rut + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (c == JOptionPane.YES_OPTION) {
                if (gestor.eliminarEmpleado(rut)) {
                    actualizarTabla();
                    mostrarEstado("🗑️ RUT " + rut + " eliminado.");
                } else {
                    mostrarError("No se encontró ese RUT.");
                }
            }
        } catch (NumberFormatException ex) { mostrarError("RUT inválido."); }
    }

    private void accionVerBeneficiados() {
        List<Empleado> b = gestor.obtenerBeneficiados();
        double total     = gestor.calcularCostoTotalBonificaciones();

        modeloTabla.setRowCount(0);
        for (Empleado e : b) {
            modeloTabla.addRow(new Object[]{
                e.getRut(),
                String.format("$%,.2f", e.getSueldo()),
                String.format("$%,.2f", e.calcularBonificacion()),
                " BENEFICIADO",
                null
            });
        }
        mostrarEstado(" " + b.size() + " beneficiados | Costo total: $" + String.format("%,.2f", total));
        JOptionPane.showMessageDialog(this,
            "<html><b>Beneficiados con bono 5%:</b><br><br>"
            + "Cantidad: <b>" + b.size() + "</b><br>"
            + "Costo total: <b>$" + String.format("%,.2f", total) + "</b><br><br>"
            + "<i>Presione  Actualizar para ver todos.</i></html>",
            "Bonificaciones", JOptionPane.INFORMATION_MESSAGE);
    }

    private void accionMayorBonificacion() {
        Empleado e = gestor.obtenerMayorBonificacion();
        if (e == null) { mostrarError("No hay empleados."); return; }
        JOptionPane.showMessageDialog(this,
            "<html><b>⬆ Mayor bonificación (entre los 30 beneficiados):</b><br><br>"
            + "RUT:     <b>" + e.getRut() + "</b><br>"
            + "Sueldo:  $" + String.format("%,.2f", e.getSueldo()) + "<br>"
            + "Bono 5%: <b>$" + String.format("%,.2f", e.calcularBonificacion()) + "</b></html>",
            "Mayor Bonificación", JOptionPane.INFORMATION_MESSAGE);
        mostrarEstado("⬆ Mayor bono: RUT " + e.getRut() + " → $" + String.format("%,.2f", e.calcularBonificacion()));
    }

    private void accionMenorBonificacion() {
        Empleado e = gestor.obtenerMenorBonificacion();
        if (e == null) { mostrarError("No hay empleados."); return; }
        JOptionPane.showMessageDialog(this,
            "<html><b>⬇ Menor bonificación:</b><br><br>"
            + "RUT:     <b>" + e.getRut() + "</b><br>"
            + "Sueldo:  $" + String.format("%,.2f", e.getSueldo()) + "<br>"
            + "Bono 5%: <b>$" + String.format("%,.2f", e.calcularBonificacion()) + "</b></html>",
            "Menor Bonificación", JOptionPane.INFORMATION_MESSAGE);
        mostrarEstado("⬇ Menor bono: RUT " + e.getRut() + " → $" + String.format("%,.2f", e.calcularBonificacion()));
    }

    private void accionCostoTotal() {
        double total = gestor.calcularCostoTotalBonificaciones();
        int    cant  = Math.min(30, gestor.getCantidadActual());
        JOptionPane.showMessageDialog(this,
            "<html><b> Costo Total de Bonificaciones:</b><br><br>"
            + "Beneficiados: <b>" + cant + " empleados</b><br>"
            + "Porcentaje:   5% del sueldo<br>"
            + "──────────────────────────<br>"
            + "Total: <b>$" + String.format("%,.2f", total) + "</b></html>",
            "Costo Total", JOptionPane.INFORMATION_MESSAGE);
        mostrarEstado(" Costo total: $" + String.format("%,.2f", total));
    }

    private void accionCargarPruebas() {
        int c = JOptionPane.showConfirmDialog(
            this, "¿Reiniciar y cargar datos de prueba?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            gestor = new GestorEmpleados();
            gestor.cargarDatosPrueba();
            actualizarTabla();
            mostrarEstado(" " + gestor.getCantidadActual() + " empleados de prueba cargados.");
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //   ACTUALIZAR TABLA
    // ═══════════════════════════════════════════════════════════════
    private void actualizarTabla() {
        modeloTabla.setRowCount(0);

        List<Empleado> todos = gestor.obtenerTodos();
        java.util.Set<Integer> benefSet = new java.util.HashSet<>();
        for (Empleado b : gestor.obtenerBeneficiados()) benefSet.add(b.getRut());

        for (Empleado e : todos) {
            modeloTabla.addRow(new Object[]{
                e.getRut(),
                String.format("$%,.2f", e.getSueldo()),
                String.format("$%,.2f", e.calcularBonificacion()),
                benefSet.contains(e.getRut()) ? " Beneficiado" : "— Normal",
                null
            });
        }

        lblCantidad.setText(
            "Empleados: " + gestor.getCantidadActual() + " / " + gestor.getCapacidad()
            + "  |  Beneficiados: " + Math.min(30, gestor.getCantidadActual()) + "  ");
    }

    // ─── Auxiliares ────────────────────────────────────────────────
    private void mostrarEstado(String msg) {
        lblEstado.setText("  " + msg);
        lblEstado.setForeground(new Color(20, 100, 20));
    }

    private void mostrarError(String msg) {
        lblEstado.setText(msg);
        lblEstado.setForeground(ROJO);
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}