<template>
    <div class="page-wrapper">
      <!-- 站点公共头部 -->
      <headerPage />
  
      <!-- 主体区域 -->
      <main class="chat-main">
        <div class="chat-container">
          <div class="chat-box" ref="chatBox">
            <div
              v-for="(msg,i) in history"
              :key="i"
              :class="['message-row', msg[2]==='user'?'user-row':'bot-row']"
            >
              <div class="message-container">
                <div class="avatar">
                  <svg v-if="msg[2]==='user'" viewBox="0 0 24 24">
                    <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                  </svg>
                  <svg v-else viewBox="0 0 24 24">
                    <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/>
                  </svg>
                </div>
                <div class="message-content">
                  <div v-if="isCodeBlock(msg[0])" v-html="formatCodeBlock(msg[0])"></div>
                  <div v-else v-html="msg[0].replace(/\n/g,'<br>')"></div>
                </div>
              </div>
            </div>
          </div>
  
          <!-- 输入区 -->
          <div class="input-box">
            <div class="input-container">
              <textarea
                ref="queryInput"
                v-model="query"
                placeholder="给教学一体机助手发送消息..."
                @input="adjustHeight"
                @keydown.enter.exact.prevent="sendQuery"
                @keydown.enter.shift.stop
              />
              <button class="send-button" @click="sendQuery">
                <svg viewBox="0 0 24 24"><path d="M2 12L22 2 13 13 22 22Z"/></svg>
              </button>
            </div>
          </div>
        </div>
      </main>
  
      <!-- 站点公共底部 -->
      <bottomPage />
    </div>
  </template>
  
  <script>
  import headerPage from "@/components/header/header.vue";
  import bottomPage from "@/components/bottom/bottom.vue";
  import hljs from "highlight.js";
  import "highlight.js/styles/default.css";
  
  /* 固定后端地址（带协议和端口） */
  const LLM_BASE = "http://211.71.76.152:11434";
  
  export default {
    name: "ChatBot",
    components: { headerPage, bottomPage },
    data() {
      return { query: "", history: [], model: "deepseek-r1:1.5b" };
    },
    mounted() { this.scrollBottom(); },
    updated() { this.scrollBottom(); },
    methods: {
      /* 发送消息 */
      async sendQuery() {
        if (!this.query.trim()) return;
  
        const ask = this.query.trim();
        this.history.push([ask, "", "user"]);
        this.query = "";
  
        const payload = {
          model: this.model,
          prompt: ask,
          stream: false,
          options: {num_gpu: 0}
        };
  
  
        try {
          const res = await fetch(`${LLM_BASE}/api/generate`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
          });
  
  
          if (!res.ok) throw new Error(`HTTP ${res.status}`);
          const data = await res.json();
          this.history.push([data.response || "(无回复)", "", "bot"]);
        } catch (e) {
          console.error(e);
          this.history.push(["发生错误，无法接收响应。", "", "bot"]);
        }
      },
  
      /* 滚动到底 */
      scrollBottom() {
        this.$nextTick(() => {
          const box = this.$refs.chatBox;
          if (box) box.scrollTop = box.scrollHeight;
        });
      },
  
      /* 自适应文本域高度 */
      adjustHeight() {
        const ta = this.$refs.queryInput;
        ta.style.height = "auto";
        const max = parseInt(getComputedStyle(ta).lineHeight) * 4;
        ta.style.height = Math.min(ta.scrollHeight, max) + "px";
      },
  
      /* 代码块高亮 */
      isCodeBlock(txt) { return txt.startsWith("```") && txt.endsWith("```"); },
      formatCodeBlock(txt) {
        const code = txt.slice(3, -3).trim();
        return `<pre><code>${hljs.highlightAuto(code).value}</code></pre>`;
      }
    }
  };
  </script>
  
  <style scoped>
  /* —— 布局 —— */
  .page-wrapper {
    height: 100%;
    display: flex;
    flex-direction: column;
    background: #f7f7f8;
  }
  
  .chat-main {
    flex: 1;
    display: flex;
    justify-content: center;
    overflow: hidden;
    background: #f7f7f8;
  }
  
  .chat-container {
    width: 100%;
    max-width: 800px;
    display: flex;
    flex-direction: column;
    height: 100%;
  }
  
  /* —— 聊天记录 —— */
  .chat-box {
    flex: 1;
    overflow-y: auto;
    padding: 0;
  }
  
  .message-row {
    padding: 24px 0;
    width: 100%;
  }
  
  .bot-row {
    background: white;
  }
  
  .message-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 0 24px;
    display: flex;
    gap: 16px;
  }
  
  .avatar {
    width: 30px;
    height: 30px;
    border-radius: 2px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }
  
  .user-row .avatar {
    background: #1e3c88;
  }
  
  .bot-row .avatar {
    background: #2c5282;
  }
  
  .avatar svg {
    width: 20px;
    height: 20px;
    fill: white;
  }
  
  .message-content {
    font-size: 14px;
    line-height: 1.6;
    padding-right: 100px;
  }
  
  /* —— 输入区 —— */
  .input-box {
    padding: 24px;
    background: #f7f7f8;
  }
  
  .input-container {
    max-width: 800px;
    margin: 0 auto;
    position: relative;
    background: white;
    border: 1px solid #e5e7eb;
    border-radius: 12px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  }
  
  .input-box textarea {
    width: 100%;
    resize: none;
    border: none;
    outline: none;
    font-size: 14px;
    line-height: 1.6;
    padding: 12px 50px 12px 16px;
    max-height: 200px;
    min-height: 44px;
    background: transparent;
  }
  
  .send-button {
    position: absolute;
    right: 8px;
    bottom: 8px;
    width: 28px;
    height: 28px;
    border: none;
    border-radius: 6px;
    background: #1e3c88;
    color: white;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: background-color 0.2s;
  }
  
  .send-button:hover {
    background: #2c5282;
  }
  
  .send-button svg {
    width: 16px;
    height: 16px;
    fill: white;
  }
  
  /* 代码块 */
  pre {
    background: #f8f9fa;
    margin: 8px 0;
    padding: 12px;
    border-radius: 6px;
    overflow: auto;
    font-size: 13px;
  }
  
  code {
    font-family: Monaco, Menlo, Consolas, 'Courier New', monospace;
  }
  
  /* 滚动条样式 */
  ::-webkit-scrollbar {
    width: 6px;
  }
  
  ::-webkit-scrollbar-track {
    background: transparent;
  }
  
  ::-webkit-scrollbar-thumb {
    background: #d1d5db;
    border-radius: 3px;
  }
  
  ::-webkit-scrollbar-thumb:hover {
    background: #9ca3af;
  }
  </style>
  