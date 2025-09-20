<template>
  <div class="homework-submit-page">
    <headerPage></headerPage>
    
    <div class="hero-section">
      <div class="hero-content">
        <h1>作业提交</h1>
        <p>探索优质课程，开启学习之旅</p>
      </div>
    </div>
    
    <div class="page-content">
      <div class="submit-form-container">
        <div class="submit-form">
          <el-form :model="form" label-width="120px" size="medium">
            <el-form-item label="作业ID">
              <el-input 
                v-model="form.homeworkId" 
                placeholder="请输入作业ID"
                class="custom-input">
              </el-input>
            </el-form-item>
            
            <el-form-item label="Python文件">
              <el-upload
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
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
import headerPage from "@/components/header/header"
import bottomPage from "@/components/bottom/bottom"
import { canAccessHomeworkSubmit } from '@/utils/role'

export default {
  name: 'HomeworkSubmit',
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
      uploadData: {
        homeworkId: ''
      }
    }
  },
  watch: {
    'form.homeworkId': {
      handler(newVal) {
        this.uploadData.homeworkId = newVal
      }
    }
  },
  methods: {
    beforeUpload(file) {
      const isPython = file.type === 'text/x-python' || file.name.endsWith('.py')
      if (!isPython) {
        this.$message.error('只能上传Python文件!')
        return false
      }
      if (!this.form.homeworkId) {
        this.$message.error('请先输入作业ID!')
        return false
      }
      return true
    },
    handleSuccess(response) {
      if (response.success) {
        this.$message({
          message: '作业提交成功！',
          type: 'success'
        })
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    handleError() {
      this.$message.error('上传失败，请重试')
    },
    // 检查用户权限
    checkPermission() {
      // 暂时禁用权限检查
      /*
      if (!canAccessHomeworkSubmit()) {
        this.$message.error('您没有权限访问此页面')
        this.$router.push('/')
      }
      */
    }
  },
  mounted() {
    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    })
    
    // 检查用户权限
    this.checkPermission()
  }
}
</script>

<style scoped>
.homework-submit-page {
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

.submit-form-container {
  margin: 0 auto;
  max-width: 800px;
}

.submit-form {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.custom-input {
  width: 100%;
}

.upload-btn {
  background-color: #1e3c88;
  border-color: #1e3c88;
  padding: 12px 20px;
  font-size: 14px;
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

.el-upload__tip i {
  margin-right: 5px;
  color: #909399;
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
  
  .submit-form {
    padding: 20px;
  }
}
</style>