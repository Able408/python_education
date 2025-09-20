<template>
  <div class="header">
    <div class="header-container">
      <div class="brand">
        <span>BJTU计算机学院教学平台</span>
      </div>
      <div class="nav-menu">
        <div @click="toPage('index')" :class="isActive('/')?'nav-item active':'nav-item'">主页</div>
        <div @click="toPage('task')" :class="isActive('/task')?'nav-item active':'nav-item'">课程中心</div>
        <div @click="toPage('homeworkList')" :class="isActive('/homeworkList')?'nav-item active':'nav-item'">课程作业</div>
        <div @click="toPage('message')" :class="isActive('/message')?'nav-item active':'nav-item'">留言</div>
        <div @click="toPage('chatbot')"  :class="isActive('/chatbot')?'nav-item active':'nav-item'">大模型助手</div>
        <div @click="toPage('practice')" :class="isActive('/practice')?'nav-item active':'nav-item'">编程实践</div>
      </div>
      <div class="user-area">
        <el-dropdown @command="handleCommand" trigger="click">
                    <span class="el-dropdown-link">
                        <div class="avatar-container">
                            <img class="user-avatar" :src="$store.state.HOST + userInfo.avatar">
                            <span class="username">{{userInfo.userName}}</span>
                            <i class="el-icon-arrow-down"></i>
                        </div>
                    </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="a"><div class="drop-item"><i class="el-icon-user"></i>个人中心</div></el-dropdown-item>
            <el-dropdown-item command="b"><div class="drop-item"><i class="el-icon-s-management"></i>我的课程</div></el-dropdown-item>
            <el-dropdown-item command="d"><div class="drop-item"><i class="el-icon-reading"></i>我的作业</div></el-dropdown-item>
            <el-dropdown-item command="h" divided><div class="drop-item logout"><i class="el-icon-switch-button"></i>退出登录</div></el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>

<script>
import { isAdmin, isTeacher, isStudent } from '@/utils/role'
// 1. 导入您的 HTTP 请求库，通常是 axios。
//    如果您的项目已经在全局配置了 axios (例如挂载到 Vue.prototype.$http)，
//    那么您可能不需要这行导入，可以直接使用 this.$http。
//    我们这里以标准的 axios 导入为例。
import axios from 'axios';

export default {
  data() {
    return{
      userInfo: {},
    }
  },
  computed: {
    // 判断是否为管理员
    isAdmin() {
      return isAdmin()
    },
    // 判断是否为教师
    isTeacher() {
      return isTeacher()
    },
    // 判断是否为学生
    isStudent() {
      return isStudent()
    }
  },
  methods: {
    isActive(path) {
      if (path === '/') {
        return this.$route.path === '/';
      }
      // 处理路径匹配，检查当前路径是否以给定路径开头
      return this.$route.path.startsWith(path);
    },
    handleCommand(command) {
      if (command == 'a') {
        this.$router.push("/center")
      } else if(command == 'b') {
        this.$router.push("/myTask")
      } else if(command == 'd') {
        this.$router.push("/myAssign")
      } else if(command == 'h') {
        this.$store.dispatch('logout').then(() => {
          window.localStorage.removeItem("user_info")
          window.localStorage.removeItem("user_token")
          this.$message({
            message: '退出成功',
            type: 'success'
          });
          setTimeout(function(){
            window.location.reload()
          },1000)
        })
      }
    },

    // 核心修改在这里
    // 2. 将 toPage 方法改为 async 异步方法，以便使用 await 关键字
    async toPage(name) {
      // 3. 判断用户点击的是否是“编程实践”
      if (name === "practice") {
        try {
          // 显示加载提示，提升用户体验
          const loading = this.$loading({
            lock: true,
            text: '正在为您准备编程环境，请稍候...',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          });

          // 4. 调用后端 /api/jupyter/login 接口获取 JupyterHub 的登录凭证
          const response = await axios.post('/api/jupyter/login', {}, { // URL 替换为您的后端接口地址
            headers: {
              // 将您主应用保存在 localStorage 中的 token 发送到后端，用于身份验证
              //'Authorization': `Bearer ${window.localStorage.getItem("user_token")}`
              'x_access_token': window.localStorage.getItem("user_token")
            }
          });

          // 5. 从后端响应中获取 jupyter_token
          //    根据您的 Java 后端 Result 类的结构，数据在 response.data.data 里面
          const jupyterToken = response.data.data.jupyter_token;

          // 关闭加载提示
          loading.close();

          if (jupyterToken) {
            // 6. 如果成功获取到 token，则调用新方法跳转到 JupyterHub
            this.redirectToJupyterHub(jupyterToken);
          } else {
            this.$message.error('获取编程环境凭证失败，请重试');
          }

        } catch (error) {
          // 如果请求失败，也要关闭加载提示
          if(this.$loading) this.$loading().close();
          console.error('获取 Jupyter token 失败:', error);
          // 向用户显示更友好的错误信息
          const errorMsg = error.response?.data?.message || '无法连接到编程实践环境，请稍后再试';
          this.$message.error(errorMsg);
        }
      } else {
        // --- 其他页面的跳转逻辑保持不变 ---
        if (name == 'index') {
          this.$router.push("/")
        } else if (name == "task") {
          this.$router.push("/task")
        } else if (name == "message") {
          this.$router.push("/message")
        } else if (name == "test") {
          this.$router.push("/test")
        } else if (name == "article") {
          this.$router.push("/article")
        } else if (name == "notice") {
          this.$router.push("/notice")
        } else if (name == "forum") {
          this.$router.push("/forum")
        } else if (name == "homeworkSubmit") {
          this.$router.push("/homework-submit")
        } else if (name == "homeworkDownload") {
          this.$router.push("/homework-download")
        } else if (name == "chatbot") {
          this.$router.push("/chatbot")
        } else if (name == "homeworkList") {
          this.$router.push("/homeworkList")
        }
      }
    },

    // --- 新增一个专门用于跳转到 JupyterHub 的方法 ---
    // redirectToJupyterHub(token) {
    //   // 创建一个隐藏的 form 表单
    //   const form = document.createElement('form');
    //   form.method = 'POST';
    //   // JupyterHub 的登录 URL，请确保地址和端口正确
    //   form.action = 'http://10.126.62.201:8888/hub/login';
    //   // 在新标签页中打开，不影响当前教学平台页面
    //   form.target = '_blank';
    //
    //   // 创建一个隐藏的 input 来存放 token
    //   const tokenInput = document.createElement('input');
    //   tokenInput.type = 'hidden';
    //   // 这个 name 必须是 'authorization_token'，这是 jupyterhub-jwtauthenticator 插件的规定
    //   tokenInput.name = 'authorization_token';
    //   tokenInput.value = token;
    //
    //   // 将 input 添加到 form 中
    //   form.appendChild(tokenInput);
    //
    //   // 将 form 添加到页面中并以编程方式触发表单提交
    //   document.body.appendChild(form);
    //   form.submit();
    //
    //   // 提交动作会在新标签页发生，完成后可以从当前页面移除这个临时 form
    //   document.body.removeChild(form);
    // }
    redirectToJupyterHub(token) {
      // 1. 构建一个包含 token 参数的 URL
      //    URL 参数的名称必须是 'token'，这是 jwtauthenticator 的规定
      const loginUrl = `http://10.126.62.201:8080/hub/login?token=${encodeURIComponent(token)}`;

      // 2. 直接使用 window.open 进行 GET 请求跳转
      //    这会在一个新标签页中打开 JupyterHub
      window.open(loginUrl, '_blank');
    }
  },
  created() {
  },
  mounted() {
    try {
      this.userInfo = JSON.parse(window.localStorage.getItem("user_info") || '{}')
      console.log('用户信息:', this.userInfo)
      console.log('用户角色 - isAdmin:', this.isAdmin)
      console.log('用户角色 - isTeacher:', this.isTeacher)
      console.log('用户角色 - isStudent:', this.isStudent)
    } catch (error)
    {
      console.error('解析用户信息时出错:', error)
    }
  }
}
</script>

<style>
.header {
  width: 100%;
  height: 70px;
  background: #1e3c88;
  color: #ffffff;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1000;
}

.header-container {
  max-width: 1300px;
  height: 100%;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.brand {
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
  letter-spacing: 1px;
  width: 280px;
}

.nav-menu {
  display: flex;
  justify-content: center;
  flex: 1;
}

.nav-item {
  height: 70px;
  line-height: 70px;
  padding: 0 15px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  font-weight: 500;
}

.nav-item:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.1);
}

.nav-item.active {
  color: #ffffff;
  font-weight: 600;
}

.nav-item.active:after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: #ffffff;
  border-radius: 0;
}

.user-area {
  display: flex;
  justify-content: flex-end;
  width: 250px;
}

.avatar-container {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.15);
  padding: 5px 12px;
  border-radius: 30px;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-container:hover {
  background: rgba(255, 255, 255, 0.25);
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.8);
  object-fit: cover;
}

.username {
  font-size: 14px;
  margin: 0 10px;
  font-weight: 500;
}

.el-dropdown-link {
  color: #ffffff;
  cursor: pointer;
}

.drop-item {
  display: flex;
  align-items: center;
}

.drop-item i {
  margin-right: 8px;
  font-size: 16px;
}

.drop-item.logout {
  color: #ef4444;
}

@media (max-width: 992px) {
  .brand {
    font-size: 18px;
    width: 220px;
  }

  .nav-item {
    padding: 0 10px;
    font-size: 14px;
  }

  .user-area {
    width: 100px;
  }

  .username {
    display: none;
  }
}
</style>