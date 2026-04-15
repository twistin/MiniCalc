(
"MiniCalc demo".postln;

MiniCalc.gui;

MiniCalc.noteToMidi("Do4").postln;
MiniCalc.noteToMidi("Bb2").postln;

MiniCalc.midiInfo(69).postln;
MiniCalc.hzToMidi(261.63).postln;

MiniCalc.parseChord("Re#m7").postln;
MiniCalc.chordToMidi("Fa maj7").postln;

MiniCalc.availableScales.postln;
MiniCalc.scale("B", \mayor, 4).postln;
MiniCalc.degrees("Do", \dorica, [1, 3, 5, 7], 4).postln;
)

(
Pbind(
    \midinote, Pseq(MiniCalc.degrees("Fa#", \menorArmo, [1, 3, 5, 7], 4), 1),
    \dur, 0.2
).play;
)
