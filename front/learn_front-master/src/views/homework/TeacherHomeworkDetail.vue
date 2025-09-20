<template>
  <div class="teacher-homework-detail-page">
    <headerPage></headerPage>

    <div class="hero-section">
      <div class="hero-content">
        <h1>作业批改</h1>
        <p>查看学生提交情况并进行批改</p>
      </div>
    </div>

    <div class="page-content">
      <div class="detail-container">
        <!-- 作业基本信息 -->
        <el-card class="info-card">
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
              <i class="el-icon-time"></i>
              <span>时间：{{ formatDate(homework.startTime) }} 至 {{ formatDate(homework.endTime) }}</span>
            </div>
            <div class="meta-item">
              <i class="el-icon-user"></i>
              <span>提交情况：{{ submittedCount }} / {{ totalStudents }}</span>
            </div>
          </div>

          <div class="description">
            <h3>作业要求</h3>
            <div class="description-content" v-html="formatDescription(homework.description)"></div>
          </div>
        </el-card>

        <!-- 学生提交列表 -->
        <el-card class="submissions-card">
          <div class="submissions-header">
            <h3>学生提交列表</h3>
            <div>
              <el-button
                  size="mini"
                  type="success"
                  @click="downloadAll">
                下载全部
              </el-button> 
              <el-button
                  size="mini"
                  type="warning"
                  @click="handleCompareCode">
                代码对比
              </el-button>
            </div> 
          </div> 

          <el-table
              :data="filteredSubmissions"
              style="width: 100%"
              border
              highlight-current-row
              @current-change="handleStudentSelect">
            <el-table-column prop="userName" label="学生姓名"></el-table-column>
            <el-table-column prop="status" label="提交状态">
              <template slot-scope="scope">
                <el-tag :type="scope.row.submission ? 'success' : 'danger'">
                  {{ scope.row.submission ? '已提交' : '未提交' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="提交时间" >
              <template slot-scope="scope">
                {{ scope.row.submission ? formatDate(scope.row.submission.updateTime) : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="分数" >
              <template slot-scope="scope">
                {{ scope.row.submission ? scope.row.submission.score : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" >
              <template slot-scope="scope">
                <el-button
                    size="mini"
                    @click="viewSubmission(scope.row)"
                    :disabled="!scope.row.submission">
                  查看
                </el-button>
                <el-button
                    size="mini"
                    type="primary"
                    @click="gradeSubmission(scope.row)"
                    v-if="scope.row.submission">
                  批改
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
                :current-page="pagination.current"
                :page-sizes="[10, 20, 50]"
                :page-size="pagination.size"
                layout="total, sizes, prev, pager, next, jumper"
                :total="pagination.total">
            </el-pagination>
          </div>
        </el-card>

        <!-- 学生提交详情 -->
        <el-card class="submission-detail-card" v-if="selectedSubmission && selectedSubmission.submission">
          <div class="detail-header">
            <h3>{{ selectedSubmission.userName }} ({{ selectedSubmission.userId }}) 的提交</h3>
            <div class="action-buttons">
              <el-button
                  type="success"
                  size="small"
                  @click="runStudentCode"
                  :loading="running">
                <i class="el-icon-video-play"></i>
                运行代码
              </el-button>
              <el-button
                  type="primary"
                  size="small"
                  @click="downloadStudentCode">
                <i class="el-icon-download"></i>
                下载代码
              </el-button>
            </div>
          </div>

          <div class="code-editor-container">
            <monaco-editor
                v-model="selectedSubmission.submission.codeContent"
                language="python"
                :options="editorOptions"
                height="300px">
            </monaco-editor>

            <div class="console-output">
              <div class="console-header">
                <span>执行结果</span>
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

          <!-- 评分区域 -->
          <div class="grading-area" v-if="isGrading">
            <h4>作业评分</h4>
            <el-form :model="gradeForm" label-width="80px">
              <el-form-item label="分数">
                <el-input-number
                    v-model="gradeForm.score"
                    :min="0"
                    :max="100"
                    :step="1"
                    controls-position="right">
                </el-input-number>
              </el-form-item>
              <el-form-item label="评语">
                <el-input
                    type="textarea"
                    :rows="4"
                    v-model="gradeForm.comment"
                    placeholder="请输入评语...">
                </el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="submitGrade">提交评分</el-button>
                <el-button @click="cancelGrade">取消</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 已评分显示 -->
          <div class="grading-result" v-if="selectedSubmission.submission.submissionStatus === 3">
            <h4>评分结果</h4>
            <div class="result-content">
              <p><strong>分数：</strong>{{ selectedSubmission.submission.score }} / 100</p>
              <p><strong>评语：</strong>{{ selectedSubmission.submission.feedback || '无' }}</p>
              <p><strong>批改时间：</strong>{{ formatDate(selectedSubmission.submission.updatedAt) }}</p>
            </div>
          </div>
        </el-card>

        <!-- 未提交提示 -->
        <el-card class="empty-card" v-if="selectedSubmission && !selectedSubmission.submission">
          <el-empty description="该学生尚未提交作业"></el-empty>
        </el-card>
      </div>
    </div>

    <el-drawer
        title="代码分析结果"
        :visible.sync="drawerVisible"
        direction="rtl"
        size="70%"

        :before-close="handleDrawerClose">

      <!-- 运行结果 -->
      <div v-if="analysisResults"  style="padding: 10px">
        <h3>代码运行结果</h3>
        <div class="result-grid">
          <el-card v-for="(result, index) in analysisResults.execution_results" :key="index" class="result-card">
            <div slot="header">
              <span>{{ result.filename }}</span>
              <small class="text-muted">执行时间: {{ result.execution_time }}秒</small>
            </div>
            <div>
              <h6>输出:</h6>
              <pre class="output-box">{{ result.output || '(无输出)' }}</pre>
              <div v-if="result.error">
                <h6 class="error-title">错误:</h6>
                <pre class="error-box">{{ result.error }}</pre>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 查重结果 -->
        <div v-if="analysisResults.plagiarism_results && analysisResults.plagiarism_results.length > 0">
          <h3 class="section-title">代码查重结果</h3>
          <el-alert type="info" :closable="false">
            系统检测到以下文件对具有较高的相似度（相似度>70%可能存在抄袭）
          </el-alert>

          <el-table :data="analysisResults.plagiarism_results" border style="width: 100%; margin-top: 20px;">
            <el-table-column prop="file1" label="文件1"></el-table-column>
            <el-table-column prop="file2" label="文件2"></el-table-column>
            <el-table-column prop="similarity" label="相似度" width="120">
              <template slot-scope="scope">
                {{ scope.row.similarity }}%
                <el-tag :type="getSimilarityTagType(scope.row.similarity)" size="mini">
                  {{ getSimilarityTagText(scope.row.similarity) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>

          <!-- 相似度热图 -->
          <div v-if="analysisResults.chart_path" class="heatmap-container">
            <h4 class="section-title">相似度热图</h4>
            <el-image :src="'/pyServer' + analysisResults.chart_path" fit="contain"></el-image>
          </div>
        </div>
      </div>

      <div v-else class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>
    </el-drawer>

    <bottomPage></bottomPage>
  </div>
</template>

<script>
import headerPage from "@/components/header/header"
import bottomPage from "@/components/bottom/bottom"
import {analyze, getCourseStudents, getHomeworkDetail, getRunCodeResult,} from '@/api/homework'
import {formatDate} from '@/utils/date'
import MonacoEditor from 'monaco-editor-vue'
import axios from "axios";
import JSZip from 'jszip'
import FileSaver from 'file-saver'

export default {
  name: 'TeacherHomeworkDetail',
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
        teacherName: ''
      },
      courseStudents: [], // 课程所有学生
      studentSubmissions: [], // 学生提交记录
      combinedData: [], // 合并后的数据
      selectedSubmission: null,
      searchStudent: '',
      filterStatus: '',
      consoleOutput: '',
      running: false,
      isGrading: false,
      gradeForm: {
        score: 0,
        feedback: ''
      },
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      totalStudents: 0,
      submittedCount: 0,
      editorOptions: {
        readOnly: true,
        automaticLayout: true,
        minimap: { enabled: false },
        fontSize: 14,
        lineNumbers: 'on',
        theme: 'vs-dark'
      },
      drawerVisible: false,
      analysisResults: null,
      selectedFiles: [], // 用于存储选择的文件
      loadingAnalysis: false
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
    filteredSubmissions() {
      let result = this.combinedData

      // 按学生姓名/学号搜索
      if (this.searchStudent) {
        const search = this.searchStudent.toLowerCase()
        result = result.filter(item =>
            item.studentName.toLowerCase().includes(search) ||
            item.studentId.toLowerCase().includes(search)
        )
      }

      // 按状态筛选
      if (this.filterStatus) {
        if (this.filterStatus === 'submitted') {
          result = result.filter(item => item.submission)
        } else if (this.filterStatus === 'not_submitted') {
          result = result.filter(item => !item.submission)
        }
      }

      return result
    }
  },
  created() {
    this.fetchHomeworkDetail()
    this.fetchCourseStudents()
  },
  methods: {
    async fetchHomeworkDetail() {
      try {
        const res = await getHomeworkDetail({
          id:this.$route.query.id
        })
        this.homework = res.data
      } catch (error) {
        this.$message.error('获取作业详情失败')
      }
    },

    async fetchCourseStudents() {
      try {
        const res = await getCourseStudents({
          taskId: this.$route.query.taskId,
          pageNumber:1,
          pageSize:999
        })
        this.courseStudents = res.data.records
        this.totalStudents = res.data.total
        this.fetchStudentSubmissions()
      } catch (error) {
        this.$message.error('获取学生列表失败')
      }
    },

    async fetchStudentSubmissions() {
      try {
        const res = await axios.post('http://localhost:8080/python/getPythonCodePage', {
          homeworkId: this.$route.query.id,
          pageNumber: 1,
          pageSize: 100
        })
        this.studentSubmissions = res.data.data.records

        // 合并学生数据和提交数据
        this.combinedData = this.courseStudents.map(s => {
          const submission = this.studentSubmissions.find(
              sub => sub.userId === s.userId
          )
          return {
            ...s,
            submission: submission || null
          }
        })

        console.log(this.combinedData,222)

        this.submittedCount = this.studentSubmissions.length
      } catch (error) {
        this.$message.error('获取提交记录失败')
      }
    },

    handleStudentSelect(submission) {
      this.selectedSubmission = submission
      this.isGrading = false
      this.clearConsole()
    },

    viewSubmission(submission) {
      this.selectedSubmission = submission
      this.clearConsole()
    },

    gradeSubmission(submission) {
      console.log(submission,22)
      this.selectedSubmission = submission
      this.gradeForm = {
        score: submission.submission.score || 0,
        comment: submission.submission.comment || ''
      }
      this.isGrading = true
    },

    async runStudentCode() {
      if (!this.selectedSubmission.submission.codeContent) {
        this.$message.warning('没有可执行的代码')
        return
      }

      this.running = true
      this.consoleOutput += '$ 正在执行学生代码...\n'

      try {
        const res = await getRunCodeResult({
          code: this.selectedSubmission.submission.codeContent
        })
        this.consoleOutput += res.output + '\n'
        this.consoleOutput += `$ 执行完成 (${res.execution_time}ms)\n`
      } catch (error) {
        this.consoleOutput += '! 执行出错:\n'
        this.consoleOutput += error.response?.data?.message || error.message + '\n'
      } finally {
        this.running = false
        this.scrollConsoleToBottom()
      }
    },

    downloadStudentCode() {
      if (!this.selectedSubmission?.submission?.codeContent) {
        this.$message.warning('没有可下载的代码内容')
        return
      }

      const blob = new Blob([this.selectedSubmission.submission.codeContent], { type: 'text/x-python' })
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')

      link.href = url
      link.download = `${this.selectedSubmission.userName}_${this.selectedSubmission.userId}_assignment.py`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)

      this.$message.success('代码下载成功')
    },

    async submitGrade() {
      if (this.gradeForm.score === null || this.gradeForm.score === undefined) {
        this.$message.warning('请输入分数')
        return
      }

      try {
        this.selectedSubmission.submission.score = this.gradeForm.score
        this.selectedSubmission.submission.comment = this.gradeForm.comment
        const r = await axios.post('http://localhost:8080/python/updatePythonCode',this.selectedSubmission.submission)
        if(r.data.success) {
          this.$message.success('评分提交成功')

        }
        this.isGrading = false
        await this.fetchStudentSubmissions() // 刷新提交列表
        // 更新当前显示的提交信息
      } catch (error) {
        this.$message.error('评分提交失败')
      }
    },

    cancelGrade() {
      this.isGrading = false
    },

    clearConsole() {
      this.consoleOutput = ''
    },

    scrollConsoleToBottom() {
      this.$nextTick(() => {
        const consoleEl = this.$el.querySelector('.output-content')
        if (consoleEl) consoleEl.scrollTop = consoleEl.scrollHeight
      })
    },

    handleSizeChange(size) {
      this.pagination.size = size
    },

    handleCurrentChange(current) {
      this.pagination.current = current
    },

    formatDate(date) {
      return formatDate(date, 'YYYY-MM-DD HH:mm')
    },

    formatDescription(desc) {
      return desc?.replace(/\n/g, '<br>') || '暂无详细要求'
    },


    // 打开代码分析抽屉
    async openCodeAnalysisDrawer(selectedFiles) {
      this.selectedFiles = selectedFiles
      this.drawerVisible = true
      this.loadingAnalysis = true
      console.log(selectedFiles,'22')
      // 准备文件数据
      const formData = new FormData()
      selectedFiles.forEach(file => {
        formData.append('files', file, file.name);
      })
      // 调试：打印FormData内容
      console.log('FormData包含的文件:');
      for (const [key, value] of formData.entries()) {
        if (value instanceof File) {
          console.log(`文件: ${value.name}, 类型: ${value.type}, 大小: ${value.size}字节`);
        }
      }
      // 发送到后端分析
      const response = await analyze(formData)
      console.log(response)
      this.analysisResults = response
      this.loadingAnalysis = false
    },

    // 相似度标签类型
    getSimilarityTagType(similarity) {
      if (similarity >= 90) return 'danger'
      if (similarity >= 80) return 'warning'
      return 'info'
    },

    // 相似度标签文本
    getSimilarityTagText(similarity) {
      if (similarity >= 90) return '高度相似'
      if (similarity >= 80) return '较高相似'
      return '中度相似'
    },

    // 关闭抽屉
    handleDrawerClose(done) {
      this.analysisResults = null
      this.selectedFiles = []
      done()
    },
    downloadAll() {
      const fileInfos = this.studentSubmissions
          .filter(item => item.filePath)
          .map(item => ({
            url: 'http://localhost:8080' + item.filePath,
            name: item.createBy || item.userId
          }));

      if (fileInfos.length === 0) {
        this.$message.warning('没有可下载的作业文件');
        return;
      }

      this.downloadVisible = true;
      this.downloadProgress = 0;
      this.downloadErrorCount = 0;

      const zip = new JSZip();
      const downloadPromises = [];

      fileInfos.forEach((fileInfo, index) => {
        const progressStep = 100 / fileInfos.length;
        const promise = this._downloadAndAddToZip(zip, fileInfo, index, progressStep)
            .catch(error => {
              console.error(`下载失败`, error);
              this.downloadErrorCount++;
            });
        downloadPromises.push(promise);
      });

      Promise.all(downloadPromises)
          .then(() => this._generateAndDownloadZip(zip, fileInfos.length))
          .catch(error => {
            console.error('下载过程出错', error);
            this.$message.error('下载过程中出现错误');
            this.downloadVisible = false;
          });
    },

    async _downloadAndAddToZip(zip, fileInfo, index, progressStep) {
      try {
        this.downloadProgress = Math.min(90, index * progressStep);

        const response = await fetch(fileInfo.url);
        if (!response.ok) {
          throw new Error(`HTTP错误: ${response.status}`);
        }

        const blob = await response.blob();
        const fileName = `${fileInfo.name}_作业.py`;
        zip.file(fileName, blob);

        return true;
      } catch (error) {
        console.error(`处理文件 ${fileInfo.url} 时出错`, error);
        throw error;
      }
    },

    _generateAndDownloadZip(zip, totalFiles) {
      this.downloadProgress = 95;

      return zip.generateAsync({ type: 'blob' })
          .then(blob => {
            FileSaver.saveAs(blob, '学生作业提交.zip');

            let message = '作业文件下载成功';
            if (this.downloadErrorCount > 0) {
              message += `（成功下载 ${totalFiles - this.downloadErrorCount} 个文件，${this.downloadErrorCount} 个文件下载失败）`;
            }

            this.$message.success(message);
            this.downloadVisible = false;
          });
    },

    closeDownloadProgress() {
      this.downloadVisible = false;
    },
    // 在需要的地方调用这个方法，比如表格操作列添加一个按钮
    async handleCompareCode() {
      const urls = [];
      const names = []
      this.studentSubmissions.forEach(item => {
        urls.push('http://localhost:8080' + item.filePath);
        names.push(item.createBy)
      });
      if (urls.length === 0) {
        this.$message.warning('没有可对比的代码文件');
        return;
      }
      const files = await this.convertUrlsToFiles(urls,names);
      await this.openCodeAnalysisDrawer(files);
    },
    async convertUrlsToFiles(urls, fileNames) {
      const files = [];

      // 处理文件名参数，若无则生成默认文件名
      const finalFilenames =  urls.map((url, index) => `${fileNames[index]}_${index + 1}.py`);

      // 遍历URL数组并转换为文件
      for (let i = 0; i < urls.length; i++) {
        try {
          const response = await fetch(urls[i]);
          if (!response.ok) {
            throw new Error(`Failed to fetch: ${response.status}`);
          }

          const blob = await response.blob();
          const fileName = finalFilenames[i];

          // 从Blob创建File对象
          const file = new File([blob], fileName, {
            type: blob.type || 'application/octet-stream'
          });

          files.push(file);
        } catch (error) {
          console.error(`Error converting URL to file: ${error}`);
        }
      }

      return files;
    }

  }
}
</script>

<style scoped>
/* 原有样式保持不变，添加以下新样式 */

.empty-card {
  margin-top: 20px;
  text-align: center;
}

.filter-section {
  display: flex;
  align-items: center;
}

/* 其他样式保持不变 */
</style>

<style scoped>
.teacher-homework-detail-page {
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

.info-card, .submissions-card, .submission-detail-card {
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

.submissions-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.submission-detail-card {
  margin-top: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.code-editor-container {
  margin-top: 20px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  overflow: hidden;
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

.grading-area, .grading-result {
  margin-top: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.grading-area h4, .grading-result h4 {
  margin-top: 0;
  color: #303133;
}

.result-content p {
  margin: 10px 0;
  color: #606266;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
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

  .submissions-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .detail-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .action-buttons {
    width: 100%;
    justify-content: flex-start;
  }
}


.result-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.result-card {
  margin-bottom: 16px;
}

.output-box, .error-box {
  background: #f5f7fa;
  padding: 8px;
  border-radius: 4px;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: monospace;
}

.error-box {
  background: #fef0f0;
  color: #f56c6c;
}

.error-title {
  color: #f56c6c;
  margin-top: 8px;
}

.section-title {
  margin: 24px 0 16px;
  color: #303133;
}

.heatmap-container {
  margin: 20px 0;
  text-align: center;
}

.loading-container {
  padding: 20px;
}
</style>
