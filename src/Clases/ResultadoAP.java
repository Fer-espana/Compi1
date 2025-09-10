/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

/**
 *
 * @author ferna
 */


import java.util.List;

public record ResultadoAP(AP ap, String cadena, boolean valido, List<PasoAP> pasos){
    public static ResultadoAP valido(AP a, String c, List<PasoAP> p){ return new ResultadoAP(a,c,true,p); }
    public static ResultadoAP invalido(AP a, String c, List<PasoAP> p){ return new ResultadoAP(a,c,false,p); }
}
