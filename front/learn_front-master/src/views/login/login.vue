.platform-description {
    color: #181818;
    font-family: '黑体';
    margin-bottom: 20px;
}

.quote-content {
    margin-top: 15px;
    margin-bottom: 15px;
    color: #181818;
    font-family: '宋体';
    text-align: center;
}
<template>
<div class="login">
  <div class="login-top">
      <div class="logo">
          <img style="width:100px;padding-left:100px" src="../../assets/image/logo.jpg">
      </div>
      <div class="btns">
          <div style="padding-right:100px;display:flex">
              <div class="toReg" @click="toRegister">
                  <div>注册</div>
              </div>
              <div class="toRegTeacher" @click="toTeacherRegister">
                  <div>教师入驻</div>
              </div>
          </div>
      </div>
  </div>
  <div class="login-center">
      <div class="login-content">
          <div>
              <div class="title">
                  <div>Online learning platform</div>
                  <br>
              </div>
              <!-- <div class="platform-description">一个智能化在线学习的平台</div> -->
              <div class="quote-content">
                  <div>我们都得经历一段努力闭嘴不抱怨的时光，</div>
                  <div>才能熠熠生辉，才能去更酷的地方，成为更酷的人。</div>
              </div>
              <!-- <div class="quote-content">
                  <div>| 最好的生活状态：一个人时，安静而丰盛</div>
                  <div>| ；两个人是，温暖而踏实。</div>
              </div> -->
              <!-- Add image below the text at smaller size -->
              <div class="left-image-container">
                  <img src="../../assets/image/login_image.jpg" class="left-background-image">
              </div>
          </div>
      </div>
      <div class="login-form">
          <div class="form-container">
              <div class="login-title">智能教培一体机系统</div>
              <div style="width:100%">
                  <el-form style="width:100%" :model="userInfo" :rules="rules" ref="ruleForm" class="demo-ruleForm">
                      <el-form-item prop="username">
                          <el-input v-model="userInfo.username" placeholder="请输入用户账号" @keyup.enter.native="toLogin"></el-input>
                      </el-form-item>
                      <el-form-item prop="password">
                          <el-input type="password" v-model="userInfo.password" placeholder="请输入用户密码" @keyup.enter.native="toLogin"></el-input>
                      </el-form-item>
                  </el-form>
              </div>
              <div class="login-btn" @click="toLogin()">
                  <div>登 陆</div>
              </div>
          </div>
      </div>
  </div>
</div>
</template>

<script>
import {login,getUser} from '../../api/api' 
export default {
  data() {
    return{
      userInfo: {
          username: "",
          password: ""
      },
      rules: {
        username: [
          { required: true, message: '请输入用户账号', trigger: 'blur' },
        ],
        password: [
          { required: true, message: '请输入用户密码', trigger: 'blur' }
        ],
      }
    }
  },
  components: {
  },
  methods: {
      toRegister() {
          this.$router.push("/register")
      },
      toTeacherRegister() {
          this.$router.push("/teacherRegister")
      },
      toLogin() {
          this.$refs["ruleForm"].validate((valid) => {
              if (valid) {
                  var params = {
                      username: this.userInfo.username,
                      password: this.userInfo.password
                  }
                  login(params).then(res => {
                      if(res.code == 1000) {
                          this.$message({
                              message: '登陆成功',
                              type: 'success'
                          });
                          var that = this
                          var token = res.data.token
                          window.localStorage.setItem("user_token",token)
                          this.getUserInfo()
                          setTimeout(function() {
                              that.$router.push("/")
                          },500)
                      } else {
                          this.$message.error(res.message);
                      }
                  })
              } else {
                  return false;
              }
          });
      },
      getUserInfo() {
          getUser().then(res => {
              if(res.code == 1000) {
                  window.localStorage.setItem("user_info",JSON.stringify(res.data))
              }
          })
      },
  },
  created() {
   
  },
  mounted() {
    
  }
}
</script>

<style scoped>
.login {
    width: 100%;
    height: 100vh; /* Use viewport height instead of percentage */
    background-color: #FCFCFC;
    display: flex;
    flex-direction: column;
    position: relative;
    overflow: hidden;
}

/* Add full page background */
.login::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-image: url('../../assets/image/login-jiantou.jpg');
    background-size: cover;
    background-position: center;
    z-index: -1;
    opacity: 0.85; /* Slightly dimmed to improve readability */
}
.login-top {
    width: 100%;
    height: 100px;
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    flex-shrink: 0; /* Prevent shrinking */
}
.logo {
    width: 30%;
    text-align: center;
    height: 100%;
    display: flex;
    align-items: center;
}
.btns {
    width: 45%;
    display: flex;
    background-color: #ffffff;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: flex-end;
}
.toReg {
    width: 130px;
    height: 40px;
    border: 1px solid #3f6ab5;
    background-color: #3f6ab5;
    color: #ffffff;
    font-family: '黑体';
    cursor: pointer;
    display: flex;
    justify-content: center;
    align-items: center;
}
.toRegTeacher {
    margin-left: 20px;
    width: 130px;
    height: 40px;
    border: 1px solid #3f6ab5;
    background-color: #3f6ab5;
    color: #ffffff;
    font-family: '黑体';
    cursor: pointer;
    display: flex;
    justify-content: center;
    align-items: center;
}

.login-center {
    width: 100%;
    flex: 1; /* Take available space */
    display: flex;
    flex-direction: row;
    align-items: center; /* Center vertically */
    margin: auto 0; /* Center in available space */
}

.login-content {
    width: 55%;
    display: flex;
    flex-direction: column;
    position: relative;
    justify-content: center; /* Center content vertically */
    align-items: center; /* Center content horizontally */
}

/* Add text background to improve readability over the full page background */
.login-content > div {
    background-color: rgba(255, 255, 255, 0.85);
    border-radius: 10px;
    padding: 30px;
    width: 80%;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    display: flex;
    flex-direction: column;
    align-items: center; /* Center all content horizontally */
    text-align: center; /* Center text */
}

/* Add styles for the left image container */
.left-image-container {
    width: 100%;
    display: flex;
    justify-content: center;
    margin-top: 30px;
}

.left-background-image {
    width: 50%;
    height: auto;
    opacity: 0.9;
}

.login-form {
    position: relative;
    display: flex;
    justify-content: center;
    align-items: center;
    width: 45%;
    /* Removed background image since it's now the full page background */
}

.form-container {
    width: 70%;
    max-width: 400px;
    background-color: rgba(255, 255, 255, 0.9);
    border-radius: 10px;
    padding: 30px;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: space-around;
    height: auto;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.title {
    font-family: '黑体';
    font-size: 55px;
    font-weight: bold;
}

.login-title {
    font-size: 36px;
    font-weight: bold;
    margin-bottom: 30px;
    text-align: center;
}

.login-btn {
    width: 130px;
    height: 40px;
    border: 1px solid #3f6ab5;
    background-color: #3f6ab5;
    color: #ffffff;
    font-size: 18px;
    font-family: '黑体';
    cursor: pointer;
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 30px;
}

.login-bottom {
    width: 100%;
    height: 80px;
    background-color: #262543;
    display: flex;
    position: relative;
}

.developer-info {
  position: absolute;
  bottom: 10px;
  right: 20px;
  color: #ffffff;
  font-family: '黑体';
  font-size: 14px;
}
</style>