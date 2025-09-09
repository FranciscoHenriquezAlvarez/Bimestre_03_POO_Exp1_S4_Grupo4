package cl.zunigaindustries.gestiondeinventariojava.dominio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

public class Inventario {

    private HashMap<String, Producto> productos;

    public Inventario() {
        productos = new HashMap<>();
    }

    public void agregarProducto(Producto producto) {
        /*Esto lo agregué ya que la prueba unitaria del test me indicó que no se estaba
        trabajando bien los casos con valores nulos*/
        if (producto == null) {
            System.out.println("Error: No se puede agregar un producto nulo.");
            return;
        }
        String codigo = normalizarCodigo(producto.getCodigo());
        if (codigo == null || codigo.isBlank()) {
            System.out.println("Error: Código de producto inválido.");
            return;
        }
        if (productos.containsKey(codigo)) {
            System.out.println("Error: Ya existe un producto con código " + codigo);
            return;
        }
        producto.setCodigo(codigo);
        productos.put(codigo, producto);
        System.out.println("Producto agregado: " + producto.getNombre());
    }

    public void eliminarProducto(String codigo) {
        Producto eliminado = productos.remove(normalizarCodigo(codigo));
        if (eliminado != null) {
            System.out.println("Producto eliminado: " + eliminado.getNombre());
        } else {
            System.out.println("Producto con código " + codigo + " no encontrado.");
        }
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        return productos.get(normalizarCodigo(codigo));
    }

    public List<Producto> buscarProductosPorNombre(String nombre) {
        List<Producto> resultados = new ArrayList<>();

        if (nombre == null) {
            return resultados;
            /* esto lo implemente por la prueba unitaria
                                ya que controla el retorno de una lista lista 
                                vacía si el nombre es nulo*/
        }

        String nombreLower = nombre.toLowerCase();
        for (Producto producto : productos.values()) {
            String n = producto.getNombre();
            if (n != null && n.toLowerCase().contains(nombreLower)) {
                resultados.add(producto);
            }
        }
        return resultados;
    }

    public List<Producto> listarProductos() {
        return new ArrayList<>(productos.values());
    }

    public String generarInformeComoTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== INFORME DE INVENTARIO ===\n");
        sb.append("Total de productos: ").append(productos.size()).append('\n');
        sb.append("--------------------------------\n");
        for (Producto p : productos.values()) {
            sb.append(p.obtenerDescripcionDetallada()).append('\n');
            sb.append("--------------------------------\n");
        }
        return sb.toString();
    }

    public void generarInformeInventario() {
        System.out.println(generarInformeComoTexto());
    }

    public boolean actualizarPrecio(String codigo, double nuevoPrecio) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        if (nuevoPrecio < 0) {
            throw new IllegalArgumentException("Precio negativo");
        }
        p.actualizarPrecio(nuevoPrecio);
        return true;
    }

    public boolean actualizarStock(String codigo, int nuevoStock) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("Stock negativo");
        }
        p.setCantidadStock(nuevoStock);
        return true;
    }

    public boolean actualizarNombre(String codigo, String nuevoNombre) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        p.setNombre(nuevoNombre);
        return true;
    }

    public boolean actualizarDescripcion(String codigo, String nuevaDescripcion) {
        Producto p = productos.get(normalizarCodigo(codigo));
        if (p == null) {
            return false;
        }
        p.setDescripcion(nuevaDescripcion);
        return true;
    }

    private String normalizarCodigo(String codigo) {
        return (codigo == null) ? null : codigo.trim().toUpperCase();
    }

    public void exportarCSV(Path path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            w.write("codigo;nombre;descripcion;precio;cantidad");
            w.newLine();

            for (Producto p : productos.values()) {
                w.write(String.join(";",
                        limpiarTextoParaCSV(p.getCodigo()),
                        limpiarTextoParaCSV(p.getNombre()),
                        limpiarTextoParaCSV(p.getDescripcion()),
                        Double.toString(p.getPrecio()),
                        Integer.toString(p.getCantidadStock())
                ));
                w.newLine();
            }
        }
    }

    private String limpiarTextoParaCSV(String s) {
        if (s == null) {
            return "";
        }
        return s.replace(";", " ");
    }

    public static final class ResultadoImportacion {

        public final int leidas, nuevas, actualizadas, fallidas;

        public ResultadoImportacion(int leidas, int nuevas, int actualizadas, int fallidas) {
            this.leidas = leidas;
            this.nuevas = nuevas;
            this.actualizadas = actualizadas;
            this.fallidas = fallidas;
        }
    }

    public ResultadoImportacion importarCSV(Path path) throws IOException {
        int leidas = 0, nuevas = 0, actualizadas = 0, fallidas = 0;

        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            while ((line = r.readLine()) != null) {
                leidas++;

                String[] cols = line.split(";", -1);
                if (cols.length < 5) {
                    fallidas++;
                    continue;
                }
                String codigo = normalizarCodigo(cols[0]);
                String nombre = cols[1].trim();
                String desc = cols[2].trim();
                String precioStr = cols[3].trim();
                String stockStr = cols[4].trim();

                if (codigo == null || codigo.isEmpty()) {
                    fallidas++;
                    continue;
                }

                try {

                    double precio = Double.parseDouble(precioStr);
                    int cantidad = Integer.parseInt(stockStr);

                    if (productos.containsKey(codigo)) {

                        Producto p = productos.get(codigo);
                        p.setPrecio(precio);
                        p.setCantidadStock(cantidad);
                        p.setNombre(nombre);
                        p.setDescripcion(desc);
                        actualizadas++;
                    } else {
                        Producto p = new Producto(codigo, nombre, desc, 0, 0);
                        p.setPrecio(precio);
                        p.setCantidadStock(cantidad);
                        productos.put(codigo, p);
                        nuevas++;
                    }
                } catch (NumberFormatException e) {
                    fallidas++;
                } catch (IllegalArgumentException e) {
                    fallidas++;
                }
            }
        }
        return new ResultadoImportacion(leidas, nuevas, actualizadas, fallidas);
    }

}
