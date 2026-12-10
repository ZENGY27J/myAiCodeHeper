(() => {
  const API_URL = '/ai/chat';
  const STORAGE_KEY = 'my-code-helper:memoryId';
  const MAX_TEXTAREA_HEIGHT = 160;

  const messagesEl = document.getElementById('messages');
  const emptyState = document.getElementById('emptyState');
  const errorBanner = document.getElementById('errorBanner');
  const input = document.getElementById('messageInput');
  const sendBtn = document.getElementById('sendBtn');
  const newChatBtn = document.getElementById('newChatBtn');
  const statusEl = document.getElementById('status');
  const sessionLabel = document.getElementById('sessionLabel');

  let memoryId = restoreMemoryId();
  let isStreaming = false;
  let abortController = null;
  let abortingForNewChat = false;

  sessionLabel.textContent = `当前会话 #${memoryId}`;
  autoResize();
  updateSendState();

  newChatBtn.addEventListener('click', startNewChat);
  sendBtn.addEventListener('click', submitCurrentInput);

  input.addEventListener('input', () => {
    autoResize();
    updateSendState();
  });

  input.addEventListener('keydown', event => {
    if (event.key !== 'Enter' || event.shiftKey || event.isComposing) return;
    event.preventDefault();
    submitCurrentInput();
  });

  function restoreMemoryId() {
    try {
      const saved = Number(sessionStorage.getItem(STORAGE_KEY));
      if (Number.isInteger(saved) && saved > 0) return saved;
    } catch (_) {
    }
    return createMemoryId();
  }

  function createMemoryId(previous) {
    let id;
    do {
      id = Math.floor(Math.random() * 2147483646) + 1;
    } while (id === previous);
    return id;
  }

  function saveMemoryId() {
    try {
      sessionStorage.setItem(STORAGE_KEY, String(memoryId));
    } catch (_) {
    }
  }

  function startNewChat() {
    if (abortController) {
      abortingForNewChat = true;
      abortController.abort();
    }

    messagesEl.querySelectorAll('.message').forEach(node => node.remove());
    emptyState.hidden = false;
    hideError();

    input.value = '';
    autoResize();

    memoryId = createMemoryId(memoryId);
    saveMemoryId();
    sessionLabel.textContent = `当前会话 #${memoryId}`;

    updateSendState();
    input.focus();
  }

  function submitCurrentInput() {
    const text = input.value.trim();
    if (!text || isStreaming) return;

    input.value = '';
    autoResize();
    updateSendState();
    hideError();

    sendMessage(text);
  }

  async function sendMessage(text) {
    isStreaming = true;
    updateSendState();
    setStatus(true);

    emptyState.hidden = true;
    appendMessage('user', text);
    const assistantMessage = appendMessage('assistant', '', {
      streaming: true,
      waiting: true
    });
    const bubble = assistantMessage.querySelector('.bubble');

    const controller = new AbortController();
    abortController = controller;

    let received = '';
    let gotAnyChunk = false;

    try {
      const params = new URLSearchParams({
        memoryId: String(memoryId),
        message: text
      });

      const response = await fetch(`${API_URL}?${params.toString()}`, {
        method: 'GET',
        headers: { Accept: 'text/event-stream' },
        signal: controller.signal,
        cache: 'no-store'
      });

      if (!response.ok) {
        const detail = await response.text().catch(() => '');
        throw new Error(`HTTP ${response.status}${detail ? `：${detail.slice(0, 160)}` : ''}`);
      }

      if (!response.body) {
        throw new Error('当前浏览器不支持流式响应');
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder('utf-8');
      let buffer = '';

      while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        buffer += decoder.decode(value, { stream: true });

        const blocks = buffer.split(/\r?\n\r?\n/);
        buffer = blocks.pop() || '';

        for (const block of blocks) {
          const chunk = readSseData(block);
          if (chunk !== null && chunk !== '') appendChunk(chunk);
        }
      }

      buffer += decoder.decode();
      if (buffer.trim()) {
        const chunk = readSseData(buffer);
        if (chunk !== null && chunk !== '') appendChunk(chunk);
      }

      if (!gotAnyChunk) {
        setBubbleText('模型没有返回内容，请稍后再试。');
        assistantMessage.classList.add('error');
        showError('模型没有返回内容');
      }
    } catch (error) {
      if (error.name === 'AbortError') {
        if (!abortingForNewChat) {
          setBubbleText(received ? `${received}\n\n（已取消）` : '（已取消）');
        }
      } else {
        const message = error instanceof Error ? error.message : String(error);
        setBubbleText(
          received
            ? `${received}\n\n[生成失败：${message}]`
            : `[请求失败：${message}]`
        );
        assistantMessage.classList.add('error');
        showError(`请求失败：${message}`);
      }
    } finally {
      assistantMessage.classList.remove('streaming', 'waiting');
      if (abortController === controller) abortController = null;
      abortingForNewChat = false;
      isStreaming = false;
      setStatus(false);
      updateSendState();
      scrollToBottom();
      input.focus();
    }

    function appendChunk(chunk) {
      if (!gotAnyChunk) {
        gotAnyChunk = true;
        assistantMessage.classList.remove('waiting');
        bubble.classList.remove('typing');
        bubble.textContent = '';
      }
      received += chunk;
      bubble.textContent = received;
      scrollToBottom();
    }

    function setBubbleText(text) {
      bubble.classList.remove('typing');
      bubble.textContent = text;
    }
  }

  function readSseData(block) {
    const dataLines = block
      .split(/\r?\n/)
      .filter(line => line.startsWith('data:'))
      .map(line => line.slice(5).replace(/^ /, ''));

    if (!dataLines.length) return null;
    return dataLines.join('\n');
  }

  function appendMessage(role, text, options = {}) {
    const message = document.createElement('article');
    message.className = [
      'message',
      role,
      options.streaming ? 'streaming' : '',
      options.waiting ? 'waiting' : ''
    ].filter(Boolean).join(' ');

    const meta = document.createElement('div');
    meta.className = 'meta';
    meta.textContent = `${role === 'user' ? '你' : 'AI'} · ${formatTime()}`;

    const bubble = document.createElement('div');
    bubble.className = 'bubble';

    if (options.waiting) {
      bubble.classList.add('typing');
      bubble.innerHTML = '<span></span><span></span><span></span>';
    } else {
      bubble.textContent = text;
    }

    message.append(meta, bubble);
    messagesEl.appendChild(message);
    scrollToBottom();
    return message;
  }

  function autoResize() {
    input.style.height = 'auto';
    input.style.height = `${Math.min(input.scrollHeight, MAX_TEXTAREA_HEIGHT)}px`;
  }

  function updateSendState() {
    sendBtn.disabled = !input.value.trim() || isStreaming;
    sendBtn.querySelector('.send-text').textContent = isStreaming ? '生成中…' : '发送';
  }

  function setStatus(active) {
    statusEl.hidden = !active;
  }

  function showError(text) {
    errorBanner.textContent = text;
    errorBanner.hidden = false;
  }

  function hideError() {
    errorBanner.textContent = '';
    errorBanner.hidden = true;
  }

  function scrollToBottom() {
    requestAnimationFrame(() => {
      messagesEl.scrollTop = messagesEl.scrollHeight;
    });
  }

  function formatTime() {
    return new Date().toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }
})();
