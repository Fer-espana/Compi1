/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

/**
 *
 * @author ferna
 */

import java.util.*;

public class AP extends Automata {
    private final Set<String> estados = new LinkedHashSet<>();
    private final Set<String> alfabeto = new LinkedHashSet<>();
    private final Set<String> pilaSimbolos = new LinkedHashSet<>();
    private String estadoInicial;
    private final Set<String> aceptacion = new LinkedHashSet<>();

    // Transición AP: (q, a|$ , X|$) → (q', γ)  con γ∈P*  (usaremos γ de longitud 0..1 para el proyecto)
    public static record T(String origen, String a, String pop, String destino, String push){}

    private final List<T> transiciones = new ArrayList<>();
    public AP(String nombre){ this.nombre = nombre; }
    @Override public String tipo(){ return "Autómata de Pila"; }

    public void addEstados(Collection<String> s){ estados.addAll(trimAll(s)); }
    public void addAlfabeto(Collection<String> s){ alfabeto.addAll(trimAll(s)); }
    public void addPilaSimbolos(Collection<String> s){ pilaSimbolos.addAll(trimAll(s)); }
    public void setEstadoInicial(String e){ estadoInicial = e.trim(); }
    public void addAceptacion(Collection<String> s){ aceptacion.addAll(trimAll(s)); }
    public void addTransicion(String q, String a, String pop, String q2, String push){
        transiciones.add(new T(q.trim(), a.trim(), pop.trim(), q2.trim(), push.trim()));
    }

    public void validarBienFormado(){
        if(estadoInicial==null) throw new IllegalStateException("AP sin estado inicial");
        if(!estados.contains(estadoInicial)) throw new IllegalStateException("Estado inicial no pertenece a N");
        if(!estados.containsAll(aceptacion)) throw new IllegalStateException("Aceptación fuera de N");
    }

    public ResultadoAP validarCadena(String cadena){
        Deque<String> stack = new ArrayDeque<>();
        List<PasoAP> pasos = new ArrayList<>();
        String q = estadoInicial;
        stack.push("#"); // base
        pasos.add(PasoAP.inicial(q, snapshot(stack)));

        int i = 0;
        while(true){
            String a = i<cadena.length() ? String.valueOf(cadena.charAt(i)) : "$";
            boolean aplico = false;
            for (T t: transiciones){
                if(!t.origen.equals(q)) continue;
                if(!(t.a.equals(a) || t.a.equals("$"))) continue;
                String top = stack.isEmpty()? "$" : stack.peek();
                if(!(t.pop.equals("$") || t.pop.equals(top))) continue;

                // aplicar
                if(!t.pop.equals("$") && !stack.isEmpty()) stack.pop();
                if(!t.push.equals("$")) stack.push(t.push);

                String qOld = q;
                q = t.destino;
                if(!t.a.equals("$")) i++; // consumió input
                pasos.add(PasoAP.paso(qOld,a,t.pop,q,t.push,snapshot(stack)));
                aplico = true;
                break;
            }
            if(!aplico) break; // ya no hay transición aplicable
            if(i>cadena.length()+10_000) break; // safety
            if(a.equals("$") && !existeEpsilon(q, stack.peek())) break;
        }
        boolean ok = (i==cadena.length()) && aceptacion.contains(q);
        return ok? ResultadoAP.valido(this,cadena,pasos) : ResultadoAP.invalido(this,cadena,pasos);
    }

    private boolean existeEpsilon(String q, String top){
        for (T t: transiciones){
            if(t.origen.equals(q) && t.a.equals("$") && (t.pop.equals("$") || t.pop.equals(top))) return true;
        }
        return false;
    }
    private static String snapshot(Deque<String> st){ return String.join("", st); }
    private static Collection<String> trimAll(Collection<String> xs){
        List<String> r=new ArrayList<>(); for(String x: xs) r.add(x.trim()); return r;
    }

    public Set<String> getEstados(){ return estados; }
    public Set<String> getAlfabeto(){ return alfabeto; }
    public Set<String> getPilaSimbolos(){ return pilaSimbolos; }
    public String getEstadoInicial(){ return estadoInicial; }
    public Set<String> getAceptacion(){ return aceptacion; }
    public List<T> getTransiciones(){ return transiciones; }
}
