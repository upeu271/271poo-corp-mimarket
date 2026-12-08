module pe.edu.upeu.sysventas {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    // S9 · JDBC + pool + logging
    requires java.sql;
    requires java.naming;        // HikariCP lo usa internamente
    requires com.zaxxer.hikari;
    requires org.slf4j;

    // S10 · Validación con anotaciones
    requires jakarta.validation;

    // S11 · Consulta de DNI (HTML) con jsoup
    requires org.jsoup;

    // S13 · Preferencias del usuario (idioma y tema)
    requires java.prefs;

    // S14 · PDF, visor, impresión y apertura de archivos
    requires com.github.librepdf.openpdf;
    requires org.apache.pdfbox;
    requires escpos.coffee;
    requires java.desktop;

    // FXMLLoader necesita entrar por reflexión a los controladores
    opens pe.edu.upeu.sysventas.controller to javafx.fxml;
    // El modelo se abre a todos: TableView (javafx.base) y Hibernate Validator lo leen por reflexión
    opens pe.edu.upeu.sysventas.model;

    exports pe.edu.upeu.sysventas;
}
