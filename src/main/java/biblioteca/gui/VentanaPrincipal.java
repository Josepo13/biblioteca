package biblioteca.gui;

import biblioteca.modelo.BibliotecaException;
import biblioteca.modelo.DatosRecurso;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Prestamo;
import biblioteca.modelo.RegistroPerfiles;
import biblioteca.modelo.Recurso;
import biblioteca.modelo.TipoRecurso;
import biblioteca.modelo.Usuario;
import biblioteca.servicios.BibliotecaFacade;
import biblioteca.servicios.ResultadoDevolucion;
import biblioteca.servicios.ServicioReportes;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Interfaz gráfica sencilla (RF-22). Solo conoce {@link BibliotecaFacade}, igual que la consola. */
public class VentanaPrincipal extends JFrame {
    private final BibliotecaFacade biblioteca;
    private final JLabel lblFecha = new JLabel();
    private final JTextArea areaRegistro = new JTextArea(7, 60);
    private final JTextArea areaReportes = new JTextArea(14, 60);

    private final DefaultTableModel mRecursos = modelo("Código", "Tipo", "Título", "Autor", "Categoría", "Estado");
    private final DefaultTableModel mUsuarios = modelo("Id", "Nombre", "Perfil", "Límite", "Préstamos vigentes");
    private final DefaultTableModel mVigentes = modelo("N.º", "Usuario", "Recurso", "Desde", "Vence", "Renovaciones");
    private final DefaultTableModel mMultas = modelo("N.º", "Recurso", "Días", "Monto", "Estado");

    private final JComboBox<String> cbUsuarioPrestamo = new JComboBox<>();
    private final JComboBox<String> cbRecursoPrestamo = new JComboBox<>();
    private final JComboBox<String> cbUsuarioMultas = new JComboBox<>();
    private final JComboBox<String> cbPolitica = new JComboBox<>();
    private final JTextField txtBusqueda = new JTextField(18);

    public VentanaPrincipal(BibliotecaFacade biblioteca) {
        super("Biblioteca · Préstamo de recursos");
        this.biblioteca = biblioteca;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        areaRegistro.setEditable(false);
        areaReportes.setEditable(false);
        biblioteca.registrarAviso(new AvisoVentana(this, areaRegistro));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Catálogo", panelCatalogo());
        pestanas.addTab("Usuarios", panelUsuarios());
        pestanas.addTab("Préstamos", panelPrestamos());
        pestanas.addTab("Multas", panelMultas());
        pestanas.addTab("Reportes", panelReportes());
        add(barra(), BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
        refrescar();
        pack();
        setLocationRelativeTo(null);
    }

    private static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    /** Ejecuta una acción mostrando los errores de negocio como mensajes claros (RNF-09). */
    private void accion(Runnable r) {
        try {
            r.run();
        } catch (BibliotecaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo completar la operación", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        refrescar();
    }

    private void registrar(String texto) {
        areaRegistro.append(texto + "\n");
    }

    private JPanel barra() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(lblFecha);
        JButton b1 = new JButton("+1 día");
        JButton b7 = new JButton("+7 días");
        JButton b30 = new JButton("+30 días");
        JButton guardar = new JButton("Guardar datos");
        b1.addActionListener(e -> accion(() -> biblioteca.avanzarDias(1)));
        b7.addActionListener(e -> accion(() -> biblioteca.avanzarDias(7)));
        b30.addActionListener(e -> accion(() -> biblioteca.avanzarDias(30)));
        guardar.addActionListener(e -> accion(() -> {
            biblioteca.guardar();
            registrar("Datos guardados.");
        }));
        p.add(b1); p.add(b7); p.add(b30); p.add(guardar);
        return p;
    }

    private JPanel panelCatalogo() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton buscar = new JButton("Buscar");
        JButton todos = new JButton("Ver todos");
        buscar.addActionListener(e -> refrescarRecursos(biblioteca.buscarRecursos(txtBusqueda.getText())));
        todos.addActionListener(e -> { txtBusqueda.setText(""); refrescar(); });
        busqueda.add(new JLabel("Título, autor o categoría:"));
        busqueda.add(txtBusqueda); busqueda.add(buscar); busqueda.add(todos);
        p.add(busqueda, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(mRecursos)), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2, 7, 4, 4));
        form.setBorder(BorderFactory.createTitledBorder("Agregar recurso"));
        JComboBox<String> tipo = new JComboBox<>();
        for (TipoRecurso t : biblioteca.tiposDeRecurso()) tipo.addItem(t.nombre());
        JTextField codigo = new JTextField(), titulo = new JTextField(), autor = new JTextField(), categoria = new JTextField(), detalle = new JTextField();
        for (String s : new String[]{"Tipo", "Código", "Título", "Autor", "Categoría", "Editorial/edición/marca", ""}) form.add(new JLabel(s));
        form.add(tipo); form.add(codigo); form.add(titulo); form.add(autor); form.add(categoria); form.add(detalle);
        JButton agregar = new JButton("Agregar");
        agregar.addActionListener(e -> accion(() -> {
            Recurso r = biblioteca.registrarRecurso((String) tipo.getSelectedItem(),
                    new DatosRecurso(codigo.getText(), titulo.getText(), autor.getText(), categoria.getText(), detalle.getText()));
            registrar("Recurso registrado: " + r);
            for (JTextField f : new JTextField[]{codigo, titulo, autor, categoria, detalle}) f.setText("");
        }));
        form.add(agregar);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelUsuarios() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(new JScrollPane(new JTable(mUsuarios)), BorderLayout.CENTER);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Registrar usuario"));
        JTextField id = new JTextField(8), nombre = new JTextField(16);
        JComboBox<String> perfil = new JComboBox<>(RegistroPerfiles.nombres().toArray(new String[0]));
        JButton registrar = new JButton("Registrar");
        JButton cambiar = new JButton("Cambiar perfil");
        registrar.addActionListener(e -> accion(() -> {
            Usuario u = biblioteca.registrarUsuario(id.getText(), nombre.getText(), (String) perfil.getSelectedItem());
            registrar("Usuario registrado: " + u);
            id.setText(""); nombre.setText("");
        }));
        cambiar.addActionListener(e -> accion(() -> {
            biblioteca.cambiarPerfil(id.getText(), (String) perfil.getSelectedItem());
            registrar("Perfil actualizado para " + id.getText());
        }));
        form.add(new JLabel("Id")); form.add(id); form.add(new JLabel("Nombre")); form.add(nombre);
        form.add(new JLabel("Perfil")); form.add(perfil); form.add(registrar); form.add(cambiar);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelPrestamos() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel controles = new JPanel(new GridLayout(2, 1));
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Usuario")); fila1.add(cbUsuarioPrestamo);
        fila1.add(new JLabel("Recurso")); fila1.add(cbRecursoPrestamo);
        controles.add(fila1); controles.add(fila2);
        JButton prestar = new JButton("Prestar");
        JButton renovar = new JButton("Renovar");
        JButton devolver = new JButton("Devolver");
        JButton esperar = new JButton("Ponerse en espera");
        JButton salir = new JButton("Salir de la espera");
        prestar.addActionListener(e -> accion(() -> {
            Prestamo pr = biblioteca.prestar(sel(cbUsuarioPrestamo), sel(cbRecursoPrestamo));
            registrar("Préstamo registrado. Vence el " + pr.getVencimiento() + ".");
        }));
        renovar.addActionListener(e -> accion(() -> {
            Prestamo pr = biblioteca.renovar(sel(cbRecursoPrestamo));
            registrar("Renovado. Nuevo vencimiento: " + pr.getVencimiento() + ".");
        }));
        devolver.addActionListener(e -> accion(() -> {
            ResultadoDevolucion r = biblioteca.devolver(sel(cbRecursoPrestamo));
            registrar("Devuelto." + (r.hayMulta() ? " Multa generada: $" + r.multa().getMonto() + " (" + r.multa().getDiasRetraso() + " día(s) de retraso)." : ""));
        }));
        esperar.addActionListener(e -> accion(() -> {
            biblioteca.ponerEnEspera(sel(cbUsuarioPrestamo), sel(cbRecursoPrestamo));
            registrar("Usuario agregado a la lista de espera. Fila: " + biblioteca.esperaDe(sel(cbRecursoPrestamo)).size() + " persona(s).");
        }));
        salir.addActionListener(e -> accion(() -> registrar(biblioteca.salirDeEspera(sel(cbUsuarioPrestamo), sel(cbRecursoPrestamo))
                ? "Usuario retirado de la fila." : "El usuario no estaba en la fila.")));
        for (JButton b : new JButton[]{prestar, renovar, devolver, esperar, salir}) fila2.add(b);
        p.add(controles, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(mVigentes)), BorderLayout.CENTER);
        JScrollPane registro = new JScrollPane(areaRegistro);
        registro.setBorder(BorderFactory.createTitledBorder("Resultados y avisos"));
        p.add(registro, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelMultas() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton ver = new JButton("Ver multas");
        ver.addActionListener(e -> refrescarMultas());
        arriba.add(new JLabel("Usuario")); arriba.add(cbUsuarioMultas); arriba.add(ver);
        p.add(arriba, BorderLayout.NORTH);
        JTable tabla = new JTable(mMultas);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pagar = new JButton("Marcar como pagada");
        pagar.addActionListener(e -> accion(() -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) throw new BibliotecaException("Seleccione una multa de la tabla");
            biblioteca.pagarMulta(Integer.parseInt(mMultas.getValueAt(fila, 0).toString()));
            registrar("Multa marcada como pagada.");
        }));
        JButton aplicar = new JButton("Aplicar política");
        aplicar.addActionListener(e -> accion(() -> {
            biblioteca.cambiarPoliticaMulta((String) cbPolitica.getSelectedItem());
            registrar("Política de multa activa: " + biblioteca.politicaActiva().nombre());
        }));
        abajo.add(pagar);
        abajo.add(new JLabel("   Política de multa:")); abajo.add(cbPolitica); abajo.add(aplicar);
        p.add(abajo, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelReportes() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton masSolicitados = new JButton("Recursos más solicitados");
        JButton porPerfil = new JButton("Préstamos por perfil");
        JButton multas = new JButton("Multas generadas");
        masSolicitados.addActionListener(e -> accion(() -> areaReportes.setText(texto("Recursos más solicitados", biblioteca.masSolicitados(5)))));
        porPerfil.addActionListener(e -> accion(() -> areaReportes.setText(texto("Préstamos por perfil de usuario", biblioteca.prestamosPorPerfil()))));
        multas.addActionListener(e -> accion(() -> {
            ServicioReportes.ResumenMultas r = biblioteca.multasEnPeriodo(LocalDate.MIN, LocalDate.MAX);
            areaReportes.setText("Multas generadas (todo el historial)\n  " + r.cantidad() + " multa(s) por un total de $" + r.total() + "\n");
        }));
        botones.add(masSolicitados); botones.add(porPerfil); botones.add(multas);
        p.add(botones, BorderLayout.NORTH);
        p.add(new JScrollPane(areaReportes), BorderLayout.CENTER);
        return p;
    }

    private static String texto(String titulo, List<ServicioReportes.Fila> filas) {
        StringBuilder sb = new StringBuilder(titulo).append("\n");
        if (filas.isEmpty()) sb.append("  Todavía no hay préstamos.\n");
        for (ServicioReportes.Fila f : filas) sb.append("  ").append(f.valor()).append(" · ").append(f.clave()).append("\n");
        return sb.toString();
    }

    private static String sel(JComboBox<String> combo) {
        Object o = combo.getSelectedItem();
        if (o == null) throw new BibliotecaException("Seleccione un elemento de la lista");
        return o.toString().split(" ")[0];
    }

    private static void llenar(JComboBox<String> combo, List<String> items) {
        Object anterior = combo.getSelectedItem();
        combo.removeAllItems();
        items.forEach(combo::addItem);
        if (anterior != null) combo.setSelectedItem(anterior);
    }

    private void refrescarRecursos(List<Recurso> recursos) {
        mRecursos.setRowCount(0);
        for (Recurso r : recursos) {
            String estado = !r.isDisponible() ? "Prestado"
                    : r.getReservadoPara() != null ? "Reservado (" + r.getReservadoPara() + ")" : "Disponible";
            mRecursos.addRow(new Object[]{r.getCodigo(), r.tipo(), r.getTitulo(), r.getAutor(), r.getCategoria(), estado});
        }
    }

    private void refrescarMultas() {
        mMultas.setRowCount(0);
        if (cbUsuarioMultas.getSelectedItem() == null) return;
        for (Multa m : biblioteca.multasDe(sel(cbUsuarioMultas))) {
            mMultas.addRow(new Object[]{m.getId(), m.getCodigoRecurso(), m.getDiasRetraso(), "$" + m.getMonto(), m.isPagada() ? "Pagada" : "Pendiente"});
        }
    }

    /** Vuelve a leer todo del núcleo, para que la pantalla siempre refleje el mismo estado que la consola. */
    public void refrescar() {
        lblFecha.setText("Fecha del sistema: " + biblioteca.hoy() + "   ");
        refrescarRecursos(biblioteca.buscarRecursos(txtBusqueda.getText()));
        mUsuarios.setRowCount(0);
        List<String> ids = new java.util.ArrayList<>();
        for (Usuario u : biblioteca.listarUsuarios()) {
            long vigentes = biblioteca.prestamosVigentes().stream().filter(p -> p.getUsuario().getId().equals(u.getId())).count();
            mUsuarios.addRow(new Object[]{u.getId(), u.getNombre(), u.getPerfil().nombre(), u.limitePrestamos(), vigentes});
            ids.add(u.getId() + " - " + u.getNombre());
        }
        List<String> codigos = new java.util.ArrayList<>();
        for (Recurso r : biblioteca.listarRecursos()) codigos.add(r.getCodigo() + " - " + r.getTitulo());
        llenar(cbUsuarioPrestamo, ids);
        llenar(cbRecursoPrestamo, codigos);
        llenar(cbUsuarioMultas, ids);
        mVigentes.setRowCount(0);
        for (Prestamo p : biblioteca.prestamosVigentes()) {
            mVigentes.addRow(new Object[]{p.getId(), p.getUsuario().getId(), p.getRecurso().getCodigo() + " " + p.getRecurso().getTitulo(),
                    p.getFechaPrestamo(), p.getVencimiento(), p.getRenovaciones()});
        }
        llenar(cbPolitica, new java.util.ArrayList<>(biblioteca.politicasDeMulta().keySet()));
        cbPolitica.setSelectedItem(biblioteca.politicaActiva().nombre());
        refrescarMultas();
    }
}
