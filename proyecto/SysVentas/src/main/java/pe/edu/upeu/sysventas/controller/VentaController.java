package pe.edu.upeu.sysventas.controller;

import com.github.anastaciocintra.escpos.EscPos;
import com.github.anastaciocintra.escpos.EscPosConst;
import com.github.anastaciocintra.escpos.Style;
import com.github.anastaciocintra.escpos.barcode.QRCode;
import com.github.anastaciocintra.output.PrinterOutputStream;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import pe.edu.upeu.sysventas.components.*;
import pe.edu.upeu.sysventas.dto.ModeloDataAutocomplet;
import pe.edu.upeu.sysventas.dto.PersonaDto;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.dto.TotalesVenta;
import pe.edu.upeu.sysventas.dto.comprobante.Comprobante;
import pe.edu.upeu.sysventas.dto.comprobante.ItemComprobante;
import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.exception.ModelNotFoundException;
import pe.edu.upeu.sysventas.model.Cliente;
import pe.edu.upeu.sysventas.model.VentCarrito;
import pe.edu.upeu.sysventas.model.Venta;
import pe.edu.upeu.sysventas.model.VentaDetalle;
import pe.edu.upeu.sysventas.service.*;
import pe.edu.upeu.sysventas.utils.ConsultaDNI;
import pe.edu.upeu.sysventas.utils.PrinterManager;

import javax.print.PrintService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;

public class VentaController {
    @FXML
    TextField autocompProducto;
    @FXML
    TextField nombreProducto, codigoPro, stockPro, cantidadPro, punitPro, preTPro, txtBaseImp, txtIgv, txtDescuento, txtImporteT;
    @FXML
    Button btnRegVenta, btnRegCarrito, btnFormCliente, btnRegCliente;
    @FXML
    TextField autocompCliente, txtDireccion;
    @FXML
    TextField razonSocial;
    @FXML
    TextField dniRuc;
    @FXML
    TableView<VentCarrito> tableView;
    AutoCompleteTextField actf;
    ModeloDataAutocomplet lastProducto;
    AutoCompleteTextField actfC;
    ModeloDataAutocomplet lastCliente;

    IProductoService ps;
    IClienteService cs;
    IVentaCarritoService daoC;
    IUsuarioService daoU;
    IVentaService daoV;
    IVentaDetalleService daoVD;
    Stage stage;
    @FXML
    private AnchorPane miContenedor;
    private final SortedSet<ModeloDataAutocomplet> entries = new TreeSet<>((ModeloDataAutocomplet o1, ModeloDataAutocomplet o2) -> o1.toString().compareTo(o2.toString()));
    private final SortedSet<ModeloDataAutocomplet> entriesC = new TreeSet<>((ModeloDataAutocomplet o1, ModeloDataAutocomplet o2) -> o1.toString().compareTo(o2.toString()));

    ConsultaDNI cDni;
    TipoProducto tipoProducto;

    public VentaController(IProductoService ps, IClienteService cs, IVentaCarritoService daoC, IUsuarioService daoU, IVentaService daoV, IVentaDetalleService daoVD, ConsultaDNI cDni) {
        this.ps = ps;
        this.cs = cs;
        this.daoC = daoC;
        this.daoU = daoU;
        this.daoV = daoV;
        this.daoVD = daoVD;
        this.cDni = cDni;
    }

    @FXML
    public void initialize(){

        Platform.runLater(() -> {
            stage = (Stage) miContenedor.getScene().getWindow();
            System.out.println("El título del stage es: " + stage.getTitle());
        });

        listarCliente();
        autoCompletarCliente();

        listarProducto();
        actf=new AutoCompleteTextField<>(entries, autocompProducto);
        autocompProducto.setOnKeyReleased(e->{
            lastProducto=(ModeloDataAutocomplet) actf.getLastSelectedObject();
            if(lastProducto!=null){
                System.out.println(lastProducto.getNameDysplay());
                nombreProducto.setText(lastProducto.getNameDysplay());
                codigoPro.setText(lastProducto.getIdx());
                String[] dato=lastProducto.getOtherData().split(":");
                punitPro.setText(dato[0]);
                stockPro.setText(dato[1]);
                tipoProducto=TipoProducto.valueOf(dato[2]);

            }
        });

        personalizarTabla();
        btnRegCarrito.setDisable(true);
        btnRegCliente.setDisable(true);
    }

    public void listarProducto(){
        entries.clear();
        entries.addAll(ps.listAutoCompletProducto());
    }
    public void listarCliente(){
        entriesC.clear();
        entriesC.addAll(cs.listAutoCompletCliente());
    }

    public void autoCompletarCliente(){
        actfC=new AutoCompleteTextField<>(entriesC, autocompCliente);
        autocompCliente.setOnKeyReleased(e->{
            lastCliente=(ModeloDataAutocomplet) actfC.getLastSelectedObject();
            if(lastCliente!=null){
                System.out.println(lastCliente.getNameDysplay());
                razonSocial.setText(lastCliente.getNameDysplay());
                String[] data=lastCliente.getOtherData().split(";");
                txtDireccion.setText(data[1]);
                dniRuc.setText(lastCliente.getIdx());
                listar();
            }else {
                btnRegCliente.setDisable(true);
                limpiarFormCliente();
            }
        });
    }

    @FXML
    public void buscarClienteCdni(){
        limpiarFormCliente();
        Stage stage = StageManager.getPrimaryStage();
        double with=stage.getMaxWidth()/2;
        if(autocompCliente.getText().length()==8 || autocompCliente.getText().length()==11){
            try {
                if(cs.findById(autocompCliente.getText())!=null){
                    btnRegCliente.setDisable(true);
                    Toast.showToast(stage, "El cliente si existe", 2000, with, 50);
                    return;}
                consultarDNIReniec(with);
            } catch (ModelNotFoundException e) {
                btnRegCliente.setDisable(true);
                Toast.showToast(stage, "El cliente no existe", 2000, with, 50);
                consultarDNIReniec(with);
            }
        }else{
            btnRegCliente.setDisable(true);
            Toast.showToast(stage, "El valor buscado debe tener 8 o 11 digitos", 2000, with, 50);
        }
    }

    public void consultarDNIReniec(double with){
        PersonaDto p=cDni.consultarDNI(autocompCliente.getText());
        if(p!=null){
            razonSocial.setText(p.getNombre()+" "+p.getApellidoPaterno()+" "+p.getApellidoMaterno());
            dniRuc.setText(p.getDni());
            btnRegCliente.setDisable(false);
            Toast.showToast(stage, "El cliente se encontró en RENIEC para registrar debe hacer clik en Add", 2000, with, 50);
        }else{
            btnRegCliente.setDisable(true);
            Toast.showToast(stage, "El cliente no se encuentra en RENIEC y debe registrar a través del formulario de cliente", 2000, with, 50);
        }
    }

    public void limpiarFormCliente(){
        razonSocial.clear();
        dniRuc.clear();
        txtDireccion.clear();
    }

    @FXML
    public void guardarCliente(){
        Stage stage = StageManager.getPrimaryStage();
        double with=stage.getMaxWidth()/2;
        try {
            Cliente c= Cliente.builder().dniruc(dniRuc.getText())
                    .nombres(razonSocial.getText())
                    .repLegal(razonSocial.getText())
                    .tipoDocumento(TipoDocumento.DNI)
                    .direccion(txtDireccion.getText())
                    .build();
            cs.save(c);
            btnRegCliente.setDisable(true);
            Toast.showToast(stage, "El cliente se guardo satisfactoriamente!", 2000, with, 50);
            listarCliente();
            listar();
        }catch (Exception e){
            Toast.showToast(stage, "Error al guardar cliente!", 2000, with, 50);
        }
    }

    public void personalizarTabla(){
        TableViewHelper<VentCarrito> tableViewHelper = new TableViewHelper<>();
        LinkedHashMap<String, ColumnInfo> columns = new LinkedHashMap<>();
        columns.put("ID Prod", new ColumnInfo("idProducto.idProducto", 100.0)); // Columna visible "Columna 1" mapea al campo "campo1"
        columns.put("Nombre Producto", new ColumnInfo("nombreProducto", 300.0)); // Columna visible "Columna 1" mapea al campo "campo1"
        columns.put("Cantidad", new ColumnInfo("cantidad", 60.0)); // Columna visible "Columna 2" mapea al campo "campo2"
        columns.put("P.Unitario", new ColumnInfo("punitario", 100.0)); // Columna visible "Columna 2" mapea al campo "campo2"
        columns.put("P.Total", new ColumnInfo("ptotal", 100.0)); // Columna visible "Columna 2" mapea al campo "campo2"

        Consumer<VentCarrito> updateAction = (VentCarrito ventCarrito) -> { System.out.println("Actualizar: " + ventCarrito); };
        Consumer<VentCarrito> deleteAction = (VentCarrito ventCarrito) -> {deleteReg(ventCarrito); };

        tableViewHelper.addColumnsInOrderWithSize(tableView, columns,updateAction, deleteAction );

        tableView.setTableMenuButtonVisible(true);
    }

    public void listar(){
        tableView.getItems().clear();
        List<VentCarrito> lista=daoC.listaCarritoCliente(dniRuc.getText());
        // Totales con BigDecimal: evita errores como 0.1 + 0.2 = 0.30000000000000004
        TotalesVenta t = TotalesVenta.desdeSubtotales(lista.stream().map(VentCarrito::getPtotal).toList());
        txtImporteT.setText(t.total().toPlainString());
        txtBaseImp.setText(t.base().toPlainString());
        txtIgv.setText(t.igv().toPlainString());
        tableView.getItems().addAll(lista);
    }

    public void editVenCarrito(VentCarrito obj) {
        System.out.println(obj.getDniruc());
    }

    public void deleteReg(VentCarrito obj) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText("Confirmar acción");
        alert.setContentText("¿Estás seguro de que deseas eliminar este elemento?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            daoC.delete(obj.getIdCarrito());
            Stage stage = StageManager.getPrimaryStage();
            double with=stage.getMaxWidth()/2;
            Toast.showToast(stage, "¡Acción completada!", 2000, with, 50);
            listar();
        } else {
            System.out.println("Acción cancelada");
        }
    }

    @FXML
    private void calcularPT(){
        if(!cantidadPro.getText().equals("")){
            double cantidad = Double.parseDouble(cantidadPro.getText());
            preTPro.setText(TotalesVenta.subtotal(cantidad, Double.parseDouble(punitPro.getText())).toPlainString());
            if(Double.parseDouble(cantidadPro.getText())>0.0){
                btnRegCarrito.setDisable(false);
            }else{
                btnRegCarrito.setDisable(true);
            }
        }else{
            btnRegCarrito.setDisable(true);
        }
    }

    @FXML
    private void registarPCarrito(){
        System.out.println("ID:"+SessionManager.getInstance().getUserId());
        try {
            VentCarrito ss= VentCarrito.builder()
                    .dniruc(dniRuc.getText())
                    .idProducto(ps.findById(Long.parseLong(codigoPro.getText())))
                    .nombreProducto(nombreProducto.getText())
                    .cantidad(Double.parseDouble(cantidadPro.getText()))
                    .punitario(Double.parseDouble(punitPro.getText()))
                    .ptotal(Double.parseDouble(preTPro.getText()))
                    .estado(1)
                    .idUsuario(daoU.findById(SessionManager.getInstance().getUserId()))
                    .tipoProducto(tipoProducto)
                    .build();
            daoC.save(ss);
            listar();
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }

    @FXML
    public void registrarVenta(){
        List<VentCarrito> carrito = daoC.listaCarritoCliente(dniRuc.getText());
        if (carrito.isEmpty()) {
            Toast.showToast(StageManager.getPrimaryStage(), "No hay productos en el carrito", 2000,
                    StageManager.getPrimaryStage().getWidth() / 2, 50);
            return;
        }
        // 1) Cabecera (patrón Builder) con totales calculados en BigDecimal
        TotalesVenta t = TotalesVenta.desdeSubtotales(carrito.stream().map(VentCarrito::getPtotal).toList());
        boolean esRuc = dniRuc.getText().length() == 11;
        Venta venta = Venta.builder()
                .dniruc(cs.findById(dniRuc.getText()))
                .idUsuario(daoU.findById(SessionManager.getInstance().getUserId()))
                .precioBase(t.base().doubleValue())
                .igv(t.igv().doubleValue())
                .precioTotal(t.total().doubleValue())
                .serie(esRuc ? "F001" : "B001")
                .tipoDoc(esRuc ? "Factura" : "Boleta")
                .numDoc(String.format("%08d", daoV.findAll().size() + 1))
                .fechaGener(LocalDate.now())                      // java.time
                .build();

        // 2) Detalle: una línea por cada ítem del carrito (composición)
        List<VentaDetalle> detalle = new ArrayList<>();
        for (VentCarrito car : carrito) {
            detalle.add(VentaDetalle.builder()
                    .idProducto(ps.findById(car.getIdProducto().getIdProducto()))
                    .cantidad(car.getCantidad())
                    .pu(car.getPunitario())
                    .descuento(0.0)
                    .subtotal(car.getPtotal())
                    .build());
        }
        venta.setDetalleVenta(detalle);

        // 3) El servicio guarda todo en UNA transacción
        try {
            daoV.registrarVenta(venta);
        } catch (RuntimeException ex) {
            Alert a = new Alert(Alert.AlertType.ERROR, ex.getMessage());
            a.setHeaderText("No se registró la venta");
            a.showAndWait();
            return;
        }
        daoC.deleteCarAll(dniRuc.getText());
        listar();
        listarProducto();                                          // el stock cambió

        Comprobante comprobante = daoV.generarComprobante(venta);
        mostrarVisorComprobante(comprobante);
        print(comprobante);
    }

    public void mostrarVisorComprobante(Comprobante boleta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/main_comprobante.fxml"));
            Parent visorRoot = loader.load();
            MainComprobanteController controller = loader.getController();
            controller.pasarDatos(boleta);
            Alert alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Visualizar Comprobante");
            alert.setHeaderText(null);
            if (visorRoot instanceof javafx.scene.layout.Region) {
                ((javafx.scene.layout.Region) visorRoot).setPrefSize(800, 600);
            }
            StackPane stackPane = new StackPane(visorRoot);
            alert.getDialogPane().setContent(stackPane);
            ButtonType closeButton = new ButtonType("Cerrar");
            alert.getButtonTypes().add(closeButton);
            alert.setOnCloseRequest(event -> alert.close());
            alert.showAndWait().ifPresent(response -> {
                if (response == closeButton) {
                    alert.close();
                }
            });
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Imprime el ticket en una impresora térmica ESC/POS (80 mm) con los MISMOS datos del PDF.
     * Si no hay impresora configurada, se omite: el comprobante PDF sigue disponible.
     */
    public void print(Comprobante c) {
        try {
            PrintService printService = PrinterManager.getInstance().getPrintService();
            EscPos escpos = new EscPos(new PrinterOutputStream(printService));
            Style titulo = new Style().setJustification(EscPosConst.Justification.Center)
                    .setBold(true).setFontSize(Style.FontSize._2, Style.FontSize._2);
            Style normal = new Style().setJustification(EscPosConst.Justification.Left_Default);
            Style centro = new Style().setJustification(EscPosConst.Justification.Center);
            String linea = "--------------------------------";

            // Emisor y documento
            escpos.writeLF(titulo, c.getTipoDocumento());
            escpos.writeLF(centro, c.getRazonSocial());
            escpos.writeLF(centro, "RUC: " + c.getRucEmisor());
            escpos.writeLF(centro, c.getDireccion());
            escpos.writeLF(centro, c.getSerie() + "-" + c.getNumero());
            escpos.writeLF(centro, linea);
            // Cliente
            escpos.writeLF(normal, "Cliente: " + c.getNombreCliente());
            escpos.writeLF(normal, c.getTipoDocCliente() + ": " + c.getNroDocCliente());
            escpos.writeLF(normal, "Fecha: " + c.getFechaEmision());
            escpos.writeLF(normal, linea);
            // Detalle
            escpos.writeLF(normal, "Cant  Descripción        Importe");
            for (ItemComprobante it : c.getItems()) {
                escpos.writeLF(normal, it.getCantidad() + "  " + it.getDescripcion() + "  S/ " + it.getSubtotal());
            }
            escpos.writeLF(normal, linea);
            escpos.writeLF(normal, "Op. gravadas: S/ " + c.getOpGravadas());
            escpos.writeLF(normal, "IGV (18%):    S/ " + c.getIgv());
            escpos.writeLF(normal, "TOTAL:        S/ " + c.getTotal());
            escpos.writeLF(normal, linea);
            // QR con los datos principales del comprobante
            String qr = c.getRucEmisor() + "|" + c.getSerie() + "|" + c.getNumero() + "|"
                    + c.getIgv() + "|" + c.getTotal() + "|" + c.getFechaEmision();
            escpos.write(new QRCode().setJustification(EscPosConst.Justification.Center)
                    .setErrorCorrectionLevel(QRCode.QRErrorCorrectionLevel.QR_ECLEVEL_M_Default)
                    .setModel(QRCode.QRModel._1_Default), qr);
            escpos.feed(2);
            escpos.writeLF(centro, "¡Gracias por su compra!");
            escpos.feed(6);
            escpos.cut(EscPos.CutMode.FULL);
            escpos.close();
        } catch (IOException | RuntimeException e) {
            System.err.println("Impresión omitida: " + e.getMessage());
        }
    }
}
