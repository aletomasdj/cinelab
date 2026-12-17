package cl.cinelab.util;

import cl.cinelab.exception.ValidacionException;
import cl.cinelab.model.enums.TipoEquipo;

import java.util.regex.Pattern;

/** Validaciones reutilizables. Cada mensaje indica que debe corregir el usuario (C7). */
public final class Validador {

    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dKk]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");

    private Validador() {
    }

    public static String validarTextoObligatorio(String valor, String campo, int maxLargo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio. Ingrese un valor.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maxLargo) {
            throw new ValidacionException("El campo '" + campo + "' no puede superar los " + maxLargo + " caracteres.");
        }
        return limpio;
    }

    public static int validarRango(int valor, int min, int max, String campo) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max
                    + " (valor ingresado: " + valor + ").");
        }
        return valor;
    }

    /** Valida formato EQ-(CAM|MIC|ILU)-NNN y que el prefijo coincida con el tipo de equipo (C5). */
    public static String validarCodigo(String codigo, TipoEquipo tipo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El codigo del equipo es obligatorio. Use el formato "
                    + tipo.getPrefijoCodigo() + "NNN.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!tipo.getPatronCodigo().matcher(limpio).matches()) {
            throw new ValidacionException("El codigo '" + codigo.trim() + "' no es valido para "
                    + tipo.getEtiqueta() + ". Debe tener el formato " + tipo.getPrefijoCodigo()
                    + "NNN (ejemplo: " + tipo.getPrefijoCodigo() + "104).");
        }
        return limpio;
    }

    /** Valida formato 12345678-9 y digito verificador (modulo 11). Retorna el RUT normalizado. */
    public static String validarRut(String rut) throws ValidacionException {
        if (rut == null || !RUT.matcher(rut.trim()).matches()) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        String limpio = rut.trim().toUpperCase();
        String cuerpo = limpio.substring(0, limpio.indexOf('-'));
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != dv) {
            throw new ValidacionException("El RUT '" + rut.trim() + "' no es valido: el digito verificador no coincide.");
        }
        return limpio;
    }

    public static String validarTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !TELEFONO.matcher(telefono.trim()).matches()) {
            throw new ValidacionException("El telefono debe tener exactamente 9 digitos numericos (ejemplo: 987654321).");
        }
        return telefono.trim();
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }
}
