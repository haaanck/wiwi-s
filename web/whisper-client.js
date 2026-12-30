/* wiwi's Whisper Client — Safe 16kHz Audio Decoding + Web Worker Bridge */
(function () {
  "use strict";

  const TARGET_SAMPLE_RATE = 16000;

  const MODELS = [
    {
      id: "onnx-community/whisper-tiny",
      label: "Tiny (Fast)",
      sizeLabel: "~41 MB",
      desc: "Best for phones & quick notes"
    },
    {
      id: "onnx-community/whisper-base",
      label: "Base (Balanced)",
      sizeLabel: "~77 MB",
      desc: "Better French & Darija/Arabic"
    },
    {
      id: "onnx-community/whisper-small",
      label: "Small (Best)",
      sizeLabel: "~249 MB",
      desc: "Highest accuracy (desktop recommended)"
    }
  ];

  // Mix multi-channel PCM down to a single Float32Array mono buffer
  function mixToMono(audioBuffer) {
    const numChannels = audioBuffer.numberOfChannels || 1;
    const len = audioBuffer.length;
    if (numChannels === 1) {
      return new Float32Array(audioBuffer.getChannelData(0));
    }
    const out = new Float32Array(len);
    for (let ch = 0; ch < numChannels; ch++) {
      const data = audioBuffer.getChannelData(ch);
      for (let i = 0; i < len; i++) {
        out[i] += data[i];
      }
    }
    const scale = 1 / numChannels;
    for (let i = 0; i < len; i++) {
      out[i] *= scale;
    }
    return out;
  }

  // Linear interpolation fallback resampler when OfflineAudioContext isn't available
  function linearResample(input, srcRate, dstRate) {
    if (srcRate === dstRate) return input;
    const ratio = srcRate / dstRate;
    const outLen = Math.max(1, Math.round(input.length / ratio));
    const out = new Float32Array(outLen);
    for (let i = 0; i < outLen; i++) {
      const pos = i * ratio;
      const idx = Math.floor(pos);
      const frac = pos - idx;
      const a = input[idx] || 0;
      const b = input[Math.min(idx + 1, input.length - 1)] || a;
      out[i] = a + (b - a) * frac;
    }
    return out;
  }

  async function decodeAudioFileTo16kMono(fileOrBlob) {
    const AC = window.AudioContext || window.webkitAudioContext;
    if (!AC) {
      throw new Error("Your browser doesn't support Web Audio decoding. Please try Chrome, Edge, or Safari.");
    }
    const arrayBuffer = await fileOrBlob.arrayBuffer();
    if (!arrayBuffer || arrayBuffer.byteLength === 0) {
      throw new Error("This audio file is empty.");
    }

    const ctx = new AC();
    let decoded;
    try {
      // Slice copy so WebKit never detaches reused buffers
      decoded = await ctx.decodeAudioData(arrayBuffer.slice(0));
    } catch (_) {
      throw new Error("Couldn't decode this audio format. Try MP3, WAV, M4A, OGG, or WebM.");
    } finally {
      if (ctx && typeof ctx.close === "function") {
        ctx.close().catch(() => {});
      }
    }

    const durationSec = decoded.duration || (decoded.length / decoded.sampleRate);
    if (decoded.sampleRate === TARGET_SAMPLE_RATE) {
      return { pcm: mixToMono(decoded), durationSec };
    }

    const OAC = window.OfflineAudioContext || window.webkitOfflineAudioContext;
    if (OAC) {
      try {
        const targetLen = Math.max(1, Math.ceil(durationSec * TARGET_SAMPLE_RATE));
        const offline = new OAC(1, targetLen, TARGET_SAMPLE_RATE);
        const src = offline.createBufferSource();
        src.buffer = decoded;
        src.connect(offline.destination);
        src.start(0);
        const rendered = await offline.startRendering();
        return { pcm: new Float32Array(rendered.getChannelData(0)), durationSec };
      } catch (_) {
        // Fall through to pure JS linear resampler
      }
    }

    return {
      pcm: linearResample(mixToMono(decoded), decoded.sampleRate, TARGET_SAMPLE_RATE),
      durationSec
    };
  }

  function humanError(raw) {
    const msg = String(raw || "Transcription failed.");
    if (/out of memory|oom|allocation failed/i.test(msg)) {
      return "This device ran out of memory for this model. Switch to Tiny (Fast, ~41 MB) and try again.";
    }
    if (/network|failed to fetch|load failed/i.test(msg)) {
      return "Could not download the AI model. Check your internet connection for the first download (after that it stays cached offline).";
    }
    if (/worker/i.test(msg)) {
      return "Background AI worker couldn't start in this browser. Try Chrome, Edge, or Safari.";
    }
    return msg;
  }

  class WhisperClient {
    constructor() {
      this.worker = null;
      this.isRunning = false;
      this.phase = "idle"; // idle | decoding | downloading | transcribing | done | error
      this.statusText = "";
      this.progressPct = 0;
      this.progressDetail = "";
      this.errorText = "";
      this.lastChunks = [];
      this.lastDevice = "";
      this.lastModelId = "";
      this.onUpdate = null;
      this.onComplete = null;
    }

    emit() {
      if (typeof this.onUpdate === "function") this.onUpdate();
    }

    ensureWorker() {
      if (this.worker) return this.worker;
      this.worker = new Worker("./whisper-worker.js", { type: "module" });
      this.worker.addEventListener("message", (ev) => {
        const msg = ev.data || {};
        if (msg.type === "progress" && msg.data) {
          this.phase = msg.data.overall >= 100 ? "transcribing" : "downloading";
          this.progressPct = msg.data.overall || 0;
          this.progressDetail = msg.data.totalMB && Number(msg.data.totalMB) > 0
            ? msg.data.loadedMB + " / " + msg.data.totalMB + " MB"
            : (msg.data.file ? msg.data.file.split("/").pop() : "");
          if (msg.data.overall < 100) {
            this.statusText = "Downloading AI model once (" + this.progressPct + "%)…";
          } else {
            this.statusText = "Model ready — transcribing your audio…";
          }
          this.emit();
        } else if (msg.type === "status") {
          if (this.phase !== "downloading" || /transcribing/i.test(msg.message || "")) {
            this.phase = /transcribing/i.test(msg.message || "") ? "transcribing" : this.phase;
          }
          this.statusText = msg.message || this.statusText;
          this.emit();
        } else if (msg.type === "complete") {
          this.isRunning = false;
          this.phase = "done";
          this.progressPct = 100;
          this.progressDetail = "";
          this.lastChunks = Array.isArray(msg.chunks) ? msg.chunks : [];
          this.lastDevice = msg.device || "wasm";
          this.lastModelId = msg.modelId || "";
          this.statusText = msg.text
            ? "Done! Transcribed directly from file."
            : "Finished, but no speech was detected in this file.";
          this.emit();
          if (typeof this.onComplete === "function") {
            this.onComplete(msg.text || "", this.lastChunks);
          }
        } else if (msg.type === "error") {
          this.isRunning = false;
          this.phase = "error";
          this.progressDetail = "";
          this.errorText = humanError(msg.error);
          this.statusText = "";
          this.emit();
        }
      });
      this.worker.addEventListener("error", (err) => {
        this.isRunning = false;
        this.phase = "error";
        this.errorText = humanError(err && err.message ? err.message : "Worker error");
        this.statusText = "";
        this.emit();
      });
      return this.worker;
    }

    cancel() {
      if (this.worker) {
        try { this.worker.terminate(); } catch (_) {}
        this.worker = null;
      }
      this.isRunning = false;
      this.phase = "idle";
      this.progressPct = 0;
      this.progressDetail = "";
      this.statusText = "Transcription cancelled.";
      this.errorText = "";
      this.emit();
    }

    async transcribeFile(fileOrBlob, opts) {
      if (!fileOrBlob) return;
      const options = opts || {};
      this.isRunning = true;
      this.phase = "decoding";
      this.progressPct = 0;
      this.progressDetail = "";
      this.errorText = "";
      this.lastChunks = [];
      this.statusText = "Preparing audio file (16 kHz mono)…";
      this.emit();

      try {
        const { pcm, durationSec } = await decodeAudioFileTo16kMono(fileOrBlob);
        if (!this.isRunning) return; // cancelled during decode
        this.statusText = "Audio decoded (" + Math.max(1, Math.round(durationSec)) + "s) — starting AI model…";
        this.emit();

        const worker = this.ensureWorker();
        worker.postMessage({
          type: "transcribe",
          audio: pcm,
          modelId: options.modelId || "onnx-community/whisper-tiny",
          language: options.language || null, // 'en' | 'fr' | 'ar' | null
          returnTimestamps: Boolean(options.returnTimestamps),
          preferGpu: Boolean(options.preferGpu)
        }, [pcm.buffer]);
      } catch (err) {
        this.isRunning = false;
        this.phase = "error";
        this.errorText = humanError(err && err.message ? err.message : err);
        this.statusText = "";
        this.emit();
      }
    }
  }

  window.WiwiWhisper = {
    MODELS,
    TARGET_SAMPLE_RATE,
    mixToMono,
    linearResample,
    decodeAudioFileTo16kMono,
    controller: new WhisperClient()
  };
})();
