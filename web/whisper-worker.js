/* wiwi's Direct Audio-to-Text Web Worker — Transformers.js v3 + Multilingual Whisper (EN / FR / AR-Darija) */
import { pipeline, env } from "https://cdn.jsdelivr.net/npm/@huggingface/transformers@3.5.2/dist/transformers.min.js";

env.allowLocalModels = false;
env.useBrowserCache = true;

// GitHub Pages doesn't send COOP/COEP headers, so single-threaded WASM is universally reliable.
if (env.backends && env.backends.onnx && env.backends.onnx.wasm) {
  env.backends.onnx.wasm.numThreads = 1;
}

const VALID_MODELS = new Set([
  "onnx-community/whisper-tiny",
  "onnx-community/whisper-base",
  "onnx-community/whisper-small"
]);

let loadedModelId = null;
let loadedDevice = null;
let transcriber = null;

function mapProgress(data, fileProgress) {
  if (!data || typeof data !== "object") return null;
  const key = data.file || data.name || "model";
  if (data.status === "progress") {
    const pct = typeof data.progress === "number"
      ? Math.max(0, Math.min(100, data.progress))
      : (data.total ? (data.loaded / data.total) * 100 : 0);
    fileProgress[key] = { loaded: data.loaded || 0, total: data.total || 0, pct };
  } else if (data.status === "done") {
    const prev = fileProgress[key] || { loaded: 1, total: 1, pct: 100 };
    fileProgress[key] = { loaded: prev.total || 1, total: prev.total || 1, pct: 100 };
  } else if (data.status === "initiate") {
    if (!fileProgress[key]) fileProgress[key] = { loaded: 0, total: 0, pct: 0 };
  }

  const entries = Object.values(fileProgress);
  const totalBytes = entries.reduce((s, e) => s + (e.total || 0), 0);
  const loadedBytes = entries.reduce((s, e) => s + (e.loaded || 0), 0);
  const overall = totalBytes > 0
    ? Math.round((loadedBytes / totalBytes) * 100)
    : (entries.length ? Math.round(entries.reduce((s, e) => s + e.pct, 0) / entries.length) : 0);

  return {
    status: data.status || "loading",
    file: data.file || "",
    loaded: data.loaded || 0,
    total: data.total || 0,
    overall: Math.max(0, Math.min(100, overall)),
    loadedMB: (loadedBytes / 1048576).toFixed(1),
    totalMB: (totalBytes / 1048576).toFixed(1)
  };
}

async function ensurePipeline(modelId, preferGpu) {
  const safeModel = VALID_MODELS.has(modelId) ? modelId : "onnx-community/whisper-tiny";
  const wantDevice = preferGpu ? "webgpu" : "wasm";

  if (transcriber && loadedModelId === safeModel && loadedDevice === wantDevice) {
    return transcriber;
  }

  if (transcriber && typeof transcriber.dispose === "function") {
    try { await transcriber.dispose(); } catch (_) {}
  }
  transcriber = null;
  loadedModelId = null;
  loadedDevice = null;

  const fileProgress = {};
  const progress_callback = (data) => {
    const info = mapProgress(data, fileProgress);
    if (info) self.postMessage({ type: "progress", data: info, modelId: safeModel });
  };

  if (preferGpu) {
    try {
      transcriber = await pipeline("automatic-speech-recognition", safeModel, {
        device: "webgpu",
        dtype: "q8",
        progress_callback
      });
      loadedModelId = safeModel;
      loadedDevice = "webgpu";
      return transcriber;
    } catch (gpuErr) {
      self.postMessage({
        type: "status",
        message: "WebGPU unavailable on this device — switching to compatible CPU mode…"
      });
    }
  }

  transcriber = await pipeline("automatic-speech-recognition", safeModel, {
    device: "wasm",
    dtype: "q8",
    progress_callback
  });
  loadedModelId = safeModel;
  loadedDevice = "wasm";
  return transcriber;
}

self.addEventListener("message", async (event) => {
  const msg = event.data || {};
  if (msg.type !== "transcribe") return;

  try {
    const modelId = msg.modelId || "onnx-community/whisper-tiny";
    const preferGpu = Boolean(msg.preferGpu);
    const language = msg.language || null; // 'en' | 'fr' | 'ar' | null (auto)
    const returnTimestamps = Boolean(msg.returnTimestamps);
    const audio = msg.audio;

    if (!(audio instanceof Float32Array) || audio.length === 0) {
      throw new Error("Could not read audio samples from this file.");
    }

    self.postMessage({ type: "status", message: "Loading AI speech model (cached for offline use)…" });
    const asr = await ensurePipeline(modelId, preferGpu);

    self.postMessage({
      type: "status",
      message: "Transcribing audio in " + (language ? language.toUpperCase() : "Auto-Detect") + " (" + loadedDevice.toUpperCase() + ")…"
    });

    const options = {
      chunk_length_s: 30,
      stride_length_s: 5,
      task: "transcribe",
      return_timestamps: returnTimestamps
    };
    if (language) {
      options.language = language;
    }

    const result = await asr(audio, options);
    const text = (result && typeof result.text === "string") ? result.text.trim() : "";
    const chunks = (result && Array.isArray(result.chunks))
      ? result.chunks.map((c) => ({
        timestamp: Array.isArray(c.timestamp) ? c.timestamp : [null, null],
        text: typeof c.text === "string" ? c.text.trim() : ""
      })).filter((c) => c.text)
      : [];

    self.postMessage({
      type: "complete",
      text,
      chunks,
      modelId: loadedModelId,
      device: loadedDevice
    });
  } catch (err) {
    const raw = (err && err.message) ? err.message : String(err);
    self.postMessage({ type: "error", error: raw });
  }
});
