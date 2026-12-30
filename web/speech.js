/* wiwi's Web Speech Studio — Voice-to-Text (EN / FR / Moroccan Darija), Arabizi Converter & TTS */
(function () {
  const LANGUAGES = [
    {
      id: "ENGLISH",
      code: "en-US",
      label: "English",
      nativeLabel: "English",
      badge: "EN",
      rtl: false,
      hint: "Tap the blooming mic and speak naturally…"
    },
    {
      id: "FRENCH",
      code: "fr-FR",
      label: "French",
      nativeLabel: "Français",
      badge: "FR",
      rtl: false,
      hint: "Appuyez sur le micro et parlez calmement…"
    },
    {
      id: "DARIJA",
      code: "ar-MA",
      label: "Darija",
      nativeLabel: "الدارجة المغربية",
      badge: "AR-MA",
      rtl: true,
      hint: "برك على الميكرو وهضر بالدارجة بشوية…"
    }
  ];

  const DARIJA_DICT = {
    salam: "سلام", slm: "سلام", labas: "لاباس", lbas: "لاباس",
    "3lik": "عليك", alik: "عليك", kifach: "كيفاش", bghit: "بغيت",
    brit: "بغيت", bghina: "بغينا", chokran: "شكراً", shokran: "شكراً",
    bzaf: "بزاف", bezzaf: "بزاف", bzzaf: "بزاف", mzyan: "مزيان",
    mezian: "مزيان", wakha: "واخا", wa5a: "واخا", inchaallah: "إن شاء الله",
    inshallah: "إن شاء الله", hamdoulillah: "الحمد لله", hamdullah: "الحمد لله",
    fin: "فين", feen: "فين", chno: "شنو", achno: "أشنو",
    daba: "دابا", ghda: "غدا", lyoum: "اليوم", lbarah: "البارح",
    dar: "الدار", lmaa: "الما", lma: "الما", atay: "أتاي",
    khobz: "الخبز", safar: "السفر", allah: "الله", y3tik: "يعطيك",
    saha: "الصحة", bsaha: "بالصحة", merhba: "مرحبا", marhba: "مرحبا",
    bsslama: "بالسلامة", bslama: "بالسلامة", ana: "أنا", nta: "نتا",
    nti: "نتي", homa: "هوما", hna: "حنا", machi: "ماشي",
    ma3lich: "ماعليش", smahli: "سمحلي", afak: "عافاك", "3afak": "عافاك",
    zwin: "زوين", zwina: "زوينة", kbir: "كبير", sghir: "صغير",
    kidayr: "كيداير", kidayra: "كيدايرة", wash: "واش", wach: "واش",
    blati: "بلاتي", sbah: "صباح", lkhir: "الخير", masa: "مساء",
    tsbah: "تصبح", koulchi: "كلشي", kolchi: "كلشي", haja: "حاجة",
    dima: "ديما", chwiya: "شوية", shwiya: "شوية", n3as: "نعاس",
    naas: "نعاس", fayq: "فايق", fayqa: "فايقة", ghzal: "غزال",
    ghzala: "غزالة"
  };

  function convertArabizi(input) {
    if (!input || !input.trim()) return "";
    return input.split(/(\s+)/).map((token) => {
      if (/^\s+$/.test(token)) return token;
      const stripped = token.toLowerCase().replace(/^[,.\?!:;]+|[,.\?!:;]+$/g, "");
      const lead = token.match(/^[,.\?!:;]*/)[0] || "";
      const trail = token.match(/[,.\?!:;]*$/)[0] || "";
      return DARIJA_DICT[stripped] ? lead + DARIJA_DICT[stripped] + trail : token;
    }).join("");
  }

  function polishText(raw, langId) {
    const cleaned = (raw || "").replace(/\s+/g, " ").trim();
    if (!cleaned) return "";
    if (langId === "DARIJA") {
      return cleaned
        .replace(/ ,/g, "،")
        .replace(/,/g, "،")
        .replace(/ \?/g, "؟")
        .replace(/\?/g, "؟")
        .replace(/\s+([،؟.!:])/g, "$1");
    }
    if (langId === "FRENCH") {
      const capped = cleaned.charAt(0).toUpperCase() + cleaned.slice(1);
      return capped
        .replace(/\s+([,.])/g, "$1")
        .replace(/(?<!\s)([?!:;])/g, " $1");
    }
    const capped = cleaned.charAt(0).toUpperCase() + cleaned.slice(1);
    return capped.replace(/\s+([,.?!:;])/g, "$1");
  }

  class WebSpeechController {
    constructor() {
      this.SR = window.SpeechRecognition || window.webkitSpeechRecognition || null;
      this.supported = Boolean(this.SR);
      this.recognition = null;
      this.isListening = false;
      this.shouldStayListening = false;
      this.isSpeaking = false;
      this.partialText = "";
      this.errorMessage = "";
      this.alternatives = [];
      this.onFinal = null;
      this.onUpdate = null;
      this.currentLocale = "en-US";
      this.currentLangId = "ENGLISH";
      this.smartPolish = true;
      this.restartTimer = null;
      if ("speechSynthesis" in window && window.speechSynthesis.getVoices) {
        try { window.speechSynthesis.getVoices(); } catch (_) {}
        if ("onvoiceschanged" in window.speechSynthesis) {
          window.speechSynthesis.onvoiceschanged = () => {
            try { window.speechSynthesis.getVoices(); } catch (_) {}
          };
        }
      }
    }

    start(locale, langId, smartPolish) {
      this.errorMessage = "";
      this.partialText = "";
      this.currentLocale = locale;
      this.currentLangId = langId;
      this.smartPolish = smartPolish;

      if (!this.supported) {
        this.errorMessage = "Your browser doesn't support live Web Speech API. Please open wiwi's in Google Chrome, Edge, or Safari.";
        if (this.onUpdate) this.onUpdate();
        return false;
      }

      this.stop();
      this.shouldStayListening = true;

      const rec = new this.SR();
      rec.lang = locale;
      rec.continuous = true;
      rec.interimResults = true;
      rec.maxAlternatives = 4;

      rec.onstart = () => {
        this.isListening = true;
        this.errorMessage = "";
        if (this.onUpdate) this.onUpdate();
      };

      rec.onresult = (event) => {
        let interim = "";
        for (let i = event.resultIndex; i < event.results.length; i++) {
          const result = event.results[i];
          const primary = result[0] ? result[0].transcript.trim() : "";
          if (result.isFinal) {
            const alts = [];
            for (let j = 1; j < result.length; j++) {
              const t = result[j].transcript.trim();
              if (t && t !== primary && !alts.includes(t)) alts.push(t);
            }
            const formatted = this.smartPolish ? polishText(primary, this.currentLangId) : primary;
            this.alternatives = alts.map((a) => (this.smartPolish ? polishText(a, this.currentLangId) : a));
            this.partialText = "";
            if (formatted && this.onFinal) this.onFinal(formatted, this.alternatives);
          } else {
            interim += (interim ? " " : "") + primary;
          }
        }
        this.partialText = interim;
        if (this.onUpdate) this.onUpdate();
      };

      rec.onerror = (event) => {
        const err = event.error;
        if (err === "no-speech") return;
        if (err === "aborted") {
          this.isListening = false;
          if (this.onUpdate) this.onUpdate();
          return;
        }
        const messages = {
          "not-allowed": "Microphone permission denied. Allow mic access in your browser address bar and try again.",
          "service-not-allowed": "Speech service blocked by browser settings. Try Chrome or Edge over HTTPS / localhost.",
          "audio-capture": "No microphone found or another app is using it.",
          "network": "Browser speech recognition needs an active internet connection. Try again when online.",
          "language-not-supported": "This browser doesn't have " + locale + " recognition yet. Try another Arabic variant in Settings."
        };
        this.errorMessage = messages[err] || ("Speech recognition paused (" + err + "). Try again.");
        this.shouldStayListening = false;
        this.isListening = false;
        if (this.onUpdate) this.onUpdate();
      };

      rec.onend = () => {
        if (this.shouldStayListening && this.recognition === rec) {
          clearTimeout(this.restartTimer);
          this.restartTimer = setTimeout(() => {
            if (!this.shouldStayListening || this.recognition !== rec) return;
            try {
              rec.start();
            } catch (_) {
              this.isListening = false;
              this.partialText = "";
              if (this.onUpdate) this.onUpdate();
            }
          }, 150);
          return;
        }
        if (this.recognition === rec || !this.shouldStayListening) {
          this.isListening = false;
          this.partialText = "";
          if (this.onUpdate) this.onUpdate();
        }
      };

      this.recognition = rec;
      try {
        rec.start();
        this.isListening = true;
        if (this.onUpdate) this.onUpdate();
        return true;
      } catch (e) {
        this.shouldStayListening = false;
        this.isListening = false;
        this.errorMessage = "Could not start microphone: " + (e.message || "try again.");
        if (this.onUpdate) this.onUpdate();
        return false;
      }
    }

    stop() {
      this.shouldStayListening = false;
      this.isListening = false;
      this.partialText = "";
      clearTimeout(this.restartTimer);
      this.restartTimer = null;
      if (this.recognition) {
        const old = this.recognition;
        this.recognition = null;
        try {
          old.stop();
        } catch (_) {}
      }
      if (this.onUpdate) this.onUpdate();
    }

    toggleReadAloud(text, locale) {
      if (!("speechSynthesis" in window)) {
        if (window.WiwiToast) window.WiwiToast("Read-aloud isn't supported in this browser.");
        return;
      }
      if (this.isSpeaking) {
        window.speechSynthesis.cancel();
        this.isSpeaking = false;
        if (this.onUpdate) this.onUpdate();
        return;
      }
      const trimmed = (text || "").trim();
      if (!trimmed) {
        if (window.WiwiToast) window.WiwiToast("Dictate or type a note to read aloud.");
        return;
      }
      window.speechSynthesis.cancel();
      const utter = new SpeechSynthesisUtterance(trimmed);
      utter.lang = locale;
      utter.rate = 0.96;
      const voices = window.speechSynthesis.getVoices();
      const prefix = locale.split("-")[0].toLowerCase();
      const best = voices.find((v) => v.lang.toLowerCase() === locale.toLowerCase())
        || voices.find((v) => v.lang.toLowerCase().startsWith(prefix));
      if (best) utter.voice = best;

      utter.onstart = () => {
        this.isSpeaking = true;
        if (this.onUpdate) this.onUpdate();
      };
      utter.onend = () => {
        this.isSpeaking = false;
        if (this.onUpdate) this.onUpdate();
      };
      utter.onerror = () => {
        this.isSpeaking = false;
        if (this.onUpdate) this.onUpdate();
      };
      window.speechSynthesis.speak(utter);
    }
  }

  window.WiwiSpeech = {
    LANGUAGES,
    convertArabizi,
    polishText,
    controller: new WebSpeechController()
  };
})();
