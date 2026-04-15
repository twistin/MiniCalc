MiniCalcGui {
    var <window, <stack, <tabButtons;
    var <fields, <resultViews, <codeViews;
    var <degreeRootMenu, <degreeScaleMenu, <degreeInput, <degreeOctaveLabel, <degreeButtons;
    var <rootLabels, <scaleLabels, <scaleKeys;
    var <degreeOctave, <selectedDegrees;
    var <theme, <uiFont, <monoFont;

    *new {
        ^super.new.init;
    }

    *open {
        ^this.new.front;
    }

    init {
        fields = IdentityDictionary.new;
        resultViews = IdentityDictionary.new;
        codeViews = IdentityDictionary.new;

        theme = (
            bg: Color(0.07, 0.07, 0.09),
            panel: Color(0.13, 0.13, 0.16),
            panelAlt: Color(0.17, 0.17, 0.22),
            panelCode: Color(0.19, 0.19, 0.24),
            text: Color(0.95, 0.95, 0.97),
            muted: Color(0.72, 0.74, 0.80),
            accent: Color(0.50, 0.47, 0.87),
            accentDim: Color(0.30, 0.26, 0.62),
            green: Color(0.12, 0.62, 0.47),
            red: Color(0.88, 0.29, 0.30),
            amber: Color(0.94, 0.64, 0.15)
        );

        uiFont = Font.default;
        monoFont = Font.defaultMonoFace;

        rootLabels = 12.collect { |pitchClass|
            MiniCalc.pitchClassName(pitchClass, \es) ++ " / " ++ MiniCalc.pitchClassName(pitchClass, \en)
        };

        scaleLabels = [
            "Mayor (Jonica)",
            "Menor natural",
            "Dorica",
            "Frigia",
            "Lidia",
            "Mixolidia",
            "Locria",
            "Menor armonica",
            "Menor melodica",
            "Pentatonica mayor",
            "Pentatonica menor",
            "Blues",
            "Cromatica",
            "Por tonos",
            "Disminuida",
            "Hijaz Kar",
            "Frigia dominante"
        ];

        scaleKeys = [
            \mayor,
            \menor,
            \dorica,
            \frigia,
            \lidia,
            \mixolidia,
            \locria,
            \menorArmo,
            \menorMelo,
            \pentatMayor,
            \pentatMenor,
            \blues,
            \cromatica,
            \entera,
            \disminuida,
            \hijazbKar,
            \flamenco
        ];

        degreeOctave = 4;
        selectedDegrees = Set.new;
        degreeButtons = Array.newClear(12);

        this.buildWindow;
        ^this;
    }

    front {
        window.front;
        this.switchTab(0);
        this.refreshDegreesPanel;
        ^this;
    }

    buildWindow {
        var mainLayout;

        window = Window("MiniCalc", Rect(120, 90, 920, 760));
        window.view.background_(theme.at(\bg));

        stack = StackLayout(
            this.buildNotePanel,
            this.buildHzPanel,
            this.buildMidiPanel,
            this.buildChordPanel,
            this.buildDegreesPanel
        );

        mainLayout = VLayout(
            this.buildTopBar,
            this.buildTabs,
            stack
        );
        mainLayout.margins = [14, 14, 14, 14];
        mainLayout.spacing = 10;

        window.layout_(mainLayout);
    }

    buildTopBar {
        var title, subtitle, view, layout;

        title = StaticText()
            .string_("MiniCalc")
            .font_(uiFont)
            .stringColor_(theme.at(\text));

        subtitle = StaticText()
            .string_("Quark GUI for note, MIDI, Hz, chord and scale work")
            .font_(uiFont)
            .stringColor_(theme.at(\muted));

        view = CompositeView().background_(theme.at(\bg));
        layout = VLayout(title, subtitle);
        layout.spacing = 2;
        view.layout_(layout);
        ^view;
    }

    buildTabs {
        var labels, layout, view;

        labels = [
            "nota -> midi",
            "hz -> midi",
            "midi -> nota",
            "acorde -> midi",
            "grados -> midi/hz"
        ];

        tabButtons = labels.collect { |label, index|
            Button()
                .states_([
                    [label, theme.at(\muted), theme.at(\panelAlt)],
                    [label, theme.at(\text), theme.at(\accentDim)]
                ])
                .font_(uiFont)
                .action_({
                    this.switchTab(index);
                });
        };

        layout = HLayout(*tabButtons);
        layout.spacing = 8;

        view = CompositeView().background_(theme.at(\bg));
        view.layout_(layout);
        ^view;
    }

    switchTab { |index|
        stack.index_(index);
        tabButtons.do { |button, buttonIndex|
            button.value_(if(buttonIndex == index) { 1 } { 0 });
        };
    }

    buildNotePanel {
        var input, result, code, controls, layout, panel;

        input = this.makeInputField({
            this.renderNotes;
        });
        result = this.makeOutputView(false);
        code = this.makeOutputView(true);

        fields.put(\note, input);
        resultViews.put(\note, result);
        codeViews.put(\note, code);

        controls = HLayout(
            input,
            this.makeActionButton("Calcular", {
                this.renderNotes;
            }),
            this.makeSecondaryButton("Limpiar", {
                this.clearPanel(\note);
            })
        );
        controls.spacing = 8;

        panel = CompositeView().background_(theme.at(\bg));
        layout = VLayout(
            this.makePanelTitle("nota -> midi"),
            this.makeHint("Notas separadas por espacio o coma.\nEj: Do4 Re#3 Mib5  |  C4, F#3, Bb2"),
            controls,
            this.makeSectionLabel("Resultado"),
            result,
            this.makeSectionLabel("Snippet SC"),
            code
        );
        layout.margins = [12, 12, 12, 12];
        layout.spacing = 8;
        panel.layout_(layout);

        this.setOutput(\note, "Escribe una o varias notas.", "");
        ^panel;
    }

    buildHzPanel {
        var input, result, code, controls, layout, panel;

        input = this.makeInputField({
            this.renderHz;
        });
        result = this.makeOutputView(false);
        code = this.makeOutputView(true);

        fields.put(\hz, input);
        resultViews.put(\hz, result);
        codeViews.put(\hz, code);

        controls = HLayout(
            input,
            this.makeActionButton("Calcular", {
                this.renderHz;
            }),
            this.makeSecondaryButton("Limpiar", {
                this.clearPanel(\hz);
            })
        );
        controls.spacing = 8;

        panel = CompositeView().background_(theme.at(\bg));
        layout = VLayout(
            this.makePanelTitle("hz -> midi"),
            this.makeHint("Frecuencias separadas por espacio o coma.\nEj: 440 261.63 392"),
            controls,
            this.makeSectionLabel("Resultado"),
            result,
            this.makeSectionLabel("Snippet SC"),
            code
        );
        layout.margins = [12, 12, 12, 12];
        layout.spacing = 8;
        panel.layout_(layout);

        this.setOutput(\hz, "Escribe una o varias frecuencias.", "");
        ^panel;
    }

    buildMidiPanel {
        var input, result, code, controls, layout, panel;

        input = this.makeInputField({
            this.renderMidis;
        });
        result = this.makeOutputView(false);
        code = this.makeOutputView(true);

        fields.put(\midi, input);
        resultViews.put(\midi, result);
        codeViews.put(\midi, code);

        controls = HLayout(
            input,
            this.makeActionButton("Calcular", {
                this.renderMidis;
            }),
            this.makeSecondaryButton("Limpiar", {
                this.clearPanel(\midi);
            })
        );
        controls.spacing = 8;

        panel = CompositeView().background_(theme.at(\bg));
        layout = VLayout(
            this.makePanelTitle("midi -> nota"),
            this.makeHint("Numeros MIDI separados por espacio o coma.\nEj: 60 69 48 52 55 59"),
            controls,
            this.makeSectionLabel("Resultado"),
            result,
            this.makeSectionLabel("Snippet SC"),
            code
        );
        layout.margins = [12, 12, 12, 12];
        layout.spacing = 8;
        panel.layout_(layout);

        this.setOutput(\midi, "Escribe uno o varios valores MIDI.", "");
        ^panel;
    }

    buildChordPanel {
        var input, result, code, controls, layout, panel;

        input = this.makeInputField({
            this.renderChord;
        });
        result = this.makeOutputView(false);
        code = this.makeOutputView(true);

        fields.put(\chord, input);
        resultViews.put(\chord, result);
        codeViews.put(\chord, code);

        controls = HLayout(
            input,
            this.makeActionButton("Calcular", {
                this.renderChord;
            }),
            this.makeSecondaryButton("Limpiar", {
                this.clearPanel(\chord);
            })
        );
        controls.spacing = 8;

        panel = CompositeView().background_(theme.at(\bg));
        layout = VLayout(
            this.makePanelTitle("acorde -> midi"),
            this.makeHint("Ej: Do Mayor  |  Lam  |  Sol7  |  Re#m7  |  Fa maj7"),
            controls,
            this.makeSectionLabel("Resultado"),
            result,
            this.makeSectionLabel("Snippet SC"),
            code
        );
        layout.margins = [12, 12, 12, 12];
        layout.spacing = 8;
        panel.layout_(layout);

        this.setOutput(\chord, "Escribe un acorde reconocido por MiniCalc.", "");
        ^panel;
    }

    buildDegreesPanel {
        var panel, layout, selectors, octaveControls, controls, degreeGrid, degreeRows;
        var result, code;

        degreeRootMenu = PopUpMenu()
            .items_(rootLabels)
            .value_(0)
            .font_(uiFont)
            .background_(theme.at(\panel))
            .stringColor_(theme.at(\text))
            .action_({
                this.refreshDegreesPanel;
            });

        degreeScaleMenu = PopUpMenu()
            .items_(scaleLabels)
            .value_(0)
            .font_(uiFont)
            .background_(theme.at(\panel))
            .stringColor_(theme.at(\text))
            .action_({
                this.refreshDegreesPanel;
            });

        degreeInput = this.makeInputField({
            this.syncDegreesFromInput;
        });

        degreeOctaveLabel = StaticText()
            .string_(degreeOctave.asString)
            .font_(uiFont)
            .stringColor_(theme.at(\text));

        result = this.makeOutputView(false);
        code = this.makeOutputView(true);

        resultViews.put(\degrees, result);
        codeViews.put(\degrees, code);

        selectors = HLayout(
            degreeRootMenu,
            degreeScaleMenu
        );
        selectors.spacing = 8;

        octaveControls = HLayout(
            this.makeSecondaryButton("-", {
                this.changeDegreeOctave(-1);
            }),
            this.makeSectionLabel("Octava raiz"),
            degreeOctaveLabel,
            this.makeSecondaryButton("+", {
                this.changeDegreeOctave(1);
            }),
            nil
        );
        octaveControls.spacing = 8;

        controls = HLayout(
            degreeInput,
            this.makeActionButton("Actualizar", {
                this.syncDegreesFromInput;
            }),
            this.makeSecondaryButton("Limpiar", {
                this.clearDegrees;
            })
        );
        controls.spacing = 8;

        degreeButtons = [
            this.makeDegreeButton(1), this.makeDegreeButton(2), this.makeDegreeButton(3), this.makeDegreeButton(4),
            this.makeDegreeButton(5), this.makeDegreeButton(6), this.makeDegreeButton(7), this.makeDegreeButton(8),
            this.makeDegreeButton(9), this.makeDegreeButton(10), this.makeDegreeButton(11), this.makeDegreeButton(12)
        ];
        degreeRows = degreeButtons.clump(4);

        degreeGrid = CompositeView().background_(theme.at(\bg));
        degreeGrid.layout_(GridLayout.rows(
            degreeRows[0],
            degreeRows[1],
            degreeRows[2]
        ));

        panel = CompositeView().background_(theme.at(\bg));
        layout = VLayout(
            this.makePanelTitle("grados -> midi / hz"),
            this.makeHint("Elige raiz y escala, escribe grados como 1 3 5 o usa los botones.\nSin grados seleccionados se muestra la escala completa."),
            selectors,
            octaveControls,
            controls,
            this.makeSectionLabel("Grados"),
            degreeGrid,
            this.makeSectionLabel("Resultado"),
            result,
            this.makeSectionLabel("Snippet SC"),
            code
        );
        layout.margins = [12, 12, 12, 12];
        layout.spacing = 8;
        panel.layout_(layout);

        this.setOutput(\degrees, "Elige raiz, escala y grados.", "");
        ^panel;
    }

    makeDegreeButton { |degree|
        ^Button()
            .states_([
                [degree.asString, theme.at(\muted), theme.at(\panelAlt)],
                [degree.asString, theme.at(\text), theme.at(\accentDim)]
            ])
            .font_(uiFont)
            .action_({
                this.toggleDegree(degree);
            });
    }

    makePanelTitle { |text|
        ^StaticText()
            .string_(text)
            .font_(uiFont)
            .stringColor_(theme.at(\text));
    }

    makeHint { |text|
        ^StaticText()
            .string_(text)
            .font_(uiFont)
            .stringColor_(theme.at(\muted))
            .background_(theme.at(\bg));
    }

    makeSectionLabel { |text|
        ^StaticText()
            .string_(text)
            .font_(uiFont)
            .stringColor_(theme.at(\muted));
    }

    makeInputField { |action|
        ^TextField()
            .string_("")
            .font_(monoFont)
            .palette_(this.makeControlPalette(theme.at(\panel), theme.at(\text)))
            .background_(theme.at(\panel))
            .stringColor_(theme.at(\text))
            .focusColor_(theme.at(\accent))
            .action_({
                action.value;
            });
    }

    makeOutputView { |isCode = false|
        var view;

        view = TextView()
            .string_("")
            .font_(monoFont)
            .palette_(this.makeControlPalette(
                if(isCode) { theme.at(\panelCode) } { theme.at(\panelAlt) },
                theme.at(\text)
            ))
            .background_(if(isCode) { theme.at(\panelCode) } { theme.at(\panelAlt) })
            .stringColor_(theme.at(\text))
            .editable_(false)
            .hasHorizontalScroller_(true)
            .hasVerticalScroller_(true)
            .autohidesScrollers_(true)
            .focusColor_(theme.at(\accent))
            .minSize_(Size(10, if(isCode) { 150 } { 170 }));

        ^view;
    }

    makeActionButton { |label, action|
        ^Button()
            .states_([
                [label, theme.at(\text), theme.at(\accentDim)],
                [label, theme.at(\text), theme.at(\accent)]
            ])
            .font_(uiFont)
            .action_({ |button|
                button.value_(0);
                action.value;
            });
    }

    makeSecondaryButton { |label, action|
        ^Button()
            .states_([
                [label, theme.at(\muted), theme.at(\panelAlt)],
                [label, theme.at(\text), theme.at(\panel)]
            ])
            .font_(uiFont)
            .action_({ |button|
                button.value_(0);
                action.value;
            });
    }

    clearPanel { |key|
        var field;
        field = fields.at(key);
        if(field.notNil) {
            field.string_("");
        };
        this.setOutput(key, this.defaultMessageFor(key), "");
    }

    setOutput { |key, resultText, codeText|
        var resultView, codeView, safeResult, safeCode;

        resultView = resultViews.at(key);
        codeView = codeViews.at(key);
        safeResult = if(resultText.isNil) { "" } { resultText };
        safeCode = if(codeText.isNil) { "" } { codeText };

        if(resultView.notNil) {
            resultView.string_(safeResult);
            resultView.stringColor_(theme.at(\text));
        };

        if(codeView.notNil) {
            codeView.string_(safeCode);
            codeView.stringColor_(theme.at(\text));
            if(safeCode.size > 0) {
                codeView.syntaxColorize;
            };
        };
    }

    makeControlPalette { |baseColor, textColor|
        var palette;

        palette = QPalette.auto(theme.at(\panelAlt), theme.at(\bg));
        palette.window = theme.at(\bg);
        palette.windowText = textColor;
        palette.base = baseColor;
        palette.baseText = textColor;
        palette.button = theme.at(\panelAlt);
        palette.buttonText = textColor;
        palette.highlight = theme.at(\accent);
        palette.highlightText = theme.at(\text);

        ^palette;
    }

    renderNotes {
        var input, parsed, valid, resultLines, code;

        input = fields.at(\note).string.trim;
        if(input.size == 0) {
            this.setOutput(\note, "Escribe una o varias notas.", "");
            ^this;
        };

        parsed = MiniCalc.parseNotes(input);
        valid = parsed.select { |item| item.at(\error) != true };
        resultLines = parsed.collect { |item|
            if(item.at(\error) == true) {
                "?" ++ "  " ++ item.at(\token) ++ "  token invalido"
            } {
                this.formatInfoLine(item.at(\info))
            }
        };

        code = this.noteSnippet(valid);
        this.setOutput(\note, this.joinLines(resultLines), code);
        ^this;
    }

    renderHz {
        var input, parsed, valid, resultLines, code;

        input = fields.at(\hz).string.trim;
        if(input.size == 0) {
            this.setOutput(\hz, "Escribe una o varias frecuencias.", "");
            ^this;
        };

        parsed = MiniCalc.parseHz(input);
        valid = parsed.select { |item| item.at(\error) != true };
        resultLines = parsed.collect { |item|
            if(item.at(\error) == true) {
                "?" ++ "  " ++ item.at(\token) ++ "  frecuencia invalida"
            } {
                this.formatHzLine(item)
            }
        };

        code = this.hzSnippet(valid);
        this.setOutput(\hz, this.joinLines(resultLines), code);
        ^this;
    }

    renderMidis {
        var input, parsed, valid, resultLines, code;

        input = fields.at(\midi).string.trim;
        if(input.size == 0) {
            this.setOutput(\midi, "Escribe uno o varios valores MIDI.", "");
            ^this;
        };

        parsed = MiniCalc.parseMidis(input);
        valid = parsed.select { |item| item.at(\error) != true };
        resultLines = parsed.collect { |item|
            if(item.at(\error) == true) {
                "?" ++ "  " ++ item.at(\token) ++ "  MIDI invalido"
            } {
                this.formatInfoLine(item.at(\info))
            }
        };

        code = this.midiSnippet(valid);
        this.setOutput(\midi, this.joinLines(resultLines), code);
        ^this;
    }

    renderChord {
        var input, chord, resultLines, code;

        input = fields.at(\chord).string.trim;
        if(input.size == 0) {
            this.setOutput(\chord, "Escribe un acorde reconocido por MiniCalc.", "");
            ^this;
        };

        chord = MiniCalc.parseChord(input);
        if(chord.isNil) {
            this.setOutput(\chord, "Acorde no reconocido.", "");
            ^this;
        };

        resultLines = [
            "Raiz: " ++ chord.at(\root),
            "Calidad: " ++ chord.at(\quality).asString,
            ""
        ] ++ chord.at(\notes).collect { |midi|
            this.formatInfoLine(MiniCalc.midiInfo(midi))
        };

        code = this.chordSnippet(chord.at(\notes));
        this.setOutput(\chord, this.joinLines(resultLines), code);
        ^this;
    }

    changeDegreeOctave { |delta|
        degreeOctave = (degreeOctave + delta).clip(0, 8);
        degreeOctaveLabel.string_(degreeOctave.asString);
        this.refreshDegreesPanel;
    }

    clearDegrees {
        selectedDegrees = Set.new;
        degreeInput.string_("");
        this.refreshDegreesPanel;
    }

    syncDegreesFromInput {
        var parsed;

        parsed = MiniCalc.parseDegrees(degreeInput.string);
        selectedDegrees = Set.new;
        parsed.do { |degree|
            selectedDegrees.add(degree);
        };

        this.refreshDegreesPanel;
    }

    refreshDegreesPanel {
        this.sanitizeSelectedDegrees;
        degreeInput.string_(this.selectedDegreesString);
        this.refreshDegreeButtons;
        this.renderDegrees;
    }

    sanitizeSelectedDegrees {
        var maxDegree, clean;

        maxDegree = this.currentScaleSize;
        clean = Set.new;
        selectedDegrees.do { |degree|
            if((degree >= 1) and: { degree <= maxDegree }) {
                clean.add(degree);
            };
        };
        selectedDegrees = clean;
    }

    refreshDegreeButtons {
        var scaleMidis, info, label;

        scaleMidis = MiniCalc.scale(this.currentRootPitchClass, this.currentScaleKey, degreeOctave);
        if(scaleMidis.isNil) {
            scaleMidis = [];
        };

        degreeButtons.do { |button, index|
            var degree, pitchClass, active;

            degree = index + 1;
            if(index < scaleMidis.size) {
                info = MiniCalc.midiInfo(scaleMidis[index]);
                pitchClass = info.at(\pitchClass);
                label = degree.asString
                    ++ " - "
                    ++ MiniCalc.pitchClassName(pitchClass, \es)
                    ++ " / "
                    ++ MiniCalc.pitchClassName(pitchClass, \en);

                active = selectedDegrees.includes(degree);

                button.enabled_(true);
                button.states_([
                    [label, theme.at(\muted), theme.at(\panelAlt)],
                    [label, theme.at(\text), theme.at(\accentDim)]
                ]);
                button.value_(if(active) { 1 } { 0 });
            } {
                button.enabled_(false);
                button.states_([
                    ["", theme.at(\muted), theme.at(\panel)],
                    ["", theme.at(\muted), theme.at(\panel)]
                ]);
                button.value_(0);
            };
        };
    }

    toggleDegree { |degree|
        if(selectedDegrees.includes(degree)) {
            selectedDegrees.remove(degree);
        } {
            if(degree <= this.currentScaleSize) {
                selectedDegrees.add(degree);
            };
        };

        degreeInput.string_(this.selectedDegreesString);
        this.refreshDegreeButtons;
        this.renderDegrees;
    }

    renderDegrees {
        var degreeList, info, lines, code;
        var rootName, scaleName;

        degreeList = this.selectedDegreesArray;
        info = MiniCalc.scaleInfo(
            this.currentRootPitchClass,
            this.currentScaleKey,
            if(degreeList.isEmpty) { nil } { degreeList },
            degreeOctave
        );

        if(info.isNil) {
            this.setOutput(\degrees, "No se pudo construir la escala.", "");
            ^this;
        };

        rootName = MiniCalc.pitchClassName(this.currentRootPitchClass, \es) ++ degreeOctave.asString;
        scaleName = this.currentScaleLabel;

        lines = if(degreeList.isEmpty) {
            [
                "Escala completa: " ++ scaleName ++ " en " ++ rootName,
                ""
            ] ++ info.at(\allInfo).collect { |item|
                this.formatInfoLine(item)
            }
        } {
            [
                "Grados: " ++ this.selectedDegreesString ++ " de " ++ scaleName ++ " en " ++ rootName,
                ""
            ] ++ info.at(\selectedInfo).collect { |item|
                this.formatInfoLine(item)
            }
        };

        code = this.degreesSnippet(info, degreeList);
        this.setOutput(\degrees, this.joinLines(lines), code);
        ^this;
    }

    currentRootPitchClass {
        ^degreeRootMenu.value;
    }

    currentScaleKey {
        ^scaleKeys[degreeScaleMenu.value];
    }

    currentScaleLabel {
        ^scaleLabels[degreeScaleMenu.value];
    }

    currentScaleSize {
        var scaleMidis;
        scaleMidis = MiniCalc.scale(this.currentRootPitchClass, this.currentScaleKey, degreeOctave);
        if(scaleMidis.isNil) { ^0 };
        ^scaleMidis.size;
    }

    selectedDegreesArray {
        ^selectedDegrees.asArray.sort;
    }

    selectedDegreesString {
        ^this.joinItems(
            this.selectedDegreesArray.collect { |degree| degree.asString },
            " "
        );
    }

    defaultMessageFor { |key|
        if(key == \note) { ^"Escribe una o varias notas." };
        if(key == \hz) { ^"Escribe una o varias frecuencias." };
        if(key == \midi) { ^"Escribe uno o varios valores MIDI." };
        if(key == \chord) { ^"Escribe un acorde reconocido por MiniCalc." };
        if(key == \degrees) { ^"Elige raiz, escala y grados." };
        ^"";
    }

    formatInfoLine { |info|
        ^info.at(\midi).asString
            ++ "  "
            ++ info.at(\nameEs)
            ++ " / "
            ++ info.at(\nameEn)
            ++ "  "
            ++ this.formatNumber(info.at(\hz))
            ++ " Hz";
    }

    formatHzLine { |item|
        var cents;

        cents = item.at(\cents);
        ^this.formatNumber(item.at(\hz))
            ++ " Hz"
            ++ "  ->  "
            ++ this.formatInfoLine(item.at(\info))
            ++ "  |  exacto: "
            ++ this.formatNumber(item.at(\exactMidi))
            ++ "  |  cents: "
            ++ if(cents > 0) { "+" ++ cents.asString } { cents.asString };
    }

    formatNumber { |value|
        ^value.asFloat.round(0.0001).asString;
    }

    noteSnippet { |valid|
        var info, midis;

        if(valid.isEmpty) { ^"" };

        if(valid.size == 1) {
            info = valid[0].at(\info);
            ^this.joinLines([
                info.at(\midi).asString ++ ".midicps.postln;",
                "Synth(\\default, [\\freq, " ++ this.formatNumber(info.at(\hz)) ++ "]);"
            ]);
        };

        midis = valid.collect { |item| item.at(\midi) };
        ^this.joinLines([
            midis.asCompileString ++ ".collect { |m| m.midicps };",
            "",
            "Pbind(",
            "    \\midinote, Pseq(" ++ midis.asCompileString ++ ", 1),",
            "    \\dur, 0.25",
            ").play;"
        ]);
    }

    hzSnippet { |valid|
        var item, hzValues, midis;

        if(valid.isEmpty) { ^"" };

        if(valid.size == 1) {
            item = valid[0];
            ^this.joinLines([
                this.formatNumber(item.at(\hz)) ++ ".cpsmidi.round.postln;",
                "// exacto: " ++ this.formatNumber(item.at(\exactMidi))
            ]);
        };

        hzValues = valid.collect { |entry| entry.at(\hz).round(0.01) };
        midis = valid.collect { |entry| entry.at(\midi) };
        ^this.joinLines([
            hzValues.asCompileString ++ ".collect { |f| f.cpsmidi.round };",
            "",
            "// resultado: " ++ midis.asCompileString
        ]);
    }

    midiSnippet { |valid|
        var info, midis;

        if(valid.isEmpty) { ^"" };

        if(valid.size == 1) {
            info = valid[0].at(\info);
            ^this.joinLines([
                info.at(\midi).asString ++ ".midicps.postln;",
                "Synth(\\default, [\\freq, " ++ this.formatNumber(info.at(\hz)) ++ "]);"
            ]);
        };

        midis = valid.collect { |item| item.at(\midi) };
        ^this.joinLines([
            midis.asCompileString ++ ".collect { |m| m.midicps };",
            "",
            "Pbind(",
            "    \\midinote, Pseq(" ++ midis.asCompileString ++ ", 1),",
            "    \\dur, 0.25",
            ").play;"
        ]);
    }

    chordSnippet { |midis|
        if(midis.isNil or: { midis.isEmpty }) { ^"" };

        ^this.joinLines([
            midis.asCompileString ++ ".collect { |m| m.midicps };",
            "",
            "Pbind(",
            "    \\midinote, Pseq(" ++ midis.asCompileString ++ ", 1),",
            "    \\dur, 0.25",
            ").play;"
        ]);
    }

    degreesSnippet { |info, degreeList|
        var targetMidis;

        targetMidis = if(degreeList.isEmpty) {
            info.at(\allMidis)
        } {
            info.at(\selectedMidis)
        };

        if(targetMidis.isNil or: { targetMidis.isEmpty }) { ^"" };

        if(targetMidis.size == 1) {
            ^this.joinLines([
                targetMidis[0].asString ++ ".midicps.postln;",
                "Synth(\\default, [\\freq, " ++ this.formatNumber(MiniCalc.midiToHz(targetMidis[0])) ++ "]);"
            ]);
        };

        ^this.joinLines([
            "// MIDI",
            targetMidis.asCompileString,
            "",
            "// Hz",
            targetMidis.collect { |midi| MiniCalc.midiToHz(midi).round(0.01) }.asCompileString,
            "",
            "Pbind(",
            "    \\midinote, Pseq(" ++ targetMidis.asCompileString ++ ", 1),",
            "    \\dur, 0.25",
            ").play;"
        ]);
    }

    joinLines { |lines|
        ^this.joinItems(lines, "\n");
    }

    joinItems { |items, separator|
        var output;

        output = "";
        items.do { |item, index|
            if(index > 0) {
                output = output ++ separator;
            };
            output = output ++ item.asString;
        };
        ^output;
    }
}
