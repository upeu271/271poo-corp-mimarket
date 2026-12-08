package pe.edu.upeu.sysventas.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.components.StageManager;
import pe.edu.upeu.sysventas.components.Toast;
import pe.edu.upeu.sysventas.config.AppContext;
import pe.edu.upeu.sysventas.dto.SessionManager;
import pe.edu.upeu.sysventas.model.Usuario;
import pe.edu.upeu.sysventas.service.IUsuarioService;

import java.io.IOException;

/** S13 · Autentica al usuario, guarda la sesión y abre la ventana principal. */
@RequiredArgsConstructor
public class LoginController {

    private final IUsuarioService us;

    @FXML private TextField usuario;
    @FXML private PasswordField clave;

    @FXML
    public void login(ActionEvent e) {
        us.loginUsuario(usuario.getText(), clave.getText())
                .ifPresentOrElse(
                        usu -> abrirMain(e, usu),
                        () -> mensajeError(e, "Usuario o clave incorrectos"));   // no revela cuál falló
    }

    private void mensajeError(ActionEvent e, String msg) {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        double w = stage.getWidth() / 1.5, h = stage.getHeight() / 2;
        Toast.showToast(stage, msg, "#FEA1B6", 2000, w, h);
    }

    private void abrirMain(ActionEvent event, Usuario usu) {
        // 1) Sesión activa: quién es y qué perfil tiene (lo usan el menú y la venta)
        SessionManager sesion = SessionManager.getInstance();
        sesion.setUserId(usu.getIdUsuario());
        sesion.setUserName(usu.getUsuario());
        sesion.setUserPerfil(usu.getIdPerfil().getNombre());

        // 2) Ventana principal, con sus controladores inyectados
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/maingui.fxml"));
            fxmlLoader.setControllerFactory(AppContext.getInstance()::getBean);
            Rectangle2D r2d = Screen.getPrimary().getVisualBounds();
            Scene scene = new Scene(fxmlLoader.load(), r2d.getWidth(), r2d.getHeight() - 50);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("MiMarket · SysVentas");
            stage.setResizable(true);
            stage.setScene(scene);
            stage.setX(r2d.getMinX());
            stage.setY(r2d.getMinY());
            stage.setWidth(r2d.getWidth());
            stage.setHeight(r2d.getHeight());
            StageManager.setPrimaryStage(stage);
            stage.show();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo abrir la ventana principal", ex);
        }
    }

    /** Botón "Salir" del login. stop() de SysVentas cierra el pool de conexiones. */
    @FXML
    public void logout(ActionEvent e) {
        Platform.exit();
    }
}
