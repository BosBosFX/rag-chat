// Configuration
const API_BASE_URL = 'http://localhost:8080/api/v1';
const API_KEY = 'dev-frontend-key-12345';
const USER_ID = 'demo-user';

// State
let currentSessionId = null;
let messageCount = 0;
let queryCount = 0;
let totalResponseTime = 0;
let totalSimilarity = 0;
let similarityCount = 0;

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    loadStats();
    updateUserId();
});

// Update UI with current user ID
function updateUserId() {
    document.getElementById('currentUserId').textContent = USER_ID;
}

// Load system stats
async function loadStats() {
    try {
        const response = await fetch(`${API_BASE_URL}/documents/stats?userId=${USER_ID}`, {
            headers: { 'X-API-KEY': API_KEY }
        });
        if (response.ok) {
            const stats = await response.json();
            document.getElementById('docCount').textContent = stats.totalDocuments || 0;
        }
    } catch (error) {
        console.error('Failed to load stats:', error);
    }
}

// Show toast notification
function showToast(title, message, icon = '✅') {
    const toast = document.getElementById('toast');
    document.getElementById('toastIcon').textContent = icon;
    document.getElementById('toastTitle').textContent = title;
    document.getElementById('toastMessage').textContent = message;
    
    toast.classList.remove('hidden');
    setTimeout(() => {
        toast.classList.add('hidden');
    }, 4000);
}

// Show/Hide Upload Modal
function showUploadModal() {
    document.getElementById('uploadModal').classList.remove('hidden');
}

function hideUploadModal() {
    document.getElementById('uploadModal').classList.add('hidden');
    document.getElementById('docTitle').value = '';
    document.getElementById('docContent').value = '';
    document.getElementById('docSource').value = '';
}

// Upload Document
async function uploadDocument(event) {
    event.preventDefault();
    
    const title = document.getElementById('docTitle').value;
    const content = document.getElementById('docContent').value;
    const source = document.getElementById('docSource').value || 'demo';
    
    if (!title || !content) {
        showToast('Error', 'Title and content are required', '❌');
        return;
    }

    showToast('Processing...', 'Uploading and embedding document', '⏳');
    
    try {
        const response = await fetch(`${API_BASE_URL}/documents?userId=${USER_ID}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-API-KEY': API_KEY
            },
            body: JSON.stringify({
                title,
                content,
                source,
                userId: USER_ID
            })
        });

        if (!response.ok) {
            throw new Error(`Upload failed: ${response.status}`);
        }

        const result = await response.json();
        hideUploadModal();
        showToast('Success!', `Document "${title}" uploaded and processed`, '✅');
        loadStats();
        
    } catch (error) {
        console.error('Upload error:', error);
        showToast('Upload Failed', error.message, '❌');
    }
}

// New Session
function newSession() {
    currentSessionId = null;
    document.getElementById('sessionName').textContent = 'New Chat Session';
    document.getElementById('sessionId').textContent = 'No active session';
    document.getElementById('chatMessages').innerHTML = `
        <div class="text-center py-12">
            <div class="text-6xl mb-4">🤖</div>
            <h3 class="text-xl font-semibold text-gray-700 mb-2">New Chat Started!</h3>
            <p class="text-gray-500">Ask your first question to begin.</p>
        </div>
    `;
    messageCount = 0;
    updateMessageCount();
    document.getElementById('messageInput').focus();
}

// Handle Enter key in input
function handleKeyPress(event) {
    if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault();
        sendMessage();
    }
}

// Send Message
async function sendMessage() {
    const input = document.getElementById('messageInput');
    const message = input.value.trim();
    
    if (!message) return;

    // Disable input
    input.disabled = true;
    document.getElementById('sendButton').disabled = true;
    
    // Add user message to UI
    addMessageToUI('USER', message);
    input.value = '';
    
    // Show typing indicator
    showTypingIndicator();
    
    try {
        const startTime = Date.now();
        
        const response = await fetch(`${API_BASE_URL}/chat`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-API-KEY': API_KEY
            },
            body: JSON.stringify({
                userId: USER_ID,
                sessionId: currentSessionId,
                message: message,
                sessionName: currentSessionId ? undefined : 'RAG Demo Session'
            })
        });

        removeTypingIndicator();

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Chat request failed');
        }

        const result = await response.json();
        const responseTime = Date.now() - startTime;
        
        // Update session info
        if (!currentSessionId && result.sessionId) {
            currentSessionId = result.sessionId;
            document.getElementById('sessionName').textContent = 'RAG Demo Session';
            document.getElementById('sessionId').textContent = result.sessionId.substring(0, 8) + '...';
        }
        
        // Add assistant message
        addMessageToUI('ASSISTANT', result.response, result.sources, result.retrievalMetadata);
        
        // Update stats
        queryCount++;
        totalResponseTime += responseTime;
        if (result.retrievalMetadata && result.retrievalMetadata.averageScore) {
            totalSimilarity += result.retrievalMetadata.averageScore;
            similarityCount++;
        }
        updateStats();
        
    } catch (error) {
        removeTypingIndicator();
        console.error('Chat error:', error);
        addMessageToUI('SYSTEM', `Error: ${error.message}`, [], null, true);
        showToast('Error', error.message, '❌');
    } finally {
        // Re-enable input
        input.disabled = false;
        document.getElementById('sendButton').disabled = false;
        input.focus();
    }
}

// Add message to UI
function addMessageToUI(sender, content, sources = [], metadata = null, isError = false) {
    const messagesContainer = document.getElementById('chatMessages');
    const messageDiv = document.createElement('div');
    messageDiv.className = 'animate-fade-in';
    
    if (sender === 'USER') {
        messageDiv.innerHTML = `
            <div class="flex justify-end">
                <div class="message-user text-white rounded-lg px-4 py-3 max-w-xl">
                    <div class="flex items-start gap-2">
                        <span class="text-xl">👤</span>
                        <div class="flex-1">
                            <div class="text-xs opacity-75 mb-1">You</div>
                            <div class="whitespace-pre-wrap">${escapeHtml(content)}</div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    } else if (sender === 'ASSISTANT') {
        messageDiv.innerHTML = `
            <div class="flex justify-start">
                <div class="bg-white border border-gray-200 rounded-lg px-4 py-3 max-w-xl shadow-sm">
                    <div class="flex items-start gap-2">
                        <span class="text-xl">🤖</span>
                        <div class="flex-1">
                            <div class="text-xs text-gray-500 mb-1">AI Assistant</div>
                            <div class="whitespace-pre-wrap text-gray-800">${escapeHtml(content)}</div>
                            
                            ${sources && sources.length > 0 ? `
                                <div class="mt-4 pt-4 border-t border-gray-100">
                                    <div class="text-xs font-semibold text-gray-700 mb-2">📚 Sources (${sources.length}):</div>
                                    <div class="space-y-2">
                                        ${sources.map(source => `
                                            <div class="source-card bg-gray-50 rounded p-2 text-xs">
                                                <div class="flex justify-between items-start mb-1">
                                                    <div class="font-semibold text-gray-900">${escapeHtml(source.title)}</div>
                                                    <div class="flex items-center gap-1">
                                                        <span class="text-yellow-500">${getStars(source.relevanceScore)}</span>
                                                        <span class="text-gray-600">${(source.relevanceScore * 100).toFixed(0)}%</span>
                                                    </div>
                                                </div>
                                                <div class="text-gray-600 italic">"${escapeHtml(source.snippet.substring(0, 100))}..."</div>
                                            </div>
                                        `).join('')}
                                    </div>
                                </div>
                            ` : ''}
                            
                            ${metadata ? `
                                <div class="mt-3 pt-3 border-t border-gray-100 text-xs text-gray-500 flex gap-4">
                                    <span>⏱️ ${metadata.totalTimeMs}ms</span>
                                    <span>📦 ${metadata.chunksRetrieved} chunks</span>
                                    ${metadata.averageScore ? `<span>📊 ${(metadata.averageScore * 100).toFixed(0)}% avg</span>` : ''}
                                </div>
                            ` : ''}
                        </div>
                    </div>
                </div>
            </div>
        `;
    } else if (sender === 'SYSTEM') {
        messageDiv.innerHTML = `
            <div class="flex justify-center">
                <div class="bg-red-50 border border-red-200 rounded-lg px-4 py-2 max-w-xl text-sm text-red-700">
                    <span class="text-xl">⚠️</span> ${escapeHtml(content)}
                </div>
            </div>
        `;
    }
    
    messagesContainer.appendChild(messageDiv);
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
    
    messageCount++;
    updateMessageCount();
}

// Show typing indicator
function showTypingIndicator() {
    const messagesContainer = document.getElementById('chatMessages');
    const typingDiv = document.createElement('div');
    typingDiv.id = 'typingIndicator';
    typingDiv.className = 'flex justify-start';
    typingDiv.innerHTML = `
        <div class="bg-gray-100 rounded-lg px-4 py-3">
            <div class="flex items-center gap-2">
                <span class="text-xl">🤖</span>
                <div class="typing-indicator flex gap-1">
                    <span class="w-2 h-2 bg-gray-500 rounded-full"></span>
                    <span class="w-2 h-2 bg-gray-500 rounded-full"></span>
                    <span class="w-2 h-2 bg-gray-500 rounded-full"></span>
                </div>
            </div>
        </div>
    `;
    messagesContainer.appendChild(typingDiv);
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

function removeTypingIndicator() {
    const indicator = document.getElementById('typingIndicator');
    if (indicator) {
        indicator.remove();
    }
}

// Update stats
function updateStats() {
    document.getElementById('queryCount').textContent = queryCount;
    
    if (queryCount > 0) {
        const avgTime = (totalResponseTime / queryCount / 1000).toFixed(1);
        document.getElementById('avgResponse').textContent = `${avgTime}s`;
    }
    
    if (similarityCount > 0) {
        const avgSim = (totalSimilarity / similarityCount * 100).toFixed(0);
        document.getElementById('avgSimilarity').textContent = `${avgSim}%`;
    }
}

function updateMessageCount() {
    document.getElementById('messageCount').textContent = `${messageCount} messages`;
}

// Helper: Convert score to stars
function getStars(score) {
    if (score >= 0.9) return '⭐⭐⭐⭐⭐';
    if (score >= 0.8) return '⭐⭐⭐⭐';
    if (score >= 0.7) return '⭐⭐⭐';
    if (score >= 0.6) return '⭐⭐';
    return '⭐';
}

// Helper: Escape HTML
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Add fade-in animation
const style = document.createElement('style');
style.textContent = `
    @keyframes fade-in {
        from { opacity: 0; transform: translateY(10px); }
        to { opacity: 1; transform: translateY(0); }
    }
    .animate-fade-in {
        animation: fade-in 0.3s ease-out;
    }
`;
document.head.appendChild(style);

console.log('RAG Chat Frontend Initialized! 🚀');
console.log(`API Base URL: ${API_BASE_URL}`);
console.log(`User ID: ${USER_ID}`);

