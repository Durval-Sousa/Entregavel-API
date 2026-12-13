package Api.seguranca.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Grava o perfil no banco como texto em minusculas ("comum" / "admin"). */
@Converter(autoApply = true)
public class PerfilConverter implements AttributeConverter<Perfil, String> {

    @Override
    public String convertToDatabaseColumn(Perfil perfil) {
        return perfil == null ? null : perfil.getValor();
    }

    @Override
    public Perfil convertToEntityAttribute(String valor) {
        return valor == null ? null : Perfil.fromValor(valor);
    }
}
