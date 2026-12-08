package pe.edu.upeu.sysventas.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.ColumnInfo;
import pe.edu.upeu.sysventas.components.TableViewHelper;
import pe.edu.upeu.sysventas.components.Toast;
import pe.edu.upeu.sysventas.components.ToltipCustom;
import pe.edu.upeu.sysventas.enums.TipoDocumento;
import pe.edu.upeu.sysventas.model.Cliente;
import pe.edu.upeu.sysventas.service.IClienteService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Mantenimiento de clientes: mismo esquema que ProductoController, con clave String (DNI/RUC). */
@RequiredArgsConstructor
public class ClienteController {
    private final IClienteService clienteService;

    @FXML private AnchorPane miContenedor;
    @FXML private ComboBox<TipoDocumento> cbxTipoDoc;
    @FXML private TextField txtDniRuc, txtNombres, txtRepLegal, txtDireccion, txtFiltroDato;
    @FXML private TableView<Cliente> tableView;
    @FXML private Label lbnMsg;

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> filtrados;
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final ToltipCustom ttc = new ToltipCustom();
    private boolean editando = false;

    @FXML
    public void initialize() {
        cbxTipoDoc.getItems().setAll(TipoDocumento.values());

        LinkedHashMap<String, ColumnInfo> columns = new LinkedHashMap<>();
        columns.put("DNI/RUC", new ColumnInfo("dniruc", 110.0));
        columns.put("Nombres", new ColumnInfo("nombres", 230.0));
        columns.put("Tipo", new ColumnInfo("tipoDocumento", 90.0));
        columns.put("Dirección", new ColumnInfo("direccion", 200.0));

        Consumer<Cliente> updateAction = this::editForm;
        Consumer<Cliente> deleteAction = c -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar a " + c.getNombres() + "?", ButtonType.YES, ButtonType.NO);
            if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                try {
                    clienteService.delete(c.getDniruc());
                    mostrarToast("Cliente eliminado");
                    listar();
                } catch (RuntimeException e) {   // p. ej. el cliente ya tiene ventas (FK)
                    lbnMsg.setText("No se puede eliminar: tiene ventas registradas");
                }
            }
        };
        new TableViewHelper<Cliente>().addColumnsInOrderWithSize(tableView, columns, updateAction, deleteAction);

        filtrados = new FilteredList<>(clientes, c -> true);
        tableView.setItems(filtrados);
        txtFiltroDato.textProperty().addListener((obs, viejo, nuevo) -> {
            String t = nuevo == null ? "" : nuevo.toLowerCase();
            filtrados.setPredicate(c -> t.isBlank()
                    || c.getDniruc().contains(t)
                    || c.getNombres().toLowerCase().contains(t));
        });
        listar();
    }

    private void listar() {
        clientes.setAll(clienteService.findAll());
    }

    @FXML
    public void validarFormulario() {
        Cliente c = Cliente.builder()
                .dniruc(txtDniRuc.getText().trim())
                .nombres(txtNombres.getText().trim())
                .repLegal(txtRepLegal.getText().isBlank() ? "-" : txtRepLegal.getText().trim())
                .direccion(txtDireccion.getText().isBlank() ? "-" : txtDireccion.getText().trim())
                .tipoDocumento(cbxTipoDoc.getValue())
                .build();

        limpiarError();
        Set<ConstraintViolation<Cliente>> errores = validator.validate(c);
        if (!errores.isEmpty()) {
            Map<String, Control> campos = Map.of("dniruc", txtDniRuc, "nombres", txtNombres,
                    "tipoDocumento", cbxTipoDoc);
            errores.forEach(v -> {
                Control ctrl = campos.get(v.getPropertyPath().toString());
                if (ctrl != null) ttc.marcarError(ctrl, v.getMessage());
            });
            lbnMsg.setText(errores.iterator().next().getMessage());
            lbnMsg.setStyle("-fx-text-fill: red;");
            return;
        }
        if (editando) {
            clienteService.update(c.getDniruc(), c);
            mostrarToast("Cliente actualizado");
        } else {
            clienteService.save(c);
            mostrarToast("Cliente registrado");
        }
        clearForm();
        listar();
    }

    private void editForm(Cliente c) {
        txtDniRuc.setText(c.getDniruc());
        txtDniRuc.setDisable(true);          // la clave primaria no se edita
        txtNombres.setText(c.getNombres());
        txtRepLegal.setText(c.getRepLegal());
        txtDireccion.setText(c.getDireccion());
        cbxTipoDoc.setValue(c.getTipoDocumento());
        editando = true;
        limpiarError();
    }

    @FXML
    public void clearForm() {
        List.of(txtDniRuc, txtNombres, txtRepLegal, txtDireccion).forEach(TextField::clear);
        cbxTipoDoc.getSelectionModel().clearSelection();
        txtDniRuc.setDisable(false);
        editando = false;
        lbnMsg.setText("");
        limpiarError();
    }

    private void limpiarError() {
        List.of(txtDniRuc, txtNombres, cbxTipoDoc).forEach(ttc::limpiarCampo);
    }

    private void mostrarToast(String msg) {
        Stage stage = (Stage) miContenedor.getScene().getWindow();
        Toast.showToast(stage, msg, 2000, stage.getWidth() / 1.5, stage.getHeight() / 2);
    }
}
