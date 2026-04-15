MiniCalc {
    classvar <esp, <eng, <namesEs, <namesEn, <espAlt, <chordIntervals, <scales;

    *initClass {
        esp = IdentityDictionary.new;
        esp.put(\do, 0);
        esp.put(\re, 2);
        esp.put(\mi, 4);
        esp.put(\fa, 5);
        esp.put(\sol, 7);
        esp.put(\la, 9);
        esp.put(\si, 11);

        eng = IdentityDictionary.new;
        eng.put(\c, 0);
        eng.put(\d, 2);
        eng.put(\e, 4);
        eng.put(\f, 5);
        eng.put(\g, 7);
        eng.put(\a, 9);
        eng.put(\b, 11);

        namesEs = ["Do", "Do#", "Re", "Re#", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "La#", "Si"];
        namesEn = ["C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"];

        espAlt = IdentityDictionary.new;
        espAlt.put(\dob, -1);
        espAlt.put(\dos, 1);
        espAlt.put(\reb, 1);
        espAlt.put(\res, 3);
        espAlt.put(\mib, 3);
        espAlt.put(\mis, 5);
        espAlt.put(\fab, 4);
        espAlt.put(\fas, 6);
        espAlt.put(\solb, 6);
        espAlt.put(\sols, 8);
        espAlt.put(\lab, 8);
        espAlt.put(\las, 10);
        espAlt.put(\sib, 10);
        espAlt.put(\sis, 12);

        chordIntervals = IdentityDictionary.new;
        chordIntervals.put(\mayor, [0, 4, 7]);
        chordIntervals.put(\m, [0, 3, 7]);
        chordIntervals.put(\dim, [0, 3, 6]);
        chordIntervals.put(\aug, [0, 4, 8]);
        chordIntervals.put(\sus2, [0, 2, 7]);
        chordIntervals.put(\sus4, [0, 5, 7]);
        chordIntervals.put("7".asSymbol, [0, 4, 7, 10]);
        chordIntervals.put(\maj7, [0, 4, 7, 11]);
        chordIntervals.put(\m7, [0, 3, 7, 10]);
        chordIntervals.put(\dim7, [0, 3, 6, 9]);
        chordIntervals.put(\m7b5, [0, 3, 6, 10]);
        chordIntervals.put("9".asSymbol, [0, 4, 7, 10, 14]);
        chordIntervals.put(\add9, [0, 4, 7, 14]);

        scales = IdentityDictionary.new;
        scales.put(\mayor, [0, 2, 4, 5, 7, 9, 11]);
        scales.put(\menor, [0, 2, 3, 5, 7, 8, 10]);
        scales.put(\dorica, [0, 2, 3, 5, 7, 9, 10]);
        scales.put(\frigia, [0, 1, 3, 5, 7, 8, 10]);
        scales.put(\lidia, [0, 2, 4, 6, 7, 9, 11]);
        scales.put(\mixolidia, [0, 2, 4, 5, 7, 9, 10]);
        scales.put(\locria, [0, 1, 3, 5, 6, 8, 10]);
        scales.put(\menorArmo, [0, 2, 3, 5, 7, 8, 11]);
        scales.put(\menorMelo, [0, 2, 3, 5, 7, 9, 11]);
        scales.put(\pentatMayor, [0, 2, 4, 7, 9]);
        scales.put(\pentatMenor, [0, 3, 5, 7, 10]);
        scales.put(\blues, [0, 3, 5, 6, 7, 10]);
        scales.put(\cromatica, [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]);
        scales.put(\entera, [0, 2, 4, 6, 8, 10]);
        scales.put(\disminuida, [0, 2, 3, 5, 6, 8, 9, 11]);
        scales.put(\hijazbKar, [0, 1, 4, 5, 7, 8, 11]);
        scales.put(\flamenco, [0, 1, 4, 5, 7, 8, 10]);
    }

    *availableScales {
        ^scales.keys.asArray.sort
    }

    *gui {
        ^MiniCalcGui.open;
    }

    *tokenize { |input|
        var normalized, tokens;
        if(input.isNil) { ^[] };

        normalized = input.asString;
        normalized = normalized.replace(",", " ");
        normalized = normalized.replace(";", " ");
        normalized = normalized.replace("\n", " ");
        normalized = normalized.replace("\t", " ");
        tokens = normalized.split($ );

        ^tokens.collect { |token|
            token.trim
        }.select { |token|
            token.notNil and: { token.size > 0 }
        };
    }

    *noteToMidi { |token|
        var parsed, pitchClass, midi;
        parsed = this.splitOctave(token);
        if(parsed.isNil) { ^nil };

        pitchClass = this.parsePitchClass(parsed[0]);
        if(pitchClass.isNil) { ^nil };

        midi = ((parsed[1] + 1) * 12) + pitchClass;
        if(this.validMidi(midi).not) { ^nil };
        ^midi.asInteger;
    }

    *notesToMidi { |input|
        ^this.parseNotes(input).collect { |item|
            item[\midi]
        }.select { |midi|
            midi.notNil
        };
    }

    *parseNotes { |input|
        ^this.tokenize(input).collect { |token|
            var midi, info;
            midi = this.noteToMidi(token);
            if(midi.isNil) {
                (token: token, error: true)
            } {
                info = this.midiInfo(midi);
                (token: token, midi: midi, info: info)
            }
        };
    }

    *midiInfo { |midi|
        var value, pitchClass, octave, hz;
        value = this.coerceMidi(midi);
        if(value.isNil) { ^nil };

        pitchClass = value % 12;
        octave = value.div(12) - 1;
        hz = (440 * (2 ** ((value - 69) / 12))).round(0.01);

        ^(
            midi: value,
            pitchClass: pitchClass,
            octave: octave,
            nameEs: namesEs[pitchClass] ++ octave.asString,
            nameEn: namesEn[pitchClass] ++ octave.asString,
            hz: hz
        );
    }

    *midiToNote { |midi, language = \es|
        var info, lang;
        info = this.midiInfo(midi);
        if(info.isNil) { ^nil };

        lang = if(language.isKindOf(Symbol)) {
            language
        } {
            language.asString.toLower.asSymbol
        };

        if(lang == \en) { ^info[\nameEn] };
        ^info[\nameEs];
    }

    *midiToHz { |midi|
        var info;
        info = this.midiInfo(midi);
        if(info.isNil) { ^nil };
        ^info[\hz];
    }

    *parseMidis { |input|
        ^this.tokenize(input).collect { |token|
            var midi, info;
            midi = this.coerceMidi(token);
            if(midi.isNil) {
                (token: token, error: true)
            } {
                info = this.midiInfo(midi);
                (token: token, midi: midi, info: info)
            }
        };
    }

    *hzToMidi { |hz|
        var value, exactMidi, midi, cents;
        value = this.coerceHz(hz);
        if(value.isNil) { ^nil };

        exactMidi = 69 + (12 * (value / 440).log2);
        midi = exactMidi.round(1).asInteger;
        if(this.validMidi(midi).not) { ^nil };

        cents = ((exactMidi - midi) * 100).round(1).asInteger;

        ^(
            hz: value,
            exactMidi: exactMidi.round(0.0001),
            midi: midi,
            cents: cents,
            info: this.midiInfo(midi)
        );
    }

    *parseHz { |input|
        ^this.tokenize(input).collect { |token|
            var data;
            data = this.hzToMidi(token);
            if(data.isNil) {
                (token: token, error: true)
            } {
                (
                    token: token,
                    hz: data[\hz],
                    exactMidi: data[\exactMidi],
                    midi: data[\midi],
                    cents: data[\cents],
                    info: data[\info]
                )
            }
        };
    }

    *parseChord { |string, baseMidi = 60|
        var source, rootNames, rootName, rootPc, rest, quality, intervals, rootMidi, base;
        if(string.isNil) { ^nil };

        source = string.asString.trim.toLower;
        if(source.size == 0) { ^nil };

        rootNames = ["sol", "do", "re", "mi", "fa", "la", "si", "c", "d", "e", "f", "g", "a", "b"];
        rootName = rootNames.detect { |candidate| source.beginsWith(candidate) };
        if(rootName.isNil) { ^nil };

        rest = this.sliceFrom(source, rootName.size).trim;
        rootPc = if(rootName.size == 1) {
            eng.at(rootName.asSymbol)
        } {
            esp.at(rootName.asSymbol)
        };

        if(rest.beginsWith("#")) {
            rootPc = rootPc + 1;
            rest = this.sliceFrom(rest, 1).trim;
        } {
            if(rest.beginsWith("sostenido")) {
                rootPc = rootPc + 1;
                rest = this.sliceFrom(rest, 9).trim;
            } {
                if(rest.beginsWith("bemol")) {
                    rootPc = rootPc - 1;
                    rest = this.sliceFrom(rest, 5).trim;
                } {
                    if(rest.beginsWith("b")) {
                        rootPc = rootPc - 1;
                        rest = this.sliceFrom(rest, 1).trim;
                    };
                };
            };
        };

        rootPc = this.wrapPitchClass(rootPc);
        quality = this.normalizeChordQuality(rest);
        if(quality.isNil) { ^nil };

        intervals = chordIntervals.at(quality);
        if(intervals.isNil) { ^nil };

        base = if(baseMidi.isNumber) { baseMidi.asInteger } { 60 };
        rootMidi = base + rootPc;

        ^(
            root: this.pitchClassName(rootPc, \es),
            rootPc: rootPc,
            quality: quality,
            notes: intervals.collect { |interval| rootMidi + interval }
        );
    }

    *chordToMidi { |string, baseMidi = 60|
        var chord;
        chord = this.parseChord(string, baseMidi);
        if(chord.isNil) { ^nil };
        ^chord[\notes];
    }

    *scale { |root = "C", scale = \mayor, octave = 4|
        var rootPc, key, intervals, rootMidi, oct;
        rootPc = this.rootPitchClass(root);
        key = this.normalizeScaleKey(scale);
        if(rootPc.isNil or: { key.isNil }) { ^nil };

        intervals = scales.at(key);
        if(intervals.isNil) { ^nil };

        oct = if(octave.isNumber) { octave.asInteger } { 4 };
        rootMidi = ((oct + 1) * 12) + rootPc;

        ^intervals.collect { |interval|
            rootMidi + interval
        }.select { |midi|
            this.validMidi(midi)
        };
    }

    *degrees { |root = "C", scale = \mayor, degreeList, octave = 4|
        var allMidis, degrees;
        allMidis = this.scale(root, scale, octave);
        if(allMidis.isNil) { ^nil };
        if(degreeList.isNil) { ^allMidis };

        degrees = this.normalizeDegreeList(degreeList);
        ^degrees.collect { |degree|
            if((degree >= 1) and: { degree <= allMidis.size }) {
                allMidis[degree - 1]
            } {
                nil
            }
        }.select { |midi|
            midi.notNil
        };
    }

    *scaleInfo { |root = "C", scale = \mayor, degreeList, octave = 4|
        var allMidis, selectedMidis, key, rootPc, selectedInfo, allInfo;
        allMidis = this.scale(root, scale, octave);
        if(allMidis.isNil) { ^nil };

        selectedMidis = if(degreeList.isNil) {
            allMidis
        } {
            this.degrees(root, scale, degreeList, octave)
        };

        key = this.normalizeScaleKey(scale);
        rootPc = this.rootPitchClass(root);
        allInfo = allMidis.collect { |midi| this.midiInfo(midi) };
        selectedInfo = selectedMidis.collect { |midi| this.midiInfo(midi) };

        ^(
            root: this.pitchClassName(rootPc, \es) ++ octave.asString,
            rootPc: rootPc,
            scale: key,
            allMidis: allMidis,
            allInfo: allInfo,
            selectedMidis: selectedMidis,
            selectedInfo: selectedInfo
        );
    }

    *pitchClassName { |pitchClass, language = \es|
        var wrapped, lang;
        wrapped = this.wrapPitchClass(pitchClass);
        lang = if(language.isKindOf(Symbol)) {
            language
        } {
            language.asString.toLower.asSymbol
        };

        if(lang == \en) { ^namesEn[wrapped] };
        ^namesEs[wrapped];
    }

    *rootPitchClass { |root|
        if(root.isNil) { ^nil };

        if(root.isNumber) {
            ^this.wrapPitchClass(root.asInteger);
        };

        if(root.isKindOf(String) or: { root.isKindOf(Symbol) }) {
            ^this.parsePitchClass(root.asString);
        };

        ^nil;
    }

    *normalizeScaleKey { |scale|
        var key;
        if(scale.isNil) { ^nil };

        key = this.onlyAlphaNum(scale.asString.toLower);

        if((key == "mayor") or: { key == "jonica" }) { ^\mayor };
        if((key == "menor") or: { key == "menornatural" }) { ^\menor };
        if(key == "dorica") { ^\dorica };
        if(key == "frigia") { ^\frigia };
        if(key == "lidia") { ^\lidia };
        if(key == "mixolidia") { ^\mixolidia };
        if(key == "locria") { ^\locria };
        if((key == "menorarmo") or: { key == "menorarmonica" }) { ^\menorArmo };
        if((key == "menormelo") or: { key == "menormelodica" }) { ^\menorMelo };
        if((key == "pentatmayor") or: { key == "pentatonicamayor" }) { ^\pentatMayor };
        if((key == "pentatmenor") or: { key == "pentatonicamenor" }) { ^\pentatMenor };
        if(key == "blues") { ^\blues };
        if(key == "cromatica") { ^\cromatica };
        if((key == "entera") or: { key == "portonos" }) { ^\entera };
        if(key == "disminuida") { ^\disminuida };
        if(key == "hijazbkar") { ^\hijazbKar };
        if((key == "flamenco") or: { key == "frigiadominante" }) { ^\flamenco };

        ^nil;
    }

    *normalizeChordQuality { |quality|
        var q;
        q = this.onlyAlphaNum(quality.asString.toLower);

        if((q.size == 0) or: { q == "mayor" } or: { q == "maj" }) { ^\mayor };
        if((q == "m") or: { q == "menor" } or: { q == "min" }) { ^\m };
        if((q == "mayor7") or: { q == "maj7" }) { ^\maj7 };
        if((q == "m7") or: { q == "menor7" } or: { q == "min7" }) { ^\m7 };
        if(q == "dim7") { ^\dim7 };
        if(q == "dim") { ^\dim };
        if(q == "aug") { ^\aug };
        if(q == "7") { ^"7".asSymbol };
        if(q == "9") { ^"9".asSymbol };
        if(q == "sus2") { ^\sus2 };
        if(q == "sus4") { ^\sus4 };
        if(q == "add9") { ^\add9 };
        if(q == "m7b5") { ^\m7b5 };

        ^nil;
    }

    *parsePitchClass { |token|
        var source, direct, base, suffix, value;
        source = token.asString.trim.toLower;
        if(source.size == 0) { ^nil };

        direct = espAlt.at(source.asSymbol);
        if(direct.notNil) { ^this.wrapPitchClass(direct) };

        base = ["sol", "do", "re", "mi", "fa", "la", "si"].detect { |candidate| source.beginsWith(candidate) };
        if(base.notNil) {
            value = esp.at(base.asSymbol);
            suffix = this.sliceFrom(source, base.size).trim;

            if(suffix.size == 0) { ^value };
            if(suffix == "#") { ^this.wrapPitchClass(value + 1) };
            if(suffix == "b") { ^this.wrapPitchClass(value - 1) };
            if(suffix == "sostenido") { ^this.wrapPitchClass(value + 1) };
            if(suffix == "bemol") { ^this.wrapPitchClass(value - 1) };

            ^nil;
        };

        if(eng.includesKey(source[0].asString.asSymbol)) {
            value = eng.at(source[0].asString.asSymbol);
            suffix = this.sliceFrom(source, 1).trim;

            if(suffix.size == 0) { ^value };
            if(suffix == "#") { ^this.wrapPitchClass(value + 1) };
            if(suffix == "b") { ^this.wrapPitchClass(value - 1) };
        };

        ^nil;
    }

    *splitOctave { |token|
        var source, idx, hasDigits, prefix, octaveText;
        source = token.asString.trim.toLower;
        if(source.size == 0) { ^nil };

        idx = source.size - 1;
        hasDigits = false;

        while { idx >= 0 and: { source[idx].isDecDigit } } {
            hasDigits = true;
            idx = idx - 1;
        };

        if(hasDigits.not) { ^nil };

        if(idx >= 0 and: { source[idx] == $- }) {
            idx = idx - 1;
        };

        if(idx < 0) { ^nil };

        prefix = source.copyRange(0, idx);
        octaveText = source.copyRange(idx + 1, source.size - 1);
        if(prefix.size == 0) { ^nil };

        ^[prefix, octaveText.asInteger];
    }

    *normalizeDegreeList { |degreeList|
        var items;
        if(degreeList.isNil) { ^[] };

        if(degreeList.isKindOf(Array)) {
            items = degreeList;
        } {
            if(degreeList.isKindOf(String) or: { degreeList.isKindOf(Symbol) }) {
                items = this.tokenize(degreeList.asString);
            } {
                items = [degreeList];
            };
        };

        ^items.collect { |item|
            this.parseIntegerValue(item)
        }.select { |value|
            value.notNil
        };
    }

    *parseDegrees { |degreeList|
        ^this.normalizeDegreeList(degreeList);
    }

    *parseIntegerValue { |value|
        if(value.isNil) { ^nil };

        if(value.isNumber) {
            if(value.frac == 0) { ^value.asInteger };
            ^nil;
        };

        if(value.isKindOf(String) or: { value.isKindOf(Symbol) }) {
            ^this.parseIntegerToken(value.asString);
        };

        ^nil;
    }

    *parseIntegerToken { |token|
        var source, idx;
        source = token.asString.trim;
        if(source.size == 0) { ^nil };

        idx = 0;
        if((source[0] == $+) or: { source[0] == $- }) {
            if(source.size == 1) { ^nil };
            idx = 1;
        };

        while { idx < source.size } {
            if(source[idx].isDecDigit.not) { ^nil };
            idx = idx + 1;
        };

        ^source.asInteger;
    }

    *parseFloatToken { |token|
        var source, idx, seenDigit, seenDot;
        source = token.asString.trim;
        if(source.size == 0) { ^nil };

        idx = 0;
        seenDigit = false;
        seenDot = false;

        if((source[0] == $+) or: { source[0] == $- }) {
            if(source.size == 1) { ^nil };
            idx = 1;
        };

        while { idx < source.size } {
            if(source[idx].isDecDigit) {
                seenDigit = true;
            } {
                if((source[idx] == $.) and: { seenDot.not }) {
                    seenDot = true;
                } {
                    ^nil;
                };
            };

            idx = idx + 1;
        };

        if(seenDigit.not) { ^nil };
        ^source.asFloat;
    }

    *coerceMidi { |value|
        var midi;
        if(value.isNil) { ^nil };

        if(value.isNumber) {
            if(value.frac != 0) { ^nil };
            midi = value.asInteger;
        } {
            if(value.isKindOf(String) or: { value.isKindOf(Symbol) }) {
                midi = this.parseIntegerToken(value.asString);
            } {
                ^nil;
            };
        };

        if(midi.isNil or: { this.validMidi(midi).not }) { ^nil };
        ^midi;
    }

    *coerceHz { |value|
        var hz;
        if(value.isNil) { ^nil };

        if(value.isNumber) {
            hz = value.asFloat;
        } {
            if(value.isKindOf(String) or: { value.isKindOf(Symbol) }) {
                hz = this.parseFloatToken(value.asString);
            } {
                ^nil;
            };
        };

        if(hz.isNil or: { hz <= 0 }) { ^nil };
        ^hz;
    }

    *onlyAlphaNum { |string|
        var out;
        out = "";
        if(string.isNil) { ^out };

        string.asString.do { |char|
            if(char.isAlphaNum) {
                out = out ++ char.toLower.asString;
            };
        };

        ^out;
    }

    *sliceFrom { |string, start|
        var source;
        source = string.asString;
        if(start >= source.size) { ^"" };
        ^source.copyRange(start, source.size - 1);
    }

    *wrapPitchClass { |pitchClass|
        ^((pitchClass % 12) + 12) % 12;
    }

    *validMidi { |midi|
        ^midi.notNil and: { midi >= 0 and: { midi <= 127 } };
    }
}
