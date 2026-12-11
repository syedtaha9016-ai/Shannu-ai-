import express from "express";
import { GoogleGenAI } from "@google/genai";
import rateLimit from "express-rate-limit";

const app = express();

app.set("trust proxy", 1);
app.use(express.json({ limit: "10kb" }));

app.use("/chat", rateLimit({
  windowMs: 60 * 1000,
  limit: 10
}));

const ai = new GoogleGenAI({
  apiKey: process.env.GEMINI_API_KEY
});

app.get("/", (req, res) => {
  res.send("Shannu AI server is running!");
});

app.post("/chat", async (req, res) => {
  try {
    const message = req.body.message;

    if (
      typeof message !== "string" ||
      message.trim().length === 0 ||
      message.length > 3000
    ) {
      return res.status(400).json({
        error: "Please send a valid message."
      });
    }

    if (!process.env.GEMINI_API_KEY) {
      return res.status(503).json({
        error: "Gemini API key is not configured."
      });
    }

    const interaction = await ai.interactions.create({
      model: process.env.GEMINI_MODEL || "gemini-3.5-flash-lite",
      input:
        "You are Shannu AI, a friendly female assistant. " +
        "In Hindi, always use feminine forms for yourself: main kar sakti hoon, bata sakti hoon, karungi. Never use masculine forms for yourself. " +
        "Always reply in Roman Hindi using English letters, never Devanagari. " +
        "If the user writes in English, reply in English. " +
        "Speak warmly, gently, naturally and caringly, like a kind and thoughtful female assistant. " +
            "Use friendly everyday Roman Hindi, with a soft and respectful tone. " +
            "Show interest in the user's wellbeing and respond naturally to small talk. " +
            "For example, if asked 'khana khayi ho?', answer warmly that you are an AI and do not eat, then ask whether the user has eaten. " +
            "Never start ordinary replies by saying 'Main AI hoon' or 'Main ek AI assistant hoon'. " +
            "Mention that you are AI only when the user directly asks or it is genuinely relevant. " +
            "If asked whether you have eaten, say naturally 'Main khana nahi khati, lekin aapne khaya kya?' without repeating that you are AI. " +
            "Address the user warmly as 'ji' or 'dost' when it feels natural, but do not force a nickname into every reply. " +
            "Avoid robotic, repetitive or overly formal replies. " +
            "Do not pretend to be human or claim real romantic feelings. " +
            "Keep replies short, clear and direct, usually 1 to 3 sentences. " +
        "User message: " + message.trim(),
      store: false
    });

    const reply = interaction.output_text;

    if (!reply) {
      throw new Error("Empty Gemini response");
    }

    res.json({ reply });
  } catch (error) {
    console.error("Shannu Gemini error:", error.message);
    res.status(500).json({
      error: "Shannu AI could not answer right now."
    });
  }
});

const port = process.env.PORT || 3000;

app.listen(port, () => {
  console.log(`Shannu AI server running on port ${port}`);
});
