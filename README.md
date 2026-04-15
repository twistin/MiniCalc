# MiniCalc Quark

MiniCalc convierte notas, MIDI, Hz, acordes y grados de escala dentro de SuperCollider.

El HTML original sigue en el repo como referencia visual. El Quark nuevo porta la logica musical a una clase reutilizable de sclang.

## Estructura

- `MiniCalc.quark`: descriptor del Quark.
- `Classes/MiniCalc.sc`: API principal.
- `Classes/MiniCalcGui.sc`: GUI nativa para SuperCollider.
- `HelpSource/Classes/MiniCalc.schelp`: ayuda integrada.
- `HelpSource/Classes/MiniCalcGui.schelp`: ayuda de la GUI.
- `Examples/MiniCalc Demo.scd`: ejemplos rapidos.

## Instalacion local

```supercollider
Quarks.install("/Users/sdcarr/Desktop/mini-calc");
```

Despues recompila la class library desde el IDE.

## Uso rapido

```supercollider
MiniCalc.gui;

MiniCalc.noteToMidi("Do4");
MiniCalc.noteToMidi("Bb2");

MiniCalc.midiInfo(69);
MiniCalc.hzToMidi(261.63);

MiniCalc.chordToMidi("Re#m7");
MiniCalc.scale("B", \mayor, 4);
MiniCalc.degrees("Do", \dorica, [1, 3, 5, 7], 4);
```

## GUI

La GUI nativa se abre con:

```supercollider
MiniCalc.gui;
// o
MiniCalcGui.open;
```

Incluye cinco paneles: notas, Hz, MIDI, acordes y grados. Cada panel muestra resultados y un snippet SC listo para reutilizar.

## Publicacion

El repo incluye una guia corta en `PUBLISHING.md` para subirlo a GitHub y darlo de alta en el directorio comunitario de Quarks.

## Entradas soportadas

- Notas en espanol: `Do4`, `Re#3`, `Mib5`, `Sib2`.
- Notas en ingles: `C4`, `F#3`, `Bb2`.
- Acordes basicos: `Do Mayor`, `Lam`, `Sol7`, `Re#m7`, `Fa maj7`, `Bm7b5`.
- Escalas por clave normalizada: `\mayor`, `\menor`, `\dorica`, `\menorArmo`, `\menorMelo`, `\pentatMayor`, `\pentatMenor`, `\blues`, `\cromatica`, `\entera`, `\disminuida`, `\hijazbKar`, `\flamenco`.

## Nota tecnica

La generacion de escalas del Quark es ascendente desde la raiz MIDI real. Eso corrige el comportamiento del HTML original cuando la raiz estaba cerca del final de la octava y algunos grados se envolvian hacia abajo.
