/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USUARIO
 */
public class Cotizacion {
    private String codigo;
    private String fecha;
    private String cliente;
    private String tipoCliente;
    private String sede;
    private String tipoSistema;
    private double potenciaKw;
    private String asesor;
    private double importe;
    private String estado;

    public Cotizacion(String codigo, String fecha, String cliente, String tipoCliente, 
                      String sede, String tipoSistema, double potenciaKw, 
                      String asesor, double importe, String estado) {
        this.codigo = codigo;
        this.fecha = fecha;
        this.cliente = cliente;
        this.tipoCliente = tipoCliente;
        this.sede = sede;
        this.tipoSistema = tipoSistema;
        this.potenciaKw = potenciaKw;
        this.asesor = asesor;
        this.importe = importe;
        this.estado = estado;
    }

    public String getCodigo() { return codigo; }
    public String getFecha() { return fecha; }
    public String getCliente() { return cliente; }
    public String getTipoCliente() { return tipoCliente; }
    public String getSede() { return sede; }
    public String getTipoSistema() { return tipoSistema; }
    public double getPotenciaKw() { return potenciaKw; }
    public String getAsesor() { return asesor; }
    public double getImporte() { return importe; }
    public String getEstado() { return estado; }
}
    
