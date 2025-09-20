<template>
  <div class="taskInfo">
    <headerPage></headerPage>
    <div class="taskInfo-content">
      <div class="taskInfo-name">
        <!-- 课程标题 -->
        <div class="taskInfo-desc">
          <div class="taskInfo-title">
            <div class="title-content">
              <span class="course-label">课程</span>
              {{task.name}}
            </div>
          </div>
        </div>
        
        <!-- 课程内容主体 -->
        <div class="taskInfo-list">
          <!-- 左侧章节列表 -->
          <div class="taskInfo-video">
            <div class="chapter-header">
              <i class="el-icon-menu"></i>
              <span>课程章节</span>
            </div>
            <div class="chapter-list">
              <div v-if="chapter.length === 0" class="no-chapter">
                <i class="el-icon-document"></i>
                <p>暂无章节内容</p>
              </div>
              <div 
                v-for="(item, index) in chapter" 
                :key="index" 
                @click="changeChapter(index)" 
                class="taskInfo-video-item"
                :class="{'active': selectChapter && selectChapter.id === item.id}">
                <div class="chapter-number">{{index + 1}}</div>
                <div class="taskInfo-video-item1">{{item.name}}</div>
                <div class="taskInfo-video-item2"><i class="el-icon-arrow-right"></i></div>
              </div>
            </div>
          </div>
          
          <!-- 右侧内容区域 -->
          <div class="taskInfo-content-area">
            <!-- 报名课程按钮 -->
            <div class="enroll-button-container">
              <el-button type="primary" size="large" class="enroll-button" @click="addTaskStudent">
                <i class="el-icon-document-checked"></i> 报名课程
              </el-button>
            </div>
            
            <!-- 章节内容区域 -->
            <div v-if="selectChapter" class="chapter-content">
              <div class="chapter-title">
                <h3>{{selectChapter.name}}</h3>
              </div>
              <div class="chapter-actions">
                <div class="action-btn" @click="toAssign()">
                  <div class="action-icon">
                    <i class="el-icon-news"></i>
                  </div>
                  <div class="action-text">章节作业</div>
                </div>
                <div class="action-btn" @click="downloadfile">
                  <div class="action-icon">
                    <i class="el-icon-download"></i>
                  </div>
                  <div class="action-text">下载课件</div>
                </div>
              </div>
            </div>
            
            <div v-else class="no-chapter-selected">
              <i class="el-icon-document"></i>
              <p>请选择左侧课程章节查看内容</p>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
  import {getApeHomeworkByChapterId,getApeTaskById,saveApeTaskStudent,getTaskStudent,getApeChapterByTaskId} from "../../api/api"
  import {isValidId} from "../../utils/request"
  import headerPage from "../../components/header/header"
  import bottomPage from "../../components/bottom/bottom"
  export default {
    data() {
      return{
        user: {},
        taskId: "",
        state: 2,
        task: {},
        chapter: [],
        selectChapter: ""
      }
    },
    components: {
      headerPage,
      bottomPage
    },
    methods: {
        changeChapter(index) {
            if (this.state != 0) {
                this.$message({
                    type: 'warning',
                    message: '报名课程通过后才能查看章节内容'
                });
                return
            }
            
            if (!this.chapter || !this.chapter[index]) {
                this.$message({
                    type: 'error',
                    message: '章节信息不存在'
                });
                return
            }
            
            this.selectChapter = this.chapter[index];
        },
        addTaskStudent() {
            if (this.state == 0) {
                this.$message({
                    type: 'success',
                    message: '报名已通过无需重复操作'
                });
            } else if(this.state == 1) {
                this.$message({
                    type: 'success',
                    message: '已存在报名记录，请耐心等待教师通过！'
                });
            } else {
                var param = {
                    taskId: this.taskId
                }
                saveApeTaskStudent(param).then(res => {
                    if (res.code == 1000) {
                        this.$message({
                            type: 'success',
                            message: '报名成功，请等待教师通过!'
                        });
                        getTaskStudent({id:this.taskId}).then(res => {
                            if (res.code == 1000) {
                                this.state = res.data
                            }
                        })
                    }
                }) 
            }
        },
        downloadfile() {
            if (this.state != 0) {
                this.$message({
                    type: 'warning',
                    message: '报名课程通过后才能下载课件'
                });
                return
            }
            if (this.selectChapter == "") {
                this.$message({
                    type: 'warning',
                    message: '请先选择章节再下载课件'
                });
                return
            } 
            if (this.selectChapter.courseware) {
                window.location.href = this.$store.state.HOST + this.selectChapter.courseware
            } else {
                this.$message({
                    type: 'warning',
                    message: '该章节暂无课件'
                });
                return
            }
        },
        toAssign() {
            if (this.state != 0) {
                this.$message({
                    type: 'warning',
                    message: '报名课程通过后才能完成作业'
                });
                return
            }
            if (this.selectChapter == "") {
                this.$message({
                    type: 'warning',
                    message: '请先选择课程章节!'
                });
                return
            }
            getApeHomeworkByChapterId({id:this.selectChapter.id}).then(res => {
                if (res.code == 1000) {
                    this.$router.push("/assignInfo?id="+ this.selectChapter.id)
                } else {
                    this.$message({
                        type: 'warning',
                        message: '该章节暂未发布作业!'
                    });
                }
            })
        }
    },
    mounted() {
      window.scrollTo({
         top: 0,
         behavior: 'smooth'
      });
      this.user = JSON.parse(window.localStorage.getItem("user_info"))
      this.taskId = this.$route.query.id
      
      // 检查课程ID是否存在
      if (!isValidId(this.taskId)) {
        this.$message({
          type: 'error',
          message: '课程ID不存在，请返回课程列表页重新选择'
        });
        // 自动返回课程列表页
        setTimeout(() => {
          this.$router.push('/task');
        }, 2000);
        return;
      }
      
      // 加载课程信息
      getApeTaskById({id:this.taskId}).then(res => {
        if (res.code == 1000) {
          if (res.data) {
            this.task = res.data
          } else {
            this.$message({
              type: 'error',
              message: '未找到相关课程信息'
            });
            // 自动返回课程列表页
            setTimeout(() => {
              this.$router.push('/task');
            }, 2000);
          }
        } else {
          this.$message({
            type: 'error',
            message: '获取课程信息失败: ' + (res.message || '未知错误')
          });
        }
      }).catch(err => {
        this.$message({
          type: 'error',
          message: '获取课程信息出错，请稍后再试'
        });
        console.error('获取课程详情错误:', err);
      })
      
      // 获取学生状态
      if (isValidId(this.taskId)) {
        getTaskStudent({id:this.taskId}).then(res => {
          if (res.code == 1000) {
            this.state = res.data
          }
        }).catch(err => {
          console.error('获取学生状态错误:', err);
        })
        
        // 加载章节信息
        getApeChapterByTaskId({id: this.taskId}).then(res => {
          if (res.code == 1000) {
            this.chapter = res.data
          }
        }).catch(err => {
          console.error('获取章节信息错误:', err);
        })
      }
    }
 }
</script>

<style scoped>
  @import url("../../assets/css/task/taskInfo.css");
  
  /* 添加额外的局部样式 */
  .course-label {
    display: inline-block;
    padding: 2px 8px;
    font-size: 14px;
    background-color: #3b82f6;
    color: white;
    border-radius: 4px;
    margin-right: 10px;
    font-weight: 500;
  }
  
  .title-content {
    display: flex;
    align-items: center;
  }
  
  /* 课程内容区域布局 */
  .taskInfo-list {
    display: flex;
    gap: 20px;
    margin-top: 20px;
  }
  
  /* 左侧章节列表 */
  .taskInfo-video {
    width: 30%;
    min-width: 280px;
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
    overflow: hidden;
    display: flex;
    flex-direction: column;
    height: 500px;
  }
  
  /* 右侧内容区域 */
  .taskInfo-content-area {
    flex: 1;
    display: flex;
    flex-direction: column;
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
    overflow: hidden;
    padding: 20px;
  }
  
  .enroll-button-container {
    display: flex;
    justify-content: center;
    margin-bottom: 30px;
  }
  
  .enroll-button {
    padding: 15px 40px;
    font-size: 16px;
    font-weight: 600;
  }
  
  .chapter-content {
    padding: 20px;
    background-color: #f9fafb;
    border-radius: 8px;
  }
  
  .chapter-title {
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #e5e7eb;
  }
  
  .chapter-title h3 {
    margin: 0;
    color: #1e3a8a;
    font-size: 18px;
  }
  
  .chapter-actions {
    display: flex;
    gap: 20px;
    padding: 10px 0;
  }
  
  .action-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    cursor: pointer;
    padding: 15px;
    border-radius: 8px;
    transition: all 0.3s;
  }
  
  .action-btn:hover {
    background-color: #f3f4f6;
  }
  
  .action-icon {
    width: 50px;
    height: 50px;
    background: #e0e7ff;
    color: #3b82f6;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    margin-bottom: 10px;
    transition: all 0.3s;
  }
  
  .action-text {
    font-size: 14px;
    color: #4b5563;
  }
  
  .action-btn:hover .action-icon {
    background: #3b82f6;
    color: white;
    transform: translateY(-3px);
  }
  
  .no-chapter-selected {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300px;
    color: #9ca3af;
    text-align: center;
  }
  
  .no-chapter-selected i {
    font-size: 50px;
    margin-bottom: 15px;
  }
  
  .chapter-header {
    padding: 15px;
    background: #f3f4f6;
    color: #1e3a8a;
    font-weight: 600;
    display: flex;
    align-items: center;
  }
  
  .chapter-header i {
    margin-right: 8px;
  }
  
  .chapter-list {
    flex: 1;
    overflow-y: auto;
    padding: 10px 0;
  }
  
  .chapter-number {
    width: 25px;
    height: 25px;
    background: #e0e7ff;
    color: #3b82f6;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    font-size: 12px;
    margin-right: 10px;
    font-weight: 600;
  }
  
  .taskInfo-video-item {
    display: flex;
    align-items: center;
    padding: 12px 15px;
    cursor: pointer;
    transition: all 0.2s ease;
    border-bottom: 1px solid #f3f4f6;
  }
  
  .taskInfo-video-item:hover {
    background-color: #f9fafb;
  }
  
  .taskInfo-video-item.active {
    background: #f0f7ff;
  }
  
  .taskInfo-video-item.active .taskInfo-video-item1 {
    color: #3b82f6;
    font-weight: 600;
  }
  
  .taskInfo-video-item.active .chapter-number {
    background: #3b82f6;
    color: white;
  }
  
  .taskInfo-video-item1 {
    flex: 1;
    font-size: 14px;
    color: #4b5563;
  }
  
  .taskInfo-video-item2 {
    color: #9ca3af;
    font-size: 16px;
  }
  
  .no-chapter {
    padding: 30px 0;
    text-align: center;
    color: #9ca3af;
  }
  
  .no-chapter i {
    font-size: 40px;
    margin-bottom: 10px;
  }
  
  /* 响应式调整 */
  @media screen and (max-width: 992px) {
    .taskInfo-list {
      flex-direction: column;
    }
    
    .taskInfo-video {
      width: 100%;
      height: auto;
      max-height: 400px;
    }
  }
</style>