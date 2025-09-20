<template>
  <div class="homework-list-page">
    <headerPage></headerPage>

    <div class="hero-section">
      <div class="hero-content">
        <h1>课程作业</h1>
        <p>完成作业，巩固学习成果</p>
      </div>
    </div>

    <div class="page-content">
      <div class="homework-container">
        <!-- 搜索和筛选区域 -->
        <div class="filter-section">
          <el-input
              v-model="searchQuery"
              placeholder="搜索作业..."
              class="search-input"
              clearable
              @clear="handleSearchClear"
              @keyup.enter.native="fetchHomeworkList">
            <el-button slot="append" icon="el-icon-search" @click="fetchHomeworkList"></el-button>
          </el-input>
          <el-button
              type="primary"
              @click="showAddDialog"
              v-if="isTeacher">  <!-- 仅教师显示 -->
            <i class="el-icon-plus"></i>
            添加作业
          </el-button>
        </div>

        <!-- 作业列表 -->
        <div class="homework-list">
          <el-card
              v-for="(homework, index) in homeworkList"
              :key="homework.id"
              class="homework-card"
              shadow="hover">
            <div class="card-header">
              <div class="homework-title">
                <h3>{{ homework.title }}</h3>
                <el-tag
                    :type="getStatusTagType(homework.endTime)"
                    size="small"
                    effect="dark">
                  {{ getStatusText(homework.endTime) }}
                </el-tag>
              </div>
              <div class="homework-meta">
                <span class="meta-item">
                  <i class="el-icon-time"></i>
                  {{ formatDate(homework.startTime) }} - {{ formatDate(homework.endTime) }}
                </span>
                <span class="meta-item">
                  <i class="el-icon-user"></i>发布教师：
                  {{ homework.createBy }}
                </span>
              </div>
            </div>

            <div class="card-content">
              <p class="homework-desc">{{ homework.description }}</p>

              <div class="action-buttons">
                <!-- <el-button
                    v-if="isTeacher"
                    type="danger"
                    size="small"
                    @click="deleteItem(homework.id)"
                >
                  <i class="el-icon-delete"></i>
                  删除
                </el-button> -->
                <el-button
                    size="small"
                    @click="viewHomeworkDetail(homework.id,homework.courseId)">
                  <i class="el-icon-document"></i>
                  查看详情
                </el-button>
              </div>
            </div>
          </el-card>

          <!-- 分页 -->
          <!-- <div class="pagination-wrapper">
            <el-pagination
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
                :current-page="pagination.current"
                :page-sizes="[5, 10, 20, 50]"
                :page-size="pagination.size"
                layout="total, sizes, prev, pager, next, jumper"
                :total="pagination.total">
            </el-pagination>
          </div> -->
        </div>
      </div>
    </div>


    <el-dialog title="添加作业" :visible.sync="addDialogVisible">
      <el-form :model="newHomework" label-width="80px">
        <el-form-item label="关联课程" prop="courseId">
          <el-select
              style="width: 100%"
              v-model="newHomework.courseId"
              placeholder="请选择课程"
              filterable>
            <el-option
                v-for="course in courseList"
                :key="course.id"
                :label="course.name"
                :value="course.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="作业标题">
          <el-input v-model="newHomework.title"   placeholder="请输入作业标题"></el-input>
        </el-form-item>
        <!-- 作业描述 -->
        <el-form-item label="作业描述">
          <el-input
              type="textarea"
              :rows="4"
              v-model="newHomework.description"
              placeholder="请输入作业要求和说明...">
          </el-input>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker placeholder="请选择开始时间" v-model="newHomework.startTime" type="datetime"></el-date-picker>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker placeholder="请选择截止时间" v-model="newHomework.endTime" type="datetime"></el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHomework">提交</el-button>
      </div>
    </el-dialog>
    <bottomPage></bottomPage>
  </div>
</template>

<script>
import headerPage from "@/components/header/header"
import bottomPage from "@/components/bottom/bottom"
import {getHomeworkList, removeHomework, saveHomework} from '@/api/homework'
import { formatDate } from '@/utils/date'
import {getUserInfo} from "@/utils/role";
import {getApeTaskByTeacher} from "@/api/api";
import {MessageBox} from "element-ui";
import store from "@/store";

export default {
  name: 'HomeworkList',
  components: {
    headerPage,
    bottomPage
  },
  data() {
    return {
      searchQuery: '',
      filterStatus: '',
      homeworkList: [],
      pagination: {
        current: 1,
        size: 5,
        total: 0
      },
      addDialogVisible: false,
      loading: false,
      courseList:[],
      newHomework: {
        title: '',
        endTime: '',
        // 其他字段...
      }
    }
  },
  computed: {
    isTeacher() {
      return getUserInfo().userType === 1
    }
  },
  created() {
    this.fetchHomeworkList()
    this.getSourceList()
  },
  methods: {
    deleteItem(id) {
      MessageBox.alert('确认删除改条课程作业吗', '提示', {
        confirmButtonText: '确定',
      }).then(() => {
        removeHomework({
          ids: id
        }).then(res => {
          this.fetchHomeworkList(); // 刷新列表
        })
      })
    },
    showAddDialog() {
      this.addDialogVisible = true;
    },
    getSourceList() {
      getApeTaskByTeacher({
        id: getUserInfo().id
      }).then(res => {
        this.courseList = res.data
      })
    },
    async submitHomework() {
      try {
        this.newHomework.teacherId = getUserInfo().id
        await saveHomework(this.newHomework);
        this.$message.success('添加成功！');
        this.fetchHomeworkList(); // 刷新列表
        this.addDialogVisible = false;
      } catch (error) {
        this.$message.error('添加失败');
      }
    },
    async fetchHomeworkList() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pagination.current,
          pageSize: this.pagination.size,
          title: this.searchQuery,
        }

        const res = await getHomeworkList(params)
        this.homeworkList = res.data.records
        this.pagination.total = res.data.total
      } catch (error) {
        console.error('获取作业列表失败:', error)
        this.$message.error('获取作业列表失败')
      } finally {
        this.loading = false
      }
    },

    handleSearchClear() {
      this.searchQuery = ''
      this.fetchHomeworkList()
    },

    handleSizeChange(size) {
      this.pagination.size = size
      this.fetchHomeworkList()
    },

    handleCurrentChange(current) {
      this.pagination.current = current
      this.fetchHomeworkList()
    },

    getStatusTagType(endTime) {
      const now = new Date();
      const endDate = new Date(endTime);
      return endDate > now ? 'primary' : 'danger';
    },

    getStatusText(endTime) {
      const now = new Date();
      const endDate = new Date(endTime);
      return endDate > now ? '进行中' : '已过期';
    },

    formatDate(date) {
      return formatDate(date, 'YYYY-MM-DD')
    },

    goToSubmit(homeworkId) {
      this.$router.push(`/homework/submit/${homeworkId}`)
    },

    viewHomeworkDetail(homeworkId,taskId) {
      if(getUserInfo().userType === 2) {
        this.$router.push(`/homeworkDetail?id=${homeworkId}`)
      } else {
        this.$router.push(`/teacherHomeworkDetail?id=${homeworkId}&taskId=${taskId}`)
      }
    }
  }
}
</script>

<style scoped>
.homework-list-page {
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

.homework-container {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.filter-section {
  display: flex;
  margin-bottom: 20px;
  gap: 15px;
  justify-content: center;
  align-items: center;
}

.search-input {
  flex: 1;
  max-width: 400px;
}

.status-filter {
  width: 150px;
}

.homework-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.homework-card {
  transition: all 0.3s ease;
  border-radius: 8px;
}

.homework-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.1);
}

.card-header {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.homework-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.homework-title h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.homework-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  font-size: 14px;
  color: #666;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.homework-desc {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.pagination-wrapper {
  margin-top: 30px;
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

  .filter-section {
    flex-direction: column;
    gap: 10px;
  }

  .search-input {
    max-width: 100%;
  }

  .status-filter {
    width: 100%;
  }

  .homework-title {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .action-buttons {
    justify-content: flex-start;
  }
}
.el-input-group {
  height: 40px !important;
}
</style>
