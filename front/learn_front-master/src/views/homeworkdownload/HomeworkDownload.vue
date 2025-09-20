<template>
  <div class="homework-download-page">
    <headerPage></headerPage>
    
    <div class="hero-section">
      <div class="hero-content">
        <h1>作业下载</h1>
        <p>获取学生提交的作业文件</p>
      </div>
    </div>
    
    <div class="page-content">
      <div class="download-form-container">
        <div class="download-form">
          <el-form :model="form" label-width="120px" size="medium">
            <el-form-item label="作业ID">
              <el-input 
                v-model="form.homeworkId" 
                placeholder="请输入作业ID"
                class="custom-input">
              </el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                class="download-btn" 
                :loading="loading"
                @click="downloadHomework">
                <i class="el-icon-download"></i>
                搜索作业
              </el-button>
            </el-form-item>
          </el-form>

          <div v-if="fileList.length > 0" class="file-list-container">
            <div class="file-list-header">
              <h3>可下载文件列表</h3>
              <el-button 
                type="primary" 
                size="small"
                class="batch-download-btn"
                :disabled="!hasSelectedFiles"
                @click="batchDownload">
                <i class="el-icon-download"></i>
                批量下载所选文件
              </el-button>
            </div>
            <el-table 
              :data="fileList" 
              style="width: 100%"
              @selection-change="handleSelectionChange">
              <el-table-column
                type="selection"
                width="55">
              </el-table-column>
              <el-table-column prop="fileName" label="文件名"></el-table-column>
              <el-table-column prop="uploadTime" label="上传时间" width="180">
                <template slot-scope="scope">
                  {{ formatDate(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template slot-scope="scope">
                  <el-button 
                    type="text" 
                    size="small"
                    @click="downloadSingleFile(scope.row)">
                    下载
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <div v-if="noFilesFound" class="no-files-message">
            <i class="el-icon-warning-outline"></i>
            <p>未找到与此ID相关的作业文件</p>
          </div>
        </div>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
import headerPage from "@/components/header/header"
import bottomPage from "@/components/bottom/bottom"
import axios from 'axios'

export default {
  name: 'HomeworkDownload',
  components: {
    headerPage,
    bottomPage
  },
  data() {
    return {
      form: {
        homeworkId: ''
      },
      fileList: [],
      loading: false,
      noFilesFound: false,
      selectedFiles: []
    }
  },
  computed: {
    hasSelectedFiles() {
      return this.selectedFiles.length > 0
    }
  },
  methods: {
    // 查询作业文件列表
    async searchHomework() {
      if (!this.form.homeworkId) {
        this.$message.error('请输入作业ID')
        return false
      }
      
      this.loading = true
      this.noFilesFound = false
      
      try {
        const response = await axios.post('http://localhost:8080/python/getPythonCodePage', {
          homeworkId: this.form.homeworkId,
          pageNumber: 1,
          pageSize: 100
        })
        
        this.loading = false
        
        if (response.data.success) {
          this.fileList = response.data.data.records || []
          
          if (this.fileList.length === 0) {
            this.noFilesFound = true
          }
        } else {
          this.$message.error(response.data.message || '获取文件列表失败')
          this.fileList = []
          this.noFilesFound = true
        }
      } catch (error) {
        this.loading = false
        this.$message.error('网络错误，请稍后重试')
        console.error('获取文件列表失败:', error)
        this.fileList = []
        this.noFilesFound = true
      }
    },
    
    // 下载所有作业文件
    async downloadHomework() {
      if (!this.form.homeworkId) {
        this.$message.error('请输入作业ID')
        return
      }
      
      this.loading = true
      
      try {
        // 查询文件列表
        await this.searchHomework()
        
        if (this.fileList.length === 0) {
          this.loading = false
          return
        }
        
        this.loading = false
      } catch (error) {
        this.loading = false
        this.$message.error('操作失败，请稍后重试')
        console.error('下载作业失败:', error)
      }
    },
    
    // 下载单个文件
    async downloadSingleFile(file) {
      try {
        const response = await axios({
          url: `http://localhost:8080/python/downloadCode/${file.id}`,
          method: 'GET',
          responseType: 'blob'
        })
        
        // 创建下载链接
        const url = window.URL.createObjectURL(new Blob([response.data]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', file.fileName)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        
        this.$message.success('文件下载成功')
      } catch (error) {
        this.$message.error('文件下载失败，请稍后重试')
        console.error('下载单个文件失败:', error)
      }
    },

    handleSelectionChange(selection) {
      this.selectedFiles = selection
    },

    // 批量下载选择的文件
    async batchDownload() {
      if (this.selectedFiles.length === 0) {
        this.$message.warning('请选择要下载的文件')
        return
      }
      
      // 显示加载提示
      const loadingInstance = this.$loading({
        lock: true,
        text: `正在准备下载 ${this.selectedFiles.length} 个文件...`,
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      
      let successCount = 0
      let failCount = 0
      
      // 使用Promise.all并行下载所有文件
      try {
        // 创建下载任务数组
        const downloadTasks = this.selectedFiles.map(async (file) => {
          try {
            // 下载单个文件
            const response = await axios({
              url: `http://localhost:8080/python/downloadCode/${file.id}`,
              method: 'GET',
              responseType: 'blob'
            })
            
            // 创建下载链接并模拟点击
            const url = window.URL.createObjectURL(new Blob([response.data]))
            const link = document.createElement('a')
            link.href = url
            link.setAttribute('download', file.fileName)
            document.body.appendChild(link)
            link.click()
            document.body.removeChild(link)
            
            successCount++
            return { success: true, file }
          } catch (error) {
            failCount++
            console.error(`下载文件 ${file.fileName} 失败:`, error)
            return { success: false, file }
          }
        })
        
        // 等待所有下载完成
        await Promise.all(downloadTasks)
        
        loadingInstance.close()
        
        // 显示下载结果
        if (failCount === 0) {
          this.$message.success(`成功下载 ${successCount} 个文件`)
        } else {
          this.$message({
            type: 'warning',
            message: `成功下载 ${successCount} 个文件，${failCount} 个文件下载失败`
          })
        }
      } catch (error) {
        loadingInstance.close()
        this.$message.error('批量下载失败，请稍后重试')
        console.error('批量下载失败:', error)
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
    },
  },
  mounted() {
    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    })
  }
}
</script>

<style scoped>
.homework-download-page {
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

.download-form-container {
  margin: 0 auto;
  max-width: 800px;
}

.download-form {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.custom-input {
  width: 100%;
}

.download-btn {
  background-color: #1e3c88;
  border-color: #1e3c88;
  padding: 12px 20px;
  font-size: 14px;
}

.download-btn:hover {
  background-color: #2850c3;
  border-color: #2850c3;
}

.file-list-container {
  margin-top: 30px;
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.file-list-container h3 {
  margin-bottom: 15px;
  font-size: 18px;
  color: #303133;
}

.file-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.batch-download-btn {
  background-color: #1e3c88;
  border-color: #1e3c88;
  padding: 8px 16px;
  font-size: 14px;
}

.batch-download-btn:hover {
  background-color: #2850c3;
  border-color: #2850c3;
}

.no-files-message {
  margin-top: 30px;
  text-align: center;
  color: #909399;
  padding: 30px 0;
}

.no-files-message i {
  font-size: 40px;
  margin-bottom: 10px;
}

.no-files-message p {
  font-size: 16px;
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
  
  .download-form {
    padding: 20px;
  }
  
  .file-list-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .batch-download-btn {
    margin-top: 10px;
  }
}
</style> 