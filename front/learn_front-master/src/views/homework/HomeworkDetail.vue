<template>
  <div class="homework-detail-page">
    <headerPage></headerPage>
    <div class="hero-section">
      <div class="hero-content">
        <h1>作业详情</h1>
        <p>查看作业要求和提交状态</p>
      </div>
    </div>
    <div class="page-content">
      <div class="detail-container">
        <!-- 作业基本信息卡片 -->
        <el-card class="info-card" v-if="homework">
          <div class="info-header">
            <h2 class="homework-title">{{ homework.title }}</h2>
            <el-tag :type="statusTagType" effect="dark">{{ statusText }}</el-tag>
          </div>
          <div class="info-meta">
            <div class="meta-item">
              <i class="el-icon-notebook-2"></i>
              <span>所属课程：{{ homework.courseName }}</span>
            </div>
            <div class="meta-item">
              <i class="el-icon-user"></i>
              <span>发布教师：{{ homework.teacherName }}</span>
            </div>
            <div class="meta-item">
              <i class="el-icon-time"></i>
              <span>时间：{{ formatDate(homework.startTime) }} 至 {{ formatDate(homework.endTime) }}</span>
            </div>
            <div class="meta-item" v-if="homework.submission">
              <i class="el-icon-upload"></i>
              <span>提交状态：{{ submissionStatusText }}</span>
            </div>
            <div class="meta-item" v-if="homework.submission">
              <i class="el-icon-star-on"></i>
              <span>得分：{{ homework.submission.score }} / 100</span>
            </div>
          </div>
          <div class="description">
            <h3>作业要求</h3>
            <div class="description-content" v-html="formatDescription(homework.description)"></div>
          </div>
        </el-card>
        <!-- 提交作业区域 -->
        <el-card class="submit-card" v-if="isStudent && !isExpired">
          <h3>提交作业</h3>
          <div>
            <el-upload
                v-if="homeworkList && homeworkList.length === 0"
                class="upload-demo"
                action="http://localhost:8080/python/uploadCode"
                :data="uploadData"
                :on-success="handleSuccess"
                :on-error="handleError"
                :before-upload="beforeUpload"
                :file-list="fileList">
              <el-button type="primary" class="upload-btn">
                <i class="el-icon-upload"></i>
                选择文件
              </el-button>
              <div slot="tip" class="el-upload__tip">
                <i class="el-icon-info"></i>
                只能上传Python文件（.py格式）
              </div>
            </el-upload>
            <div style="margin-top: 30px">
              <el-alert
                  v-if="homeworkList && homeworkList.length > 0"
                  title="作业已提交"
                  type="success"
                  show-icon
                  :closable="false">
              </el-alert>
              <el-alert
                  v-else
                  title="作业未提交"
                  type="warning"
                  show-icon
                  :closable="false">
              </el-alert>
              <div class="feedback" v-if="homeworkList && homeworkList.length > 0">
                <h4>教师反馈：</h4>
                <p>{{ homeworkList[0].comment }}</p>
              </div>
            </div>
            <div class="code-editor-container">
              <div class="editor-header">
                <h4>在线编辑器</h4>
                <div class="editor-actions">
                  <el-button
                      type="success"
                      size="small"
                      @click="runCode"
                      :loading="running">
                    <i class="el-icon-video-play"></i>
                    运行代码
                  </el-button>
                  <el-button
                      v-if="homeworkList.length > 0"
                      type="primary"
                      size="small"
                      @click="updateCode">
                    <i class="el-icon-download"></i>
                    更新代码
                  </el-button>
                  <el-button
                      v-else
                      type="primary"
                      size="small"
                      @click="downloadCode">
                    <i class="el-icon-download"></i>
                    下载代码
                  </el-button>
                </div>
              </div>
              <monaco-editor
                  v-model="codeContent"
                  language="python"
                  :options="editorOptions"
                  height="300px">
              </monaco-editor>
              <div class="console-output">
                <div class="console-header">
                  <span>控制台输出</span>
                  <el-button
                      type="text"
                      size="mini"
                      @click="clearConsole">
                    <i class="el-icon-delete"></i>
                    清空
                  </el-button>
                </div>
                <pre class="output-content">{{ consoleOutput }}</pre>
              </div>
            </div>
          </div>
        </el-card>
        <!-- 已过期提示 -->
        <el-card class="expired-card" v-if="isExpired">
          <el-alert
              title="作业提交已截止"
              type="error"
              description="当前时间已超过作业截止时间，无法提交"
              show-icon>
          </el-alert>
        </el-card>
      </div>
    </div>
    <bottomPage></bottomPage>
  </div>
</template>

<script>
import headerPage from "@/components/header/header"
import bottomPage from "@/components/bottom/bottom"
import {getHomeworkDetail, getRunCodeResult} from '@/api/homework'
import { formatDate } from '@/utils/date'
import MonacoEditor from 'monaco-editor-vue'
import {getUserInfo} from "@/utils/role";
import axios from "axios";

export default {
  name: 'HomeworkDetail',
  components: {
    headerPage,
    bottomPage,
    MonacoEditor
  },
  data() {
    return {
      homework: {
        id: null,
        title: '',
        description: '',
        startTime: null,
        endTime: null,
        courseName: '',
        teacherName: '',
        templateCode: '',
        submission: null
      },
      uploadData: {
        homeworkId: ''
      },
      fileList: [],
      isStudent: true, // 根据实际用户角色设置
      loading: false,
      codeContent: '# 在这里编写你的Python代码',
      consoleOutput: '',
      running: false,
      editorOptions: {
        automaticLayout: true,
        minimap: { enabled: false },
        fontSize: 14,
        lineNumbers: 'on',
        theme: 'vs-dark',
        scrollBeyondLastLine: false,
        renderWhitespace: 'selection',
        wordWrap: 'on'
      },
      homeworkList:[]
    }
  },
  computed: {
    statusText() {
      const now = new Date()
      if (now < new Date(this.homework.startTime)) return '未开始'
      if (now > new Date(this.homework.endTime)) return '已截止'
      return '进行中'
    },
    statusTagType() {
      switch (this.statusText) {
        case '未开始': return 'info'
        case '进行中': return 'success'
        case '已截止': return 'danger'
        default: return ''
      }
    },
    submissionStatusText() {
      if (!this.homework.submission) return '未提交'
      switch (this.homework.submission.submissionStatus) {
        case 1: return '已保存草稿'
        case 2: return '已提交待批改'
        case 3: return '已批改'
        default: return '未知状态'
      }
    },
    isExpired() {
      return new Date() > new Date(this.homework.endTime)
    }
  },
  created() {
    this.uploadData.homeworkId = this.$route.query.id
    this.uploadData.userId = getUserInfo().id
    this.uploadData.userName = getUserInfo().userName
    this.fetchHomeworkDetail()
    this.getHomeWork()
  },
  methods: {
    handleError() {
      this.$message.error('上传失败，请重试')
    },
    handleSuccess(response) {
      if (response.success) {
        this.$message({
          message: '作业提交成功！',
          type: 'success'
        })
        this.getHomeWork()
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    async getHomeWork() {
      const r = await axios.post('http://localhost:8080/python/getPythonCodePage', {
        homeworkId: this.$route.query.id,
        userId: getUserInfo().id,
        pageNumber: 1,
        pageSize: 100
      })
      this.homeworkList = r.data.data.records
      if(this.homeworkList.length > 0) {
        this.codeContent = this.homeworkList[0].codeContent
      }
    },
    async runCode() {
      if (!this.codeContent.trim()) {
        this.$message.warning('请输入要执行的代码')
        return
      }
      this.running = true
      this.consoleOutput += '$ 正在执行代码...\n'
      try {
        const res = await getRunCodeResult({
          code: this.codeContent,
        })
        if(res.error) {
           this.consoleOutput += res.error + '\n'
           this.consoleOutput += `$ 执行出错 (${res.execution_time}ms)\n`
        } else {
           this.consoleOutput += res.output + '\n'
           this.consoleOutput += `$ 执行完成 (${res.execution_time}ms)\n`
        }
       
      } catch (error) {
        this.consoleOutput += '! 执行出错:\n'
        this.consoleOutput += error.response?.data?.message || error.message + '\n'
      } finally {
        this.running = false
        // 滚动到底部
        this.$nextTick(() => {
          const consoleEl = document.querySelector('.output-content')
          console.log(consoleEl)
          if (consoleEl) consoleEl.scrollTop = consoleEl.scrollHeight
        })
      }
    },
    downloadCode() {
      if (!this.codeContent.trim()) {
        this.$message.warning('没有可下载的代码内容')
        return
      }
      const blob = new Blob([this.codeContent], { type: 'text/x-python' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')

      link.href = url
      link.download = `assignment_${this.homework.id}_${Date.now()}.py`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)

      this.$message.success('代码下载成功')
    },
    async updateCode() {
      this.homeworkList[0].codeContent = this.codeContent
      const r = await axios.post('http://localhost:8080/python/updatePythonCode', this.homeworkList[0])
      if(r.data.success) {
        this.$message.success('更新成功')

      }
    },
    clearConsole() {
      this.consoleOutput = ''
    },
    async fetchHomeworkDetail() {
      this.loading = true
      try {
        console.log(this.$route.query)
        const res = await getHomeworkDetail({
          id: this.$route.query.id
        })
        this.homework = res.data
      } catch (error) {
        this.$message.error('获取作业详情失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    formatDate(date) {
      return formatDate(date, 'YYYY-MM-DD HH:mm')
    },
    formatDescription(desc) {
      return desc?.replace(/\n/g, '<br>') || '暂无详细要求'
    },
    beforeUpload(file) {
      const isPython = file.type === 'text/x-python' || file.name.endsWith('.py')
      if (!isPython) {
        this.$message.error('只能上传Python文件!')
        return false
      }
      return true
    }
  }
}
</script>

<style scoped>
.homework-detail-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.hero-section {
  background: linear-gradient(135deg, #1e3c88 0%, #2850c3 100%);
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
  position: relative;
}

.hero-section::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40px;
  background: linear-gradient(to bottom right, transparent 49.5%, #f5f7fa 50%);
}

.hero-content {
  max-width: 800px;
  padding: 0 20px;
  z-index: 1;
}

.hero-content h1 {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 10px;
  letter-spacing: 2px;
}

.hero-content p {
  font-size: 16px;
  opacity: 0.9;
}

.page-content {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin: -40px auto 60px;
  padding: 0 20px;
  z-index: 2;
  position: relative;
}

.detail-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card, .submit-card, .expired-card {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.homework-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.info-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 14px;
}

.meta-item i {
  margin-right: 8px;
  color: #909399;
}

.description {
  margin-top: 20px;
}

.description h3 {
  color: #303133;
  margin-bottom: 10px;
}

.description-content {
  line-height: 1.6;
  color: #606266;
}

.submit-card {
  margin-top: 20px;
}

.submit-card h3 {
  margin-top: 0;
  color: #303133;
}

.upload-btn {
  background-color: #1e3c88;
  border-color: #1e3c88;
  padding: 12px 20px;
}

.upload-btn:hover {
  background-color: #2850c3;
  border-color: #2850c3;
}

.el-upload__tip {
  color: #606266;
  font-size: 14px;
  margin-top: 10px;
}

.code-editor {
  margin-top: 20px;
}

.code-editor h4 {
  margin: 15px 0 10px;
  color: #303133;
}

.feedback {
  margin-top: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.feedback h4 {
  margin-top: 0;
  color: #303133;
}

.feedback p {
  color: #606266;
  line-height: 1.6;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-section {
    height: 180px;
  }

  .hero-content h1 {
    font-size: 26px;
  }

  .hero-content p {
    font-size: 14px;
  }

  .page-content {
    margin-top: -40px;
    padding: 0 15px;
  }

  .info-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .info-meta {
    flex-direction: column;
    gap: 10px;
  }
}

.code-editor-container {
  width: 100%;
  margin-top: 20px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 15px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #e6e6e6;
}

.editor-header h4 {
  margin: 0;
  font-size: 14px;
  color: #333;
}

.editor-actions {
  display: flex;
  gap: 10px;
}

.console-output {
  border-top: 1px solid #e6e6e6;
  background-color: #1e1e1e;
  color: #d4d4d4;
  font-family: 'Consolas', 'Monaco', monospace;
  max-height: 200px;
  overflow-y: auto;
}

.console-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 5px 15px;
  background-color: #252526;
  font-size: 13px;
}

.output-content {
  margin: 0;
  padding: 10px 15px;
  white-space: pre-wrap;
  line-height: 1.5;
  font-size: 13px;
  min-height: 60px;
}

/* 控制台输出颜色 */
.output-content {
  color: #d4d4d4;
}
.output-content >>> .error {
  color: #f48771;
}
.output-content >>> .success {
  color: #4ec9b0;
}

/* 暗色主题优化 */
.dark-mode .code-editor-container {
  border-color: #434343;
}
.dark-mode .editor-header {
  background-color: #252526;
  border-color: #434343;
}
</style>
