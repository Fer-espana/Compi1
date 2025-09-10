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

public class AFD extends Automata {
    private final Set<String> estados = new LinkedHashSet<>();
    private final Set<String> alfabeto = new LinkedHashSet<>();
    private String estadoInicial;
    private final Set<String> aceptacion = new LinkedHashSet<>();
    // δ: estado → (simbolo → estadoDestino)
    private final Map<String, Map<String,String>> delta = new LinkedHashMap<>();

    public AFD(String nombre){ this.nombre = nombre; }

    @Override public String tipo(){ return "Autómata Finito Determinista"; }

    public void addEstados(Collection<String> es){ estados.addAll(normaliza(es)); }
    public void addAlfabeto(Collection<String> t){ alfabeto.addAll(normaliza(t)); }
    public void setEstadoInicial(String e){ this.estadoInicial = e; }
    public void addAceptacion(Collection<String> a){ aceptacion.addAll(normaliza(a)); }

    public void addTransicion(String origen, String simbolo, String destino){
        origen=origen.trim(); simbolo=simbolo.trim(); destino=destino.trim();
        delta.computeIfAbsent(origen,k->new LinkedHashMap<>());
        Map<String,String> porSimbolo = delta.get(origen);
        // determinismo: no puede existir (origen,simbolo) duplicado
        if(porSimbolo.containsKey(simbolo)){
            throw new IllegalArgumentException(
                "Transición duplicada en AFD: ("+origen+", "+simbolo+")");
        }
        porSimbolo.put(simbolo, destino);
    }

    public void validarBienFormado(){
        if(nombre==null || nombre.isEmpty()) throw new IllegalStateException("AFD sin nombre");
        if(estadoInicial==null) throw new IllegalStateException("AFD sin estado inicial");
        if(!estados.contains(estadoInicial)) throw new IllegalStateException("Estado inicial no pertenece a N");
        if(!estados.containsAll(aceptacion)) throw new IllegalStateException("Estados de aceptación fuera de N");
        // símbolos deben pertenecer al alfabeto
        for (var e: delta.entrySet()){
            for (var s: e.getValue().keySet()){
                if(!alfabeto.contains(s)) throw new IllegalStateException("Símbolo '"+s+"' no está en T");
            }
        }
    }

    public ResultadoAFD validarCadena(String cadena){
        List<PasoAFD> pasos = new ArrayList<>();
        String actual = estadoInicial;
        pasos.add(PasoAFD.inicial(actual));
        for(char ch: cadena.toCharArray()){
            String s = String.valueOf(ch);
            String sig = delta.getOrDefault(actual, Map.of()).get(s);
            pasos.add(PasoAFD.mov(actual, s, sig));
            if(sig==null) return ResultadoAFD.invalido(this, cadena, pasos);
            actual = sig;
        }
        boolean ok = aceptacion.contains(actual);
        return ok ? ResultadoAFD.valido(this, cadena, pasos) :
                    ResultadoAFD.invalido(this, cadena, pasos);
    }

    public Set<String> getEstados(){ return estados; }
    public Set<String> getAlfabeto(){ return alfabeto; }
    public String getEstadoInicial(){ return estadoInicial; }
    public Set<String> getAceptacion(){ return aceptacion; }
    public Map<String, Map<String,String>> getDelta(){ return delta; }
    


    private static Collection<String> normaliza(Collection<String> xs){
        List<String> r = new ArrayList<>();
        for(String x: xs){ r.add(x.trim()); }
        return r;
    }
}
