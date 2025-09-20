<template>
  <div class="task">
    <headerPage></headerPage>
    <div class="task-page-content">
      <!-- 页面标题 -->
      <div class="page-header">
        <div class="header-content">
          <div class="title-container">
            <h1 class="page-title">课程中心</h1>
          </div>
          <div class="subtitle-container">
            <p class="page-subtitle">探索优质课程，开启学习之旅</p>
          </div>
        </div>
      </div>
      
      <!-- 搜索区域 -->
      <div class="task-page-search">
        <div class="search-title">
          <div class="search-title-left">
            <i class="el-icon-search"></i>
            <span>课程检索</span>
          </div>
          <div class="search-title-right">
            <el-button icon="el-icon-search" size="small" type="primary" @click="searchPage()">搜索</el-button>
            <el-button icon="el-icon-refresh" size="small" type="warning" @click="refresh()">重置</el-button>
          </div>
        </div>
        
        <div class="search-form">
          <div class="task-search-item">
            <div class="search-label">课程名称：</div>
            <div class="search-input">
              <el-input size="small" v-model="search.name" placeholder="请输入课程名称"></el-input>
            </div>
          </div>
          <div class="task-search-item">
            <div class="search-label">教师名称：</div>
            <div class="search-input">
              <el-input size="small" v-model="search.teacherName" placeholder="请输入教师名称"></el-input>
            </div>
          </div>
          <div class="task-search-item">
            <div class="search-label">专业名称：</div>
            <div class="search-input">
              <el-input size="small" v-model="search.major" placeholder="请输入专业名称"></el-input>
            </div>
          </div>
          <div class="task-search-item">
            <div class="search-label">简介内容：</div>
            <div class="search-input">
              <el-input size="small" v-model="search.taskDescribe" placeholder="请输入课程简介内容"></el-input>
            </div>
          </div>
        </div>
        
        <div class="task-category-filter">
          <div class="category-label">课程分类：</div>
          <div class="category-tags">
            <span class="task-search-type" 
                  :class="{'active': search.classification === ''}" 
                  @click="searchClass('')">全部</span>
            <span class="task-search-type" 
                  :class="{'active': search.classification === item.name}" 
                  @click="searchClass(item.name)" 
                  v-for="(item,index) in classification" 
                  :key="index">{{item.name}}</span>
          </div>
        </div>
      </div>
      
      <!-- 课程列表标题 -->
      <div class="task-font">
        <span>课程列表</span>
        <small v-if="total > 0">共 {{total}} 门课程</small>
      </div>
      
      <!-- 课程列表 -->
      <div class="task-page-list">
        <div class="empty-placeholder" v-if="tableData.length === 0">
          <i class="el-icon-document"></i>
          <p>暂无符合条件的课程，请尝试调整搜索条件</p>
        </div>
        
        <div @click="toTaskInfo(item.id)" 
             v-for="(item,index) in tableData" 
             :key="index" 
             class="task-page-item">
          <div class="task-page-image">
            <div class="image-overlay"></div>
            <img :src="$store.state.HOST + item.image" 
                 @error="handleImageError($event)" 
                 :alt="item.name">
          </div>
          <div class="task-card-content">
            <div class="task-page-name">
              <div class="task-page-name-one">{{item.name || '未命名课程'}}</div>
              <div class="task-page-name-two">{{item.taskDescribe || '暂无描述'}}</div>
            </div>
            <div class="task-page-user">
              <div class="user-info-group">
                <div class="teacher-info">
                  <i class="el-icon-user"></i>
                  <span>{{item.teacherName || '未知教师'}}</span>
                </div>
                <div class="student-info">
                  <i class="el-icon-user-solid"></i>
                  <span>{{item.num || 0}}人</span>
                </div>
              </div>
              <el-button type="primary" size="mini" plain @click.stop="toTaskInfo(item.id)">查看详情</el-button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页器 -->
      <div class="task-page-fenye" v-if="tableData.length > 0">
        <el-pagination
          background
          :page-size="search.pageSize"
          layout="total, prev, pager, next"
          @current-change="handleCurrentChange"
          :total="total">
        </el-pagination>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
  import {getApeTaskPage,getApeClassificationList} from '../../api/api' 
  import headerPage from "../../components/header/header"
  import bottomPage from "../../components/bottom/bottom"
  export default {
    data() {
      return{
        search: {
          name: "",
          state: 0,
          teacherName: "",
          major: "",
          taskDescribe: "",
          classification: "",
          pageSize: 4,
          pageNumber: 1,
          type: 0,
        },
        tableData: [],
        classification: [],
        total: 0
      }
    },
    components: {
      headerPage,
      bottomPage
    },
    methods: {
      searchPage() {
        this.search.pageNumber = 1
        this.query()
      },
      searchClass(name) {
        this.search.pageNumber = 1
        this.search.classification = name
        this.query()
      },
      query() {
        getApeTaskPage(this.search).then(res => {
          if(res.code == 1000) {
            this.tableData = res.data.records || [];
            this.total = res.data.total || 0;
            // 检查数据
            console.log('课程数据加载成功:', this.tableData);
          } else {
            this.$notify.error({
              title: '错误',
              message: res.message || '获取课程列表失败'
            });
            // 记录错误
            console.error('获取课程列表失败:', res);
            // 清空数据防止显示旧数据
            this.tableData = [];
            this.total = 0;
          }
        }).catch(error => {
          // 处理网络错误
          console.error('课程列表请求错误:', error);
          this.$notify.error({
            title: '网络错误',
            message: '获取课程列表失败，请检查网络连接'
          });
          this.tableData = [];
          this.total = 0;
        });
      },
      refresh() {
        this.search = {
          name: "",
          teacherName: "",
          major: "",
          state: 0,
          taskDescribe: "",
          classification: "",
          pageSize: 4,
          pageNumber: 1,
          type: 0,
        },
        this.query()
      },
      handleCurrentChange(val) {
        this.search.pageNumber = val
        this.query()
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
      getApeClassificationList() {
        getApeClassificationList().then(res => {
            if(res.code == 1000) {
                this.classification = res.data
            } else {
                this.$notify.error({
                title: '错误',
                message: res.message
                });
            }
        })
      },
      handleImageError(event) {
        // 使用已有图片作为默认图片
        event.target.src = require('../../assets/image/avatar.jpeg')
      },
    },
    created() {
     
    },
    mounted() {
      // 初始化分类列表
      this.getApeClassificationList()
      
      // 滚动到页面顶部
      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      });
      
      // 处理URL查询参数
      try {
        // 获取并设置搜索条件
        const name = this.$route.query.name
        if (name) {
          this.search.name = name
        }
        
        const major = this.$route.query.major
        if (major) {
          this.search.major = major
        }
        
        // 获取数据
        this.query()
      } catch (error) {
        console.error('初始化课程列表失败:', error)
        this.$notify.error({
          title: '错误',
          message: '加载课程列表失败，请刷新页面重试'
        });
      }
    }
 }
</script>

<style scoped>
  @import url("../../assets/css/task/task.css");
</style>