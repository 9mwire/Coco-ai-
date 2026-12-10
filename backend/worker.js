const MODEL = "gemini-2.5-flash";
const MAX_BODY_BYTES = 16 * 1024;
const MAX_TEXT_CHARS = 8000;

function json(data, status = 200, origin = "*") {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "content-type": "application/json; charset=utf-8",
      "access-control-allow-origin": origin,
      "access-control-allow-methods": "POST, OPTIONS",
      "access-control-allow-headers": "content-type",
      "cache-control": "no-store"
    }
  });
}

export default {
  async fetch(request, env) {
    const origin = request.headers.get("Origin") || "*";
    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "access-control-allow-origin": origin,
          "access-control-allow-methods": "POST, OPTIONS",
          "access-control-allow-headers": "content-type",
          "access-control-max-age": "86400"
        }
      });
    }

    const url = new URL(request.url);
    if (request.method !== "POST" || url.pathname !== "/analyze") {
      return json({ error: "Not found" }, 404, origin);
    }
    if (!env.GEMINI_API_KEY) {
      return json({ error: "Server AI key is not configured." }, 503, origin);
    }

    const declaredLength = Number(request.headers.get("content-length") || 0);
    if (declaredLength > MAX_BODY_BYTES) {
      return json({ error: "Request is too large." }, 413, origin);
    }

    let payload;
    try {
      const raw = await request.text();
      if (new TextEncoder().encode(raw).length > MAX_BODY_BYTES) {
        return json({ error: "Request is too large." }, 413, origin);
      }
      payload = JSON.parse(raw);
    } catch {
      return json({ error: "A valid JSON request is required." }, 400, origin);
    }

    const userText = payload?.contents?.[0]?.parts?.[0]?.text;
    const systemText = payload?.systemInstruction?.parts?.[0]?.text || "";
    if (typeof userText !== "string" || !userText.trim() ||
        userText.length > MAX_TEXT_CHARS || systemText.length > 3000) {
      return json({ error: "The analysis prompt is missing or too long." }, 400, origin);
    }

    const apiUrl = new URL(
      `https://generativelanguage.googleapis.com/v1beta/models/${MODEL}:generateContent`
    );
    apiUrl.searchParams.set("key", env.GEMINI_API_KEY);

    try {
      const upstream = await fetch(apiUrl, {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({
          contents: payload.contents,
          systemInstruction: payload.systemInstruction,
          generationConfig: { temperature: 0.25, maxOutputTokens: 700 }
        })
      });
      const result = await upstream.json().catch(() => ({}));
      if (!upstream.ok) {
        return json({ error: "Gemini analysis is temporarily unavailable." }, 502, origin);
      }
      return json(result, 200, origin);
    } catch {
      return json({ error: "Could not connect to the AI provider." }, 502, origin);
    }
  }
};
