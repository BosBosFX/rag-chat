// Configuration
const API_BASE_URL = 'http://localhost:8080/api/v1';
const API_KEY = 'dev-frontend-key-12345';
let USER_ID = 'demo-user';

// State
let currentSessionId = null;
let currentSessionName = null;
let currentIsFavorite = false;
let messageCount = 0;
let queryCount = 0;
let totalResponseTime = 0;
let sessions = [];

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    const savedUserId = localStorage.getItem('userId');
    if (savedUserId) {
        USER_ID = savedUserId;
        document.getElementById('userIdInput').value = USER_ID;
    }
    loadStats();
    loadSessions();
});

// Switch User
function switchUser() {
    const newUserId = document.getElementById('userIdInput').value.trim();
    if (!newUserId) {
        showToast('Error', 'User ID cannot be empty', '❌');
        document.getElementById('userIdInput').value = USER_ID;
        return;
    }
    
    USER_ID = newUserId;
    localStorage.setItem('userId', USER_ID);
    
    // Reset state
    currentSessionId = null;
    currentSessionName = null;
    currentIsFavorite = false;
    messageCount = 0;
    queryCount = 0;
    
    // Reload UI
    showToast('User Switched', `Now using: ${USER_ID}`, '👤');
    loadSessions();
    loadStats();
    clearChatWindow();
}

// Load Sessions
async function loadSessions() {
    try {
        const response = await fetch(
            `${API_BASE_URL}/sessions?userId=${USER_ID}&page=0&size=100`, 
            { headers: { 'X-API-KEY': API_KEY } }
        );
        
        if (!response.ok) throw new Error('Failed to load sessions');
        
        const data = await response.json();
        sessions = data.content || [];
        
        renderSessions();
        updateSessionCount();
        
    } catch (error) {
        console.error('Load sessions error:', error);
    }
}

// Render Sessions List
function renderSessions() {
    const container = document.getElementById('sessionsList');
    
    if (sessions.length === 0) {
        container.innerHTML = `
            <div class="p-8 text-center text-gray-400">
                <div class="text-4xl mb-2">💬</div>
                <p class="text-sm">No sessions yet</p>
                <p class="text-xs mt-1">Start a new chat!</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = sessions.map(session => `
        <div 
            class="session-item px-4 py-3 border-b border-gray-100 cursor-pointer ${currentSessionId === session.id ? 'active' : ''}"
            onclick='loadSession("${session.id}")'
        >
            <div class="flex items-start justify-between gap-2">
                <div class="flex-1 min-w-0">
                    <div class="flex items-center gap-1">
                        ${session.isFavorite ? '<span class="text-yellow-500">⭐</span>' : ''}
                        <div class="font-medium text-gray-900 text-sm truncate">${escapeHtml(session.sessionName || 'Untitled Session')}</div>
                    </div>
                    <div class="text-xs text-gray-500 mt-1">${session.messageCount || 0} messages</div>
                    <div class="text-xs text-gray-400">${formatDate(session.createdAt)}</div>
                </div>
            </div>
        </div>
    `).join('');
}

// Load Session and Messages
async function loadSession(sessionId) {
    try {
        // Load session details
        const sessionResponse = await fetch(
            `${API_BASE_URL}/sessions/${sessionId}?userId=${USER_ID}`, 
            { headers: { 'X-API-KEY': API_KEY } }
        );
        
        if (!sessionResponse.ok) throw new Error('Session not found');
        
        const session = await sessionResponse.json();
        currentSessionId = session.id;
        currentSessionName = session.sessionName;
        currentIsFavorite = session.isFavorite;
        
        // Update UI
        document.getElementById('sessionName').textContent = session.sessionName || 'Untitled Session';
        document.getElementById('sessionId').textContent = session.id.substring(0, 13) + '...';
        document.getElementById('favoriteBtn').textContent = session.isFavorite ? '⭐' : '☆';
        
        // Load messages
        const messagesResponse = await fetch(
            `${API_BASE_URL}/sessions/${sessionId}/messages?userId=${USER_ID}&page=0&size=100&sort=createdAt,asc`, 
            { headers: { 'X-API-KEY': API_KEY } }
        );
        
        if (!messagesResponse.ok) throw new Error('Failed to load messages');
        
        const messagesData = await messagesResponse.json();
        const messages = messagesData.content || [];
        
        // Clear and render messages
        const chatContainer = document.getElementById('chatMessages');
        chatContainer.innerHTML = '';
        
        if (messages.length === 0) {
            chatContainer.innerHTML = `
                <div class="text-center py-12">
                    <div class="text-4xl mb-2">💬</div>
                    <p class="text-gray-500">Session loaded! Start chatting...</p>
                </div>
            `;
        } else {
            messages.forEach(msg => {
                const sources = msg.retrievedContext && msg.retrievedContext.sources 
                    ? msg.retrievedContext.sources 
                    : [];
                    
                const metadata = msg.retrievedContext ? {
                    chunksRetrieved: msg.retrievedContext.chunks_retrieved,
                    averageScore: msg.retrievedContext.average_score
                } : null;
                
                addMessageToUI(msg.sender, msg.content, sources, metadata, false, false);
            });
        }
        
        messageCount = messages.length;
        updateMessageCount();
        renderSessions(); // Re-render to highlight active session
        
    } catch (error) {
        console.error('Load session error:', error);
        showToast('Error', error.message, '❌');
    }
}

// Create New Session
function createNewSession() {
    currentSessionId = null;
    currentSessionName = null;
    currentIsFavorite = false;
    messageCount = 0;
    
    document.getElementById('sessionName').textContent = 'New Chat Session';
    document.getElementById('sessionId').textContent = 'No active session';
    document.getElementById('favoriteBtn').textContent = '☆';
    
    clearChatWindow();
    updateMessageCount();
    renderSessions();
    document.getElementById('messageInput').focus();
}

// Clear Chat Window
function clearChatWindow() {
    document.getElementById('chatMessages').innerHTML = `
        <div class="text-center py-12">
            <div class="text-6xl mb-4">🤖</div>
            <h3 class="text-xl font-semibold text-gray-700 mb-2">New Chat Started!</h3>
            <p class="text-gray-500">Ask your first question to begin.</p>
        </div>
    `;
}

// Toggle Favorite
async function toggleFavorite() {
    if (!currentSessionId) {
        showToast('Error', 'No active session', '❌');
        return;
    }
    
    try {
        const newFavorite = !currentIsFavorite;
        
        const response = await fetch(
            `${API_BASE_URL}/sessions/${currentSessionId}/favorite?userId=${USER_ID}`,
            {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-API-KEY': API_KEY
                },
                body: JSON.stringify({ isFavorite: newFavorite })
            }
        );
        
        if (!response.ok) throw new Error('Failed to toggle favorite');
        
        currentIsFavorite = newFavorite;
        document.getElementById('favoriteBtn').textContent = newFavorite ? '⭐' : '☆';
        
        showToast('Success', newFavorite ? 'Added to favorites' : 'Removed from favorites', newFavorite ? '⭐' : '☆');
        loadSessions();
        
    } catch (error) {
        console.error('Toggle favorite error:', error);
        showToast('Error', error.message, '❌');
    }
}

// Rename Session
function renameCurrentSession() {
    if (!currentSessionId) {
        showToast('Error', 'No active session to rename', '❌');
        return;
    }
    
    document.getElementById('newSessionName').value = currentSessionName || '';
    document.getElementById('renameModal').classList.remove('hidden');
}

function hideRenameModal() {
    document.getElementById('renameModal').classList.add('hidden');
}

async function submitRename(event) {
    event.preventDefault();
    
    const newName = document.getElementById('newSessionName').value.trim();
    if (!newName) return;
    
    try {
        const response = await fetch(
            `${API_BASE_URL}/sessions/${currentSessionId}/rename?userId=${USER_ID}`,
            {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-API-KEY': API_KEY
                },
                body: JSON.stringify({ sessionName: newName })
            }
        );
        
        if (!response.ok) throw new Error('Failed to rename session');
        
        currentSessionName = newName;
        document.getElementById('sessionName').textContent = newName;
        hideRenameModal();
        showToast('Success', 'Session renamed', '✏️');
        loadSessions();
        
    } catch (error) {
        console.error('Rename error:', error);
        showToast('Error', error.message, '❌');
    }
}

// Delete Session
function deleteCurrentSession() {
    if (!currentSessionId) {
        showToast('Error', 'No active session to delete', '❌');
        return;
    }
    
    document.getElementById('deleteModal').classList.remove('hidden');
}

function hideDeleteModal() {
    document.getElementById('deleteModal').classList.add('hidden');
}

async function confirmDelete() {
    try {
        const response = await fetch(
            `${API_BASE_URL}/sessions/${currentSessionId}?userId=${USER_ID}`,
            {
                method: 'DELETE',
                headers: { 'X-API-KEY': API_KEY }
            }
        );
        
        if (!response.ok) throw new Error('Failed to delete session');
        
        hideDeleteModal();
        showToast('Success', 'Session deleted', '🗑️');
        
        // Reset to new session
        createNewSession();
        loadSessions();
        
    } catch (error) {
        console.error('Delete error:', error);
        showToast('Error', error.message, '❌');
    }
}

// Load Stats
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

function updateSessionCount() {
    document.getElementById('sessionCount').textContent = sessions.length;
}

// Toast Notification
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

// Upload Modal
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
            const error = await response.json();
            throw new Error(error.message || 'Upload failed');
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

// Handle Enter Key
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
    addMessageToUI('USER', message, [], null, false, true);
    input.value = '';
    
    // Show typing indicator
    showTypingIndicator();
    
    try {
        const startTime = Date.now();
        
        const requestBody = {
            userId: USER_ID,
            message: message
        };
        
        if (currentSessionId) {
            requestBody.sessionId = currentSessionId;
        } else {
            requestBody.sessionName = 'Chat Session - ' + new Date().toLocaleString();
        }
        
        const response = await fetch(`${API_BASE_URL}/chat`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-API-KEY': API_KEY
            },
            body: JSON.stringify(requestBody)
        });

        removeTypingIndicator();

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Chat request failed');
        }

        const result = await response.json();
        const responseTime = Date.now() - startTime;
        
        // Update session info if new session
        if (!currentSessionId && result.sessionId) {
            currentSessionId = result.sessionId;
            currentSessionName = requestBody.sessionName;
            currentIsFavorite = false;
            document.getElementById('sessionName').textContent = requestBody.sessionName;
            document.getElementById('sessionId').textContent = result.sessionId.substring(0, 13) + '...';
            document.getElementById('favoriteBtn').textContent = '☆';
            loadSessions(); // Refresh session list
        }
        
        // Add assistant message
        addMessageToUI('ASSISTANT', result.response, result.sources || [], result.retrievalMetadata, false, true);
        
        // Update stats
        queryCount++;
        totalResponseTime += responseTime;
        updateGlobalStats();
        
    } catch (error) {
        removeTypingIndicator();
        console.error('Chat error:', error);
        addMessageToUI('SYSTEM', `Error: ${error.message}`, [], null, true, true);
        showToast('Error', error.message, '❌');
    } finally {
        // Re-enable input
        input.disabled = false;
        document.getElementById('sendButton').disabled = false;
        input.focus();
    }
}

// Add Message to UI
function addMessageToUI(sender, content, sources = [], metadata = null, isError = false, animate = true) {
    const messagesContainer = document.getElementById('chatMessages');
    
    // Clear welcome message if present
    if (messagesContainer.innerHTML.includes('Welcome to RAG Chat')) {
        messagesContainer.innerHTML = '';
    }
    
    const messageDiv = document.createElement('div');
    messageDiv.className = animate ? 'animate-fade-in' : '';
    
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
                                                    <div class="font-semibold text-gray-900">${escapeHtml(source.title || 'Untitled')}</div>
                                                    <div class="flex items-center gap-1">
                                                        <span class="text-yellow-500">${getStars(source.relevanceScore)}</span>
                                                        <span class="text-gray-600">${(source.relevanceScore * 100).toFixed(0)}%</span>
                                                    </div>
                                                </div>
                                                <div class="text-gray-600 italic">"${escapeHtml((source.snippet || '').substring(0, 100))}..."</div>
                                            </div>
                                        `).join('')}
                                    </div>
                                </div>
                            ` : ''}
                            
                            ${metadata ? `
                                <div class="mt-3 pt-3 border-t border-gray-100 text-xs text-gray-500 flex gap-4">
                                    ${metadata.chunksRetrieved ? `<span>📦 ${metadata.chunksRetrieved} chunks</span>` : ''}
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
    
    if (!isError) {
        messageCount++;
        updateMessageCount();
    }
}

// Typing Indicator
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
    if (indicator) indicator.remove();
}

// Update Stats
function updateGlobalStats() {
    document.getElementById('queryCount').textContent = queryCount;
    
    if (queryCount > 0) {
        const avgTime = (totalResponseTime / queryCount / 1000).toFixed(1);
        document.getElementById('avgResponse').textContent = `${avgTime}s`;
    }
}

function updateMessageCount() {
    document.getElementById('messageCount').textContent = `${messageCount} messages`;
}

// Helpers
function getStars(score) {
    if (score >= 0.9) return '⭐⭐⭐⭐⭐';
    if (score >= 0.8) return '⭐⭐⭐⭐';
    if (score >= 0.7) return '⭐⭐⭐';
    if (score >= 0.6) return '⭐⭐';
    return '⭐';
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    const now = new Date();
    const diff = now - date;
    
    if (diff < 60000) return 'Just now';
    if (diff < 3600000) return `${Math.floor(diff / 60000)}m ago`;
    if (diff < 86400000) return `${Math.floor(diff / 3600000)}h ago`;
    if (diff < 604800000) return `${Math.floor(diff / 86400000)}d ago`;
    
    return date.toLocaleDateString();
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
console.log('Features: User switching, Session management, Favorites, Rename, Delete, History');
