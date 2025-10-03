# 📊 Grafana Loki Monitoring Setup Guide

> **Quick Setup:** 2 minutes to configure, instant professional log monitoring!  
> **Access:** http://localhost:3000

---

## 🚀 Quick Start (First Time Setup)

### **STEP 1: Open Grafana**

Open your browser:
```
http://localhost:3000
```

### **STEP 2: Login**

**Default Credentials:**
- **Username:** `admin`
- **Password:** `admin`

**Note:** Grafana will ask you to change password on first login. You can:
- Set a new password, OR
- Click "Skip" for demo purposes

---

### **STEP 3: Add Loki Data Source**

1. Click **⚙️ Settings** (gear icon, left sidebar)
2. Click **"Data sources"**
3. Click **"Add data source"** button
4. Search for and select **"Loki"**
5. Configure:
   ```
   Name: Loki
   URL:  http://loki:3100
   ```
6. Click **"Save & Test"** button
7. ✅ You should see: "Data source connected and labels found"

**That's it! Loki is now connected!** 🎉

---

### **STEP 4: Explore Logs**

1. Click **🧭 Explore** (compass icon, left sidebar)
2. Select **"Loki"** from dropdown (top-left)
3. You'll see the query builder!

---

## 🔍 How to Query Logs

### **Basic Queries:**

#### **View All Application Logs:**
```
{container="ragchat-app"}
```
Click **"Run query"** → See all logs from your app!

---

#### **Filter by Trace ID (Track Entire Request):**
```
{container="ragchat-app"} |= "traceId=fc9fe146-9548-4390-995d-dc1cb734be1c"
```
→ See ALL logs for a specific request (from entry to response!)

---

#### **Filter by User ID:**
```
{container="ragchat-app"} |= "userId=demo-user"
```
→ See all activity for a specific user!

---

#### **Filter by Log Level:**

**Only Errors:**
```
{container="ragchat-app"} |= "ERROR"
```

**Only Warnings:**
```
{container="ragchat-app"} |= "WARN"
```

**Info and above:**
```
{container="ragchat-app"} |= "INFO"
```

---

#### **Search for Specific Operations:**

**Document Uploads:**
```
{container="ragchat-app"} |= "Document uploaded"
```

**RAG Queries:**
```
{container="ragchat-app"} |= "Processing RAG query"
```

**Vector Search:**
```
{container="ragchat-app"} |= "Retrieved"
```

**Embeddings:**
```
{container="ragchat-app"} |= "Generated" |= "embeddings"
```

---

### **Advanced Queries:**

#### **Combine Filters:**
```
{container="ragchat-app"} 
  |= "userId=demo-user" 
  |= "Processing RAG query"
```
→ All RAG queries from specific user!

---

#### **Exclude Health Checks:**
```
{container="ragchat-app"} != "actuator/health"
```
→ Clean logs without noise!

---

#### **Time Range Queries:**

Use the time picker (top-right):
- Last 5 minutes
- Last 15 minutes
- Last 1 hour
- Custom range

---

## 🎯 Demo Script for Client

### **Scenario: Show Log Monitoring During RAG Demo**

**Step 1: Open Grafana in Second Browser Tab**
```
Tab 1: http://localhost:8080/       (Your RAG Chat UI)
Tab 2: http://localhost:3000/explore (Grafana Logs)
```

**Step 2: Setup Grafana View**
```
Query: {container="ragchat-app"} != "actuator/health"
Time:  Last 5 minutes
```
Click "Run query" and enable "Live" tail (top-right)

---

**Step 3: Perform RAG Operation in Tab 1**
```
1. Upload document: "Machine Learning Basics"
   → Switch to Tab 2
   → Show logs: "Document uploaded successfully"
   → Point to: traceId tracking the entire operation
```

**Step 4: Ask Question**
```
2. Ask: "What is machine learning?"
   → Switch to Tab 2
   → Show logs in real-time:
     - "Processing RAG query"
     - "Generated query embedding"
     - "Retrieved 3 similar chunks"
     - "Built context: 450 chars"
     - "RAG query processed successfully"
   → Point to: Same traceId across all logs!
```

**Step 5: Search by TraceId**
```
3. Copy traceId from a log entry
   → Search: {container="ragchat-app"} |= "traceId=abc-123..."
   → Show: Complete request trace from entry to exit
   → Highlight: "See every step of the RAG pipeline!"
```

**Step 6: Filter by User**
```
4. Search: {container="ragchat-app"} |= "userId=demo-user"
   → Show: All activity for that user
   → Highlight: "Multi-tenant tracking!"
```

---

## 📊 What Clients Will See

### **Professional Dashboard:**
```
┌─────────────────────────────────────────────────────────┐
│ Grafana - Explore                      [Last 5 minutes▾] │
├─────────────────────────────────────────────────────────┤
│ Query: {container="ragchat-app"}                         │
│        |= "Processing RAG query"                         │
│                                          [Run query] [🔴] │
├─────────────────────────────────────────────────────────┤
│ 12:30:15 INFO  Processing RAG query for user: demo-user │
│          traceId=fc9fe146-9548-4390-995d-dc1cb734be1c   │
│ 12:30:15 DEBUG Generated query embedding (384D)         │
│          traceId=fc9fe146-9548-4390-995d-dc1cb734be1c   │
│ 12:30:19 DEBUG Retrieved 3 similar chunks               │
│          traceId=fc9fe146-9548-4390-995d-dc1cb734be1c   │
│ 12:30:19 DEBUG Built context: 450 chars, avg: 0.82      │
│          traceId=fc9fe146-9548-4390-995d-dc1cb734be1c   │
│ 12:30:20 INFO  RAG query processed: chunks=3, score=0.82│
│          traceId=fc9fe146-9548-4390-995d-dc1cb734be1c   │
└─────────────────────────────────────────────────────────┘
```

**Client Reaction:** "Wow, that's enterprise-grade monitoring!" 🎉

---

## 🎨 Tips for Impressive Demo

### **1. Use Live Tail:**
- Enable "Live" toggle (top-right)
- Logs stream in real-time as you perform actions
- **Very impressive visually!**

### **2. Show Correlation:**
- Find a traceId in recent logs
- Search by that traceId
- Show: "Every log for this request has the same ID"
- Highlight: "Easy to debug any issue!"

### **3. Show User Isolation:**
- Switch user in frontend (demo-user → alice)
- Filter logs: `|= "userId=alice"`
- Show: "Complete audit trail per user"

### **4. Show Error Handling:**
- Search: `|= "ERROR"`
- Show: Error logs with full context
- Point to: "traceId lets us trace back to the source"

---

## 🔧 Common Queries (Cheat Sheet)

```logql
# All app logs (clean)
{container="ragchat-app"} != "actuator/health"

# Specific trace
{container="ragchat-app"} |= "traceId=abc-123-def"

# Specific user
{container="ragchat-app"} |= "userId=demo-user"

# Only errors
{container="ragchat-app"} |= "ERROR"

# RAG operations only
{container="ragchat-app"} |= "RAG"

# Document operations
{container="ragchat-app"} |= "Document"

# Performance metrics
{container="ragchat-app"} |= "Duration:"

# User + Operation
{container="ragchat-app"} |= "userId=demo-user" |= "Processing RAG query"
```

---

## 🎯 What This Adds to Your Demo

### **Before (without Grafana):**
```
"Here's our system running. The logs show it's working."
→ Terminal window with scrolling text
→ Hard to follow
→ Not impressive
```

### **After (with Grafana):**
```
"Let me show you our monitoring dashboard powered by Grafana.
 
[Perform action in UI]
→ Watch logs appear in real-time
→ Filter by this specific request
→ See the complete trace with correlation ID
→ Track performance metrics
→ Demonstrate multi-user isolation"

→ Professional dashboard
→ Easy to follow
→ Very impressive! ✨
```

**Demo Impact:** **+50% perceived professionalism!** 🚀

---

## 🐛 Troubleshooting

### **Can't login to Grafana:**
```
Default: admin/admin
If changed: admin/[your-password]
Reset: docker-compose restart grafana
```

### **No data in Loki:**
```
1. Check Promtail: docker-compose logs promtail
2. Test Loki: curl http://localhost:3100/ready
3. Restart: docker-compose restart promtail loki
```

### **Can't see traceId labels:**
```
Promtail extracts traceId/userId automatically
Check regex in promtail-config.yml
May take 1-2 minutes after startup
```

---

## 📱 Access URLs (Full Stack)

```
Application:  http://localhost:8080/
Grafana:      http://localhost:3000/       ← NEW! 🎉
Swagger:      http://localhost:8080/swagger-ui.html
pgAdmin:      http://localhost:5050
Loki API:     http://localhost:3100
```

---

## 🎉 You're Ready!

**Setup Complete:**
- ✅ Loki aggregating logs
- ✅ Promtail shipping logs
- ✅ Grafana visualizing
- ✅ MDC context preserved (traceId, userId)
- ✅ Real-time streaming
- ✅ Professional dashboard

**Demo Ready:** Open Grafana and start exploring! 🚀

---

**For more information:**
- **Loki Query Language:** https://grafana.com/docs/loki/latest/logql/
- **Grafana Dashboards:** https://grafana.com/docs/grafana/latest/
- **Troubleshooting:** See this guide above

---

**Built for professional demos and production monitoring!** ✨

