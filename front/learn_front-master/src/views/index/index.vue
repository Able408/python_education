<template>
    <div class="index">
        <headerPage class="header-component"></headerPage>
        
        <div class="hero-section">
            <div class="hero-content">
                <h1 class="hero-title">
                    探索<span class="highlight">计算机科学</span>的奥秘<br>
                    成就<span class="highlight">数字未来</span>的梦想
                </h1>
                <p class="hero-subtitle">
                    北京交通大学计算机与信息技术学院 · 本科教学平台
                </p>
                
                <!-- 搜索框 -->
                <div class="search-container">
                    <div class="search-box">
                        <i class="el-icon-search search-icon"></i>
                        <input 
                            type="text" 
                            v-model="searchKey" 
                            placeholder="搜索课程、教师或专业..." 
                            class="search-input"
                            @keyup.enter="searchTask()"
                        >
                        <el-button @click="searchTask()" class="search-button">搜索</el-button>
                    </div>
                    <!-- <div class="search-tags">
                        <span>热门搜索:</span>
                        <el-tag @click="quickSearch('人工智能')" size="small">人工智能</el-tag>
                        <el-tag @click="quickSearch('电子信息')" size="small">数据结构</el-tag>
                        <el-tag @click="quickSearch('软件工程')" size="small">计算机网络</el-tag>
                    </div> -->
                </div>
            </div>
        </div>
        
        <div class="main-content">
            <!-- 专业课程展示 -->
            <div class="section-container">
                <div class="section-header">
                    <h2 class="section-title">专业课程</h2>
                    <el-button type="text" @click="toAllMajors" class="view-all">查看全部 <i class="el-icon-arrow-right"></i></el-button>
                </div>
                <div class="course-grid">
                    <div 
                        v-for="(item, index) in majorDisplay" 
                        :key="index" 
                        class="course-card"
                        @click="majorTask(item.name)"
                        v-if="index < 4"
                    >
                        <div class="course-icon">
                            <i :class="getMajorIcon(index)"></i>
                        </div>
                        <div class="course-info">
                            <h3 class="course-name">{{item.name}}</h3>
                        </div>
                    </div>
                    <div class="course-card more-card" @click="toAllMajors">
                        <div class="course-icon">
                            <i class="el-icon-more"></i>
                        </div>
                        <div class="course-info">
                            <h3 class="course-name">更多专业</h3>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <bottomPage class="footer-component"></bottomPage>
    </div>
</template>

<script>
    import {getApeMajorList, getIndexAchievement} from '../../api/api' 
    import headerPage from "../../components/header/header"
    import bottomPage from "../../components/bottom/bottom" 
    
    export default {
        data() {
            return{
                searchKey: "",
                major: [],
                majorDisplay: [],
                data: {
                    count: 0,
                    count1: 0,
                    count2: 0,
                    total: 0
                }
            }
        },
        components: {
            headerPage,
            bottomPage
        },
        methods: {
            searchTask() {
                if (this.searchKey) {
                    this.$router.push("/task?name=" + this.searchKey)
                }
            },
            quickSearch(keyword) {
                this.searchKey = keyword;
                this.searchTask();
            },
            majorTask(major) {
                this.$router.push("/task?major=" + major)
            },
            toAllMajors() {
                this.$router.push("/task")
            },
            getApeMajorList() {
                getApeMajorList().then(res => {
                    if(res.code == 1000) {
                        this.major = res.data
                        this.majorDisplay = this.major
                    } else {
                        this.$notify.error({
                            title: '错误',
                            message: res.message
                        });
                    }
                })
            },
            getIndexAchievement() {
                getIndexAchievement().then(res => {
                    if(res.code == 1000) {
                        this.data = res.data
                    } else {
                        this.$notify.error({
                            title: '错误',
                            message: res.message
                        });
                    }
                })
            },
            getMajorIcon(index) {
                const icons = [
                    'el-icon-cpu', 
                    'el-icon-data-analysis', 
                    'el-icon-monitor', 
                    'el-icon-odometer', 
                    'el-icon-connection'
                ];
                return icons[index % icons.length];
            }
        },
        mounted() {
            this.getApeMajorList()
            this.getIndexAchievement()
        }
    }
</script>

<style>
    .index {
        min-height: 100vh;
        background-color: #f5f7fa;
        font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Microsoft YaHei", sans-serif;
        display: flex;
        flex-direction: column;
        overflow-x: hidden;
        position: relative;
        margin: 0;
        padding: 0;
    }
    
    .header-component, .footer-component {
        flex-shrink: 0;
    }
    
    /* 英雄区域 */
    .hero-section {
        background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
        padding: 60px 0;
        color: white;
        margin-bottom: 30px;
    }
    
    .hero-content {
        width: 1200px;
        max-width: 95%;
        margin: 0 auto;
        text-align: center;
    }
    
    .hero-title {
        font-size: 36px;
        font-weight: 700;
        line-height: 1.3;
        margin-bottom: 15px;
        text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
    }
    
    .highlight {
        color: #93c5fd;
    }
    
    .hero-subtitle {
        font-size: 18px;
        opacity: 0.9;
        margin-bottom: 30px;
    }
    
    /* 搜索区域 */
    .search-container {
        max-width: 600px;
        margin: 0 auto;
    }
    
    .search-box {
        display: flex;
        align-items: center;
        background: white;
        border-radius: 8px;
        padding: 5px 10px;
        margin-bottom: 15px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }
    
    .search-icon {
        color: #6b7280;
        font-size: 18px;
        margin-right: 10px;
    }
    
    .search-input {
        flex: 1;
        height: 45px;
        border: none;
        background: transparent;
        font-size: 16px;
        color: #1f2937;
        outline: none;
    }
    
    .search-button {
        background: #3b82f6;
        color: #ffffff;
        border: none;
        height: 45px;
        padding: 0 20px;
        border-radius: 6px;
        font-weight: 500;
        font-size: 16px;
    }
    
    .search-tags {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 10px;
        font-size: 14px;
        color: rgba(255, 255, 255, 0.9);
    }
    
    .el-tag {
        cursor: pointer;
        transition: all 0.2s;
        margin-right: 5px;
        background-color: rgba(255, 255, 255, 0.2);
        border: none;
        color: white;
    }
    
    .el-tag:hover {
        transform: translateY(-2px);
        background-color: rgba(255, 255, 255, 0.3);
    }
    
    /* 主要内容区域 */
    .main-content {
        flex: 1;
        width: 1200px;
        max-width: 95%;
        margin: 0 auto;
        display: flex;
        flex-direction: column;
        gap: 30px;
        padding-bottom: 30px;
    }
    
    /* 通用部分样式 */
    .section-container {
        background: #ffffff;
        border-radius: 12px;
        padding: 25px;
        margin-bottom: 30px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
    }
    
    .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 25px;
    }
    
    .section-title {
        font-size: 22px;
        font-weight: 600;
        color: #1e3a8a;
        position: relative;
        padding-left: 15px;
    }
    
    .section-title:before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 4px;
        height: 24px;
        background: #3b82f6;
        border-radius: 2px;
    }
    
    .view-all {
        font-size: 14px;
        color: #3b82f6;
        font-weight: 500;
    }
    
    /* 课程网格 */
    .course-grid {
        display: grid;
        grid-template-columns: repeat(5, 1fr);
        gap: 20px;
    }
    
    .course-card {
        background: #f9fafb;
        border-radius: 10px;
        padding: 25px 20px;
        display: flex;
        flex-direction: column;
        align-items: center;
        transition: all 0.3s;
        cursor: pointer;
        border: 1px solid #eaedf1;
        height: 150px;
    }
    
    .course-card:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 20px rgba(0, 0, 0, 0.05);
        background: #f0f7ff;
    }
    
    .course-card.more-card {
        background: #f0f7ff;
        border: 1px dashed #3b82f6;
    }
    
    .course-card.more-card:hover {
        background: #dbeafe;
    }
    
    /* 响应式处理 */
    @media (max-width: 1200px) {
        .course-grid {
            grid-template-columns: repeat(4, 1fr);
        }
    }
    
    @media (max-width: 900px) {
        .course-grid {
            grid-template-columns: repeat(2, 1fr);
        }
        
        .course-card {
            height: 130px;
            padding: 20px;
        }
    }
    
    @media (max-width: 600px) {
        .hero-title {
            font-size: 28px;
        }
        
        .hero-subtitle {
            font-size: 16px;
        }
        
        .course-grid {
            grid-template-columns: 1fr;
        }
        
        .search-box {
            flex-direction: column;
            padding: 10px;
        }
        
        .search-input {
            width: 100%;
            margin-bottom: 10px;
        }
        
        .search-button {
            width: 100%;
        }
        
        .section-container {
            padding: 15px;
        }
    }
    
    /* 课程卡片样式 */
    .course-icon {
        width: 70px;
        height: 70px;
        background: #e0e7ff;
        color: #3b82f6;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 30px;
        margin-bottom: 15px;
        transition: all 0.3s;
    }
    
    .course-card:hover .course-icon {
        background: #3b82f6;
        color: white;
        transform: scale(1.05);
    }
    
    .course-info {
        text-align: center;
    }
    
    .course-name {
        font-size: 16px;
        font-weight: 600;
        color: #1e3a8a;
        margin: 0 0 5px;
    }
</style>