<template>
  <div class="my-course-page">
    <headerPage></headerPage>
    
    <!-- 重构页面头部 -->
    <div class="main-content">
      <!-- 页面头部内容移到主内容区内 -->
      <div class="page-header-container">
        <div class="header-content">
          <h1 class="page-title">我的课程</h1>
          <p class="page-subtitle">探索优质课程，开启学习之旅</p>
        </div>
      </div>
      
      <!-- 课程统计信息 -->
      <div class="course-stats" v-if="total > 0">
        <div class="stat-item">
          <span class="stat-value">{{total}}</span>
          <span class="stat-label">已加入课程</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-value">{{Math.max(0, tableData.filter(item => item.answer).length)}}</span>
          <span class="stat-label">已学习课程</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <el-button type="primary" size="small" @click="$router.push('/task')">
            <i class="el-icon-plus"></i> 添加新课程
          </el-button>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="tableData.length === 0" class="empty-state">
        <div class="empty-icon">
          <i class="el-icon-notebook-2"></i>
        </div>
        <h3 class="empty-title">您还没有加入任何课程</h3>
        <p class="empty-desc">浏览课程中心，发现适合您的学习内容</p>
        <el-button type="primary" @click="$router.push('/task')">
          <i class="el-icon-collection"></i> 浏览课程中心
        </el-button>
      </div>
      
      <!-- 课程列表 -->
      <div v-else class="course-list">
        <div v-for="(item, index) in tableData" 
             :key="index" 
             class="course-card"
             @click="toTaskInfo(item.taskId)">
          <div class="course-image">
            <img :src="$store.state.HOST + item.image" 
                 @error="handleImageError($event)" 
                 :alt="item.taskName">
            <div class="image-overlay"></div>
          </div>
          
          <div class="course-content">
            <h3 class="course-title">{{item.taskName || '未命名课程'}}</h3>
            <p class="course-description">{{item.taskDescribe || '暂无描述'}}</p>
            
            <div class="course-meta">
              <div class="teacher-info">
                <i class="el-icon-user"></i>
                <span>{{item.teacherName || '未知讲师'}}</span>
              </div>
              <div class="student-info">
                <i class="el-icon-data-analysis"></i>
                <span>{{item.num || 0}} 名学生</span>
              </div>
            </div>
            
            <div class="course-actions">
              <el-tooltip content="继续学习" placement="top" :open-delay="300">
                <el-button type="primary" size="small" class="action-button" @click.stop="toTaskInfo(item.taskId)">
                  <i class="el-icon-video-play"></i> 进入学习
                </el-button>
              </el-tooltip>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页控件 -->
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          background
          :current-page.sync="search.pageNumber"
          :page-size="search.pageSize"
          layout="prev, pager, next, jumper, total"
          @current-change="handleCurrentChange"
          :total="total">
        </el-pagination>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script> 
  import {getApeMyTaskPage} from '../../api/api' 
  import headerPage from "../../components/header/header"
  import bottomPage from "../../components/bottom/bottom"
  export default {
    data() {
      return{
        search: {
          state: 0,
          pageSize: 8,
          pageNumber: 1
        },
        tableData: [],
        total: 0
      }
    },
    components: {
      headerPage,
      bottomPage
    },
    methods: {
      query() {
        getApeMyTaskPage(this.search).then(res => {
          if (res.code == 1000) {
            this.tableData = res.data.records || [];
            this.total = res.data.total || 0;
            console.log('我的课程加载成功:', this.tableData);
          } else {
            this.$notify.error({
              title: '获取失败',
              message: res.message || '获取课程列表失败'
            });
            console.error('获取我的课程失败:', res);
            this.tableData = [];
            this.total = 0;
          }
        }).catch(error => {
          console.error('课程请求错误:', error);
          this.$notify.error({
            title: '网络错误',
            message: '获取课程列表失败，请检查网络连接'
          });
          this.tableData = [];
          this.total = 0;
        });
      },
      handleCurrentChange(val) {
        this.search.pageNumber = val;
        this.query();
      },
      toTaskInfo(id) {
        if(!id) {
          this.$notify.error({
            title: '错误',
            message: '课程ID无效，无法查看详情'
          });
          return;
        }
        this.$router.push("taskInfo?id=" + id);
      },
      handleImageError(event) {
        // 替换为默认图片
        event.target.src = require('../../assets/image/avatar.jpeg');
      }
    },
    created() {
     
    },
    mounted() {
      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      });
      this.query();
    }
 }
</script>

<style scoped>
.my-course-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
  font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Helvetica, Arial, sans-serif;
}

/* 主内容区 */
.main-content {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 30px 20px 60px;
  flex: 1;
  position: relative;
}

/* 页面头部容器 */
.page-header-container {
  text-align: center;
  background: linear-gradient(135deg, #2d4b9a 0%, #3e5ea3 100%);
  border-radius: 12px;
  padding: 40px 20px;
  margin-bottom: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.page-header-container:before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: rgba(255, 255, 255, 0.2);
}

.header-content {
  position: relative;
  z-index: 1;
}

.page-title {
  font-size: 34px;
  font-weight: 700;
  margin-bottom: 14px;
  color: #ffffff;
  position: relative;
  display: inline-block;
}

.page-subtitle {
  font-size: 16px;
  margin: 0;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 0.5px;
  font-weight: 400;
}

/* 课程统计信息 */
.course-stats {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 15px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #1e3c88;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background-color: #ebeef5;
}

/* 空状态 */
.empty-state {
  background: white;
  border-radius: 12px;
  padding: 60px 20px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.empty-icon {
  font-size: 64px;
  color: #d4d7de;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 20px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 10px;
}

.empty-desc {
  font-size: 16px;
  color: #909399;
  margin-bottom: 25px;
}

/* 课程列表 */
.course-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(270px, 1fr));
  gap: 25px;
  margin-top: 30px;
}

.course-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  height: 100%;
  position: relative;
}

.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.course-image {
  height: 160px;
  position: relative;
  overflow: hidden;
}

.course-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.course-card:hover .course-image img {
  transform: scale(1.08);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0) 50%, rgba(0,0,0,0.7));
  opacity: 0.8;
  transition: opacity 0.3s;
}

.course-card:hover .image-overlay {
  opacity: 0.9;
}

.course-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.course-title {
  margin: 0 0 12px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.3s;
  line-height: 1.4;
}

.course-card:hover .course-title {
  color: #1e3c88;
}

.course-description {
  color: #606266;
  font-size: 14px;
  margin: 0 0 18px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
  font-weight: 400;
}

.course-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  color: #909399;
  font-size: 13px;
}

.teacher-info, .student-info {
  display: flex;
  align-items: center;
}

.teacher-info i, .student-info i {
  margin-right: 6px;
  font-size: 14px;
}

.course-actions {
  margin-top: auto;
  text-align: right;
}

.action-button {
  font-weight: 500;
  border-radius: 20px;
  padding: 8px 16px;
  transition: all 0.3s;
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(30, 60, 136, 0.2);
}

/* 分页控件 */
.pagination-container {
  margin-top: 50px;
  text-align: center;
  padding-bottom: 20px;
}

@media (max-width: 992px) {
  .course-stats {
    flex-wrap: wrap;
    padding: 15px;
  }
  
  .stat-item {
    padding: 10px;
    width: 45%;
  }
  
  .stat-divider:nth-of-type(1) {
    display: none;
  }
}

@media (max-width: 768px) {
  .page-header-container {
    padding: 30px 15px;
  }
  
  .page-title {
    font-size: 28px;
  }
  
  .page-subtitle {
    font-size: 14px;
  }
  
  .course-list {
    grid-template-columns: repeat(auto-fill, minmax(230px, 1fr));
    gap: 20px;
  }
  
  .course-content {
    padding: 15px;
  }
}

@media (max-width: 576px) {
  .course-list {
    grid-template-columns: 1fr;
  }
  
  .stat-item {
    width: 100%;
  }
  
  .stat-divider {
    display: none;
  }
  
  .course-stats {
    flex-direction: column;
    gap: 15px;
  }
}
</style>