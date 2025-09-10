/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportes;

/**
 *
 * @author ferna
 */

import Clases.AFD;
import Clases.AP;
import java.util.*;

public class GraphvizGenerator {

    public static String dotAFD(AFD afd){
        StringBuilder g = new StringBuilder();
        g.append("digraph ").append(afd.getNombre()).append(" {\n");
        g.append("rankdir=LR; node [shape=circle,fontname=\"Arial\"]; edge [fontname=\"Arial\"]; \n");
        g.append("__start [shape=none,label=\"\"]; __start -> \""+afd.getEstadoInicial()+"\";\n");
        for(String q: afd.getEstados()){
            String shape = afd.getAceptacion().contains(q) ? "doublecircle" : "circle";
            g.append("\"").append(q).append("\" [shape=").append(shape).append("];\n");
            Map<String,String> row = afd.getDelta().getOrDefault(q, Map.of());
            for (var e: row.entrySet()){
                g.append("\"").append(q).append("\" -> \"").append(e.getValue())
                 .append("\" [label=\"").append(e.getKey()).append("\"];\n");
            }
        }
        g.append("}\n");
        return g.toString();
    }

    public static String dotAP(AP ap){
        StringBuilder g = new StringBuilder();
        g.append("digraph ").append(ap.getNombre()).append(" {\n");
        g.append("rankdir=LR; node [shape=circle,fontname=\"Arial\"]; edge [fontname=\"Arial\"]; \n");
        g.append("__start [shape=none,label=\"\"]; __start -> \""+ap.getEstadoInicial()+"\";\n");
        for(String q: ap.getEstados()){
            String shape = ap.getAceptacion().contains(q) ? "doublecircle" : "circle";
            g.append("\"").append(q).append("\" [shape=").append(shape).append("];\n");
        }
        for (AP.T t: ap.getTransiciones()){
            String lab = "("+t.a()+") / ("+t.pop()+") : ("+t.push()+")";
            g.append("\"").append(t.origen()).append("\" -> \"").append(t.destino())
             .append("\" [label=\"").append(lab).append("\"];\n");
        }
        g.append("}\n");
        return g.toString();
    }
}
