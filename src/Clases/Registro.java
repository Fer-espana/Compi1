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

public final class Registro {
  private static final Map<String,Automata> MAP = new LinkedHashMap<>();
  private Registro(){}
  public static void put(Automata a){ MAP.put(a.getNombre(), a); }
  public static Automata get(String nombre){ return MAP.get(nombre); }
  public static List<Automata> todos(){ return new ArrayList<>(MAP.values()); }
  public static List<String> nombres(){ return new ArrayList<>(MAP.keySet()); }
  public static void clear(){ MAP.clear(); }
}
