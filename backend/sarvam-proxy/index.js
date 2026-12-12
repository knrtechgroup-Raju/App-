const express = require("express");

const app = express();
app.use(express.json({ limit: "64kb" }));

const SARVAM_TTS_URL = "https://api.sarvam.ai/text-to-speech";

app.post("/api/sarvam/telugu-sos-voice", async (req, res) => {
  try {
    const apiKey = process.env.SARVAM_API_KEY;
    if (!apiKey) {
      return res.status(503).json({
        error: "SARVAM_API_KEY is not configured in backend environment."
      });
    }

    const rawText = typeof req.body?.text === "string" ? req.body.text.trim() : "";
    const text = (
      rawText ||
      "నమస్తే, వాక్ సురక్ష నుండి కాల్ చేస్తున్నాం. సతీష్ గారు కొత్తగూడెం లో అత్యవసర పరిస్థితిలో ఉన్నారు."
    ).slice(0, 500);

    const payload = {
      inputs: [text],
      target_language_code: "te-IN",
      speaker: "anushka",
      pitch: 0.0,
      pace: 0.98,
      loudness: 1.25,
      speech_sample_rate: 22050,
      enable_preprocessing: true,
      model: "bulbul:v2"
    };

    const sarvamResponse = await fetch(SARVAM_TTS_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "api-subscription-key": apiKey
      },
      body: JSON.stringify(payload)
    });

    if (!sarvamResponse.ok) {
      const errText = await sarvamResponse.text();
      return res.status(sarvamResponse.status).json({
        error: "Sarvam AI TTS request failed",
        details: errText
      });
    }

    const data = await sarvamResponse.json();
    const audioBase64 = Array.isArray(data?.audios) ? data.audios[0] : null;
    if (!audioBase64) {
      return res.status(502).json({ error: "No audio returned by Sarvam AI" });
    }

    return res.json({
      audioBase64,
      mimeType: "audio/wav",
      languageCode: "te-IN",
      provider: "sarvam-ai"
    });
  } catch (err) {
    return res.status(500).json({ error: err?.message || "Internal proxy error" });
  }
});

app.post("/sos-alert", async (req, res) => {
  try {
    const name = typeof req.body?.name === "string" && req.body.name.trim()
      ? req.body.name.trim()
      : "Sathish";
    const lat = Number(req.body?.lat ?? 17.5525);
    const lng = Number(req.body?.lng ?? 80.6235);
    const recipient = typeof req.body?.recipient === "string" && req.body.recipient.trim()
      ? req.body.recipient.trim()
      : "Indu";

    const teluguScript = `నమస్తే, వాక్ సురక్ష నుండి కాల్ చేస్తున్నాం. ${name} గారు కొత్తగూడెం లో ఎమర్జెన్సీ లో ఉన్నారు.`;
    const teluguRoman = `Namaste, Walk Suraksh nunchi call chestunnam. ${name} garu Kothagudem lo emergency lo unnaru.`;

    let audioBase64 = null;
    const apiKey = process.env.SARVAM_API_KEY;
    if (apiKey) {
      const sarvamResponse = await fetch(SARVAM_TTS_URL, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "api-subscription-key": apiKey
        },
        body: JSON.stringify({
          inputs: [teluguScript],
          target_language_code: "te-IN",
          speaker: "anushka",
          pitch: 0.0,
          pace: 0.98,
          loudness: 1.25,
          speech_sample_rate: 22050,
          enable_preprocessing: true,
          model: "bulbul:v2"
        })
      });
      if (sarvamResponse.ok) {
        const data = await sarvamResponse.json();
        audioBase64 = Array.isArray(data?.audios) ? data.audios[0] : null;
      }
    }

    return res.json({
      ok: true,
      name,
      recipient,
      lat,
      lng,
      callStatus: "Call Connected - AI Speaking in Telugu",
      transcript: teluguRoman,
      teluguScript,
      audioBase64,
      provider: audioBase64 ? "sarvam-ai-backend" : "sarvam-backend-ack"
    });
  } catch (err) {
    return res.status(500).json({ error: err?.message || "Failed to process /sos-alert" });
  }
});

const port = process.env.PORT || 8080;
app.listen(port, () => {
  console.log(`Sarvam AI Telugu SOS Voice Proxy listening on port ${port}`);
});
