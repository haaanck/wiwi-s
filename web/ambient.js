/* wiwi's Offline Ambient Sound Engine (Web Audio API) */
(function () {
  const LAYERS = [
    { id: "rain", title: "Gentle Rain", subtitle: "Warm shower & soft drops" },
    { id: "wind", title: "Forest Wind", subtitle: "Soft canopy breeze" },
    { id: "stream", title: "Warm Stream", subtitle: "Quiet rippling brook" },
    { id: "fire", title: "Cozy Hearth", subtitle: "Low rumble & ember crackle" },
    { id: "crickets", title: "Night Crickets", subtitle: "Calm twilight chorus" },
    { id: "brown", title: "Brown Noise", subtitle: "Deep velvet focus blanket" }
  ];

  const PRESETS = [
    { id: "rainy_tea", title: "Rainy Tea", subtitle: "Rain & hearth", levels: { rain: 0.68, fire: 0.34 } },
    { id: "forest_walk", title: "Forest Walk", subtitle: "Wind & brook", levels: { wind: 0.62, stream: 0.44 } },
    { id: "deep_focus", title: "Deep Focus", subtitle: "Velvet & rain", levels: { brown: 0.56, rain: 0.28 } },
    { id: "quiet_night", title: "Quiet Night", subtitle: "Crickets & breeze", levels: { crickets: 0.42, wind: 0.26 } }
  ];

  class WebAmbientEngine {
    constructor() {
      this.ctx = null;
      this.masterNode = null;
      this.layerNodes = {};
      this.timers = [];
      this.isPlaying = false;
      this.masterVolume = 0.78;
      this.levels = { rain: 0.65, wind: 0, stream: 0, fire: 0, crickets: 0, brown: 0 };
      this.activePresetId = null;
      this.timerMinutesTotal = 0;
      this.timerSecondsRemaining = 0;
      this.onChange = null;
      this._tickHandle = null;
    }

    ensureContext() {
      if (this.ctx) {
        if (this.ctx.state === "suspended") this.ctx.resume().catch(() => {});
        return;
      }
      const AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return;
      this.ctx = new AC();
      this.masterNode = this.ctx.createGain();
      this.masterNode.gain.value = 0.0001;
      this.masterNode.connect(this.ctx.destination);

      this.buildRain();
      this.buildWind();
      this.buildStream();
      this.buildFire();
      this.buildCrickets();
      this.buildBrown();
    }

    makeNoiseBuffer(type, seconds = 4) {
      const sr = this.ctx.sampleRate;
      const len = sr * seconds;
      const buf = this.ctx.createBuffer(1, len, sr);
      const data = buf.getChannelData(0);
      let b0 = 0, b1 = 0, b2 = 0, lastOut = 0;

      for (let i = 0; i < len; i++) {
        const w = Math.random() * 2 - 1;
        if (type === "pink") {
          b0 = 0.99765 * b0 + w * 0.099046;
          b1 = 0.963 * b1 + w * 0.2965164;
          b2 = 0.57 * b2 + w * 1.0526913;
          data[i] = (b0 + b1 + b2 + w * 0.1848) * 0.14;
        } else if (type === "brown") {
          lastOut = (lastOut + 0.028 * w) / 1.028;
          data[i] = lastOut * 2.8;
        } else {
          data[i] = w * 0.5;
        }
      }
      return buf;
    }

    attachLoop(buffer, output) {
      const src = this.ctx.createBufferSource();
      src.buffer = buffer;
      src.loop = true;
      src.connect(output);
      src.start();
      return src;
    }

    buildRain() {
      const gain = this.ctx.createGain();
      gain.gain.value = 0;
      const lp = this.ctx.createBiquadFilter();
      lp.type = "lowpass";
      lp.frequency.value = 2100;
      lp.connect(gain);
      gain.connect(this.masterNode);
      this.attachLoop(this.makeNoiseBuffer("pink", 5), lp);
      this.layerNodes.rain = gain;

      // Occasional soft raindrop plinks
      const id = setInterval(() => {
        if (!this.isPlaying || !this.ctx || this.levels.rain < 0.05) return;
        const osc = this.ctx.createOscillator();
        const env = this.ctx.createGain();
        const now = this.ctx.currentTime;
        osc.type = "sine";
        osc.frequency.setValueAtTime(1000 + Math.random() * 1400, now);
        osc.frequency.exponentialRampToValueAtTime(480, now + 0.06);
        env.gain.setValueAtTime(0.0001, now);
        env.gain.linearRampToValueAtTime(0.035, now + 0.008);
        env.gain.exponentialRampToValueAtTime(0.0001, now + 0.08);
        osc.connect(env);
        env.connect(gain);
        osc.start(now);
        osc.stop(now + 0.09);
      }, 420);
      this.timers.push(id);
    }

    buildWind() {
      const gain = this.ctx.createGain();
      gain.gain.value = 0;
      const bp = this.ctx.createBiquadFilter();
      bp.type = "bandpass";
      bp.frequency.value = 420;
      bp.Q.value = 1.4;
      const lfo = this.ctx.createOscillator();
      const lfoAmt = this.ctx.createGain();
      lfo.frequency.value = 0.09;
      lfoAmt.gain.value = 240;
      lfo.connect(lfoAmt);
      lfoAmt.connect(bp.frequency);
      lfo.start();
      bp.connect(gain);
      gain.connect(this.masterNode);
      this.attachLoop(this.makeNoiseBuffer("pink", 5), bp);
      this.layerNodes.wind = gain;
    }

    buildStream() {
      const gain = this.ctx.createGain();
      gain.gain.value = 0;
      const bp = this.ctx.createBiquadFilter();
      bp.type = "bandpass";
      bp.frequency.value = 880;
      bp.Q.value = 0.85;
      const lfo = this.ctx.createOscillator();
      const lfoAmt = this.ctx.createGain();
      lfo.frequency.value = 0.42;
      lfoAmt.gain.value = 260;
      lfo.connect(lfoAmt);
      lfoAmt.connect(bp.frequency);
      lfo.start();
      bp.connect(gain);
      gain.connect(this.masterNode);
      this.attachLoop(this.makeNoiseBuffer("pink", 4), bp);
      this.layerNodes.stream = gain;
    }

    buildFire() {
      const gain = this.ctx.createGain();
      gain.gain.value = 0;
      const lp = this.ctx.createBiquadFilter();
      lp.type = "lowpass";
      lp.frequency.value = 320;
      lp.connect(gain);
      gain.connect(this.masterNode);
      this.attachLoop(this.makeNoiseBuffer("brown", 4), lp);
      this.layerNodes.fire = gain;

      // Occasional warm wood crackle pop
      const id = setInterval(() => {
        if (!this.isPlaying || !this.ctx || this.levels.fire < 0.05) return;
        if (Math.random() > 0.6) return;
        const buf = this.ctx.createBuffer(1, 512, this.ctx.sampleRate);
        const d = buf.getChannelData(0);
        for (let i = 0; i < d.length; i++) {
          d[i] = (Math.random() * 2 - 1) * Math.exp(-i / 70) * 0.45;
        }
        const src = this.ctx.createBufferSource();
        src.buffer = buf;
        const hp = this.ctx.createBiquadFilter();
        hp.type = "highpass";
        hp.frequency.value = 950;
        src.connect(hp);
        hp.connect(gain);
        src.start();
      }, 650);
      this.timers.push(id);
    }

    buildCrickets() {
      const gain = this.ctx.createGain();
      gain.gain.value = 0;
      gain.connect(this.masterNode);
      this.layerNodes.crickets = gain;

      const id = setInterval(() => {
        if (!this.isPlaying || !this.ctx || this.levels.crickets < 0.04) return;
        const now = this.ctx.currentTime;
        const base = 3950 + Math.random() * 350;
        for (let p = 0; p < 3; p++) {
          const osc = this.ctx.createOscillator();
          const env = this.ctx.createGain();
          const t0 = now + p * 0.09;
          osc.type = "sine";
          osc.frequency.value = base;
          env.gain.setValueAtTime(0.0001, t0);
          env.gain.linearRampToValueAtTime(0.045, t0 + 0.02);
          env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.07);
          osc.connect(env);
          env.connect(gain);
          osc.start(t0);
          osc.stop(t0 + 0.08);
        }
      }, 1550);
      this.timers.push(id);
    }

    buildBrown() {
      const gain = this.ctx.createGain();
      gain.gain.value = 0;
      const lp = this.ctx.createBiquadFilter();
      lp.type = "lowpass";
      lp.frequency.value = 540;
      lp.connect(gain);
      gain.connect(this.masterNode);
      this.attachLoop(this.makeNoiseBuffer("brown", 5), lp);
      this.layerNodes.brown = gain;
    }

    syncGains() {
      if (!this.ctx || !this.masterNode) return;
      const now = this.ctx.currentTime;
      const targetMaster = this.isPlaying ? Math.max(0.0001, this.masterVolume * 0.75) : 0.0001;
      this.masterNode.gain.setTargetAtTime(targetMaster, now, this.isPlaying ? 0.18 : 0.22);
      LAYERS.forEach((l) => {
        const node = this.layerNodes[l.id];
        if (node) node.gain.setTargetAtTime(this.levels[l.id] || 0, now, 0.08);
      });
    }

    getSummary() {
      const active = LAYERS.filter((l) => (this.levels[l.id] || 0) > 0.01).map((l) => l.title);
      if (active.length === 0) return "Pick a sound layer";
      if (active.length <= 2) return active.join(" + ");
      return active[0] + " + " + (active.length - 1) + " more";
    }

    getActiveCount() {
      return LAYERS.filter((l) => (this.levels[l.id] || 0) > 0.01).length;
    }

    emit() {
      if (this.onChange) this.onChange();
    }

    togglePlayPause() {
      if (this.isPlaying) {
        this.isPlaying = false;
        this.syncGains();
        this.stopTick();
      } else {
        this.ensureContext();
        if (this.getActiveCount() === 0) {
          this.levels.rain = 0.65;
        }
        this.isPlaying = true;
        this.syncGains();
        this.startTick();
      }
      this.emit();
    }

    setLayerVolume(id, val) {
      this.levels[id] = Math.max(0, Math.min(1, Number(val) || 0));
      this.activePresetId = null;
      this.syncGains();
      this.emit();
    }

    toggleLayer(id) {
      if ((this.levels[id] || 0) > 0.01) {
        this.setLayerVolume(id, 0);
      } else {
        this.ensureContext();
        const defaults = { rain: 0.62, wind: 0.56, stream: 0.5, fire: 0.48, crickets: 0.38, brown: 0.52 };
        this.levels[id] = defaults[id] || 0.55;
        this.activePresetId = null;
        if (!this.isPlaying) {
          this.isPlaying = true;
          this.startTick();
        }
        this.syncGains();
        this.emit();
      }
    }

    setMasterVolume(val) {
      this.masterVolume = Math.max(0, Math.min(1, Number(val) || 0));
      this.syncGains();
      this.emit();
    }

    applyPreset(preset) {
      this.ensureContext();
      LAYERS.forEach((l) => {
        this.levels[l.id] = preset.levels[l.id] || 0;
      });
      this.activePresetId = preset.id;
      this.isPlaying = true;
      this.syncGains();
      this.startTick();
      this.emit();
    }

    clearAll() {
      LAYERS.forEach((l) => {
        this.levels[l.id] = 0;
      });
      this.activePresetId = null;
      this.isPlaying = false;
      this.syncGains();
      this.stopTick();
      this.emit();
    }

    setSleepTimerMinutes(mins) {
      const clamped = Math.max(0, Math.min(180, parseInt(mins, 10) || 0));
      this.timerMinutesTotal = clamped;
      this.timerSecondsRemaining = clamped * 60;
      if (clamped > 0 && !this.isPlaying) {
        this.togglePlayPause();
        return;
      }
      this.syncGains();
      this.emit();
    }

    startTick() {
      if (this._tickHandle) return;
      this._tickHandle = setInterval(() => {
        if (!this.isPlaying || this.timerMinutesTotal <= 0) return;
        this.timerSecondsRemaining = Math.max(0, this.timerSecondsRemaining - 1);
        if (this.timerSecondsRemaining <= 8 && this.masterNode && this.ctx) {
          const factor = this.timerSecondsRemaining / 8;
          this.masterNode.gain.setTargetAtTime(Math.max(0.0001, this.masterVolume * 0.75 * factor), this.ctx.currentTime, 0.25);
        }
        if (this.timerSecondsRemaining === 0) {
          this.isPlaying = false;
          this.timerMinutesTotal = 0;
          this.syncGains();
          this.stopTick();
          if (window.WiwiToast) window.WiwiToast("Ambient sound faded out softly");
        }
        this.emit();
      }, 1000);
    }

    stopTick() {
      if (this._tickHandle) {
        clearInterval(this._tickHandle);
        this._tickHandle = null;
      }
    }

    playChime() {
      try {
        this.ensureContext();
        if (!this.ctx) return;
        const now = this.ctx.currentTime;
        [523.25, 659.25, 783.99].forEach((freq, idx) => {
          const osc = this.ctx.createOscillator();
          const env = this.ctx.createGain();
          const t = now + idx * 0.14;
          osc.type = "sine";
          osc.frequency.value = freq;
          env.gain.setValueAtTime(0.0001, t);
          env.gain.linearRampToValueAtTime(0.14, t + 0.02);
          env.gain.exponentialRampToValueAtTime(0.0001, t + 0.75);
          osc.connect(env);
          env.connect(this.ctx.destination);
          osc.start(t);
          osc.stop(t + 0.8);
        });
      } catch (_) {}
    }
  }

  window.WiwiAmbient = {
    LAYERS,
    PRESETS,
    engine: new WebAmbientEngine()
  };
})();
