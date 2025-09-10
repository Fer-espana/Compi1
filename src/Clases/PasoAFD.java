/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

/**
 *
 * @author ferna
 */


public record PasoAFD(String estado, String simbolo, String destino, String nota){
    public static PasoAFD inicial(String e){ return new PasoAFD(e,null,e,"inicio"); }
    public static PasoAFD mov(String e, String a, String d){ 
        return new PasoAFD(e,a,d, d==null ? "sin transición" : "ok"); 
    }
}
