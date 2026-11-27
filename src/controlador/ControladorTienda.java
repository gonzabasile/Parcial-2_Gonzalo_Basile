/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;

import modelo.Producto;

public class ControladorTienda {

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, Double> colPrecio;

    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private ListView<String> listaCarrito;

    @FXML
    private TextField txtCantidad;

    @FXML
    private Label lblMensaje;

    private ArrayList<Producto> productos;
    private ArrayList<Producto> carrito;

    @FXML
    public void initialize() {

        productos = new ArrayList<>();
        carrito = new ArrayList<>();

        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        colPrecio.setCellValueFactory(
                new PropertyValueFactory<>("precio")
        );

        colStock.setCellValueFactory(
                new PropertyValueFactory<>("stock")
        );

        cargarProductos();
    }

    private void cargarProductos() {

        try {

            ObjectInputStream entrada = new ObjectInputStream(
                    new FileInputStream("productos.dat")
            );

            productos = (ArrayList<Producto>) entrada.readObject();

            entrada.close();

            tablaProductos.setItems(
                    FXCollections.observableArrayList(productos)
            );

            lblMensaje.setText("Productos cargados correctamente.");

        } catch (Exception e) {

            lblMensaje.setText("Error al cargar productos.dat");

            e.printStackTrace();
        }
    }

    @FXML
    public void agregarAlCarrito() {

        Producto productoSeleccionado =
                tablaProductos.getSelectionModel().getSelectedItem();

        if (productoSeleccionado == null) {

            lblMensaje.setText("Seleccione un producto.");

            return;
        }

        int cantidad;

        try {

            cantidad = Integer.parseInt(txtCantidad.getText());

        } catch (NumberFormatException e) {

            lblMensaje.setText("Ingrese una cantidad válida.");

            return;
        }

        if (cantidad <= 0) {

            lblMensaje.setText("La cantidad debe ser mayor a cero.");

            return;
        }

        if (cantidad > productoSeleccionado.getStock()) {

            lblMensaje.setText("No hay suficiente stock.");

            return;
        }

        for (int i = 0; i < cantidad; i++) {

            carrito.add(productoSeleccionado);
        }

        productoSeleccionado.setStock(
                productoSeleccionado.getStock() - cantidad
        );

        actualizarCarrito();

        tablaProductos.refresh();

        txtCantidad.clear();

        lblMensaje.setText("Producto agregado al carrito.");
    }

    private void actualizarCarrito() {

        ArrayList<String> productosCarrito = new ArrayList<>();

        for (Producto producto : productos) {

            int cantidad = 0;

            for (Producto productoCarrito : carrito) {

                if (producto == productoCarrito) {

                    cantidad++;
                }
            }

            if (cantidad > 0) {

                productosCarrito.add(
                        producto.getNombre()
                        + " - Cantidad: " + cantidad
                        + " - Precio: $" + producto.getPrecio()
                );
            }
        }

        listaCarrito.setItems(
                FXCollections.observableArrayList(productosCarrito)
        );
    }

    @FXML
    public void finalizarCompra() {

        if (carrito.isEmpty()) {

            lblMensaje.setText("El carrito está vacío.");

            return;
        }

        double total = 0;

        for (Producto producto : carrito) {

            total = total + producto.getPrecio();
        }

        try {

            PrintWriter ticket = new PrintWriter(
                    new FileWriter("ticket.txt")
            );

            ticket.println("TICKET DE COMPRA");
            ticket.println("-------------------------");

            for (Producto producto : productos) {

                int cantidad = 0;

                for (Producto productoCarrito : carrito) {

                    if (producto == productoCarrito) {

                        cantidad++;
                    }
                }

                if (cantidad > 0) {

                    double subtotal = producto.getPrecio() * cantidad;

                    ticket.println("Producto: " + producto.getNombre());
                    ticket.println("Cantidad: " + cantidad);
                    ticket.println("Precio unitario: $" + producto.getPrecio());
                    ticket.println("Subtotal: $" + subtotal);
                    ticket.println("-------------------------");
                }
            }

            ticket.println("TOTAL: $" + total);

            ticket.close();

            ObjectOutputStream salida = new ObjectOutputStream(
                    new FileOutputStream("productos.dat")
            );

            salida.writeObject(productos);

            salida.close();

            carrito.clear();

            actualizarCarrito();

            tablaProductos.refresh();

            lblMensaje.setText(
                    "Compra realizada. Ticket generado correctamente."
            );

        } catch (Exception e) {

            lblMensaje.setText("Error al finalizar la compra.");

            e.printStackTrace();
        }
    }
}