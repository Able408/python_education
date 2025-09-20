<template>
  <div class="my-assignments-page">
    <headerPage></headerPage>
    
    <!-- 页面顶部背景区域 -->
    <div class="page-hero">
      <div class="hero-content">
        <h1 class="hero-title">章节作业</h1>
        <p class="hero-subtitle">提升学习效果，巩固知识点</p>
      </div>
    </div>
    
    <div class="main-content">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <el-skeleton :rows="5" animated />
      </div>
      
      <!-- 错误状态 -->
      <div v-else-if="error" class="error-state">
        <i class="el-icon-warning-outline"></i>
        <h3>数据加载出错</h3>
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="retryQuery" icon="el-icon-refresh">重新加载</el-button>
      </div>
      
      <!-- 正常内容 -->
      <template v-else>
        <!-- 没有课程 -->
        <div v-if="courses.length === 0" class="empty-state">
          <img src="../../assets/image/empty-courses.svg" alt="无课程" class="empty-image">
          <h3 class="empty-title">您还没有加入任何课程</h3>
          <p class="empty-desc">浏览课程中心，加入更多课程并开始学习</p>
          <el-button type="primary" @click="$router.push('/task')" icon="el-icon-collection">浏览课程中心</el-button>
        </div>
        
        <!-- 有课程但无作业 -->
        <div v-else-if="homeworkList.length === 0" class="empty-state">
          <img src="../../assets/image/empty-homework.svg" alt="无作业" class="empty-image">
          <h3 class="empty-title">暂无待完成的作业</h3>
          <p class="empty-desc">您已加入了 {{ courses.length }} 门课程，但目前没有章节作业</p>
        </div>
        
        <!-- 作业列表 -->
        <div v-else class="assignments-container">
          <!-- 作业统计指标 -->
          <div class="assignment-stats">
            <div class="stat-card">
              <div class="stat-value">{{ totalHomeworkCount }}</div>
              <div class="stat-label">总作业数</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ completedHomeworkCount }}</div>
              <div class="stat-label">已完成</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ totalHomeworkCount - completedHomeworkCount }}</div>
              <div class="stat-label">待完成</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ Math.round((completedHomeworkCount / totalHomeworkCount) * 100) }}%</div>
              <div class="stat-label">完成率</div>
            </div>
          </div>
          
          <!-- 筛选器 -->
          <div class="assignments-filters">
            <div class="filter-group">
              <span class="filter-label">筛选：</span>
              <el-radio-group v-model="filterStatus" size="small" @change="handleFilterChange">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button label="pending">待完成</el-radio-button>
                <el-radio-button label="completed">已完成</el-radio-button>
              </el-radio-group>
            </div>
            
            <div class="search-group">
              <el-input
                placeholder="搜索作业..."
                prefix-icon="el-icon-search"
                v-model="searchQuery"
                clearable
                @clear="resetSearch"
                @input="handleSearch">
              </el-input>
            </div>
          </div>
          
          <!-- 课程分组视图 -->
          <div class="course-groups">
            <el-collapse v-model="activeGroups">
              <el-collapse-item 
                v-for="course in groupedHomework" 
                :key="course.taskId"
                :title="course.taskName"
                :name="course.taskId">
                <template slot="title">
                  <div class="course-group-header">
                    <i class="el-icon-notebook-2"></i>
                    <span>{{ course.taskName }}</span>
                    <el-tag size="mini" type="info" class="chapter-count">{{ course.chapters.length }} 个章节</el-tag>
                  </div>
                </template>
                
                <!-- 章节作业列表 -->
                <div class="chapter-assignments">
                  <el-card 
                    v-for="chapter in course.chapters" 
                    :key="chapter.chapterId" 
                    shadow="hover"
                    class="chapter-card"
                    :class="{ 'completed-card': chapter.completed }">
                    
                    <div class="chapter-content">
                      <div class="chapter-info">
                        <div class="chapter-number">
                          <span class="number">{{ chapter.sort || 1 }}</span>
                        </div>
                        <div class="chapter-details">
                          <h4 class="chapter-name">{{ chapter.chapterName }}</h4>
                          <p class="chapter-desc">{{ chapter.chapterDesc || '章节作业' }}</p>
                        </div>
                      </div>
                      
                      <div class="chapter-actions">
                        <el-tag 
                          :type="chapter.completed ? 'success' : 'warning'"
                          size="small"
                          effect="dark">
                          {{ chapter.completed ? '已完成' : '待完成' }}
                        </el-tag>
                        <el-button 
                          type="primary" 
                          plain
                          size="small" 
                          icon="el-icon-edit-outline"
                          @click.stop="toAssignInfo(chapter.chapterId)">
                          {{ chapter.completed ? '查看作业' : '做作业' }}
                        </el-button>
                      </div>
                    </div>
                  </el-card>
                </div>
              </el-collapse-item>
            </el-collapse>
          </div>
          
          <!-- 列表为空时的提示 -->
          <div v-if="filteredHomework.length === 0" class="filtered-empty-state">
            <i class="el-icon-search"></i>
            <p>没有找到匹配的作业</p>
            <el-button type="text" @click="resetFilters">清除筛选条件</el-button>
          </div>
          
          <!-- 提示区域 -->
          <div class="tips-container">
            <i class="el-icon-info-circle"></i>
            <span>点击章节卡片可查看详情并提交答案，提交后的作业将由老师批阅。</span>
          </div>
        </div>
      </template>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
  import {getMyApeHomework, getApeMyTaskPage, getApeChapterByTaskId, getApeHomeworkStudentFlag} from "../../api/api"
  import headerPage from "../../components/header/header"
  import bottomPage from "../../components/bottom/bottom"
  export default {
    data() {
      return{
        courses: [],
        homeworkList: [],
        completedHomeworkCount: 0,
        loading: true,
        error: false,
        errorMessage: '',
        search: {
          pageSize: 999,
          pageNumber: 1,
          state: 0
        },
        // 分组和筛选
        activeGroups: [], // 当前展开的课程组
        filterStatus: 'all',
        searchQuery: '',
        filteredHomework: []
      }
    },
    components: {
      headerPage,
      bottomPage
    },
    computed: {
      // 计算作业总数
      totalHomeworkCount() {
        return this.homeworkList.length;
      },
      
      // 按课程分组的作业
      groupedHomework() {
        const grouped = {};
        
        // 首先按课程ID分组
        this.filteredHomework.forEach(homework => {
          if (!grouped[homework.taskId]) {
            grouped[homework.taskId] = {
              taskId: homework.taskId,
              taskName: homework.taskName,
              chapters: []
            };
          }
          
          grouped[homework.taskId].chapters.push(homework);
        });
        
        // 将对象转为数组
        const result = Object.values(grouped);
        
        // 对每个课程内的章节按序号排序
        result.forEach(course => {
          course.chapters.sort((a, b) => {
            return (a.sort || 0) - (b.sort || 0);
          });
        });
        
        return result;
      }
    },
    methods: {
      // 获取用户的课程和作业数据
      async query() {
        this.loading = true;
        this.error = false;
        this.courses = [];
        this.homeworkList = [];
        this.completedHomeworkCount = 0;
        
        try {
          // 1. 获取用户加入的课程
          const courseRes = await getApeMyTaskPage(this.search);
          
          if(courseRes.code !== 1000 || !courseRes.data || !courseRes.data.records) {
            throw new Error(courseRes.message || '获取课程数据失败');
          }
          
          this.courses = courseRes.data.records;
          
          if(this.courses.length === 0) {
            this.loading = false;
            return;
          }
          
          // 2. 获取每个课程的章节
          const chapterPromises = this.courses.map(course => this.getChaptersForCourse(course));
          await Promise.all(chapterPromises);
          
          // 3. 排序作业列表（按课程名和章节序号）
          this.sortHomeworkList();
          
          // 4. 应用初始筛选
          this.applyFilters();
          
          // 5. 自动展开第一个课程组
          if (this.groupedHomework.length > 0) {
            this.activeGroups = [this.groupedHomework[0].taskId];
          }
          
          this.loading = false;
        } catch (error) {
          console.error('加载作业数据错误:', error);
          this.error = true;
          this.errorMessage = typeof error === 'string' ? error : (error.message || '获取作业数据失败，请稍后重试');
          this.loading = false;
        }
      },
      
      // 获取单个课程的章节信息
      async getChaptersForCourse(course) {
        try {
          const chapterRes = await getApeChapterByTaskId({id: course.taskId});
          
          if(chapterRes.code !== 1000 || !chapterRes.data) {
            console.warn(`获取课程 ${course.taskName} 的章节失败`);
            return;
          }
          
          const chapters = chapterRes.data;
          
          // 筛选有作业的章节
          const chaptersWithHomework = chapters.filter(chapter => chapter.homework === 1);
          
          if(chaptersWithHomework.length === 0) {
            return;
          }
          
          // 获取每个章节作业的完成状态
          const statusPromises = chaptersWithHomework.map(chapter => this.checkHomeworkStatus(chapter));
          await Promise.all(statusPromises);
          
          // 保存有作业的章节
          for(const chapter of chaptersWithHomework) {
            this.homeworkList.push({
              taskId: course.taskId,
              taskName: course.taskName,
              chapterId: chapter.id,
              chapterName: chapter.name,
              chapterDesc: chapter.description || '',
              sort: chapter.sort,
              completed: chapter.completed || false
            });
          }
        } catch (err) {
          console.error(`获取课程 ${course.taskName} 的章节失败:`, err);
        }
      },
      
      // 检查作业完成状态
      async checkHomeworkStatus(chapter) {
        try {
          const statusRes = await getApeHomeworkStudentFlag({id: chapter.id});
          chapter.completed = statusRes.code === 1000;
          if(chapter.completed) {
            this.completedHomeworkCount++;
          }
        } catch (err) {
          console.error(`获取章节 ${chapter.name} 的作业状态失败:`, err);
          chapter.completed = false;
        }
      },
      
      // 排序作业列表
      sortHomeworkList() {
        this.homeworkList.sort((a, b) => {
          // 首先按课程名称排序
          if (a.taskName < b.taskName) return -1;
          if (a.taskName > b.taskName) return 1;
          
          // 然后按章节序号排序
          return (a.sort || 0) - (b.sort || 0);
        });
        
        // 初始化筛选后的作业列表
        this.filteredHomework = [...this.homeworkList];
      },
      
      // 应用筛选和搜索
      applyFilters() {
        // 先按状态筛选
        let filtered = [...this.homeworkList];
        
        if (this.filterStatus === 'pending') {
          filtered = filtered.filter(item => !item.completed);
        } else if (this.filterStatus === 'completed') {
          filtered = filtered.filter(item => item.completed);
        }
        
        // 再按搜索词筛选
        if (this.searchQuery.trim()) {
          const query = this.searchQuery.toLowerCase().trim();
          filtered = filtered.filter(item => 
            item.taskName.toLowerCase().includes(query) || 
            item.chapterName.toLowerCase().includes(query) ||
            item.chapterDesc.toLowerCase().includes(query)
          );
        }
        
        this.filteredHomework = filtered;
      },
      
      // 处理筛选变化
      handleFilterChange() {
        this.applyFilters();
      },
      
      // 处理搜索
      handleSearch() {
        this.applyFilters();
      },
      
      // 重置搜索
      resetSearch() {
        this.searchQuery = '';
        this.applyFilters();
      },
      
      // 重置所有筛选条件
      resetFilters() {
        this.filterStatus = 'all';
        this.searchQuery = '';
        this.applyFilters();
      },
      
      // 重试加载数据
      retryQuery() {
        this.query();
      },
      
      // 跳转到作业详情页
      toAssignInfo(chapterId) {
        this.$router.push(`/assignInfo?id=${chapterId}`);
      }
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

<style>
.my-assignments-page {
  min-height: 100vh;
  background-color: #f8f9fa;
}

/* 顶部背景区域 */
.page-hero {
  position: relative;
  height: 240px;
  background: linear-gradient(135deg, #1a73e8, #6c5ce7); 
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  overflow: hidden;
}

.page-hero::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('data:image/svg+xml;charset=utf8,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 320"%3E%3Cpath fill="%23ffffff" fill-opacity="0.05" d="M0,128L48,122.7C96,117,192,107,288,133.3C384,160,480,224,576,229.3C672,235,768,181,864,149.3C960,117,1056,107,1152,122.7C1248,139,1344,181,1392,202.7L1440,224L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"%3E%3C/path%3E%3C/svg%3E');
  background-position: center bottom;
  background-repeat: no-repeat;
  z-index: 1;
}

.hero-content {
  z-index: 2;
  padding: 0 20px;
}

.hero-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.hero-subtitle {
  font-size: 18px;
  font-weight: 300;
  opacity: 0.9;
}

/* 主要内容区域 */
.main-content {
  max-width: 1200px;
  margin: -60px auto 60px;
  padding: 0 20px;
  position: relative;
  z-index: 2;
}

/* 加载状态 */
.loading-state {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* 错误状态 */
.error-state {
  background: white;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  text-align: center;
}

.error-state i {
  font-size: 48px;
  color: #f56c6c;
  margin-bottom: 20px;
}

.error-state h3 {
  font-size: 22px;
  margin-bottom: 10px;
  color: #303133;
}

.error-state p {
  color: #909399;
  margin-bottom: 20px;
}

/* 空状态 */
.empty-state {
  background: white;
  border-radius: 8px;
  padding: 60px 20px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.empty-image {
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 22px;
  color: #303133;
  margin-bottom: 10px;
}

.empty-desc {
  color: #909399;
  margin-bottom: 20px;
}

/* 作业容器 */
.assignments-container {
  margin-bottom: 40px;
}

/* 统计卡片 */
.assignment-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 150px;
  background: white;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a73e8;
  margin-bottom: 5px;
}

.stat-label {
  color: #606266;
  font-size: 15px;
}

/* 筛选器 */
.assignments-filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-label {
  margin-right: 10px;
  color: #606266;
}

.search-group {
  max-width: 250px;
}

/* 课程分组 */
.course-groups {
  margin-bottom: 30px;
}

.course-group-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.course-group-header i {
  color: #1a73e8;
}

.chapter-count {
  margin-left: 10px;
}

/* 章节作业列表 */
.chapter-assignments {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 15px;
}

.chapter-card {
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
  border-left: 4px solid #e6e6e6;
}

.chapter-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.completed-card {
  border-left-color: #67c23a;
}

.chapter-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chapter-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.chapter-number {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f2f6fc;
  border-radius: 50%;
}

.chapter-number .number {
  font-size: 16px;
  font-weight: 600;
  color: #1a73e8;
}

.chapter-details {
  flex: 1;
}

.chapter-name {
  margin: 0 0 5px;
  font-size: 16px;
  color: #303133;
}

.chapter-desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.chapter-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

/* 筛选后空状态 */
.filtered-empty-state {
  text-align: center;
  padding: 40px 20px;
  background: white;
  border-radius: 8px;
  margin-bottom: 20px;
}

.filtered-empty-state i {
  font-size: 32px;
  color: #909399;
  margin-bottom: 10px;
}

/* 提示区域 */
.tips-container {
  background-color: #f8f9fa;
  border-left: 4px solid #909399;
  padding: 15px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
}

.tips-container i {
  color: #909399;
  font-size: 18px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .page-hero {
    height: 200px;
  }
  
  .hero-title {
    font-size: 32px;
  }
  
  .stat-card {
    min-width: 120px;
  }
  
  .assignments-filters {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .search-group {
    max-width: 100%;
    width: 100%;
  }
  
  .chapter-assignments {
    grid-template-columns: 1fr;
  }
}
</style>