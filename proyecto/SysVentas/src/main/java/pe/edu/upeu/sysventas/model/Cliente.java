package pe.edu.upeu.sysventas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;
import pe.edu.upeu.sysventas.enums.TipoDocumento;

@Builder
@Data
public class Cliente {
    @NotBlank(message = "El DNI/RUC es obligatorio")
    @Pattern(regexp = "\\d{8}|\\d{11}", message = "El DNI tiene 8 dígitos y el RUC 11")
    String dniruc;
    @NotBlank(message = "Los nombres son obligatorios")
    String nombres;
    String repLegal;
    String direccion;
    @NotNull(message = "El tipo de documento es obligatorio")
    TipoDocumento tipoDocumento;
}
