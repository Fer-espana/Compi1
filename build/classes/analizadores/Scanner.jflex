/* ============================
 * Scanner.jflex — Analizadores
 * ============================ */
package Analizadores;

import java_cup.runtime.Symbol;

%%
%public
%class Scanner
%unicode
%cup
%line
%column

%{
  /* Helpers */
  private Symbol tok(int id){ return new Symbol(id, yyline+1, yycolumn+1, yytext()); }
%}

/* ==== Expresiones regulares ==== */
LineTerminator = \r|\n|\r\n
WhiteSpace     = {LineTerminator} | [ \t\f]+
ComentLinea    = "//"[^\r\n]* {LineTerminator}?
ComentMulti    = "/*" [^*]* ("*"+ [^/][^*]*)* "*"+ "/"

/* Identificadores (nombres de estados, autómatas, etc.) */
ID      = [A-Za-z_][A-Za-z0-9_]*

/* Carácter del alfabeto (un solo símbolo): dígitos o minúsculas o '#'
   (Evita confundir estados en mayúsculas con CHAR)
*/
CHAR    = [0-9a-z#]

/* Cadena "..." con escapes, segura para JFlex 1.7.0 */
CADENA  = \"([^\"\\n\\r]|\\.)*\"

/* ==== REGLAS ==== */
%%

{WhiteSpace}   { /* ignore */ }
{ComentLinea}  { /* ignore */ }
{ComentMulti}  { /* ignore */ }

/* Tags de apertura/cierre */
"</AFD>"       { return tok(sym.END_AFD); }
"</AP>"        { return tok(sym.END_AP); }
"<AFD"         { return tok(sym.LT_AFD); }
"<AP"          { return tok(sym.LT_AP); }

/* Palabras clave / atributos / funciones */
"Nombre"       { return tok(sym.PR_NOMBRE); }
"Transiciones" { return tok(sym.PR_TRANSI); }
"verAutomatas" { return tok(sym.PR_VER_AUT); }
"desc"         { return tok(sym.PR_DESC); }

/* Conjuntos */
"N"            { return tok(sym.PR_N); }
"T"            { return tok(sym.PR_T); }
"P"            { return tok(sym.PR_P); }
"I"            { return tok(sym.PR_I); }
"A"            { return tok(sym.PR_A); }

/* Símbolos/Separadores (asegura "->" antes de "-" y ">" al final) */
"->"           { return tok(sym.FLECHA); }
"{"            { return tok(sym.LLAV_IZQ); }
"}"            { return tok(sym.LLAV_DER); }
"("            { return tok(sym.PAREN_IZQ); }
")"            { return tok(sym.PAREN_DER); }
","            { return tok(sym.COMA); }
";"            { return tok(sym.PT_COMA); }
":"            { return tok(sym.DOS_PUNTOS); }
"|"            { return tok(sym.VERTICAL); }
"="            { return tok(sym.IGUAL); }
">"            { return tok(sym.MAYOR); }
"$"            { return tok(sym.DOLAR); }

/* Literales (orden: CADENA, CHAR, luego ID) */
{CADENA}       { return tok(sym.CADENA); }
{CHAR}         { return tok(sym.CHAR); }
{ID}           { return tok(sym.ID); }

/* EOF */
<<EOF>>        { return new Symbol(sym.EOF); }

/* Cualquier otro carácter -> ignóralo o podrías reportarlo como error léxico */
.              { /* opcional: manejar errores léxicos */ }
