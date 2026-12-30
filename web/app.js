/* wiwi's Cozy Web Toolkit — Main App (XSS-safe DOM, localStorage, Web Speech & Web Audio) */
(function () {
  "use strict";

  const STORAGE_KEY = "wiwis_web_state_v1";

  const ICONS = {
    home: '<path d="M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6h-6v6H4a1 1 0 0 1-1-1z" fill="currentColor"/>',
    mic: '<rect x="9" y="3" width="6" height="11" rx="3" fill="currentColor"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3M8 21h8" stroke="currentColor" stroke-width="2" stroke-linecap="round" fill="none"/>',
    drop: '<path d="M12 3C8.5 8 5 11.5 5 15a7 7 0 0 0 14 0c0-3.5-3.5-7-7-12z" fill="currentColor"/>',
    bell: '<path d="M12 3a6 6 0 0 0-6 6v4l-2 3h16l-2-3V9a6 6 0 0 0-6-6z" fill="currentColor"/><circle cx="12" cy="19.5" r="2" fill="currentColor"/>',
    moon: '<path d="M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z" fill="currentColor"/>',
    palette: '<path d="M12 3a9 9 0 1 0 0 18 2 2 0 0 0 2-2 1.8 1.8 0 0 1 1.8-1.8H18a3 3 0 0 0 3-3C21 7.9 16.9 3 12 3z" fill="currentColor"/><circle cx="7.5" cy="11" r="1.4" fill="#fff"/><circle cx="10.5" cy="7.5" r="1.4" fill="#fff"/><circle cx="14.5" cy="7.5" r="1.4" fill="#fff"/><circle cx="16.5" cy="11" r="1.4" fill="#fff"/>',
    sounds: '<path d="M4 10v4M8 6v12M12 3v18M16 7v10M20 10v4" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" fill="none"/>',
    timer: '<circle cx="12" cy="13" r="7.5" stroke="currentColor" stroke-width="2.2" fill="none"/><path d="M9 2.5h6M12 9v4.5l3 1.5" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" fill="none"/>',
    checklist: '<path d="M4 7l2 2 3-3M12 7.5h8M4 13h16M4 18.5h16" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" fill="none"/>',
    mood: '<circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2" fill="none"/><circle cx="9" cy="10" r="1.2" fill="currentColor"/><circle cx="15" cy="10" r="1.2" fill="currentColor"/><path d="M8.5 14.5c1.2 1.8 5.8 1.8 7 0" stroke="currentColor" stroke-width="2" stroke-linecap="round" fill="none"/>',
    breathe: '<path d="M3 9h11a2.5 2.5 0 1 0-2.5-2.5M3 13h15a2.5 2.5 0 1 1-2.5 2.5M3 17h8" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" fill="none"/>',
    calc: '<rect x="5" y="3" width="14" height="18" rx="3" stroke="currentColor" stroke-width="2" fill="none"/><path d="M8 7h8M8.5 12h2M13.5 12h2M8.5 16h2M13.5 16h2" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>',
    units: '<path d="M4 8h13m0 0-3-3m3 3-3 3M20 16H7m0 0 3-3m-3 3 3 3" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    bubble: '<circle cx="9" cy="10" r="5" fill="currentColor" opacity="0.85"/><circle cx="16.5" cy="15.5" r="3.5" fill="currentColor" opacity="0.6"/><circle cx="16.5" cy="6.5" r="2.2" fill="currentColor"/>',
    plus: '<path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"/>',
    back: '<path d="M15 5l-7 7 7 7" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    play: '<path d="M7 5l12 7-12 7z" fill="currentColor"/>',
    pause: '<rect x="6.5" y="5" width="4" height="14" rx="1.2" fill="currentColor"/><rect x="13.5" y="5" width="4" height="14" rx="1.2" fill="currentColor"/>',
    stop: '<rect x="6" y="6" width="12" height="12" rx="2.5" fill="currentColor"/>',
    trash: '<path d="M5 7h14M9 7V5h6v2M7 7l1 13h8l1-13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    copy: '<rect x="9" y="9" width="10" height="11" rx="2" stroke="currentColor" stroke-width="2" fill="none"/><path d="M5 15V6a2 2 0 0 1 2-2h8" stroke="currentColor" stroke-width="2" stroke-linecap="round" fill="none"/>',
    volume: '<path d="M4 9h4l5-4v14l-5-4H4z" fill="currentColor"/><path d="M16.5 8.5a5 5 0 0 1 0 7M19 6a8.5 8.5 0 0 1 0 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" fill="none"/>',
    settings: '<circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2" fill="none"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.66.26 1.15.9 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z" stroke="currentColor" stroke-width="1.6" fill="none"/>',
    close: '<path d="M6 6l12 12M18 6L6 18" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"/>',
    download: '<path d="M12 4v11m0 0-4-4m4 4 4-4M5 19h14" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    upload: '<path d="M12 16V5m0 0-4 4m4-4 4 4M5 19h14" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    check: '<circle cx="12" cy="12" r="9" fill="currentColor"/><path d="M8 12.5l2.7 2.7L16 9.5" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    circle: '<circle cx="12" cy="12" r="8.5" stroke="currentColor" stroke-width="2" fill="none"/>',
    petal: '<circle cx="12" cy="7.5" r="3.4" fill="#fff"/><circle cx="16.3" cy="10.6" r="3.4" fill="#fff"/><circle cx="14.7" cy="15.6" r="3.4" fill="#fff"/><circle cx="9.3" cy="15.6" r="3.4" fill="#fff"/><circle cx="7.7" cy="10.6" r="3.4" fill="#fff"/><circle cx="12" cy="12" r="2.7" fill="#F1AE5D"/>',
    heart: '<path d="M12 20s-7.5-4.7-7.5-10A4.5 4.5 0 0 1 12 6.8 4.5 4.5 0 0 1 19.5 10c0 5.3-7.5 10-7.5 10z" fill="currentColor"/>',
    star: '<path d="M12 3l2.6 5.6 6.1.7-4.5 4.2 1.2 6-5.4-3-5.4 3 1.2-6-4.5-4.2 6.1-.7z" fill="currentColor"/>',
    spark: '<path d="M12 3l1.6 5.4L19 10l-5.4 1.6L12 17l-1.6-5.4L5 10l5.4-1.6z" fill="currentColor"/>',
    translate: '<path d="M4 6h10M9 4v2m-2 0c1 4 4 7 7 9M11 6c-1 4-4 7-7 9M14 20l3.5-9 3.5 9M15.2 17h4.6" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    reset: '<path d="M4 12a8 8 0 1 0 2.3-5.7L4 8.5M4 4v4.5h4.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
    wave: '<path d="M3 12c2-4 4-4 6 0s4 4 6 0 4-4 6 0" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" fill="none"/>',
    fire: '<path d="M12 3c2 3.5 5 5.2 5 9.5A5 5 0 0 1 7 12.5c0-2.5 1.5-4 2.8-5.3.2 1.5 1 2.2 1.8 2.2-.3-2.5 0-4.8.4-6.4z" fill="currentColor"/>'
  };

  function iconSvg(name, size) {
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("aria-hidden", "true");
    if (size) {
      svg.setAttribute("width", String(size));
      svg.setAttribute("height", String(size));
    }
    svg.innerHTML = ICONS[name] || ICONS.petal;
    return svg;
  }

  function el(tag, attrs, children) {
    const node = document.createElement(tag);
    if (attrs) {
      Object.entries(attrs).forEach(([k, v]) => {
        if (v === undefined || v === null || v === false) return;
        if (k === "class") node.className = v;
        else if (k === "text") node.textContent = v;
        else if (k === "style") node.setAttribute("style", v);
        else if (k.startsWith("on") && typeof v === "function") {
          node.addEventListener(k.slice(2).toLowerCase(), v);
        } else if (k === "checked") node.checked = Boolean(v);
        else if (k === "value") node.value = String(v);
        else node.setAttribute(k, String(v));
      });
    }
    function appendChildSafe(parent, child) {
      if (child === null || child === undefined || child === false) return;
      if (Array.isArray(child)) {
        child.forEach((item) => appendChildSafe(parent, item));
      } else if (typeof child === "string" || typeof child === "number") {
        parent.appendChild(document.createTextNode(String(child)));
      } else {
        parent.appendChild(child);
      }
    }
    if (children !== null && children !== undefined && children !== false) {
      appendChildSafe(node, children);
    }
    return node;
  }

  const THEMES = [
    { id: "floral_rug", name: "Floral Rug", subtitle: "Warm cream & petal pink", bg: "#FAF6EC", swatch: "#EEA6B9" },
    { id: "mint_tea", name: "Mint Tea", subtitle: "Sage linen & warm brass", bg: "#EFF6EC", swatch: "#7BB58E" },
    { id: "lavender_dusk", name: "Lavender", subtitle: "Soft lilac & dusty mist", bg: "#F3EEF9", swatch: "#B89AD8" },
    { id: "sunset_peach", name: "Tangier Peach", subtitle: "Apricot & terracotta", bg: "#FCEFE4", swatch: "#EE9B7D" },
    { id: "cocoa_night", name: "Cocoa Night", subtitle: "Cozy dark espresso", bg: "#211B18", swatch: "#E091A6" }
  ];

  const BUBBLE_COLORS = [
    { id: "petal", label: "Petal", main: "#EEA6B9", sec: "#9AC3D9" },
    { id: "sky", label: "Sky", main: "#9AC3D9", sec: "#D9EEF8" },
    { id: "mint", label: "Mint", main: "#93B652", sec: "#D7EBCC" },
    { id: "honey", label: "Honey", main: "#F1AE5D", sec: "#FDE5C2" },
    { id: "lavender", label: "Lilac", main: "#C5A8E0", sec: "#E9DEF6" },
    { id: "espresso", label: "Pearl", main: "#6B5F54", sec: "#C9B8AA" }
  ];

  const BUBBLE_ICONS = [
    { id: "petal", label: "Petal" },
    { id: "drop", label: "Drop" },
    { id: "mic", label: "Mic" },
    { id: "heart", label: "Heart" },
    { id: "star", label: "Star" },
    { id: "moon", label: "Moon" }
  ];

  const BUBBLE_TOOLS = [
    { id: "water", label: "+250ml Water", short: "Water", icon: "drop", bg: "#9AC3D9" },
    { id: "voice", label: "Speech Studio", short: "Speech", icon: "mic", bg: "#EEA6B9" },
    { id: "sleep", label: "Sleep Garden", short: "Sleep", icon: "moon", bg: "#C5A8E0" },
    { id: "sounds", label: "Ambient Sounds", short: "Sounds", icon: "sounds", bg: "#9ACBD6" },
    { id: "reminders", label: "Reminders", short: "Chimes", icon: "bell", bg: "#F1AE5D" },
    { id: "timer", label: "Tea Timer", short: "Timer", icon: "timer", bg: "#93B652" },
    { id: "checklist", label: "Checklist", short: "List", icon: "checklist", bg: "#A9CCA0" },
    { id: "mood", label: "Mood", short: "Mood", icon: "mood", bg: "#F0B4C5" },
    { id: "breathe", label: "Box Breathe", short: "Breathe", icon: "breathe", bg: "#9ACBD6" },
    { id: "split_calc", label: "Split & Tip", short: "Split", icon: "calc", bg: "#E8BC82" },
    { id: "units", label: "Unit Converter", short: "Units", icon: "units", bg: "#C2B5DF" },
    { id: "themes", label: "Themes & Bubble", short: "Themes", icon: "palette", bg: "#E7B8C8" },
    { id: "add_slot", label: "Add Tool Slot", short: "Add Slot", icon: "plus", bg: "#93B652" }
  ];

  function todayKey(offsetDays = 0) {
    const d = new Date();
    d.setDate(d.getDate() + offsetDays);
    return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
  }

  function dayShort(offsetDays = 0) {
    const d = new Date();
    d.setDate(d.getDate() + offsetDays);
    return d.toLocaleDateString(undefined, { weekday: "short" });
  }

  function formatDuration(mins) {
    const m = Math.max(0, Math.round(mins));
    const h = Math.floor(m / 60);
    const rem = m % 60;
    return h > 0 ? h + "h " + rem + "m" : rem + "m";
  }

  function formatMMSS(sec) {
    const s = Math.max(0, Math.floor(sec));
    return String(Math.floor(s / 60)).padStart(2, "0") + ":" + String(s % 60).padStart(2, "0");
  }

  function formatRelTime(ts) {
    return new Date(ts).toLocaleString(undefined, { month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" });
  }

  function defaultState() {
    return {
      theme: "floral_rug",
      dailyWaterGoalMl: 2000,
      sleepGoalHours: 8,
      activeSleepStartMs: 0,
      selectedLangId: "ENGLISH",
      arabicVariant: "ar-MA",
      smartPunctuation: true,
      whisperLang: "auto", // auto | en | fr | ar
      whisperModelId: "onnx-community/whisper-tiny",
      whisperTimestamps: false,
      waterReminderEnabled: false,
      waterReminderIntervalMin: 60,
      lastWaterReminderFiredMs: 0,
      showBubble: true,
      bubble: {
        sizePx: 62,
        opacity: 0.96,
        paletteId: "petal",
        iconId: "petal",
        bob: true,
        edgeSnap: true,
        tools: ["water", "voice", "sleep", "sounds", "reminders", "timer"],
        x: null,
        y: null
      },
      transcripts: [],
      waterLogs: [],
      sleepLogs: [],
      reminders: [],
      checklist: [],
      moods: [],
      slots: [
        { id: 1, title: "Voice Ideas", description: "Reserved slot for your next tool", note: "Jot quick ideas here" },
        { id: 2, title: "Habit Notes", description: "Custom offline card", note: "" }
      ]
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      return Object.assign({}, base, parsed, {
        bubble: Object.assign({}, base.bubble, parsed.bubble || {})
      });
    } catch (_) {
      return defaultState();
    }
  }

  let state = loadState();
  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {}
  }

  // Ephemeral UI state — open directly on Audio-to-Text upload studio!
  let activeTab = "voice"; // voice | home | water | reminders
  let activeSub = null;    // sleep | sounds | themes | timer | checklist | mood | breathe | split_calc | units
  let bubbleExpanded = false;
  let draftTitle = "";
  let draftText = "";
  let editingTranscriptId = null;
  let speechSearch = "";
  let speechFilterLang = "";
  let uploadedAudioFile = null;
  let uploadedAudioUrl = null;
  let uploadedAudioName = "";
  let uploadedAudioSize = 0;
  let uploadedAudioSpeed = 1;
  let whisperChunks = [];
  let audioEl = null;

  // Tea timer state
  let teaLabel = "Mint Tea";
  let teaTotalSec = 5 * 60;
  let teaRemSec = 5 * 60;
  let teaRunning = false;
  let teaInterval = null;

  // Box breathe state
  let breatheRunning = false;
  let breatheStep = 0;
  let breatheCycles = 0;
  let breatheInterval = null;
  const BREATHE_STEPS = ["Inhale slowly", "Hold gently", "Exhale softly", "Rest & hold"];

  // Split & Units ephemeral state
  let splitBill = "120";
  let splitTip = 10;
  let splitPeople = 2;
  let unitMode = "ml";
  let unitVal = "250";
  let unitRev = false;

  // Toast
  let toastTimer = null;
  function showToast(msg) {
    const root = document.getElementById("toast-root");
    if (!root) return;
    root.textContent = msg;
    root.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => root.classList.add("hidden"), 2800);
  }
  window.WiwiToast = showToast;

  // Wire speech callbacks (update Speech Studio DOM in-place so <audio> playback & focus aren't destroyed)
  const speech = window.WiwiSpeech.controller;
  function updateSpeechLiveUI() {
    if (activeTab !== "voice" || activeSub) return false;
    const ring = document.getElementById("speech-mic-ring");
    const orb = document.getElementById("speech-mic-orb");
    const status = document.getElementById("speech-status-text");
    const partial = document.getElementById("speech-partial-box");
    const errWrap = document.getElementById("speech-error-box");
    const errText = document.getElementById("speech-error-text");
    const altsWrap = document.getElementById("speech-alts-box");
    const draft = document.getElementById("speech-draft-area");
    const readBtn = document.getElementById("speech-read-btn");
    if (!ring || !orb || !status || !draft) return false;

    const lang = getSelectedLang();
    ring.className = "mic-ring" + (speech.isListening ? " listening" : "");
    orb.className = "mic-orb" + (speech.isListening ? " listening" : "");
    orb.setAttribute("aria-label", speech.isListening ? "Stop dictation" : "Start voice-to-text");
    orb.textContent = "";
    orb.appendChild(iconSvg(speech.isListening ? "stop" : "mic"));

    status.style.color = speech.isListening ? "var(--primary-accent)" : "var(--ink-muted)";
    status.textContent = speech.isListening ? "Listening in " + lang.nativeLabel + "…" : lang.hint;

    if (partial) {
      if (speech.partialText) {
        partial.style.display = "block";
        partial.className = "note-item" + (lang.rtl ? " rtl" : "");
        partial.textContent = speech.partialText;
      } else {
        partial.style.display = "none";
        partial.textContent = "";
      }
    }

    if (errWrap && errText) {
      if (speech.errorMessage) {
        errWrap.style.display = "block";
        errText.textContent = speech.errorMessage;
      } else {
        errWrap.style.display = "none";
        errText.textContent = "";
      }
    }

    if (draft.value !== draftText) {
      draft.value = draftText;
    }

    if (readBtn) {
      readBtn.setAttribute("aria-label", speech.isSpeaking ? "Stop read aloud" : "Read note aloud");
      readBtn.textContent = "";
      readBtn.appendChild(iconSvg(speech.isSpeaking ? "stop" : "volume"));
    }

    if (altsWrap) {
      altsWrap.textContent = "";
      if (speech.alternatives.length) {
        altsWrap.style.display = "flex";
        altsWrap.appendChild(el("span", { class: "muted", style: "width:100%;", text: "Alternatives (tap to swap):" }));
        speech.alternatives.slice(0, 3).forEach((alt) => {
          altsWrap.appendChild(el("button", {
            class: "chip",
            onclick: () => {
              draftText = alt;
              draft.value = alt;
            }
          }, alt));
        });
      } else {
        altsWrap.style.display = "none";
      }
    }
    return true;
  }

  speech.onFinal = (text) => {
    draftText = draftText.trim() ? draftText.trim() + " " + text : text;
    if (!updateSpeechLiveUI()) render();
  };
  speech.onUpdate = () => {
    updateSpeechLiveUI();
  };

  // Wire ambient callbacks
  const ambient = window.WiwiAmbient.engine;
  ambient.onChange = () => {
    if (activeSub === "sounds" || activeTab === "home" || activeSub === "timer" || activeSub === "breathe") {
      updateAmbientLabelsOnly();
    }
  };

  function updateAmbientLabelsOnly() {
    document.querySelectorAll("[data-ambient-summary]").forEach((n) => {
      n.textContent = ambient.getSummary();
    });
    document.querySelectorAll("[data-ambient-status]").forEach((n) => {
      n.textContent = ambient.isPlaying ? "Playing" : "Offline";
    });
    document.querySelectorAll("[data-ambient-timer]").forEach((n) => {
      n.textContent = ambient.timerMinutesTotal > 0
        ? "Stops in " + formatMMSS(ambient.timerSecondsRemaining)
        : "Continuous playback until paused";
    });
  }

  function applyTheme() {
    document.documentElement.setAttribute("data-theme", state.theme);
  }

  function navigateTab(tab) {
    activeTab = tab;
    activeSub = null;
    bubbleExpanded = false;
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function openSub(sub) {
    activeSub = sub;
    bubbleExpanded = false;
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function getSelectedLang() {
    return window.WiwiSpeech.LANGUAGES.find((l) => l.id === state.selectedLangId) || window.WiwiSpeech.LANGUAGES[0];
  }

  function getActiveLocale() {
    const lang = getSelectedLang();
    return lang.id === "DARIJA" ? state.arabicVariant : lang.code;
  }

  function logWater(ml) {
    state.waterLogs.unshift({ id: Date.now(), amountMl: ml, dayKey: todayKey(), ts: Date.now() });
    saveState();
    showToast("+" + ml + " ml logged to wiwi's");
    render();
  }

  function todayWaterTotal() {
    const tk = todayKey();
    return state.waterLogs.filter((l) => l.dayKey === tk).reduce((s, l) => s + l.amountMl, 0);
  }

  // ---- Navigation Render ----
  function renderNav() {
    const tabs = [
      { id: "voice", label: "Audio→Text", icon: "upload" },
      { id: "home", label: "Toolkit", icon: "home" },
      { id: "water", label: "Water", icon: "drop" },
      { id: "reminders", label: "Chimes", icon: "bell" }
    ];
    const rail = document.getElementById("rail-nav-items");
    const bottom = document.getElementById("bottom-nav");
    rail.textContent = "";
    bottom.textContent = "";

    tabs.forEach((t) => {
      const isActive = !activeSub && activeTab === t.id;
      const makeBtn = () => el("button", {
        class: "nav-item" + (isActive ? " active" : ""),
        "aria-label": t.label,
        onclick: () => navigateTab(t.id)
      }, [iconSvg(t.icon), el("span", { text: t.label })]);
      rail.appendChild(makeBtn());
      bottom.appendChild(makeBtn());
    });
  }

  function subHeader(title, subtitle, rightNode) {
    return el("div", { class: "sub-header" }, [
      el("button", {
        class: "icon-btn",
        "aria-label": "Back",
        onclick: () => { activeSub = null; render(); }
      }, iconSvg("back")),
      el("div", { style: "flex:1;" }, [
        el("h1", { text: title }),
        el("p", { text: subtitle })
      ]),
      rightNode || null
    ]);
  }

  function tileBtn(icon, label, accentColor, bgColor, badge, onClick) {
    return el("button", { class: "tile", onclick: onClick }, [
      el("div", {
        class: "tile-icon",
        style: "background:" + bgColor + "; color:" + accentColor + ";"
      }, [
        iconSvg(icon),
        badge ? el("span", { class: "tile-badge", text: badge }) : null
      ]),
      el("span", { class: "tile-label", text: label })
    ]);
  }

  // ---- HOME TOOLKIT ----
  function renderHome() {
    const tk = todayKey();
    const wTotal = todayWaterTotal();
    const wPct = Math.min(100, Math.round((wTotal / Math.max(1, state.dailyWaterGoalMl)) * 100));
    const latestSleep = state.sleepLogs[0];
    const openChecklist = state.checklist.filter((c) => !c.done).length;
    const avgSleep = state.sleepLogs.length
      ? Math.round(state.sleepLogs.slice(0, 7).reduce((s, x) => s + x.durationMinutes, 0) / Math.min(7, state.sleepLogs.length))
      : 0;

    return el("div", null, [
      // Minimal cozy header (no time, date, or search bar)
      el("div", { class: "top-bar" }, [
        el("h1", { class: "brand-title" }, [
          el("img", { src: "./icon.svg", alt: "wiwi's" }),
          "wiwi's"
        ]),
        el("div", { class: "row" }, [
          el("button", {
            class: "icon-btn",
            "aria-label": "Themes & Bubble",
            onclick: () => openSub("themes")
          }, iconSvg("palette")),
          el("span", { class: "badge" }, [iconSvg("check", 14), "Web Ready"])
        ])
      ]),

      // Core 4 shortcuts
      el("div", { class: "card" }, [
        el("div", { class: "tile-grid" }, [
          tileBtn("mic", "Speech", "var(--primary-accent)", "var(--primary-soft)", null, () => navigateTab("voice")),
          tileBtn("drop", "Water", "var(--tertiary-accent)", "var(--tertiary-soft)", String(state.waterLogs.filter((l) => l.dayKey === tk).length || ""), () => navigateTab("water")),
          tileBtn("moon", "Sleep", "var(--sleep-accent)", "var(--sleep-soft)", state.activeSleepStartMs ? "Zzz" : null, () => openSub("sleep")),
          tileBtn("palette", "Themes", "var(--warm-accent)", "var(--warm-soft)", null, () => openSub("themes"))
        ])
      ]),

      // Direct Audio-to-Text Upload Hero
      el("div", { class: "card upload-hero", style: "cursor:pointer;", onclick: () => navigateTab("voice") }, [
        el("div", { class: "row", style: "gap:14px;" }, [
          el("div", {
            style: "width:64px;height:64px;border-radius:20px;background:var(--tertiary-accent);display:flex;align-items:center;justify-content:center;color:#fff;flex-shrink:0;"
          }, iconSvg("upload", 30)),
          el("div", { style: "flex:1;" }, [
            el("h2", { class: "section-title", text: "Audio File → Text" }),
            el("p", { class: "muted", text: "Upload MP3, WAV, M4A, OGG & transcribe directly in English, Français & Darija/Arabic." }),
            el("div", { style: "margin-top:8px;" }, [
              el("button", {
                class: "btn btn-tertiary",
                onclick: (e) => { e.stopPropagation(); navigateTab("voice"); }
              }, [iconSvg("upload"), "Upload & Transcribe"])
            ])
          ])
        ])
      ]),

      // Water Peek Card
      el("div", { class: "card card-blue", style: "cursor:pointer;", onclick: () => navigateTab("water") }, [
        el("div", { class: "row" }, [
          el("div", { style: "flex:1;" }, [
            el("div", { class: "row-between" }, [
              el("h3", { class: "card-title", text: "Today's Water" }),
              el("span", { style: "font-size:12px;font-weight:800;color:var(--tertiary-accent);", text: wTotal + " / " + state.dailyWaterGoalMl + " ml" })
            ]),
            el("div", { class: "progress-track", style: "margin-top:8px;" }, [
              el("div", { class: "progress-fill", style: "width:" + wPct + "%;" })
            ])
          ]),
          el("button", {
            class: "btn btn-tertiary",
            style: "border-radius:50%;width:52px;height:52px;padding:0;",
            onclick: (e) => { e.stopPropagation(); logWater(250); }
          }, "+250")
        ])
      ]),

      // Sleep Garden Peek Card
      el("div", { class: "card card-sleep", style: "cursor:pointer;", onclick: () => openSub("sleep") }, [
        el("div", { class: "row" }, [
          el("div", { style: "width:48px;height:48px;border-radius:16px;background:var(--card-solid);display:flex;align-items:center;justify-content:center;color:var(--sleep-accent);flex-shrink:0;" }, iconSvg("moon", 24)),
          el("div", { style: "flex:1;" }, [
            el("div", { class: "row-between" }, [
              el("h3", { class: "card-title", text: "Sleep Garden" }),
              el("span", {
                style: "font-size:12px;font-weight:800;color:var(--sleep-accent);",
                text: state.activeSleepStartMs ? "Sleeping…" : (latestSleep ? "Last " + formatDuration(latestSleep.durationMinutes) : "Goal " + state.sleepGoalHours + "h")
              })
            ]),
            el("p", {
              class: "muted",
              text: state.activeSleepStartMs ? "Tap to wake up & save your sleep log" : (avgSleep ? "7-night avg: " + formatDuration(avgSleep) : "Track bedtime, wake-up & 7-night trends")
            })
          ])
        ])
      ]),

      // Ambient Sounds Quick Peek Card
      el("div", { class: "card card-sounds", style: "cursor:pointer;", onclick: () => openSub("sounds") }, [
        el("div", { class: "row" }, [
          el("div", { style: "width:48px;height:48px;border-radius:16px;background:var(--card-solid);display:flex;align-items:center;justify-content:center;color:var(--sounds-accent);flex-shrink:0;" }, iconSvg("sounds", 24)),
          el("div", { style: "flex:1;" }, [
            el("div", { class: "row-between" }, [
              el("h3", { class: "card-title", text: "Ambient Sounds" }),
              el("span", { "data-ambient-status": "1", style: "font-size:12px;font-weight:800;color:var(--sounds-accent);", text: ambient.isPlaying ? "Playing" : "Offline" })
            ]),
            el("p", { "data-ambient-summary": "1", class: "muted", text: ambient.getSummary() })
          ]),
          el("button", {
            class: "btn btn-sounds",
            style: "border-radius:50%;width:48px;height:48px;padding:0;",
            "aria-label": ambient.isPlaying ? "Pause ambient sounds" : "Play ambient sounds",
            onclick: (e) => { e.stopPropagation(); ambient.togglePlayPause(); render(); }
          }, iconSvg(ambient.isPlaying ? "pause" : "play", 20))
        ])
      ]),

      // Mini Tools Grid
      el("div", { class: "card" }, [
        el("h2", { class: "section-title", text: "Mini Tools" }),
        el("p", { class: "muted", style: "margin-bottom:10px;", text: "Cozy utilities ready to use right now" }),
        el("div", { class: "tile-grid" }, [
          tileBtn("timer", "Tea Timer", "var(--warm-accent)", "var(--warm-soft)", null, () => openSub("timer")),
          tileBtn("checklist", "Checklist", "var(--secondary-accent)", "var(--secondary-soft)", openChecklist ? String(openChecklist) : null, () => openSub("checklist")),
          tileBtn("mood", "Mood", "var(--primary-accent)", "var(--primary-soft)", null, () => openSub("mood")),
          tileBtn("breathe", "Breathe", "var(--tertiary-accent)", "var(--tertiary-soft)", null, () => openSub("breathe")),
          tileBtn("calc", "Split & Tip", "var(--primary-accent)", "var(--primary-soft)", null, () => openSub("split_calc")),
          tileBtn("units", "Units", "var(--tertiary-accent)", "var(--tertiary-soft)", null, () => openSub("units")),
          tileBtn("bell", "Chimes", "var(--warm-accent)", "var(--warm-soft)", null, () => navigateTab("reminders")),
          tileBtn("bubble", state.showBubble ? "Bubble On" : "3D Bubble", "var(--secondary-accent)", "var(--secondary-soft)", state.showBubble ? "3D" : null, () => {
            state.showBubble = !state.showBubble;
            saveState();
            render();
          })
        ])
      ]),

      // Expandable Toolkit Slots
      el("div", { class: "card" }, [
        el("div", { class: "row-between", style: "margin-bottom:10px;" }, [
          el("div", null, [
            el("h2", { class: "section-title", text: "Expandable Toolkit" }),
            el("p", { class: "muted", text: "Custom slots saved for ideas you add next" })
          ]),
          el("button", { class: "icon-btn", "aria-label": "Add toolkit slot", onclick: openAddSlotModal }, iconSvg("plus"))
        ]),
        state.slots.length === 0
          ? el("p", { class: "muted", text: "Tap + to reserve a slot for your next tool." })
          : el("div", { class: "stack" }, state.slots.map((s) =>
            el("div", { class: "note-item row-between", style: "cursor:pointer;", onclick: () => openEditSlotModal(s) }, [
              el("div", { style: "min-width:0;flex:1;" }, [
                el("div", { style: "font-weight:800;", text: s.title }),
                el("div", { class: "muted", text: s.note || s.description })
              ]),
              el("button", {
                class: "icon-btn",
                "aria-label": "Delete slot",
                onclick: (e) => {
                  e.stopPropagation();
                  state.slots = state.slots.filter((x) => x.id !== s.id);
                  saveState();
                  render();
                }
              }, iconSvg("trash", 18))
            ])
          ))
      ])
    ]);
  }

  // ---- AUDIO → TEXT & SPEECH STUDIO ----
  const whisper = window.WiwiWhisper ? window.WiwiWhisper.controller : null;

  function formatTimestamp(sec) {
    if (typeof sec !== "number" || !isFinite(sec) || sec < 0) return "0:00";
    const m = Math.floor(sec / 60);
    const s = Math.floor(sec % 60);
    return m + ":" + String(s).padStart(2, "0");
  }

  function formatFileSize(bytes) {
    if (!bytes) return "";
    if (bytes < 1048576) return Math.max(1, Math.round(bytes / 1024)) + " KB";
    return (bytes / 1048576).toFixed(1) + " MB";
  }

  function updateWhisperLiveUI() {
    if (!whisper || activeTab !== "voice" || activeSub) return false;
    const box = document.getElementById("whisper-progress-box");
    const statusEl = document.getElementById("whisper-status-text");
    const detailEl = document.getElementById("whisper-detail-text");
    const fillEl = document.getElementById("whisper-progress-fill");
    const errBox = document.getElementById("whisper-error-box");
    const errText = document.getElementById("whisper-error-text");
    const runBtn = document.getElementById("whisper-run-btn");
    const cancelBtn = document.getElementById("whisper-cancel-btn");
    if (!box || !statusEl || !fillEl) return false;

    const showBox = whisper.isRunning || whisper.phase === "done" || Boolean(whisper.statusText);
    box.style.display = showBox ? "flex" : "none";
    statusEl.textContent = whisper.statusText || "";
    if (detailEl) {
      detailEl.textContent = whisper.progressDetail || (whisper.phase === "downloading" ? whisper.progressPct + "%" : "");
    }
    const indet = whisper.isRunning && (whisper.phase === "decoding" || whisper.phase === "transcribing");
    fillEl.className = "progress-fill" + (indet ? " indeterminate" : "");
    if (!indet) {
      fillEl.style.width = (whisper.phase === "done" ? 100 : whisper.progressPct) + "%";
    }

    if (errBox && errText) {
      errBox.style.display = whisper.errorText ? "block" : "none";
      errText.textContent = whisper.errorText || "";
    }
    if (runBtn) {
      runBtn.style.display = whisper.isRunning ? "none" : "inline-flex";
    }
    if (cancelBtn) {
      cancelBtn.style.display = whisper.isRunning ? "inline-flex" : "none";
    }
    return true;
  }

  function renderChunksInto(container, activeCtrl) {
    if (!container) return;
    container.textContent = "";
    if (!whisperChunks.length) {
      container.style.display = "none";
      return;
    }
    container.style.display = "flex";
    container.appendChild(el("span", { class: "muted", style: "font-weight:700;", text: "Timestamped segments (tap to jump):" }));
    const isRtl = state.whisperLang === "ar" || getSelectedLang().rtl;
    whisperChunks.forEach((c) => {
      const startSec = c.timestamp && typeof c.timestamp[0] === "number" ? c.timestamp[0] : 0;
      const endSec = c.timestamp && typeof c.timestamp[1] === "number" ? c.timestamp[1] : null;
      const range = endSec !== null ? formatTimestamp(startSec) + "–" + formatTimestamp(endSec) : formatTimestamp(startSec);
      container.appendChild(el("button", {
        class: "chunk-row",
        style: "width:100%;text-align:" + (isRtl ? "right" : "left") + ";",
        onclick: () => {
          if (activeCtrl) {
            try { activeCtrl.currentTime = startSec; activeCtrl.play().catch(() => {}); } catch (_) {}
          }
        }
      }, [
        el("span", { class: "chunk-time", text: range }),
        el("span", { class: isRtl ? "rtl" : "", style: "flex:1;", text: c.text })
      ]));
    });
  }

  if (whisper) {
    whisper.onUpdate = () => {
      updateWhisperLiveUI();
    };
    whisper.onComplete = (text, chunks) => {
      whisperChunks = Array.isArray(chunks) ? chunks : [];
      if (text) {
        const targetLangId = state.whisperLang === "fr" ? "FRENCH" : (state.whisperLang === "ar" ? "DARIJA" : (state.whisperLang === "en" ? "ENGLISH" : state.selectedLangId));
        if (state.whisperLang !== "auto") {
          state.selectedLangId = targetLangId;
          saveState();
        }
        const polished = state.smartPunctuation ? window.WiwiSpeech.polishText(text, targetLangId) : text;
        draftText = polished;
        const draft = document.getElementById("speech-draft-area");
        if (draft) {
          draft.value = draftText;
          draft.className = "textarea" + (targetLangId === "DARIJA" ? " rtl" : "");
        }
        const chunksWrap = document.getElementById("whisper-chunks-box");
        const activeCtrl = document.getElementById("uploaded-audio-ctrl");
        if (chunksWrap) renderChunksInto(chunksWrap, activeCtrl);
        showToast("Audio transcribed directly!");
      } else {
        showToast("No speech detected in this audio file.");
      }
      updateWhisperLiveUI();
    };
  }

  function handleAudioFileSelected(f) {
    if (!f) return;
    if (uploadedAudioUrl) URL.revokeObjectURL(uploadedAudioUrl);
    uploadedAudioFile = f;
    uploadedAudioUrl = URL.createObjectURL(f);
    uploadedAudioName = f.name || "audio-file";
    uploadedAudioSize = f.size || 0;
    whisperChunks = [];
    if (!draftTitle) draftTitle = uploadedAudioName.replace(/\.[^.]+$/, "");
    if (whisper && !whisper.isRunning) {
      whisper.phase = "idle";
      whisper.errorText = "";
      whisper.statusText = "";
      whisper.progressPct = 0;
    }
    showToast("Loaded \"" + uploadedAudioName + "\"");
    render();
  }

  function renderSpeech() {
    const lang = getSelectedLang();
    const isRtlEditor = lang.rtl || state.whisperLang === "ar";
    const whisperModels = window.WiwiWhisper ? window.WiwiWhisper.MODELS : [];

    const draftArea = el("textarea", {
      id: "speech-draft-area",
      class: "textarea" + (isRtlEditor ? " rtl" : ""),
      placeholder: isRtlEditor ? "النص غادي يبان هنا بعد ما ترفع الأوديو أو تهضر…" : "Upload an audio file above or dictate below — your transcript appears here…",
      value: draftText,
      oninput: (e) => { draftText = e.target.value; }
    });
    draftArea.value = draftText;

    const titleInput = el("input", {
      class: "input",
      placeholder: "Note title (optional)",
      value: draftTitle,
      oninput: (e) => { draftTitle = e.target.value; }
    });
    titleInput.value = draftTitle;

    const fileInput = el("input", {
      type: "file",
      accept: "audio/*,.mp3,.wav,.m4a,.ogg,.opus,.webm,.aac,.flac,.mp4",
      style: "display:none;",
      onchange: (e) => {
        const f = e.target.files && e.target.files[0];
        handleAudioFileSelected(f);
      }
    });

    const startDirectTranscription = () => {
      if (!uploadedAudioFile) {
        fileInput.click();
        return;
      }
      if (!whisper) {
        showToast("Direct AI transcriber failed to load — refresh the page.");
        return;
      }
      whisperChunks = [];
      const cw = document.getElementById("whisper-chunks-box");
      if (cw) cw.style.display = "none";
      whisper.transcribeFile(uploadedAudioFile, {
        modelId: state.whisperModelId || "onnx-community/whisper-tiny",
        language: state.whisperLang === "auto" ? null : state.whisperLang,
        returnTimestamps: Boolean(state.whisperTimestamps),
        preferGpu: false
      });
    };

    let audioCtrl = null;
    let audioPlayerNode = null;
    if (uploadedAudioUrl) {
      audioCtrl = el("audio", {
        id: "uploaded-audio-ctrl",
        src: uploadedAudioUrl,
        controls: true,
        preload: "metadata",
        playsinline: "",
        style: "width:100%;margin-top:8px;"
      });
      audioCtrl.playbackRate = uploadedAudioSpeed;
      const speedBtns = [];
      [0.75, 1, 1.25, 1.5, 2].forEach((sp) => {
        const b = el("button", {
          class: "chip" + (uploadedAudioSpeed === sp ? " active" : ""),
          onclick: () => {
            uploadedAudioSpeed = sp;
            audioCtrl.playbackRate = sp;
            speedBtns.forEach(([val, btn]) => {
              btn.className = "chip" + (val === sp ? " active" : "");
            });
          }
        }, sp + "×");
        speedBtns.push([sp, b]);
      });

      audioPlayerNode = el("div", { class: "note-item stack", style: "margin-top:4px;" }, [
        el("div", { class: "row-between" }, [
          el("div", { style: "min-width:0;flex:1;" }, [
            el("div", { style: "font-weight:800;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;", text: uploadedAudioName }),
            uploadedAudioSize ? el("div", { class: "muted", style: "font-size:11px;", text: formatFileSize(uploadedAudioSize) }) : null
          ]),
          el("button", {
            class: "chip",
            onclick: () => {
              if (whisper && whisper.isRunning) whisper.cancel();
              audioCtrl.pause();
              URL.revokeObjectURL(uploadedAudioUrl);
              uploadedAudioUrl = null;
              uploadedAudioFile = null;
              uploadedAudioName = "";
              uploadedAudioSize = 0;
              whisperChunks = [];
              audioEl = null;
              render();
            }
          }, "Remove")
        ]),
        audioCtrl,
        el("div", { class: "wrap" }, [
          speedBtns.map(([, b]) => b),
          el("button", {
            class: "chip",
            onclick: () => {
              fileInput.click();
            }
          }, [iconSvg("upload", 14), "Replace"])
        ]),
        el("button", {
          id: "whisper-run-btn",
          class: "btn btn-tertiary btn-lg",
          style: "display:" + (whisper && whisper.isRunning ? "none" : "inline-flex") + ";",
          onclick: startDirectTranscription
        }, [iconSvg("spark"), "Transcribe Audio File"]),
        el("button", {
          id: "whisper-cancel-btn",
          class: "btn btn-outline btn-lg",
          style: "display:" + (whisper && whisper.isRunning ? "inline-flex" : "none") + ";",
          onclick: () => { if (whisper) whisper.cancel(); }
        }, [iconSvg("stop"), "Cancel Transcription"]),
        el("div", {
          id: "whisper-progress-box",
          class: "ai-progress-box",
          style: "display:" + (whisper && (whisper.isRunning || whisper.phase === "done" || whisper.statusText) ? "flex" : "none") + ";"
        }, [
          el("div", { class: "row-between" }, [
            el("strong", { id: "whisper-status-text", style: "font-size:13px;", text: whisper ? whisper.statusText : "" }),
            el("span", { id: "whisper-detail-text", class: "muted", style: "font-size:12px;", text: whisper ? (whisper.progressDetail || (whisper.phase === "downloading" ? whisper.progressPct + "%" : "")) : "" })
          ]),
          el("div", { class: "progress-track" }, [
            el("div", {
              id: "whisper-progress-fill",
              class: "progress-fill" + (whisper && whisper.isRunning && (whisper.phase === "decoding" || whisper.phase === "transcribing") ? " indeterminate" : ""),
              style: "width:" + (whisper ? (whisper.phase === "done" ? 100 : whisper.progressPct) : 0) + "%;"
            })
          ])
        ]),
        el("div", {
          id: "whisper-error-box",
          class: "card-warm",
          style: "padding:10px 12px;border-radius:14px;font-size:13px;display:" + (whisper && whisper.errorText ? "block" : "none") + ";"
        }, [
          el("span", { id: "whisper-error-text", text: whisper ? whisper.errorText : "" })
        ]),
        el("div", { class: "row-between", style: "padding-top:2px;" }, [
          el("span", { class: "muted", style: "font-size:11px;", text: "Backup mic mode (volume up):" }),
          el("button", {
            class: "chip",
            onclick: () => {
              audioCtrl.play().catch(() => {});
              if (!speech.isListening) {
                speech.start(getActiveLocale(), lang.id, state.smartPunctuation);
              }
              showToast("Playing & listening with mic!");
            }
          }, [iconSvg("mic", 14), "Play & Listen"])
        ])
      ]);
    }

    const dropzone = el("div", {
      class: "dropzone",
      role: "button",
      tabindex: "0",
      "aria-label": "Upload audio file to transcribe",
      onclick: () => fileInput.click(),
      onkeydown: (e) => { if (e.key === "Enter" || e.key === " ") { e.preventDefault(); fileInput.click(); } }
    }, [
      el("div", { class: "dropzone-icon" }, iconSvg("upload", 28)),
      el("strong", { style: "font-size:16px;", text: uploadedAudioUrl ? "Pick another audio file" : "Tap to upload an audio file" }),
      el("span", { class: "muted", style: "font-size:12px;", text: "MP3, WAV, M4A, OGG, WhatsApp Opus, WebM • Transcribes silently & stays private in your browser" })
    ]);
    dropzone.addEventListener("dragover", (e) => { e.preventDefault(); dropzone.classList.add("dragover"); });
    dropzone.addEventListener("dragleave", () => dropzone.classList.remove("dragover"));
    dropzone.addEventListener("drop", (e) => {
      e.preventDefault();
      dropzone.classList.remove("dragover");
      const f = e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files[0];
      if (f) handleAudioFileSelected(f);
    });

    const chunksBox = el("div", { id: "whisper-chunks-box", class: "stack", style: "display:none;" });
    renderChunksInto(chunksBox, audioCtrl);

    return el("div", null, [
      el("div", { class: "top-bar" }, [
        el("div", null, [
          el("h1", { style: "margin:0;font-size:25px;font-weight:800;", text: "Audio → Text" }),
          el("p", { class: "muted", text: "Direct file upload AI • English • Français • Darija" })
        ]),
        el("button", {
          class: "icon-btn",
          "aria-label": "Open Toolkit",
          onclick: () => navigateTab("home")
        }, iconSvg("home"))
      ]),

      // #1 FIRST CHOICE HERO — Direct Audio File Transcription (Whisper AI)
      el("div", { class: "card upload-hero stack" }, [
        el("div", { class: "row-between" }, [
          el("div", null, [
            el("h2", { class: "section-title", text: "Upload Audio → Text" }),
            el("p", { class: "muted", text: "Works silently on phones & desktop (no speaker loop)" })
          ]),
          el("span", { class: "badge" }, "Direct AI")
        ]),

        // Language picker for transcription
        el("div", { class: "wrap" }, [
          [["auto", "Auto-Detect"], ["en", "English"], ["fr", "Français"], ["ar", "Darija / AR"]].map(([code, label]) =>
            el("button", {
              class: "chip" + (state.whisperLang === code ? " active-green" : ""),
              onclick: () => {
                state.whisperLang = code;
                if (code === "en") state.selectedLangId = "ENGLISH";
                else if (code === "fr") state.selectedLangId = "FRENCH";
                else if (code === "ar") state.selectedLangId = "DARIJA";
                saveState();
                render();
              }
            }, label)
          )
        ]),

        // Model selector
        el("div", { class: "model-grid" }, whisperModels.map((m) =>
          el("button", {
            class: "model-btn" + (state.whisperModelId === m.id ? " active" : ""),
            onclick: () => {
              state.whisperModelId = m.id;
              saveState();
              render();
            }
          }, [
            el("strong", { text: m.label }),
            el("span", { text: m.sizeLabel })
          ])
        )),

        // Timestamps toggle
        el("div", { class: "switch-row", style: "padding:2px 0;" }, [
          el("span", { class: "muted", style: "font-size:13px;font-weight:700;", text: "Include clickable timestamps" }),
          el("button", {
            class: "switch" + (state.whisperTimestamps ? " on" : ""),
            "aria-label": "Toggle timestamps",
            onclick: () => { state.whisperTimestamps = !state.whisperTimestamps; saveState(); render(); }
          })
        ]),

        fileInput,
        !uploadedAudioUrl ? dropzone : null,
        audioPlayerNode,
        el("p", { class: "muted", style: "font-size:11px;text-align:center;", text: "First run downloads the AI model once into your browser cache. After that, audio files stay 100% on your device & work offline." })
      ]),

      // Transcript Editor (right underneath upload hero!)
      el("div", { class: "card stack" }, [
        el("div", { class: "row-between" }, [
          el("h3", { class: "card-title", text: "Transcript" }),
          el("span", { class: "muted", style: "font-size:12px;", text: getActiveLocale() })
        ]),
        titleInput,
        draftArea,
        chunksBox,
        el("div", {
          id: "speech-alts-box",
          class: "wrap",
          style: "display:" + (speech.alternatives.length ? "flex" : "none") + ";"
        }, speech.alternatives.length ? [
          el("span", { class: "muted", style: "width:100%;", text: "Alternatives (tap to swap):" }),
          ...speech.alternatives.slice(0, 3).map((alt) => el("button", {
            class: "chip",
            onclick: () => {
              draftText = alt;
              draftArea.value = alt;
            }
          }, alt))
        ] : null),
        el("div", { class: "wrap" }, [
          el("button", {
            class: "btn btn-secondary",
            onclick: () => {
              const body = draftText.trim();
              if (!body) { showToast("Transcribe an audio file or type a note first."); return; }
              const t = draftTitle.trim() || body.split(/\s+/).slice(0, 5).join(" ");
              if (editingTranscriptId) {
                state.transcripts = state.transcripts.map((n) => n.id === editingTranscriptId ? { ...n, title: t, text: body, langId: lang.id } : n);
                showToast("Note updated");
              } else {
                state.transcripts.unshift({ id: Date.now(), title: t, text: body, langId: lang.id, ts: Date.now() });
                showToast("Saved to browser storage");
              }
              draftTitle = "";
              draftText = "";
              whisperChunks = [];
              editingTranscriptId = null;
              saveState();
              render();
            }
          }, editingTranscriptId ? "Update" : "Save"),
          el("button", {
            class: "btn btn-outline",
            onclick: () => {
              draftText = window.WiwiSpeech.polishText(draftText, lang.id);
              showToast("Transcript polished");
              render();
            }
          }, [iconSvg("spark"), "Polish"]),
          el("button", {
            class: "btn btn-outline",
            onclick: () => {
              if (!draftText.trim()) { showToast("Type or dictate Darija Arabizi first."); return; }
              draftText = window.WiwiSpeech.convertArabizi(draftText);
              state.selectedLangId = "DARIJA";
              saveState();
              showToast("Converted Darija Arabizi → العربية");
              render();
            }
          }, [iconSvg("translate"), "Arabizi → AR"]),
          el("button", {
            id: "speech-read-btn",
            class: "icon-btn",
            "aria-label": speech.isSpeaking ? "Stop read aloud" : "Read note aloud",
            onclick: () => speech.toggleReadAloud(draftText, getActiveLocale())
          }, iconSvg(speech.isSpeaking ? "stop" : "volume")),
          el("button", {
            class: "icon-btn",
            "aria-label": "Copy transcript",
            onclick: () => {
              if (!draftText.trim()) return;
              navigator.clipboard.writeText(draftText).then(() => showToast("Copied to clipboard")).catch(() => showToast("Copy failed"));
            }
          }, iconSvg("copy")),
          el("button", {
            class: "icon-btn",
            "aria-label": "Download transcript",
            onclick: () => {
              if (!draftText.trim()) return;
              const blob = new Blob([draftText], { type: "text/plain;charset=utf-8" });
              const url = URL.createObjectURL(blob);
              const a = el("a", { href: url, download: (draftTitle.trim() || "wiwis-note") + ".txt" });
              document.body.appendChild(a);
              a.click();
              a.remove();
              URL.revokeObjectURL(url);
            }
          }, iconSvg("download")),
          draftText || draftTitle ? el("button", {
            class: "btn btn-outline",
            onclick: () => { draftTitle = ""; draftText = ""; whisperChunks = []; editingTranscriptId = null; render(); }
          }, "Clear") : null
        ])
      ]),

      // Live Microphone Dictation (secondary option)
      el("div", { class: "card stack" }, [
        el("div", { class: "row-between" }, [
          el("h3", { class: "card-title", text: "Live Microphone Dictation" }),
          el("span", { class: "badge " + (speech.supported ? "badge-pink" : "badge-warm") }, speech.supported ? "Mic Ready" : "Use Chrome")
        ]),
        el("div", { class: "lang-grid" }, window.WiwiSpeech.LANGUAGES.map((l) =>
          el("button", {
            class: "lang-btn" + (l.id === state.selectedLangId ? " active" : ""),
            onclick: () => {
              if (speech.isListening) speech.stop();
              state.selectedLangId = l.id;
              saveState();
              render();
            }
          }, [
            el("strong", { text: l.label }),
            el("span", { text: l.id === "DARIJA" ? state.arabicVariant : l.nativeLabel })
          ])
        )),
        state.selectedLangId === "DARIJA" ? el("div", { class: "wrap" }, [
          [["ar-MA", "Morocco"], ["ar-DZ", "Algeria"], ["ar-TN", "Tunisia"], ["ar-SA", "Standard AR"]].map(([code, name]) =>
            el("button", {
              class: "chip" + (state.arabicVariant === code ? " active-green" : ""),
              onclick: () => {
                if (speech.isListening) speech.stop();
                state.arabicVariant = code;
                saveState();
                render();
              }
            }, name + " (" + code + ")")
          )
        ]) : null,
        el("div", { class: "mic-stage" }, [
          el("div", { id: "speech-mic-ring", class: "mic-ring" + (speech.isListening ? " listening" : "") }, [
            el("button", {
              id: "speech-mic-orb",
              class: "mic-orb" + (speech.isListening ? " listening" : ""),
              "aria-label": speech.isListening ? "Stop dictation" : "Start voice-to-text",
              onclick: () => {
                if (speech.isListening) speech.stop();
                else speech.start(getActiveLocale(), lang.id, state.smartPunctuation);
              }
            }, iconSvg(speech.isListening ? "stop" : "mic"))
          ]),
          el("div", {
            id: "speech-status-text",
            style: "font-weight:700;text-align:center;color:" + (speech.isListening ? "var(--primary-accent)" : "var(--ink-muted)") + ";",
            text: speech.isListening ? "Listening in " + lang.nativeLabel + "…" : lang.hint
          }),
          el("div", {
            id: "speech-partial-box",
            class: "note-item" + (lang.rtl ? " rtl" : ""),
            style: "width:100%;background:var(--primary-soft);display:" + (speech.partialText ? "block" : "none") + ";",
            text: speech.partialText || ""
          }),
          el("div", {
            id: "speech-error-box",
            class: "card-warm",
            style: "width:100%;padding:10px 12px;border-radius:14px;font-size:13px;display:" + (speech.errorMessage ? "block" : "none") + ";"
          }, [
            el("div", { class: "row-between" }, [
              el("span", { id: "speech-error-text", text: speech.errorMessage || "" }),
              el("button", { class: "icon-btn", "aria-label": "Dismiss", onclick: () => { speech.errorMessage = ""; updateSpeechLiveUI(); } }, iconSvg("close", 16))
            ])
          ])
        ])
      ]),

      // (Duplicate Transcript Editor removed — moved right under Upload hero above)

      // Saved Notes
      (() => {
        const listWrap = el("div", { class: "stack" });
        const fillList = () => {
          listWrap.textContent = "";
          const list = state.transcripts.filter((n) => {
            const mLang = !speechFilterLang || n.langId === speechFilterLang;
            const q = speechSearch.trim().toLowerCase();
            const mQ = !q || n.title.toLowerCase().includes(q) || n.text.toLowerCase().includes(q);
            return mLang && mQ;
          });
          if (list.length === 0) {
            listWrap.appendChild(el("p", { class: "muted text-center", style: "padding:14px 0;", text: "Your transcript basket is quiet. Speak in English, French, or Moroccan Darija and save your notes." }));
            return;
          }
          list.forEach((n) => {
            const nl = window.WiwiSpeech.LANGUAGES.find((x) => x.id === n.langId) || lang;
            listWrap.appendChild(el("div", {
              class: "note-item",
              style: "cursor:pointer;",
              onclick: () => {
                editingTranscriptId = n.id;
                draftTitle = n.title;
                draftText = n.text;
                state.selectedLangId = n.langId;
                render();
                window.scrollTo({ top: 0, behavior: "smooth" });
              }
            }, [
              el("div", { class: "row-between" }, [
                el("strong", { text: n.title }),
                el("div", { class: "row" }, [
                  el("span", { class: "badge badge-pink", text: nl.badge }),
                  el("button", {
                    class: "icon-btn",
                    "aria-label": "Delete note",
                    onclick: (e) => {
                      e.stopPropagation();
                      state.transcripts = state.transcripts.filter((x) => x.id !== n.id);
                      saveState();
                      render();
                    }
                  }, iconSvg("trash", 17))
                ])
              ]),
              el("p", { class: "muted" + (nl.rtl ? " rtl" : ""), style: "margin-top:6px;", text: n.text }),
              el("div", { class: "muted", style: "font-size:11px;margin-top:6px;", text: formatRelTime(n.ts) })
            ]));
          });
        };
        fillList();
        return el("div", { class: "card stack" }, [
          el("h2", { class: "section-title", text: "Saved Notes (" + state.transcripts.length + ")" }),
          el("input", {
            class: "input",
            placeholder: "Filter saved transcripts…",
            value: speechSearch,
            oninput: (e) => { speechSearch = e.target.value; fillList(); }
          }),
          el("div", { class: "wrap" }, [
            el("button", { class: "chip" + (!speechFilterLang ? " active" : ""), onclick: () => { speechFilterLang = ""; render(); } }, "All"),
            ...window.WiwiSpeech.LANGUAGES.map((l) => el("button", {
              class: "chip" + (speechFilterLang === l.id ? " active" : ""),
              onclick: () => { speechFilterLang = speechFilterLang === l.id ? "" : l.id; render(); }
            }, l.badge))
          ]),
          listWrap
        ]);
      })()
    ]);
  }

  // ---- WATER TRACKER ----
  function renderWater() {
    const tk = todayKey();
    const todayLogs = state.waterLogs.filter((l) => l.dayKey === tk);
    const total = todayLogs.reduce((s, l) => s + l.amountMl, 0);
    const pct = Math.min(100, Math.round((total / Math.max(1, state.dailyWaterGoalMl)) * 100));

    const week = [];
    for (let i = 6; i >= 0; i--) {
      const k = todayKey(-i);
      const val = state.waterLogs.filter((l) => l.dayKey === k).reduce((s, l) => s + l.amountMl, 0);
      week.push({ label: dayShort(-i), val });
    }
    const maxVal = Math.max(state.dailyWaterGoalMl, ...week.map((w) => w.val), 500);

    return el("div", null, [
      el("div", { class: "top-bar" }, [
        el("div", null, [
          el("h1", { style: "margin:0;font-size:26px;font-weight:800;", text: "Water Bloom" }),
          el("p", { class: "muted", text: "Gentle daily hydration tracker" })
        ]),
        todayLogs.length ? el("button", {
          class: "btn btn-outline",
          onclick: () => {
            const first = todayLogs[0];
            state.waterLogs = state.waterLogs.filter((l) => l.id !== first.id);
            saveState();
            showToast("Undid " + first.amountMl + "ml");
            render();
          }
        }, "Undo") : null
      ]),
      el("div", { class: "card card-blue text-center" }, [
        el("div", { class: "big-number", text: total + " ml" }),
        el("p", { class: "muted", text: "of " + state.dailyWaterGoalMl + " ml daily goal (" + pct + "%)" }),
        el("div", { class: "progress-track", style: "margin:14px 0;" }, [
          el("div", { class: "progress-fill", style: "width:" + pct + "%;" })
        ]),
        el("div", { class: "wrap", style: "justify-content:center;" }, [
          [150, 250, 350, 500].map((ml) => el("button", { class: "btn btn-tertiary", onclick: () => logWater(ml) }, "+" + ml + " ml"))
        ])
      ]),
      el("div", { class: "card" }, [
        el("div", { class: "row-between" }, [
          el("strong", { text: "Daily Goal (ml)" }),
          el("div", { class: "row" }, [
            el("button", { class: "btn btn-outline", onclick: () => { state.dailyWaterGoalMl = Math.max(500, state.dailyWaterGoalMl - 250); saveState(); render(); } }, "-250"),
            el("strong", { text: String(state.dailyWaterGoalMl) }),
            el("button", { class: "btn btn-outline", onclick: () => { state.dailyWaterGoalMl = Math.min(6000, state.dailyWaterGoalMl + 250); saveState(); render(); } }, "+250")
          ])
        ])
      ]),
      el("div", { class: "card" }, [
        el("h3", { class: "card-title", text: "Last 7 Days" }),
        el("div", { class: "bar-chart" }, week.map((d) => el("div", { class: "bar-col" }, [
          el("div", { class: "bar-fill", style: "height:" + Math.max(6, Math.round((d.val / maxVal) * 86)) + "px;", title: d.val + " ml" }),
          el("span", { class: "bar-label", text: d.label })
        ])))
      ]),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "Today's Logs (" + todayLogs.length + ")" }),
        todayLogs.length === 0
          ? el("p", { class: "muted", text: "Tap +250 ml to log your first sip today." })
          : todayLogs.map((l) => el("div", { class: "note-item row-between" }, [
            el("strong", { text: "+" + l.amountMl + " ml" }),
            el("div", { class: "row" }, [
              el("span", { class: "muted", text: formatRelTime(l.ts) }),
              el("button", {
                class: "icon-btn",
                "aria-label": "Delete water log",
                onclick: () => { state.waterLogs = state.waterLogs.filter((x) => x.id !== l.id); saveState(); render(); }
              }, iconSvg("trash", 17))
            ])
          ]))
      ])
    ]);
  }

  // ---- SLEEP GARDEN ----
  function renderSleep() {
    const isSleeping = state.activeSleepStartMs > 0;
    const elapsedMin = isSleeping ? Math.max(1, Math.round((Date.now() - state.activeSleepStartMs) / 60000)) : 0;
    const week = [];
    for (let i = 6; i >= 0; i--) {
      const k = todayKey(-i);
      const val = state.sleepLogs.filter((l) => l.dayKey === k).reduce((s, l) => s + l.durationMinutes, 0);
      week.push({ label: dayShort(-i), val });
    }
    const maxMin = Math.max(state.sleepGoalHours * 60, ...week.map((w) => w.val), 120);

    const bedInput = el("input", { class: "input", type: "time", step: "60", value: "23:00" });
    const wakeInput = el("input", { class: "input", type: "time", step: "60", value: "07:00" });
    const qualitySel = el("select", { class: "select" }, [5, 4, 3, 2, 1].map((q) => el("option", { value: q, text: q + " / 5 stars" })));
    qualitySel.value = "4";
    const noteIn = el("input", { class: "input", placeholder: "Optional dream or rest note…" });

    return el("div", null, [
      subHeader("Sleep Garden", "1-minute precision rest tracker"),
      el("div", { class: "card card-sleep text-center" }, [
        isSleeping
          ? el("div", null, [
            el("div", { class: "big-number", text: formatDuration(elapsedMin) }),
            el("p", { class: "muted", style: "margin:6px 0 12px;", text: "Sleep timer active — sweet dreams" }),
            el("div", { class: "wrap", style: "justify-content:center;" }, [
              el("button", {
                class: "btn btn-sleep",
                onclick: () => {
                  const mins = Math.max(1, Math.round((Date.now() - state.activeSleepStartMs) / 60000));
                  state.sleepLogs.unshift({ id: Date.now(), dayKey: todayKey(), durationMinutes: mins, quality: 4, note: "Sleep session", ts: Date.now() });
                  state.activeSleepStartMs = 0;
                  saveState();
                  showToast("Logged " + formatDuration(mins) + " of sleep");
                  render();
                }
              }, "Wake Up & Save"),
              el("button", {
                class: "btn btn-outline",
                onclick: () => { state.activeSleepStartMs = 0; saveState(); render(); }
              }, "Cancel")
            ])
          ])
          : el("div", null, [
            el("p", { class: "muted", style: "margin-bottom:10px;", text: "Goal: " + state.sleepGoalHours + " hours per night" }),
            el("button", {
              class: "btn btn-sleep",
              onclick: () => {
                state.activeSleepStartMs = Date.now();
                saveState();
                showToast("Sleep timer started");
                render();
              }
            }, [iconSvg("moon"), "Start Sleeping Now"])
          ])
      ]),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "Log Sleep Manually (1-min step)" }),
        el("div", { class: "two-col" }, [
          el("label", null, [el("span", { class: "muted", text: "Bedtime" }), bedInput]),
          el("label", null, [el("span", { class: "muted", text: "Wake time" }), wakeInput])
        ]),
        qualitySel,
        noteIn,
        el("button", {
          class: "btn btn-sleep",
          onclick: () => {
            const [bh, bm] = (bedInput.value || "23:00").split(":").map(Number);
            const [wh, wm] = (wakeInput.value || "07:00").split(":").map(Number);
            let mins = (wh * 60 + wm) - (bh * 60 + bm);
            if (mins <= 0) mins += 1440;
            mins = Math.max(1, mins);
            state.sleepLogs.unshift({ id: Date.now(), dayKey: todayKey(), durationMinutes: mins, quality: Number(qualitySel.value) || 4, note: noteIn.value.trim(), ts: Date.now() });
            saveState();
            showToast("Logged " + formatDuration(mins));
            render();
          }
        }, "Save Sleep Entry")
      ]),
      el("div", { class: "card" }, [
        el("h3", { class: "card-title", text: "Last 7 Nights" }),
        el("div", { class: "bar-chart" }, week.map((d) => el("div", { class: "bar-col" }, [
          el("div", { class: "bar-fill sleep", style: "height:" + Math.max(6, Math.round((d.val / maxMin) * 86)) + "px;", title: formatDuration(d.val) }),
          el("span", { class: "bar-label", text: d.label })
        ])))
      ]),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "Sleep History (" + state.sleepLogs.length + ")" }),
        state.sleepLogs.length === 0
          ? el("p", { class: "muted", text: "No sleep entries yet." })
          : state.sleepLogs.map((l) => el("div", { class: "note-item row-between" }, [
            el("div", null, [
              el("strong", { text: formatDuration(l.durationMinutes) + " • " + l.quality + "/5 ★" }),
              el("div", { class: "muted", text: l.note || formatRelTime(l.ts) })
            ]),
            el("button", {
              class: "icon-btn",
              "aria-label": "Delete sleep entry",
              onclick: () => { state.sleepLogs = state.sleepLogs.filter((x) => x.id !== l.id); saveState(); render(); }
            }, iconSvg("trash", 17))
          ]))
      ])
    ]);
  }

  // ---- AMBIENT SOUNDS ----
  let waveAnimId = null;
  function startWaveLoop(canvas) {
    if (waveAnimId) cancelAnimationFrame(waveAnimId);
    let phase = 0;
    const draw = () => {
      if (!canvas.isConnected) return;
      const ctx = canvas.getContext("2d");
      const w = canvas.width = canvas.clientWidth * (window.devicePixelRatio || 1);
      const h = canvas.height = canvas.clientHeight * (window.devicePixelRatio || 1);
      ctx.clearRect(0, 0, w, h);
      const mid = h / 2;
      const ampScale = ambient.isPlaying ? (0.35 + ambient.masterVolume * 0.65) : 0.16;
      const colors = ["#7EB2CA", "#EEA6B9", "#93B652"];
      colors.forEach((col, idx) => {
        ctx.beginPath();
        ctx.strokeStyle = col;
        ctx.lineWidth = 3 * (window.devicePixelRatio || 1);
        ctx.lineCap = "round";
        const freq = 2 + idx * 0.8;
        const amp = h * (0.28 - idx * 0.05) * ampScale;
        for (let i = 0; i <= 64; i++) {
          const norm = i / 64;
          const x = w * norm;
          const env = Math.sin(norm * Math.PI);
          const y = mid + Math.sin(norm * freq * Math.PI * 2 + phase * (idx % 2 === 0 ? 1 : -1) + idx) * amp * env;
          if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
        }
        ctx.stroke();
      });
      phase += ambient.isPlaying ? 0.04 : 0.012;
      waveAnimId = requestAnimationFrame(draw);
    };
    draw();
  }

  function renderSounds() {
    const canvas = el("canvas", { class: "wave-canvas" });
    setTimeout(() => startWaveLoop(canvas), 20);

    return el("div", null, [
      subHeader("Ambient Sounds", "Live synthesized nature & focus audio", el("span", { class: "badge badge-sounds", text: "Offline" })),
      el("div", { class: "card " + (ambient.isPlaying ? "card-sounds" : "") }, [
        el("div", { class: "row-between", style: "margin-bottom:12px;" }, [
          el("div", null, [
            el("div", { class: "muted", text: ambient.isPlaying ? "Playing Now" : "Ready to Relax" }),
            el("h2", { class: "section-title", "data-ambient-summary": "1", text: ambient.getSummary() })
          ]),
          el("button", {
            class: "btn " + (ambient.isPlaying ? "btn-primary" : "btn-sounds"),
            style: "border-radius:50%;width:58px;height:58px;padding:0;",
            "aria-label": ambient.isPlaying ? "Pause" : "Play",
            onclick: () => { ambient.togglePlayPause(); render(); }
          }, iconSvg(ambient.isPlaying ? "pause" : "play", 26))
        ]),
        canvas,
        el("div", { class: "row-between", style: "margin-top:12px;" }, [
          el("strong", { text: "Master Volume" }),
          el("span", { class: "muted", text: Math.round(ambient.masterVolume * 100) + "%" })
        ]),
        el("input", {
          type: "range", min: "0", max: "1", step: "0.01", class: "slider",
          value: ambient.masterVolume,
          oninput: (e) => { ambient.setMasterVolume(e.target.value); e.target.previousSibling.lastChild.textContent = Math.round(e.target.value * 100) + "%"; }
        })
      ]),
      el("div", { class: "card" }, [
        el("h3", { class: "card-title", style: "margin-bottom:10px;", text: "Cozy Mixes" }),
        el("div", { class: "two-col" }, window.WiwiAmbient.PRESETS.map((p) =>
          el("button", {
            class: "preset-btn" + (ambient.activePresetId === p.id ? " active" : ""),
            onclick: () => { ambient.applyPreset(p); showToast("Playing " + p.title); render(); }
          }, [
            iconSvg("sounds", 20),
            el("div", null, [
              el("div", { style: "font-weight:800;font-size:14px;", text: p.title }),
              el("div", { class: "muted", style: "font-size:11px;", text: p.subtitle })
            ])
          ])
        ))
      ]),
      el("div", { class: "card stack" }, [
        el("div", { class: "row-between" }, [
          el("h3", { class: "card-title", text: "Layer Mixer" }),
          ambient.getActiveCount() ? el("button", { class: "chip", onclick: () => { ambient.clearAll(); render(); } }, "Reset") : null
        ]),
        window.WiwiAmbient.LAYERS.map((layer) => {
          const val = ambient.levels[layer.id] || 0;
          const isOn = val > 0.01;
          const pctLabel = el("span", { class: "badge badge-sounds", text: isOn ? Math.round(val * 100) + "%" : "Off" });
          const iconMap = { rain: "drop", wind: "breathe", stream: "wave", fire: "fire", crickets: "moon", brown: "petal" };
          return el("div", { class: "layer-card" + (isOn ? " on" : "") }, [
            el("div", { class: "row-between", style: "cursor:pointer;", onclick: () => { ambient.toggleLayer(layer.id); render(); } }, [
              el("div", { class: "row" }, [
                el("div", { style: "width:40px;height:40px;border-radius:12px;background:var(--card-solid);display:flex;align-items:center;justify-content:center;color:var(--sounds-accent);" }, iconSvg(iconMap[layer.id] || "sounds", 20)),
                el("div", null, [
                  el("div", { style: "font-weight:800;", text: layer.title }),
                  el("div", { class: "muted", style: "font-size:12px;", text: layer.subtitle })
                ])
              ]),
              pctLabel
            ]),
            el("input", {
              type: "range", min: "0", max: "1", step: "0.01", class: "slider", style: "margin-top:8px;",
              value: val,
              oninput: (e) => {
                const v = Number(e.target.value);
                ambient.setLayerVolume(layer.id, v);
                pctLabel.textContent = v > 0.01 ? Math.round(v * 100) + "%" : "Off";
              }
            })
          ]);
        })
      ]),
      el("div", { class: "card stack" }, [
        el("div", { class: "row-between" }, [
          el("div", null, [
            el("h3", { class: "card-title", text: "Fade-Out Timer" }),
            el("p", { "data-ambient-timer": "1", class: "muted", text: ambient.timerMinutesTotal > 0 ? "Stops in " + formatMMSS(ambient.timerSecondsRemaining) : "Continuous playback until paused" })
          ]),
          ambient.timerMinutesTotal > 0 ? el("div", { class: "row" }, [
            el("button", { class: "chip", onclick: () => { ambient.setSleepTimerMinutes(Math.max(1, ambient.timerMinutesTotal - 1)); render(); } }, "-1m"),
            el("button", { class: "chip", onclick: () => { ambient.setSleepTimerMinutes(Math.min(180, ambient.timerMinutesTotal + 1)); render(); } }, "+1m")
          ]) : null
        ]),
        el("div", { class: "wrap" }, [[0, "Off"], [1, "1m"], [5, "5m"], [15, "15m"], [30, "30m"], [60, "60m"]].map(([m, label]) =>
          el("button", {
            class: "chip" + (ambient.timerMinutesTotal === m ? " active-warm" : ""),
            onclick: () => { ambient.setSleepTimerMinutes(m); render(); }
          }, label)
        ))
      ])
    ]);
  }

  // ---- REMINDERS ----
  function renderReminders() {
    const titleIn = el("input", { class: "input", placeholder: "Reminder title (e.g. Tea break)" });
    const timeIn = el("input", { class: "input", type: "time", step: "60", value: "10:30" });
    return el("div", null, [
      el("div", { class: "top-bar" }, [
        el("div", null, [
          el("h1", { style: "margin:0;font-size:26px;font-weight:800;", text: "Gentle Chimes" }),
          el("p", { class: "muted", text: "Soft browser & audio reminders" })
        ]),
        el("button", {
          class: "btn btn-outline",
          onclick: () => {
            ambient.playChime();
            if ("Notification" in window && Notification.permission === "default") {
              Notification.requestPermission().catch(() => {});
            }
            showToast("Gentle chime played!");
          }
        }, [iconSvg("bell"), "Test Chime"])
      ]),
      el("div", { class: "card stack" }, [
        el("div", { class: "switch-row" }, [
          el("div", null, [
            el("strong", { text: "Repeating Water Chime" }),
            el("p", { class: "muted", text: "Every " + state.waterReminderIntervalMin + " minute(s) while this tab is open" })
          ]),
          el("button", {
            class: "switch" + (state.waterReminderEnabled ? " on" : ""),
            "aria-label": "Toggle water reminder",
            onclick: () => {
              state.waterReminderEnabled = !state.waterReminderEnabled;
              state.lastWaterReminderFiredMs = Date.now();
              if (state.waterReminderEnabled && "Notification" in window && Notification.permission === "default") {
                Notification.requestPermission().catch(() => {});
              }
              saveState();
              render();
            }
          })
        ]),
        el("div", { class: "wrap" }, [1, 15, 30, 60, 90, 120].map((m) => el("button", {
          class: "chip" + (state.waterReminderIntervalMin === m ? " active-warm" : ""),
          onclick: () => { state.waterReminderIntervalMin = m; saveState(); render(); }
        }, m + "m")))
      ]),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "Add Custom Reminder (1-min step)" }),
        titleIn,
        timeIn,
        el("button", {
          class: "btn btn-warm",
          onclick: () => {
            if (!titleIn.value.trim()) { showToast("Enter a reminder title."); return; }
            state.reminders.unshift({ id: Date.now(), title: titleIn.value.trim(), time: timeIn.value || "10:30", enabled: true });
            saveState();
            showToast("Reminder saved");
            render();
          }
        }, "Add Reminder")
      ]),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "Your Reminders (" + state.reminders.length + ")" }),
        state.reminders.length === 0
          ? el("p", { class: "muted", text: "No custom reminders yet." })
          : state.reminders.map((r) => el("div", { class: "note-item row-between" }, [
            el("div", null, [
              el("strong", { text: r.title }),
              el("div", { class: "muted", text: "Daily at " + r.time })
            ]),
            el("div", { class: "row" }, [
              el("button", {
                class: "switch" + (r.enabled ? " on" : ""),
                "aria-label": "Toggle reminder",
                onclick: () => { r.enabled = !r.enabled; saveState(); render(); }
              }),
              el("button", {
                class: "icon-btn",
                "aria-label": "Delete reminder",
                onclick: () => { state.reminders = state.reminders.filter((x) => x.id !== r.id); saveState(); render(); }
              }, iconSvg("trash", 17))
            ])
          ]))
      ])
    ]);
  }

  // ---- THEMES & BUBBLE ----
  function renderThemes() {
    const bp = BUBBLE_COLORS.find((c) => c.id === state.bubble.paletteId) || BUBBLE_COLORS[0];
    return el("div", null, [
      subHeader("Themes & Bubble", "Custom wallpapers, colors & bubble tools"),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "App Themes & Backgrounds" }),
        THEMES.map((t) => el("button", {
          class: "theme-row" + (state.theme === t.id ? " active" : ""),
          onclick: () => { state.theme = t.id; applyTheme(); saveState(); showToast("Theme: " + t.name); render(); }
        }, [
          el("div", { class: "theme-thumb", style: "background:" + t.bg + ";border-color:" + t.swatch + ";box-shadow:inset 0 0 0 12px " + t.swatch + "55;" }),
          el("div", { style: "flex:1;" }, [
            el("div", { style: "font-weight:800;", text: t.name }),
            el("div", { class: "muted", text: t.subtitle })
          ]),
          state.theme === t.id ? iconSvg("check", 22) : null
        ]))
      ]),
      el("div", { class: "card stack" }, [
        el("h3", { class: "card-title", text: "Tools in Bubble (" + state.bubble.tools.length + ")" }),
        el("p", { class: "muted", text: "Choose which shortcuts pop out of your 3D bubble" }),
        el("div", { class: "wrap" }, BUBBLE_TOOLS.map((tool) => {
          const on = state.bubble.tools.includes(tool.id);
          return el("button", {
            class: "chip" + (on ? " active-green" : ""),
            onclick: () => {
              if (on) {
                if (state.bubble.tools.length > 1) state.bubble.tools = state.bubble.tools.filter((id) => id !== tool.id);
              } else {
                state.bubble.tools = BUBBLE_TOOLS.map((x) => x.id).filter((id) => state.bubble.tools.includes(id) || id === tool.id);
              }
              saveState();
              render();
            }
          }, [iconSvg(tool.icon, 16), tool.short]);
        }))
      ]),
      el("div", { class: "card stack" }, [
        el("div", { class: "switch-row" }, [
          el("div", null, [
            el("strong", { text: "3D Floating Bubble" }),
            el("p", { class: "muted", text: "Draggable across all pages" })
          ]),
          el("button", {
            class: "switch" + (state.showBubble ? " on" : ""),
            "aria-label": "Toggle 3D bubble",
            onclick: () => { state.showBubble = !state.showBubble; saveState(); render(); }
          })
        ]),
        (() => {
          const previewOrb = el("div", {
            class: "sphere-3d" + (state.bubble.bob ? " bob" : ""),
            style: "width:" + state.bubble.sizePx + "px;height:" + state.bubble.sizePx + "px;opacity:" + state.bubble.opacity + ";background:radial-gradient(circle at 30% 26%, #fff, " + bp.main + " 58%, " + bp.sec + " 100%);"
          }, iconSvg(state.bubble.iconId, Math.round(state.bubble.sizePx * 0.42)));
          const sizeLbl = el("span", { class: "muted", text: state.bubble.sizePx + "px" });
          const opLbl = el("span", { class: "muted", text: Math.round(state.bubble.opacity * 100) + "%" });
          const updatePreview = () => {
            previewOrb.style.width = state.bubble.sizePx + "px";
            previewOrb.style.height = state.bubble.sizePx + "px";
            previewOrb.style.opacity = String(state.bubble.opacity);
            previewOrb.textContent = "";
            previewOrb.appendChild(iconSvg(state.bubble.iconId, Math.round(state.bubble.sizePx * 0.42)));
            sizeLbl.textContent = state.bubble.sizePx + "px";
            opLbl.textContent = Math.round(state.bubble.opacity * 100) + "%";
            renderBubble();
          };
          return el("div", { class: "stack" }, [
            el("div", { class: "note-item", style: "height:120px;display:flex;align-items:center;justify-content:center;" }, previewOrb),
            el("strong", { text: "Color" }),
            el("div", { class: "wrap" }, BUBBLE_COLORS.map((c) => el("button", {
              class: "chip" + (state.bubble.paletteId === c.id ? " active" : ""),
              onclick: () => { state.bubble.paletteId = c.id; saveState(); render(); }
            }, c.label))),
            el("strong", { text: "Center Charm" }),
            el("div", { class: "wrap" }, BUBBLE_ICONS.map((ic) => el("button", {
              class: "chip" + (state.bubble.iconId === ic.id ? " active" : ""),
              onclick: () => { state.bubble.iconId = ic.id; saveState(); render(); }
            }, [iconSvg(ic.id, 15), ic.label]))),
            el("div", { class: "row-between" }, [el("strong", { text: "Size" }), sizeLbl]),
            el("input", { type: "range", min: "48", max: "88", class: "slider", value: state.bubble.sizePx, oninput: (e) => { state.bubble.sizePx = Number(e.target.value); updatePreview(); }, onchange: saveState }),
            el("div", { class: "row-between" }, [el("strong", { text: "Opacity" }), opLbl]),
            el("input", { type: "range", min: "0.55", max: "1", step: "0.01", class: "slider", value: state.bubble.opacity, oninput: (e) => { state.bubble.opacity = Number(e.target.value); updatePreview(); }, onchange: saveState })
          ]);
        })(),
        el("div", { class: "switch-row" }, [
          el("span", { text: "Gentle float animation" }),
          el("button", { class: "switch" + (state.bubble.bob ? " on" : ""), onclick: () => { state.bubble.bob = !state.bubble.bob; saveState(); render(); } })
        ]),
        el("div", { class: "switch-row" }, [
          el("span", { text: "Snap to screen edge" }),
          el("button", { class: "switch" + (state.bubble.edgeSnap ? " on" : ""), onclick: () => { state.bubble.edgeSnap = !state.bubble.edgeSnap; saveState(); render(); } })
        ])
      ])
    ]);
  }

  // ---- MINI TOOLS ----
  function ambientQuickPill() {
    return el("div", { class: "card " + (ambient.isPlaying ? "card-sounds" : ""), style: "cursor:pointer;", onclick: () => openSub("sounds") }, [
      el("div", { class: "row-between" }, [
        el("div", { class: "row" }, [
          iconSvg("sounds", 20),
          el("div", null, [
            el("div", { style: "font-weight:800;font-size:14px;", text: ambient.isPlaying ? "Soundscape playing" : "Add ambient sound" }),
            el("div", { "data-ambient-summary": "1", class: "muted", style: "font-size:12px;", text: ambient.getSummary() })
          ])
        ]),
        el("button", {
          class: "icon-btn",
          "aria-label": ambient.isPlaying ? "Pause ambient sound" : "Play ambient sound",
          onclick: (e) => { e.stopPropagation(); ambient.togglePlayPause(); render(); }
        }, iconSvg(ambient.isPlaying ? "pause" : "play", 18))
      ])
    ]);
  }

  function renderTimer() {
    return el("div", null, [
      subHeader("Tea & Focus Timer", "1-minute minimum gentle countdown"),
      el("div", { class: "card text-center" }, [
        el("div", { class: "big-number", text: formatMMSS(teaRemSec) }),
        el("p", { class: "muted", style: "margin:4px 0 14px;", text: teaLabel }),
        el("div", { class: "wrap", style: "justify-content:center;margin-bottom:12px;" }, [
          el("button", {
            class: "btn btn-secondary",
            onclick: () => {
              if (teaRunning) {
                teaRunning = false;
                clearInterval(teaInterval);
              } else {
                if (teaRemSec === 0) teaRemSec = teaTotalSec;
                teaRunning = true;
                teaInterval = setInterval(() => {
                  teaRemSec = Math.max(0, teaRemSec - 1);
                  if (teaRemSec === 0) {
                    teaRunning = false;
                    clearInterval(teaInterval);
                    ambient.playChime();
                    showToast(teaLabel + " finished!");
                  }
                  if (activeSub === "timer") render();
                }, 1000);
              }
              render();
            }
          }, [iconSvg(teaRunning ? "pause" : "play"), teaRunning ? "Pause" : "Start"]),
          el("button", {
            class: "btn btn-outline",
            onclick: () => { teaRunning = false; clearInterval(teaInterval); teaRemSec = teaTotalSec; render(); }
          }, [iconSvg("reset"), "Reset"])
        ]),
        el("div", { class: "row", style: "justify-content:center;" }, [
          el("button", { class: "btn btn-outline", onclick: () => { teaRunning = false; clearInterval(teaInterval); const m = Math.max(1, Math.floor(teaTotalSec / 60) - 1); teaTotalSec = teaRemSec = m * 60; teaLabel = "Custom"; render(); } }, "-1m"),
          el("strong", { text: Math.floor(teaTotalSec / 60) + " min" }),
          el("button", { class: "btn btn-outline", onclick: () => { teaRunning = false; clearInterval(teaInterval); const m = Math.min(180, Math.floor(teaTotalSec / 60) + 1); teaTotalSec = teaRemSec = m * 60; teaLabel = "Custom"; render(); } }, "+1m")
        ])
      ]),
      el("div", { class: "card wrap" }, [
        [["Quick", 1], ["Mint Tea", 3], ["Steep", 5], ["Stretch", 10], ["Focus", 25], ["Deep Work", 45]].map(([label, m]) =>
          el("button", {
            class: "chip" + (teaLabel === label ? " active-green" : ""),
            onclick: () => { teaRunning = false; clearInterval(teaInterval); teaLabel = label; teaTotalSec = teaRemSec = m * 60; render(); }
          }, label + " (" + m + "m)")
        )
      ]),
      ambientQuickPill()
    ]);
  }

  function renderChecklist() {
    const inp = el("input", { class: "input", placeholder: "Add an item…" });
    return el("div", null, [
      subHeader("Quick Checklist", "Saved automatically in your browser"),
      el("div", { class: "card row" }, [
        inp,
        el("button", {
          class: "btn btn-primary",
          onclick: () => {
            if (!inp.value.trim()) return;
            state.checklist.unshift({ id: Date.now(), text: inp.value.trim(), done: false });
            saveState();
            render();
          }
        }, iconSvg("plus"))
      ]),
      el("div", { class: "card stack" }, [
        state.checklist.length === 0
          ? el("p", { class: "muted", text: "Nothing on your list yet." })
          : state.checklist.map((item) => el("div", { class: "note-item row-between", style: "cursor:pointer;", onclick: () => { item.done = !item.done; saveState(); render(); } }, [
            el("div", { class: "row" }, [
              iconSvg(item.done ? "check" : "circle", 20),
              el("span", { class: item.done ? "strike" : "", text: item.text })
            ]),
            el("button", {
              class: "icon-btn",
              "aria-label": "Delete item",
              onclick: (e) => { e.stopPropagation(); state.checklist = state.checklist.filter((x) => x.id !== item.id); saveState(); render(); }
            }, iconSvg("trash", 17))
          ]))
      ])
    ]);
  }

  function renderMood() {
    const choices = ["Happy", "Calm", "Cozy", "Focused", "Sleepy", "Low"];
    let picked = "Calm";
    const noteIn = el("textarea", { class: "textarea", style: "min-height:80px;", placeholder: "One thing I'm grateful for…" });
    const chipsWrap = el("div", { class: "wrap" });
    const drawChips = () => {
      chipsWrap.textContent = "";
      choices.forEach((c) => chipsWrap.appendChild(el("button", {
        class: "chip" + (picked === c ? " active" : ""),
        onclick: () => { picked = c; drawChips(); }
      }, c)));
    };
    drawChips();

    return el("div", null, [
      subHeader("Mood & Gratitude", "Cozy daily check-in"),
      el("div", { class: "card stack" }, [
        chipsWrap,
        noteIn,
        el("button", {
          class: "btn btn-primary",
          onclick: () => {
            state.moods.unshift({ id: Date.now(), mood: picked, note: noteIn.value.trim(), ts: Date.now() });
            saveState();
            showToast("Check-in saved");
            render();
          }
        }, "Save Check-In")
      ]),
      el("div", { class: "card stack" }, state.moods.length === 0
        ? el("p", { class: "muted", text: "No check-ins yet." })
        : state.moods.map((m) => el("div", { class: "note-item row-between" }, [
          el("div", null, [
            el("strong", { text: m.mood }),
            m.note ? el("div", { class: "muted", text: m.note }) : null,
            el("div", { class: "muted", style: "font-size:11px;", text: formatRelTime(m.ts) })
          ]),
          el("button", {
            class: "icon-btn",
            onclick: () => { state.moods = state.moods.filter((x) => x.id !== m.id); saveState(); render(); }
          }, iconSvg("trash", 17))
        ])))
    ]);
  }

  function renderBreathe() {
    const expand = breatheRunning && (breatheStep === 0 || breatheStep === 1);
    return el("div", null, [
      subHeader("Box Breathe", "Centered 4-4-4-4 calming pacer"),
      el("div", { class: "breathe-wrap" }, [
        el("div", { class: "card", style: "width:100%;padding:28px;" }, [
          el("div", { class: "breathe-orb-stage" }, [
            el("div", { class: "breathe-orb" + (expand ? " expand" : "") }, iconSvg("petal", 36))
          ]),
          el("h2", { class: "section-title", style: "font-size:26px;", text: breatheRunning ? BREATHE_STEPS[breatheStep] : "Tap Start to begin" }),
          el("p", { class: "muted", style: "margin:6px 0 18px;", text: "Completed cycles: " + breatheCycles }),
          el("button", {
            class: "btn btn-tertiary",
            onclick: () => {
              if (breatheRunning) {
                breatheRunning = false;
                clearInterval(breatheInterval);
              } else {
                breatheRunning = true;
                breatheStep = 0;
                breatheInterval = setInterval(() => {
                  breatheStep = (breatheStep + 1) % 4;
                  if (breatheStep === 0) breatheCycles += 1;
                  if (activeSub === "breathe") render();
                }, 4000);
              }
              render();
            }
          }, breatheRunning ? "Pause" : "Start Breathing")
        ]),
        el("div", { style: "width:100%;margin-top:6px;" }, ambientQuickPill())
      ])
    ]);
  }

  function renderSplit() {
    const eachEl = el("div", { class: "big-number" });
    const subEl = el("p", { class: "muted" });
    const recalc = () => {
      const bill = parseFloat(splitBill) || 0;
      const tip = bill * (splitTip / 100);
      const total = bill + tip;
      const each = splitPeople > 0 ? total / splitPeople : total;
      eachEl.textContent = each.toFixed(2);
      subEl.textContent = "Tip: " + tip.toFixed(2) + " • Total: " + total.toFixed(2);
    };
    recalc();
    return el("div", null, [
      subHeader("Split & Tip", "Quick café bill splitter"),
      el("div", { class: "card stack" }, [
        el("label", null, [el("span", { class: "muted", text: "Total bill" }), el("input", { class: "input", type: "number", value: splitBill, oninput: (e) => { splitBill = e.target.value; recalc(); } })]),
        el("div", { class: "wrap" }, [0, 5, 10, 15, 20].map((p) => el("button", { class: "chip" + (splitTip === p ? " active" : ""), onclick: () => { splitTip = p; render(); } }, p + "%"))),
        el("div", { class: "row-between" }, [
          el("strong", { text: "People" }),
          el("div", { class: "row" }, [
            el("button", { class: "btn btn-outline", onclick: () => { splitPeople = Math.max(1, splitPeople - 1); render(); } }, "-"),
            el("strong", { text: String(splitPeople) }),
            el("button", { class: "btn btn-outline", onclick: () => { splitPeople = Math.min(20, splitPeople + 1); render(); } }, "+")
          ])
        ])
      ]),
      el("div", { class: "card card-warm text-center" }, [
        el("span", { class: "muted", text: "Per Person" }),
        eachEl,
        subEl
      ])
    ]);
  }

  function renderUnits() {
    const resEl = el("div", { class: "big-number" });
    const subEl = el("p", { class: "muted" });
    const recalc = () => {
      const v = parseFloat(unitVal) || 0;
      let from = "ml", to = "cups", res = v / 240;
      if (unitMode === "ml") { if (unitRev) { from = "cups"; to = "ml"; res = v * 240; } }
      else if (unitMode === "c") { from = unitRev ? "°F" : "°C"; to = unitRev ? "°C" : "°F"; res = unitRev ? (v - 32) * 5 / 9 : v * 9 / 5 + 32; }
      else if (unitMode === "km") { from = unitRev ? "mi" : "km"; to = unitRev ? "km" : "mi"; res = unitRev ? v / 0.621371 : v * 0.621371; }
      else { from = unitRev ? "lb" : "kg"; to = unitRev ? "kg" : "lb"; res = unitRev ? v / 2.20462 : v * 2.20462; }
      resEl.textContent = res.toFixed(2) + " " + to;
      subEl.textContent = (unitVal || "0") + " " + from + " = " + res.toFixed(2) + " " + to;
    };
    recalc();

    return el("div", null, [
      subHeader("Unit Converter", "Everyday quick conversions"),
      el("div", { class: "card stack" }, [
        el("div", { class: "wrap" }, [["ml", "ml ↔ cups"], ["c", "°C ↔ °F"], ["km", "km ↔ mi"], ["kg", "kg ↔ lb"]].map(([id, label]) =>
          el("button", { class: "chip" + (unitMode === id ? " active" : ""), onclick: () => { unitMode = id; unitRev = false; render(); } }, label)
        )),
        el("div", { class: "row" }, [
          el("input", { class: "input", type: "number", value: unitVal, oninput: (e) => { unitVal = e.target.value; recalc(); } }),
          el("button", { class: "icon-btn", "aria-label": "Swap units", onclick: () => { unitRev = !unitRev; render(); } }, iconSvg("units"))
        ])
      ]),
      el("div", { class: "card card-blue text-center" }, [
        el("span", { class: "muted", text: "Result" }),
        resEl,
        subEl
      ])
    ]);
  }

  // ---- MODALS ----
  function openModal(content) {
    const root = document.getElementById("modal-root");
    root.textContent = "";
    const backdrop = el("div", { class: "modal-backdrop", onclick: (e) => { if (e.target === backdrop) closeModal(); } }, [
      el("div", { class: "modal-card" }, content)
    ]);
    root.appendChild(backdrop);
  }
  function closeModal() {
    document.getElementById("modal-root").textContent = "";
  }

  function openAddSlotModal() {
    const tIn = el("input", { class: "input", placeholder: "Tool name (e.g. Grocery List)" });
    const dIn = el("input", { class: "input", placeholder: "What will it do?" });
    const nIn = el("textarea", { class: "textarea", style: "min-height:80px;", placeholder: "Quick note (optional)" });
    openModal(el("div", { class: "stack" }, [
      el("h2", { class: "section-title", text: "Add Toolkit Slot" }),
      tIn, dIn, nIn,
      el("div", { class: "row", style: "justify-content:flex-end;" }, [
        el("button", { class: "btn btn-outline", onclick: closeModal }, "Cancel"),
        el("button", {
          class: "btn btn-secondary",
          onclick: () => {
            if (!tIn.value.trim()) return;
            state.slots.unshift({ id: Date.now(), title: tIn.value.trim(), description: dIn.value.trim() || "Custom slot", note: nIn.value.trim() });
            saveState();
            closeModal();
            render();
          }
        }, "Add Slot")
      ])
    ]));
  }

  function openEditSlotModal(slot) {
    const nIn = el("textarea", { class: "textarea", style: "min-height:100px;", value: slot.note });
    nIn.value = slot.note || "";
    openModal(el("div", { class: "stack" }, [
      el("h2", { class: "section-title", text: slot.title }),
      el("p", { class: "muted", text: slot.description }),
      nIn,
      el("div", { class: "row", style: "justify-content:flex-end;" }, [
        el("button", { class: "btn btn-outline", onclick: closeModal }, "Close"),
        el("button", {
          class: "btn btn-secondary",
          onclick: () => { slot.note = nIn.value; saveState(); closeModal(); render(); }
        }, "Save Note")
      ])
    ]));
  }

  // ---- FLOATING 3D BUBBLE ----
  function renderBubble() {
    const root = document.getElementById("bubble-root");
    root.textContent = "";
    if (!state.showBubble) return;

    const bp = BUBBLE_COLORS.find((c) => c.id === state.bubble.paletteId) || BUBBLE_COLORS[0];
    const sz = state.bubble.sizePx;
    const defaultX = window.innerWidth - sz - 14;
    const defaultY = Math.max(80, window.innerHeight - sz - 104);
    const bx = state.bubble.x !== null ? Math.min(Math.max(8, state.bubble.x), window.innerWidth - sz - 8) : defaultX;
    const by = state.bubble.y !== null ? Math.min(Math.max(60, state.bubble.y), window.innerHeight - sz - 24) : defaultY;
    const onLeft = bx < window.innerWidth / 2;

    const anchor = el("div", {
      class: "bubble-anchor" + (onLeft ? " left" : ""),
      style: "left:" + bx + "px;top:" + by + "px;"
    });

    if (bubbleExpanded) {
      const menu = el("div", { class: "bubble-menu" });
      state.bubble.tools.forEach((tid) => {
        const tool = BUBBLE_TOOLS.find((t) => t.id === tid);
        if (!tool) return;
        const label = tool.id === "water" ? "+250ml (" + todayWaterTotal() + "/" + state.dailyWaterGoalMl + ")" : tool.label;
        menu.appendChild(el("button", {
          class: "bubble-action",
          onclick: () => {
            bubbleExpanded = false;
            if (tool.id === "water") logWater(250);
            else if (tool.id === "voice" || tool.id === "reminders") navigateTab(tool.id);
            else if (tool.id === "add_slot") openAddSlotModal();
            else openSub(tool.id);
          }
        }, [
          el("span", { class: "bubble-pill", text: label }),
          el("div", {
            class: "sphere-3d",
            style: "width:44px;height:44px;opacity:" + state.bubble.opacity + ";background:radial-gradient(circle at 30% 26%, #fff, " + tool.bg + " 68%, #fff 100%);"
          }, iconSvg(tool.icon, 18))
        ]));
      });
      anchor.appendChild(menu);
    }

    const orb = el("button", {
      class: "sphere-3d" + (state.bubble.bob && !bubbleExpanded ? " bob" : ""),
      "aria-label": bubbleExpanded ? "Close 3D bubble menu" : "Open 3D bubble menu",
      style: "width:" + sz + "px;height:" + sz + "px;opacity:" + state.bubble.opacity + ";background:radial-gradient(circle at 30% 26%, #fff, " + bp.main + " 58%, " + bp.sec + " 100%);"
    }, iconSvg(bubbleExpanded ? "close" : state.bubble.iconId, Math.round(sz * 0.42)));

    // Drag & click handling
    let dragging = false, moved = false, startX = 0, startY = 0, origX = bx, origY = by;
    orb.addEventListener("pointerdown", (e) => {
      dragging = true;
      moved = false;
      startX = e.clientX;
      startY = e.clientY;
      origX = bx;
      origY = by;
      orb.setPointerCapture(e.pointerId);
    });
    orb.addEventListener("pointermove", (e) => {
      if (!dragging) return;
      const dx = e.clientX - startX;
      const dy = e.clientY - startY;
      if (Math.abs(dx) > 6 || Math.abs(dy) > 6) moved = true;
      if (moved) {
        const nx = Math.min(Math.max(8, origX + dx), window.innerWidth - sz - 8);
        const ny = Math.min(Math.max(16, origY + dy), window.innerHeight - sz - 16);
        anchor.style.left = nx + "px";
        anchor.style.top = ny + "px";
        state.bubble.x = nx;
        state.bubble.y = ny;
      }
    });
    orb.addEventListener("pointerup", () => {
      if (!dragging) return;
      dragging = false;
      if (!moved) {
        bubbleExpanded = !bubbleExpanded;
      } else if (state.bubble.edgeSnap) {
        state.bubble.x = (state.bubble.x < window.innerWidth / 2) ? 10 : (window.innerWidth - sz - 10);
      }
      saveState();
      renderBubble();
    });
    orb.addEventListener("pointercancel", () => {
      dragging = false;
    });

    anchor.appendChild(orb);
    root.appendChild(anchor);
  }

  // ---- MAIN RENDER ----
  function render() {
    applyTheme();
    renderNav();
    const main = document.getElementById("app-main");
    main.textContent = "";

    try {
      let view;
      if (activeSub === "sleep") view = renderSleep();
      else if (activeSub === "sounds") view = renderSounds();
      else if (activeSub === "themes") view = renderThemes();
      else if (activeSub === "timer") view = renderTimer();
      else if (activeSub === "checklist") view = renderChecklist();
      else if (activeSub === "mood") view = renderMood();
      else if (activeSub === "breathe") view = renderBreathe();
      else if (activeSub === "split_calc") view = renderSplit();
      else if (activeSub === "units") view = renderUnits();
      else if (activeTab === "voice") view = renderSpeech();
      else if (activeTab === "water") view = renderWater();
      else if (activeTab === "reminders") view = renderReminders();
      else view = renderHome();

      main.appendChild(view);
    } catch (err) {
      console.error("Render error:", err);
      main.appendChild(el("div", { class: "card stack" }, [
        el("h2", { class: "section-title", text: "Something hiccuped" }),
        el("p", { class: "muted", text: String(err && err.message ? err.message : err) }),
        el("button", { class: "btn btn-primary", onclick: () => navigateTab("home") }, "Back to Toolkit")
      ]));
    }
    renderBubble();
  }

  // Gentle repeating water & custom daily reminder checker
  setInterval(() => {
    const now = new Date();
    if (state.waterReminderEnabled) {
      const intervalMs = Math.max(1, state.waterReminderIntervalMin) * 60000;
      if (now.getTime() - (state.lastWaterReminderFiredMs || 0) >= intervalMs) {
        state.lastWaterReminderFiredMs = now.getTime();
        saveState();
        ambient.playChime();
        showToast("Time for a gentle sip of water!");
        if ("Notification" in window && Notification.permission === "granted") {
          new Notification("wiwi's gentle chime", { body: "Time for a sip of water!", icon: "./icon.svg" });
        }
      }
    }

    const hhmm = String(now.getHours()).padStart(2, "0") + ":" + String(now.getMinutes()).padStart(2, "0");
    const stamp = todayKey() + " " + hhmm;
    let changed = false;
    state.reminders.forEach((r) => {
      if (!r.enabled || r.time !== hhmm || r.lastFiredMinute === stamp) return;
      r.lastFiredMinute = stamp;
      changed = true;
      ambient.playChime();
      showToast("Reminder: " + r.title);
      if ("Notification" in window && Notification.permission === "granted") {
        new Notification("wiwi's reminder", { body: r.title, icon: "./icon.svg" });
      }
    });
    if (changed) saveState();
  }, 15000);

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  window.addEventListener("resize", renderBubble);
  render();
})();
