package util;

import estructura.ListaCotizaciones;
import modelo.Cotizacion;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class LectorCSV {

    public static ListaCotizaciones cargarCotizaciones(String rutaArchivo) {
        ListaCotizaciones lista = new ListaCotizaciones();
        File archivo = new File(rutaArchivo);

        if (!archivo.exists() || !archivo.isFile()) {
            System.err.println("[ERROR] El archivo no existe en la ruta: " + rutaArchivo);
            return lista;
        }

        try (BufferedReader br = Files.newBufferedReader(
                archivo.toPath(), StandardCharsets.UTF_8)) {

            String linea;
            char separador = ';';
            boolean primerRegistro = true;

            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                if (primerRegistro) {
                    separador = detectarSeparador(linea);
                }

                String[] datos = separarCampos(linea, separador);

                if (primerRegistro) {
                    primerRegistro = false;
                    if (datos.length > 0 && datos[0].trim().equalsIgnoreCase("codigo")) {
                        continue;
                    }
                }

                if (datos.length != 10) {
                    System.err.println("[AVISO] Línea incompleta o incorrecta ignorada: " + linea);
                    continue;
                }

                try {
                    String codigo = datos[0].trim();
                    String fecha = datos[1].trim();
                    String cliente = datos[2].trim();
                    String tipoCliente = datos[3].trim();
                    String sede = datos[4].trim();
                    String tipoSistema = datos[5].trim();
                    double potenciaKw = convertirNumero(datos[6], separador);
                    String asesor = datos[7].trim();
                    double importe = convertirNumero(datos[8], separador);
                    String estado = datos[9].trim();

                    if (codigo.isEmpty() || fecha.isEmpty()) {
                        System.err.println("[AVISO] Registro sin código o fecha ignorado: " + linea);
                        continue;
                    }

                    Cotizacion cotizacion = new Cotizacion(
                            codigo, fecha, cliente, tipoCliente, sede,
                            tipoSistema, potenciaKw, asesor, importe, estado
                    );

                    lista.insertarAlFinal(cotizacion);

                } catch (NumberFormatException e) {
                    System.err.println("[AVISO] Error al convertir números en la línea: " + linea);
                }
            }

            System.out.println("[EXITO] Se cargaron " + lista.getTamanio() + " cotizaciones desde el archivo.");

        } catch (IOException e) {
            System.err.println("[ERROR] Error al leer el archivo plano: " + e.getMessage());
        }

        return lista;
    }

    private static char detectarSeparador(String linea) {
        int puntoComa = contarSeparadores(linea, ';');
        int coma = contarSeparadores(linea, ',');
        return puntoComa >= coma ? ';' : ',';
    }

    private static int contarSeparadores(String linea, char separador) {
        int cantidad = 0;
        boolean entreComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char caracter = linea.charAt(i);

            if (caracter == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (caracter == separador && !entreComillas) {
                cantidad++;
            }
        }

        return cantidad;
    }

    private static String[] separarCampos(String linea, char separador) {
        String[] datos = new String[10];
        StringBuilder campo = new StringBuilder();

        int cantidad = 0;
        boolean entreComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char caracter = linea.charAt(i);

            if (caracter == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (caracter == separador && !entreComillas) {
                if (cantidad >= datos.length) {
                    return new String[0];
                }
                datos[cantidad++] = campo.toString();
                campo.setLength(0);
            } else {
                campo.append(caracter);
            }
        }

        if (entreComillas || cantidad >= datos.length) {
            return new String[0];
        }

        datos[cantidad++] = campo.toString();

        if (cantidad != 10) {
            return new String[0];
        }

        return datos;
    }

    private static double convertirNumero(String valor, char separador) {
        String numero = valor.trim();
        if (separador == ';') {
            numero = numero.replace(",", ".");
        }
        return Double.parseDouble(numero);
    }
}