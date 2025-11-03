# 🤗 HuggingFace Setup Guide

Complete guide to setting up HuggingFace Inference API for RAG Chat System

> **Last Updated:** November 2025  
> **Difficulty:** Easy (15 minutes)  
> **⚠️ Important:** The endpoint has been updated to `https://router.huggingface.co/hf-inference/models` (old endpoint deprecated Nov 1, 2025)

---

## 📋 Overview

This guide covers:

1. ✅ Creating a HuggingFace account
2. ✅ Generating API token with correct permissions
3. ✅ Configuring token in docker-compose
4. ✅ Understanding free tier limitations
5. ✅ Troubleshooting common issues

---

## 🎯 Step 1: Create HuggingFace Account

### Option A: Email Signup

1. Go to **https://huggingface.co/join**
2. Fill in details:
   - Email address
   - Username (unique)
   - Password (strong!)
3. Verify email (check inbox/spam)
4. Complete profile (optional but recommended)

### Option B: GitHub/Google OAuth

1. Go to **https://huggingface.co/join**
2. Click **"Continue with GitHub"** or **"Continue with Google"**
3. Authorize HuggingFace access
4. Complete! (No email verification needed)

**✅ Account Created!** Now you have access to:

- 🤖 1000+ AI models
- 📚 100K+ datasets
- 🆓 Free Inference API (limited)

---

## 🔑 Step 2: Generate API Token

### Navigate to Token Settings:

1. Click your **profile picture** (top-right)
2. Select **"Settings"**
3. Click **"Access Tokens"** (left sidebar)
4. Click **"New token"** button

### Token Configuration:

**Important:** Token must have correct permissions!

#### Required Settings:

```
Name: rag-chat-api-token
Role: read (minimum)
      ⬇️
      IMPORTANT: Also check "Inference API" if available!
```

#### Detailed Options:

| Setting           | Value                | Required?        |
| ----------------- | -------------------- | ---------------- |
| **Name**          | `rag-chat-api-token` | ✅ Yes           |
| **Role**          | `read`               | ✅ Yes           |
| **Inference API** | ✅ Checked           | ✅ **CRITICAL!** |
| **Repositories**  | All repos            | ✅ Yes           |
| **Expiration**    | No expiration        | ⚠️ Recommended   |

### Generate Token:

1. Fill in name: `rag-chat-api-token`
2. Select role: `read`
3. ⚠️ **CRITICAL:** Enable "Inference API" permission
4. Click **"Generate token"**
5. **Copy token immediately!** (You can't see it again)

**Your token looks like:** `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`

### ⚠️ Token Security:

- **DO NOT** commit tokens to Git
- **DO NOT** share tokens publicly
- **DO** use environment variables
- **DO** regenerate if compromised

---

## ⚠️ Important: API Endpoint Migration (November 2025)

**HuggingFace has migrated to a new Inference Providers API:**

- **Old endpoint (deprecated):** `https://api-inference.huggingface.co/models`
- **New endpoint:** `https://router.huggingface.co/hf-inference/models`

**This project is already configured with the new endpoint.** If you're updating from an older version, make sure to use:

- `HF_INFERENCE_ENDPOINT=https://router.huggingface.co/hf-inference/models` in your `.env` file or `docker-compose.yml`

The old endpoint will return 404 errors starting November 1, 2025.

---

## 🔧 Step 3: Configure Token in Project

### Method 1: docker-compose.yml (Recommended)

**Edit:** `/home/besafx/Desktop/rag-chat/docker-compose.yml`

```yaml
services:
  app:
    environment:
      # HuggingFace Configuration
      HF_API_KEY: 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 # ← PASTE YOUR TOKEN HERE
      HF_EMBEDDING_MODEL: BAAI/bge-small-en-v1.5
      HF_LLM_MODEL: HuggingFaceH4/zephyr-7b-beta
```

**Start services:**

```bash
docker-compose up -d
```

### Method 2: .env File (Alternative)

**Create:** `/home/besafx/Desktop/rag-chat/.env`

```bash
# HuggingFace API Token
HF_API_KEY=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

# Model Configuration
HF_EMBEDDING_MODEL=BAAI/bge-small-en-v1.5
HF_LLM_MODEL=HuggingFaceH4/zephyr-7b-beta
```

**Update docker-compose.yml:**

```yaml
services:
  app:
    env_file:
      - .env
```

**Important:** Add `.env` to `.gitignore`!

```bash
echo ".env" >> .gitignore
```

### Method 3: Environment Variable (Development)

**Linux/Mac:**

```bash
export HF_API_KEY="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"
HF_API_KEY=$HF_API_KEY docker-compose up -d
```

**Windows (PowerShell):**

```powershell
$env:HF_API_KEY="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"
docker-compose up -d
```

---

## ✅ Step 4: Verify Configuration

### Check Services Started:

```bash
docker-compose ps
```

**Expected output:**

```
ragchat-app       Up (healthy)
ragchat-postgres  Up (healthy)
```

### Check Logs for Token:

```bash
docker-compose logs app | grep "HuggingFaceService initialized"
```

**Expected output:**

```
HuggingFaceService initialized with LLM model: HuggingFaceH4/zephyr-7b-beta
EmbeddingService initialized with model: BAAI/bge-small-en-v1.5 (384D)
```

### Test Embedding API:

**Upload a document:**

```bash
curl -X POST "http://localhost:8080/api/v1/documents?userId=test" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Doc",
    "content": "This is a test document for embeddings.",
    "userId": "test"
  }'
```

**Success:** Returns `201 Created` with `chunkCount > 0`  
**Failure:** Returns `500` with embedding error

---

## 📊 Free Tier vs Paid Tier

### 🆓 Free Tier (What You Get)

| Feature              | Limit        | Notes                           |
| -------------------- | ------------ | ------------------------------- |
| **Embedding API**    | ✅ Available | BAAI/bge-small-en-v1.5 works!   |
| **Small Models**     | ✅ Available | GPT-2, DistilBERT, etc.         |
| **Large LLMs**       | ❌ Limited   | Mistral-7B, Zephyr → 404 errors |
| **Rate Limit**       | ~30 req/hour | Per model                       |
| **Monthly Requests** | ~1000 total  | Across all models               |
| **Inference Speed**  | Variable     | Can be slow                     |
| **Cold Start**       | Yes          | Models may need loading         |

### 💰 Pro Tier ($9/month - What You Get)

| Feature               | Limit        | Notes                        |
| --------------------- | ------------ | ---------------------------- |
| **All Models**        | ✅ Unlimited | Including Mistral-7B, Zephyr |
| **Instant Inference** | ✅ Yes       | No cold starts               |
| **Rate Limit**        | 1000 req/min | 100x higher                  |
| **Priority Queue**    | ✅ Yes       | Faster responses             |
| **Dedicated Support** | ✅ Yes       | Email support                |
| **Advanced Features** | ✅ Yes       | Batch API, webhooks          |

### 🎯 Which Tier Do I Need?

**Free Tier is OK for:**

- ✅ Development & testing
- ✅ Document embedding (works great!)
- ✅ Proof of concept
- ✅ Low-volume usage (<100 queries/day)

**Upgrade to Pro if:**

- ❌ Need instant LLM responses (no fallback)
- ❌ High volume (>100 queries/day)
- ❌ Production deployment
- ❌ Customer-facing application

---

## 🐛 Troubleshooting

### Issue 1: "401 Unauthorized"

**Symptoms:**

```
Hugging Face API error: 401 - Unauthorized
```

**Causes:**

- ❌ Token not set
- ❌ Invalid token
- ❌ Token expired

**Solutions:**

1. Check token is set in docker-compose.yml
2. Verify token starts with `hf_`
3. Regenerate token on HuggingFace
4. Restart services: `docker-compose restart app`

---

### Issue 2: "404 Model Not Found"

**Symptoms:**

```
Hugging Face LLM API error: 404 - Not Found
```

**Causes:**

- ❌ Free tier limitation (expected!)
- ❌ Model name typo
- ❌ Model not loaded yet

**Solutions:**

1. **If free tier:** This is expected! Check `sources` array - RAG still works
2. **If typo:** Check model name in docker-compose.yml
3. **If model loading:** Wait 30s and try again
4. **For production:** Upgrade to Pro tier ($9/month)

---

### Issue 3: "503 Service Unavailable"

**Symptoms:**

```
Hugging Face API error: 503 - Service Unavailable
Model is currently loading
```

**Cause:**

- Model is in cold start (loading into memory)

**Solution:**

- Wait 30-60 seconds
- Try request again
- Use smaller/more popular models (load faster)

---

### Issue 4: Rate Limit Exceeded

**Symptoms:**

```
Hugging Face API error: 429 - Too Many Requests
```

**Cause:**

- Exceeded free tier rate limit (30 req/hour per model)

**Solutions:**

1. Wait for rate limit to reset (60 minutes)
2. Use different models (each has separate limit)
3. Implement caching to reduce API calls
4. Upgrade to Pro tier (1000 req/min)

---

### Issue 5: "Inference API Permission Required"

**Symptoms:**

```
403 Forbidden - Inference API access required
```

**Cause:**

- Token doesn't have "Inference API" permission

**Solution:**

1. Go to HuggingFace Settings → Access Tokens
2. Delete old token
3. Create new token with "Inference API" permission checked
4. Update token in docker-compose.yml
5. Restart: `docker-compose restart app`

---

## 🔄 Alternatives to HuggingFace

### Option 1: Local LLM (Ollama)

**Pros:** Free, fast, no API limits, private  
**Cons:** Requires GPU, setup complexity

**Setup:**

```bash
# Install Ollama
curl https://ollama.ai/install.sh | sh

# Pull model
ollama pull mistral

# Update HuggingFaceServiceImpl to point to:
# http://localhost:11434/api/generate
```

---

### Option 2: OpenAI API

**Pros:** Best quality, reliable, fast  
**Cons:** $0.01-0.03 per 1K tokens

**Setup:**

```bash
# Get API key from platform.openai.com
# Create new service: OpenAIService
# Use GPT-4 or GPT-3.5-turbo
```

---

### Option 3: Anthropic Claude

**Pros:** High quality, good for long context  
**Cons:** $0.008-0.024 per 1K tokens

**Setup:**

```bash
# Get API key from console.anthropic.com
# Create new service: AnthropicService
# Use Claude 3 Sonnet or Haiku
```

---

## 📚 Model Recommendations

### For Embeddings (Free Tier ✅):

| Model                                     | Dimensions | Speed  | Accuracy |
| ----------------------------------------- | ---------- | ------ | -------- |
| **BAAI/bge-small-en-v1.5**                | 384        | Fast   | Good ⭐  |
| `sentence-transformers/all-MiniLM-L6-v2`  | 384        | Fast   | OK       |
| `sentence-transformers/all-mpnet-base-v2` | 768        | Medium | Better   |

**Current:** BAAI/bge-small-en-v1.5 (recommended!)

### For LLM (Pro Tier Required 💰):

| Model                                | Size | Speed  | Quality |
| ------------------------------------ | ---- | ------ | ------- |
| `HuggingFaceH4/zephyr-7b-beta`       | 7B   | Fast   | Good ⭐ |
| `mistralai/Mistral-7B-Instruct-v0.1` | 7B   | Fast   | Good    |
| `google/flan-t5-xl`                  | 3B   | Faster | OK      |
| `meta-llama/Llama-2-7b-chat-hf`      | 7B   | Medium | Better  |

**Current:** zephyr-7b-beta (fallback on free tier)

---

## ✅ Quick Checklist

Before deploying to production:

- [ ] HuggingFace account created
- [ ] API token generated with "Inference API" permission
- [ ] Token configured in docker-compose.yml
- [ ] Token added to .gitignore (if using .env)
- [ ] Services started and healthy
- [ ] Logs show models initialized
- [ ] Document upload tested (embeddings work)
- [ ] RAG chat tested (retrieval works, check `sources`)
- [ ] Decided on free vs pro tier
- [ ] Implemented fallback handling (if free tier)
- [ ] Rate limiting strategy in place
- [ ] Monitoring/alerting configured

---

## 📞 Support & Resources

- **HuggingFace Docs:** https://huggingface.co/docs/api-inference
- **Model Hub:** https://huggingface.co/models
- **Community Forum:** https://discuss.huggingface.co
- **Pricing:** https://huggingface.co/pricing
- **Status Page:** https://status.huggingface.co

---

**Setup Complete!** ✅ Your RAG system is ready to use HuggingFace API!

For more information:

- [RAG_FLOW_EXPLANATION.md](./RAG_FLOW_EXPLANATION.md) - How RAG works
- [API_EXAMPLES.md](./API_EXAMPLES.md) - Example requests
- [DOCKER.md](./DOCKER.md) - Environment configuration
