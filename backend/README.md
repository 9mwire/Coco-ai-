# Coco AI Gemini backend

This small Cloudflare Worker keeps GEMINI_API_KEY on the server. Never put the Gemini key in Android source, BuildConfig, GitHub files, or the APK.

## Deploy (free-tier option)

1. Create a Cloudflare account and open Workers & Pages.
2. Create a Worker named `coco-ai-gemini`.
3. Copy `worker.js` into the Worker editor and deploy it.
4. In Worker Settings → Variables and Secrets, add a secret named `GEMINI_API_KEY` with the key created at https://aistudio.google.com/apikey.
5. Redeploy if Cloudflare asks.
6. Test the public Worker URL by sending a POST request to `https://YOUR-WORKER.workers.dev/analyze` with JSON shaped like:
   `{"contents":[{"parts":[{"text":"Summarize these historical multipliers: 1.2, 2.1, 1.5"}]}],"systemInstruction":{"parts":[{"text":"Explain uncertainty."}]}}`

The Worker accepts only POST /analyze, limits request size, does not log or return the secret, and returns a generic error if Gemini fails. Add Cloudflare rate limiting / Turnstile or authenticated user access before making the endpoint widely public; CORS is not authentication.

## Connect the Android app

Build with the public backend URL (trailing slash required):

```bash
gradle testDebugUnitTest assembleDebug -PCOCO_API_BASE_URL=https://YOUR-WORKER.workers.dev/
```

The backend URL is public and can be included in the app. The Gemini API key must only exist as a Worker secret.

Until the backend is deployed and configured, the app's local crash statistics and Room history continue to work; AI analysis displays a setup message.
