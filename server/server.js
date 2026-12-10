
import express from "express";
import OpenAI from "openai";
import rateLimit from "express-rate-limit";

const app = express();

// Render proxy setting
app.set("trust proxy", 1);

app.use(express.json({ limit: "10kb" }));

app.use("/chat", rateLimit({
  windowMs: 60 * 1000,
  limit: 10
}));

const client = new OpenAI({
  apiKey: process.env.OPENAI_API_KEY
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

    const response = await client.responses.create({
      model: process.env.OPENAI_MODEL,
      instructions:
        "You are Shannu AI, a helpful assistant. " +
        "Reply naturally in Hindi or the language used by the user.",
      input: message.trim()
    });

    res.json({
      reply: response.output_text
    });

  } catch (error) {
    console.error("Shannu server error:", error.message);
    res.status(500).json({
      error: "Shannu AI could not answer right now."
    });
  }
});

const port = process.env.PORT || 3000;

app.listen(port, () => {
  console.log(`Shannu AI server running on port ${port}`);
});
