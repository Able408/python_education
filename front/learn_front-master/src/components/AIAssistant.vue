<template>
    <div class="ai-assistant">
      <!-- 聊天窗口 -->
      <div v-if="isOpen" class="chat-window">
        <div class="chat-header">
          <span>AI 助手</span>
          <el-button type="text" @click="isOpen = false">
            <i class="el-icon-close"></i>
          </el-button>
        </div>
        <div class="chat-messages" ref="messageContainer">
          <div v-for="(message, index) in messages" :key="index" 
               :class="['message', message.type]">
            {{ message.content }}
          </div>
        </div>
        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            placeholder="请输入您的问题..."
            @keyup.enter="sendMessage"
          >
            <el-button slot="append" @click="sendMessage">发送</el-button>
          </el-input>
        </div>
      </div>
      
      <!-- 悬浮按钮 -->
      <div class="floating-button" @click="toggleChat">
        <i class="el-icon-chat-dot-round"></i>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    name: 'AIAssistant',
    data() {
      return {
        isOpen: false,
        inputMessage: '',
        messages: []
      }
    },
    methods: {
      toggleChat() {
        this.isOpen = !this.isOpen
      },
      async sendMessage() {
        if (!this.inputMessage.trim()) return
        
        // 添加用户消息
        this.messages.push({
          type: 'user',
          content: this.inputMessage
        })
        
        const userMessage = this.inputMessage
        this.inputMessage = ''
        
        // 这里添加调用大模型的逻辑
        try {
          // 模拟AI响应
          const response = await this.mockAIResponse(userMessage)
          this.messages.push({
            type: 'ai',
            content: response
          })
        } catch (error) {
          this.messages.push({
            type: 'ai',
            content: '抱歉，我遇到了一些问题，请稍后再试。'
          })
        }
        
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      },
      scrollToBottom() {
        const container = this.$refs.messageContainer
        container.scrollTop = container.scrollHeight
      },
      // 模拟AI响应的方法，实际使用时需要替换为真实的API调用
      mockAIResponse(message) {
        return new Promise((resolve) => {
          setTimeout(() => {
            resolve(`我收到了您的消息："${message}"，这是一个模拟的响应。`)
          }, 1000)
        })
      }
    }
  }
  </script>
  
  <style lang="less" scoped>
  .ai-assistant {
    position: fixed;
    right: 20px;
    bottom: 20px;
    z-index: 1000;
    
    .floating-button {
      width: 60px;
      height: 60px;
      background-color: #409EFF;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
      transition: all 0.3s;
      
      i {
        font-size: 24px;
        color: white;
      }
      
      &:hover {
        transform: scale(1.1);
      }
    }
    
    .chat-window {
      position: absolute;
      bottom: 80px;
      right: 0;
      width: 350px;
      height: 500px;
      background: white;
      border-radius: 8px;
      box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
      display: flex;
      flex-direction: column;
      
      .chat-header {
        padding: 10px 15px;
        background: #409EFF;
        color: white;
        border-radius: 8px 8px 0 0;
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      
      .chat-messages {
        flex: 1;
        padding: 15px;
        overflow-y: auto;
        
        .message {
          margin-bottom: 10px;
          padding: 8px 12px;
          border-radius: 4px;
          max-width: 80%;
          
          &.user {
            background: #409EFF;
            color: white;
            margin-left: auto;
          }
          
          &.ai {
            background: #f4f4f5;
            color: #333;
            margin-right: auto;
          }
        }
      }
      
      .chat-input {
        padding: 15px;
        border-top: 1px solid #eee;
      }
    }
  }
  </style> 