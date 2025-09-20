<template>
  <div id="app">
    <router-view/>
    <AIAssistant/>
  </div>
</template>

<style>
  html,body,#app,.common-layout{
    margin: 0;
    padding: 0;
    height: 100%;
    overflow-x: hidden;
    scroll-behavior: smooth;
    overscroll-behavior: none;
  }
  
  * {
    box-sizing: border-box;
    -webkit-overflow-scrolling: touch;
  }
  
  body {
    position: relative;
    min-height: 100vh;
    overflow-anchor: none;
  }
  
  #app {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
  }
  
  .xiaoshi {
    display: none;
  }
  body::-webkit-scrollbar {
    width: 8px;
    height: 8px;
  }
  /* 滚动条的宽度 */
  ::-webkit-scrollbar {
    width: 8px;
    height: 8px;
    background-color: #e4e4e4;
    border-radius: 6px;
  }
  /* 滚动条的滑块 */
  ::-webkit-scrollbar-thumb {
    background-color: #a1a3a9;
    border-radius: 6px;
  }
  .el-pagination {
    padding-bottom:10px!important;
    padding-top:10px!important;
    display:flex;
    justify-content: flex-end
  }
  /* 对话框圆角 */
  .el-dialog__wrapper .el-dialog {
    border-radius: 8px;
  }
  .el-dialog__title {
    font-size: 14px !important;
    font-family: "黑体";
  }
  /* 对话框样式 */
  .el-dialog__header {
    border-bottom: 1px solid #e3e8ee;
  }
 
</style>

<script>
import AIAssistant from '@/components/AIAssistant.vue'

export default {
  name: 'App',
  components: {
    AIAssistant
  }
}
</script>