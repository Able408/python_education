<template>
  <div class="message-page">
    <headerPage></headerPage>
    
    <div class="hero-section">
      <div class="hero-content">
        <h1>留言咨询</h1>
        <p>欢迎提出问题和建议，我们会尽快回复您</p>
      </div>
    </div>
    
    <div class="page-content">
      <div class="message-tab-container">
        <div class="tab-header">
          <div class="tab-item" :class="{'active': activeTab === 'new'}" @click="switchTab('new')">
            <i class="el-icon-edit-outline"></i>
            <span>发表新留言</span>
          </div>
          <div class="tab-item" :class="{'active': activeTab === 'my', 'has-message': total > 0}" @click="switchTab('my')">
            <i class="el-icon-chat-dot-square"></i>
            <span>我的留言</span>
            <span class="badge" v-if="total > 0">{{total}}</span>
          </div>
        </div>
        
        <!-- 发表留言区域 -->
        <div class="message-form" v-show="activeTab === 'new'">
          <el-input 
            type="textarea" 
            resize="none" 
            rows="6" 
            v-model="content" 
            placeholder="请输入您的问题或建议..."
            maxlength="500"
            show-word-limit>
          </el-input>
          <div class="form-actions">
            <el-button plain @click="refresh">
              <i class="el-icon-delete"></i> 清空内容
            </el-button>
            <el-button type="primary" @click="add" :disabled="!content.trim()">
              <i class="el-icon-s-promotion"></i> 提交留言
            </el-button>
          </div>
        </div>
        
        <!-- 我的留言列表(标签页内) -->
        <div class="my-messages" v-show="activeTab === 'my'">
          <div class="empty-state" v-if="tableData.length === 0">
            <div class="empty-icon">
              <i class="el-icon-chat-line-round"></i>
            </div>
            <p>您还没有发表过留言</p>
            <small>留言提交后，管理员会尽快回复</small>
            <el-button type="primary" class="empty-action" @click="switchTab('new')">
              <i class="el-icon-edit"></i> 发表留言
            </el-button>
          </div>
          
          <div class="message-list" v-else>
            <div v-for="(item, index) in tableData" :key="index" class="message-card">
              <div class="message-card-header">
                <div class="message-user">
                  <div class="user-avatar">
                    <i class="el-icon-user"></i>
                  </div>
                  <div class="message-info">
                    <div class="username">我</div>
                    <div class="message-time">{{formatDate(item.createTime)}}</div>
                  </div>
                </div>
                <div class="message-badge" :class="{'is-replied': item.answer}">
                  {{item.answer ? '已回复' : '待回复'}}
                </div>
              </div>
              
              <div class="message-card-body">
                <p class="message-content">{{item.content}}</p>
              </div>
              
              <div class="message-card-reply" v-if="item.answer">
                <div class="reply-avatar">
                  <i class="el-icon-s-custom"></i>
                </div>
                <div class="reply-content">
                  <div class="reply-header">
                    <span class="reply-name">管理员</span>
                    <span class="reply-time">{{formatDate(item.answerTime)}}</span>
                  </div>
                  <p>{{item.answer}}</p>
                </div>
              </div>
            </div>
            
            <!-- 分页控件 -->
            <div class="pagination-container" v-if="total > 0">
              <el-pagination
                background
                :current-page.sync="pageNumber"
                :page-size="1"
                layout="prev, pager, next, jumper"
                @current-change="handleCurrentChange"
                :total="total">
              </el-pagination>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 留言列表区域(外部) -->
      <div class="message-list-section" v-show="activeTab === 'new'">
        <div class="empty-state" v-if="tableData.length === 0">
          <div class="empty-icon">
            <i class="el-icon-chat-line-round"></i>
          </div>
          <p>您还没有发表过留言</p>
          <small>留言提交后，管理员会尽快回复</small>
        </div>
        
        <div class="message-list" v-else>
          <div v-for="(item, index) in tableData" :key="index" class="message-card">
            <div class="message-card-header">
              <div class="message-user">
                <div class="user-avatar">
                  <i class="el-icon-user"></i>
                </div>
                <div class="message-info">
                  <div class="username">我</div>
                  <div class="message-time">{{formatDate(item.createTime)}}</div>
                </div>
              </div>
              <div class="message-badge" :class="{'is-replied': item.answer}">
                {{item.answer ? '已回复' : '待回复'}}
              </div>
            </div>
            
            <div class="message-card-body">
              <p class="message-content">{{item.content}}</p>
            </div>
            
            <div class="message-card-reply" v-if="item.answer">
              <div class="reply-avatar">
                <i class="el-icon-s-custom"></i>
              </div>
              <div class="reply-content">
                <div class="reply-header">
                  <span class="reply-name">管理员</span>
                  <span class="reply-time">{{formatDate(item.answerTime)}}</span>
                </div>
                <p>{{item.answer}}</p>
              </div>
            </div>
          </div>
          
          <!-- 分页控件 -->
          <div class="pagination-container" v-if="total > 0">
            <el-button type="text" @click="switchTab('my')">查看全部留言 <i class="el-icon-arrow-right"></i></el-button>
          </div>
        </div>
      </div>
    </div>
    
    <bottomPage></bottomPage>
  </div>
</template>

<script>
  import {getApeMessagePage, saveApeMessage} from '../../api/api' 
  import headerPage from "../../components/header/header"
  import bottomPage from "../../components/bottom/bottom"
  export default {
    data() {
      return{
        activeTab: 'new',
        pageSize: 1, // 修改为每页显示1条
        pageNumber: 1,
        tableData: [],
        total: 0,
        content: ""
      }
    },
    components: {
      headerPage,
      bottomPage
    },
    methods: {
        switchTab(tab) {
          this.activeTab = tab;
          // 如果切换到我的留言标签，刷新数据
          if (tab === 'my') {
            this.query();
          }
        },
        formatDate(timestamp) {
          if (!timestamp) return '';
          const date = new Date(timestamp);
          return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
        },
        add() {
          if (!this.content.trim()) {
            this.$message({
              message: '留言内容不能为空',
              type: 'warning'
            });
            return;
          }
          
          var param = {
            content: this.content
          }
          saveApeMessage(param).then(res => {
            if(res.code == 1000) {
              this.$message({
                message: '留言提交成功，请耐心等待回复',
                type: 'success'
              });
              this.refresh();
              this.query();
              // 提交成功后自动切换到我的留言标签
              this.switchTab('my');
            } else {
              this.$notify.error({
                title: '提交失败',
                message: res.message
              });
            }
          })
        },
        refresh() {
            this.content = ""
        },
        handleCurrentChange(val) {
          this.pageNumber = val;
          this.query();
        },
        query() {
          var param = {
            flag: 0,
            pageSize: this.pageSize,
            pageNumber: this.pageNumber,
          }
          getApeMessagePage(param).then(res => {
            if(res.code == 1000) {
              this.tableData = res.data.records;
              this.total = res.data.total;
            } else {
              this.$notify.error({
                title: '获取数据失败',
                message: res.message
              });
            }
          })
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
.message-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 顶部横幅区域 */
.hero-section {
  background: linear-gradient(135deg, #1e3c88 0%, #4364bc 100%);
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
  background: linear-gradient(to bottom right, transparent 49.5%, white 50%);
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

/* 页面内容区域 */
.page-content {
  width: 100%;
  max-width: 1200px;
  margin: -40px auto 60px;
  padding: 0 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
  z-index: 2;
  position: relative;
}

/* 留言表单区域 */
.message-tab-container {
  flex: 1;
  min-width: 300px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.tab-header {
  display: flex;
  border-bottom: 1px solid #ebeef5;
}

.tab-item {
  padding: 16px 20px;
  font-size: 15px;
  font-weight: 500;
  color: #606266;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: all 0.3s;
  position: relative;
}

.tab-item i {
  margin-right: 8px;
  font-size: 16px;
}

.tab-item.active {
  color: #1e3c88;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background-color: #1e3c88;
}

.tab-item.has-message {
  color: #1e3c88;
}

.badge {
  background-color: #1e3c88;
  color: white;
  border-radius: 10px;
  padding: 2px 8px;
  font-size: 12px;
  margin-left: 8px;
}

.message-form {
  padding: 20px;
}

.form-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.form-actions button {
  margin-left: 10px;
}

/* 我的留言列表(标签页内) */
.my-messages {
  padding: 20px;
}

/* 留言列表区域 */
.message-list-section {
  flex: 1;
  min-width: 350px;
}

.empty-state {
  background: white;
  border-radius: 10px;
  padding: 30px;
  text-align: center;
  color: #909399;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.empty-icon {
  font-size: 60px;
  color: #d4d7de;
  margin-bottom: 15px;
}

.empty-state p {
  font-size: 16px;
  margin-bottom: 5px;
}

.empty-state small {
  font-size: 13px;
  opacity: 0.7;
  display: block;
  margin-bottom: 20px;
}

.empty-action {
  margin-top: 10px;
}

.message-card {
  background: white;
  border-radius: 10px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: all 0.3s;
}

.message-card:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.message-card-header {
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #f0f2f5;
}

.message-user {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #1e3c88;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.user-avatar i {
  font-size: 20px;
}

.message-info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 500;
  color: #303133;
  font-size: 15px;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.message-badge {
  padding: 3px 10px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
  background-color: #f5f7fa;
  color: #909399;
}

.message-badge.is-replied {
  background-color: #ecf5ff;
  color: #409eff;
}

.message-card-body {
  padding: 20px;
}

.message-content {
  margin: 0;
  color: #303133;
  line-height: 1.6;
  white-space: pre-wrap;
}

.message-card-reply {
  padding: 15px 20px;
  background-color: #f9fafc;
  display: flex;
  border-top: 1px solid #ebeef5;
}

.reply-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.reply-content {
  flex: 1;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.reply-name {
  font-size: 14px;
  font-weight: 500;
  color: #409eff;
}

.reply-time {
  font-size: 12px;
  color: #909399;
}

.reply-content p {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

/* 分页控件 */
.pagination-container {
  margin-top: 30px;
  text-align: center;
}

@media (max-width: 768px) {
  .page-content {
    flex-direction: column;
  }
  
  .hero-section {
    height: 180px;
  }
  
  .hero-content h1 {
    font-size: 26px;
  }
}
</style>