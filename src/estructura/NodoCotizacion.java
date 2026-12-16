/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructura;
import modelo.Cotizacion;

public class NodoCotizacion {
    private Cotizacion dato;
    private NodoCotizacion siguiente;

    public NodoCotizacion(Cotizacion dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public Cotizacion getDato() { return dato; }
    public void setDato(Cotizacion dato) { this.dato = dato; }
    public NodoCotizacion getSiguiente() { return siguiente; }
    public void setSiguiente(NodoCotizacion siguiente) { this.siguiente = siguiente; }
}
