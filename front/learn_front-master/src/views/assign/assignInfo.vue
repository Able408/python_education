<template>
  <div class="assign-info-page">
    <headerPage></headerPage>
    
    <!-- 顶部背景区域 -->
    <div class="page-hero">
      <div class="hero-content">
        <div class="hero-breadcrumb">
          <span @click="$router.push('/myAssign')" class="breadcrumb-item">章节作业</span>
          <i class="el-icon-arrow-right"></i>
          <span class="breadcrumb-current">{{ chapter.name }}</span>
        </div>
        <h1 class="hero-title">{{ chapter.taskName }} - {{ chapter.name }}</h1>
        <div class="assignment-status">
          <el-tag :type="flag ? 'success' : 'warning'" effect="dark">
            {{ flag ? '已提交' : '未提交' }}
          </el-tag>
          <div class="score-info" v-if="flag">
            <span class="score-item">总分：<b>{{ total }}</b> 分</span>
            <span class="score-item">得分：<b>{{ defen }}</b> 分</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="main-content">
      <!-- 作业内容 -->
      <div class="assignment-container">
        <!-- 作业说明 -->
        <div class="assignment-description" v-if="chapter.description">
          <div class="section-title">
            <i class="el-icon-document"></i>
            <span>作业说明</span>
          </div>
          <div class="description-content">
            {{ chapter.description || '完成以下习题，检验本章学习效果。' }}
          </div>
        </div>
        
        <!-- 作业题目 -->
        <div class="assignment-questions">
          <div class="section-title">
            <i class="el-icon-question"></i>
            <span>作业题目</span>
          </div>
          
          <div class="question-list">
            <transition-group name="fade-list">
              <div 
                v-for="(item, index) in homework" 
                :key="index"
                class="question-item"
                :class="{ 'correct': flag && item.score == item.point, 'incorrect': flag && item.score != item.point }">
                
                <!-- 题号和分值 -->
                <div class="question-header">
                  <div class="question-number">
                    <span>{{ index + 1 }}</span>
                  </div>
                  <div class="question-meta">
                    <div class="question-title">{{ item.title }}</div>
                    <div class="question-type">
                      {{ getQuestionType(item.type) }} · {{ item.point }} 分
                    </div>
                  </div>
                </div>
                
                <!-- 答案区域 -->
                <div class="question-content">
                  <!-- 单选题 -->
                  <el-radio-group v-model="item.solution" v-if="item.type == 0" :disabled="flag">
                    <div 
                      v-for="(e, s) in item.content" 
                      :key="s"
                      class="option-item">
                      <el-radio :label="e.value">
                        {{ e.value }}. {{ e.option }}
                      </el-radio>
                    </div>
                  </el-radio-group>
                  
                  <!-- 多选题 -->
                  <el-checkbox-group v-model="item.solution" v-if="item.type == 1" :disabled="flag">
                    <div 
                      v-for="(e, s) in item.content" 
                      :key="s"
                      class="option-item">
                      <el-checkbox :label="e.value">
                        {{ e.value }}. {{ e.option }}
                      </el-checkbox>
                    </div>
                  </el-checkbox-group>
                  
                  <!-- 填空题 -->
                  <div v-if="item.type == 2" class="text-answer">
                    <el-input 
                      v-model="item.solution" 
                      type="textarea" 
                      :rows="3"
                      placeholder="请输入您的答案..." 
                      :disabled="flag">
                    </el-input>
                    
                    <!-- 附件上传 -->
                    <div class="attachment-upload" v-if="!flag">
                      <el-upload
                        action="#"
                        :auto-upload="false"
                        :limit="1"
                        :on-change="handleFileChange($event, index)"
                        :file-list="getFileListByIndex(index)">
                        <el-button size="small" type="primary" icon="el-icon-paperclip">
                          添加附件
                        </el-button>
                        <div slot="tip" class="el-upload__tip">支持 Word、PDF、图片等格式，单个文件不超过 10MB</div>
                      </el-upload>
                    </div>
                    
                    <!-- 已上传附件展示 -->
                    <div class="attachment-list" v-if="flag && item.attachment">
                      <div class="attachment-item">
                        <i class="el-icon-document"></i>
                        <span class="attachment-name">{{ item.attachment.name }}</span>
                        <el-button 
                          type="text" 
                          size="mini" 
                          icon="el-icon-download" 
                          @click="downloadAttachment(item.attachment)">
                          下载
                        </el-button>
                      </div>
                    </div>
                  </div>
                  
                  <!-- 判断题 -->
                  <el-radio-group v-model="item.solution" v-if="item.type == 3" :disabled="flag">
                    <div class="option-item">
                      <el-radio label="正确">正确</el-radio>
                    </div>
                    <div class="option-item">
                      <el-radio label="错误">错误</el-radio>
                    </div>
                  </el-radio-group>
                </div>
                
                <!-- 正确答案与解析（已提交时显示） -->
                <div class="answer-analysis" v-if="flag">
                  <div class="correct-answer">
                    <span class="label">正确答案：</span>
                    <span 
                      class="value"
                      :class="{ 'text-success': item.score == item.point, 'text-danger': item.score != item.point }">
                      {{ item.answer }}
                    </span>
                  </div>
                  <div class="answer-explanation" v-if="item.explanation">
                    <span class="label">解析：</span>
                    <span class="value">{{ item.explanation }}</span>
                  </div>
                </div>
              </div>
            </transition-group>
          </div>
        </div>
        
        <!-- 提交按钮 -->
        <div class="submission-actions" v-if="!flag">
          <el-button @click="$router.push('/myAssign')" icon="el-icon-back">返回列表</el-button>
          <el-button type="primary" @click="submit" icon="el-icon-check">提交作业</el-button>
        </div>
        
        <!-- 已提交状态按钮 -->
        <div class="submission-actions" v-else>
          <el-button @click="$router.push('/myAssign')" icon="el-icon-back">返回列表</el-button>
          <el-button type="info" icon="el-icon-data-analysis" @click="viewAnalysis">查看班级统计</el-button>
        </div>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
  import {getApeChapterById, getApeHomeworkStudentList, saveApeHomeworkStudent, getApeHomeworkStudentFlag} from "../../api/api"
  import headerPage from "../../components/header/header"
  import bottomPage from "../../components/bottom/bottom"
  
  export default {
    data() {
      return {
        chapterId: "",
        chapter: {},
        homework: [],
        total: 0,
        defen: 0,
        flag: false,
        attachments: {} // 存储题目的附件信息
      }
    },
    components: {
      headerPage,
      bottomPage
    },
    computed: {
      completionRate() {
        if (this.total === 0) return 0;
        return Math.round((this.defen / this.total) * 100);
      }
    },
    methods: {
      // 获取章节信息
      getApeChapterById() {
        getApeChapterById({id: this.chapterId}).then(res => {
          if(res.code == 1000) {
            this.chapter = res.data
          }
        })
      },
      
      // 获取作业题目列表
      getApeHomeworkStudentList() {
        var param = {
          chapterId: this.chapterId
        }
        getApeHomeworkStudentList(param).then(res => {
          if (res.code == 1000) {
            this.homework = res.data
            for(let i = 0; i < this.homework.length; i++) {
              var item = this.homework[i]
              this.total = this.total + item.score
              this.defen = this.defen + item.point
              
              // 初始化附件对象
              if (!this.attachments[i]) {
                this.attachments[i] = [];
              }
              
              if (item.type == "0" || item.type == "1") {
                if (item.content) {
                  item.content = JSON.parse(item.content)
                }
                if(item.type == 1) {
                  if(item.solution) {
                    item.solution = item.solution.split(",")
                  } else {
                    item.solution = []
                  }
                }
              }
            }
          }
        })
      },
      
      // 提交作业
      submit() {
        this.$confirm('确定要提交作业内容吗？提交后无法修改！', '提交确认', {
          confirmButtonText: '确定提交',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          // 处理多选题答案格式
          for(let i = 0; i < this.homework.length; i++) {
            var item = this.homework[i]
            if(item.type == 1) {
              item.solution = item.solution.join(",")
            }
            
            // 添加附件信息
            if (this.attachments[i] && this.attachments[i].length > 0) {
              item.attachment = this.attachments[i][0];
            }
          }
          
          var param = {
            homework: this.homework
          }
          
          saveApeHomeworkStudent(param).then(res => {
            if (res.code == 1000) {
              this.$message({
                type: 'success',
                message: '作业提交成功！'
              });
              
              // 上传附件（如果有的话）
              this.uploadAttachments().then(() => {
                // 刷新页面或重新获取数据
                this.getApeHomeworkStudentFlag();
                this.getApeHomeworkStudentList();
              });
            }
          })
        }).catch(() => {
          // 取消提交
          this.$message({
            type: 'info',
            message: '已取消提交'
          });
        });
      },
      
      // 检查作业提交状态
      getApeHomeworkStudentFlag() {
        getApeHomeworkStudentFlag({id: this.chapterId}).then(res => {
          if(res.code == 1000) {
            this.flag = true
          } else {
            this.flag = false
          }
        })
      },
      
      // 获取题目类型名称
      getQuestionType(type) {
        const types = {
          '0': '单选题',
          '1': '多选题',
          '2': '填空题',
          '3': '判断题'
        };
        return types[type] || '未知类型';
      },
      
      // 处理文件选择变化
      handleFileChange(file, questionIndex) {
        // 保存文件引用
        this.attachments[questionIndex] = [file];
      },
      
      // 根据题目索引获取文件列表
      getFileListByIndex(index) {
        return this.attachments[index] || [];
      },
      
      // 上传附件
      uploadAttachments() {
        // 这里实现文件上传逻辑
        // 实际项目中需要替换为真实的文件上传API
        return new Promise(resolve => {
          console.log('附件上传成功', this.attachments);
          setTimeout(resolve, 500);
        });
      },
      
      // 下载附件
      downloadAttachment(attachment) {
        // 实际项目中需要替换为真实的下载逻辑
        console.log('下载附件', attachment);
        this.$message({
          type: 'info',
          message: '开始下载附件：' + attachment.name
        });
      },
      
      // 查看班级统计
      viewAnalysis() {
        this.$message({
          type: 'info',
          message: '班级统计功能正在开发中'
        });
      }
    },
    mounted() {
      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      });
      
      var chapterId = this.$route.query.id
      if (chapterId) {
        this.chapterId = chapterId
      }
      
      this.getApeChapterById();
      this.getApeHomeworkStudentList();
      this.getApeHomeworkStudentFlag();
    }
  }
</script>

<style>
.assign-info-page {
  min-height: 100vh;
  background-color: #f8f9fa;
}

/* 顶部背景区域 */
.page-hero {
  position: relative;
  height: 200px;
  background: linear-gradient(135deg, #6c5ce7, #1a73e8);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.page-hero::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('data:image/svg+xml;charset=utf8,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 320"%3E%3Cpath fill="%23ffffff" fill-opacity="0.05" d="M0,256L48,240C96,224,192,192,288,181.3C384,171,480,181,576,181.3C672,181,768,171,864,186.7C960,203,1056,245,1152,229.3C1248,213,1344,139,1392,101.3L1440,64L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"%3E%3C/path%3E%3C/svg%3E');
  background-position: center bottom;
  background-repeat: no-repeat;
  z-index: 1;
}

.hero-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 1200px;
  padding: 0 20px;
}

.hero-breadcrumb {
  margin-bottom: 15px;
  font-size: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.breadcrumb-item {
  cursor: pointer;
  opacity: 0.8;
  transition: opacity 0.2s;
}

.breadcrumb-item:hover {
  opacity: 1;
  text-decoration: underline;
}

.breadcrumb-current {
  font-weight: 500;
}

.hero-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 15px;
}

.assignment-status {
  display: flex;
  align-items: center;
  gap: 15px;
}

.score-info {
  display: flex;
  gap: 15px;
}

.score-item {
  font-size: 15px;
}

.score-item b {
  font-size: 16px;
}

/* 主要内容区域 */
.main-content {
  max-width: 1000px;
  margin: -40px auto 60px;
  padding: 0 20px;
  position: relative;
  z-index: 2;
}

.assignment-container {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 30px;
  margin-bottom: 30px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.section-title i {
  color: #1a73e8;
  font-size: 20px;
}

/* 作业说明 */
.assignment-description {
  margin-bottom: 30px;
}

.description-content {
  line-height: 1.6;
  color: #606266;
  font-size: 15px;
}

/* 题目列表 */
.question-list {
  margin-bottom: 40px;
}

/* 列表动画 */
.fade-list-enter-active, .fade-list-leave-active {
  transition: all 0.5s;
}
.fade-list-enter, .fade-list-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

.question-item {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 25px;
  margin-bottom: 25px;
  transition: all 0.3s;
  border-left: 4px solid #909399;
}

.question-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.question-item.correct {
  border-left-color: #67c23a;
  background-color: rgba(103, 194, 58, 0.05);
}

.question-item.incorrect {
  border-left-color: #f56c6c;
  background-color: rgba(245, 108, 108, 0.05);
}

.question-header {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  margin-bottom: 20px;
}

.question-number {
  width: 32px;
  height: 32px;
  background-color: #1a73e8;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 15px;
  flex-shrink: 0;
}

.question-meta {
  flex: 1;
}

.question-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
  line-height: 1.4;
}

.question-type {
  font-size: 14px;
  color: #909399;
}

.question-content {
  margin-bottom: 20px;
}

.option-item {
  margin-bottom: 12px;
}

/* 文本答案区域 */
.text-answer {
  margin-bottom: 15px;
}

/* 附件上传 */
.attachment-upload {
  margin-top: 15px;
}

.attachment-list {
  margin-top: 15px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  padding: 10px 15px;
  background-color: #fafafa;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #606266;
}

.attachment-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 答案分析区域 */
.answer-analysis {
  background-color: #f8f9fa;
  border-radius: 4px;
  padding: 15px;
  margin-top: 15px;
  border-left: 3px solid #909399;
}

.correct-answer, .answer-explanation {
  margin-bottom: 8px;
}

.label {
  font-weight: 600;
  color: #606266;
  margin-right: 5px;
}

.value {
  color: #303133;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

/* 提交按钮区域 */
.submission-actions {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .page-hero {
    height: auto;
    padding: 40px 0;
  }
  
  .hero-title {
    font-size: 24px;
  }
  
  .assignment-status {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .score-info {
    margin-top: 10px;
  }
  
  .assignment-container {
    padding: 20px;
  }
  
  .question-item {
    padding: 15px;
  }
  
  .submission-actions {
    flex-direction: column;
  }
  
  .submission-actions .el-button {
    width: 100%;
  }
}
</style>