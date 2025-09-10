/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

/**
 *
 * @author ferna
 */


public record PasoAP(String estado, String a, String pop, String destino, String push, String pila){
    public static PasoAP inicial(String e, String pila){ return new PasoAP(e,"$","$",e,"#",pila); }
    public static PasoAP paso(String e, String a, String pop, String d, String push, String pila){
        return new PasoAP(e,a,pop,d,push,pila);
    }
}
