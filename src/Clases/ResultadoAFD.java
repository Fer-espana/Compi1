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

public record ResultadoAFD(AFD afd, String cadena, boolean valido, List<PasoAFD> pasos){
    public static ResultadoAFD valido(AFD a, String c, List<PasoAFD> p){ return new ResultadoAFD(a,c,true,p); }
    public static ResultadoAFD invalido(AFD a, String c, List<PasoAFD> p){ return new ResultadoAFD(a,c,false,p); }
}
