<template>
    <div class="footer">
        <div class="footer-content">
            <div class="footer-copyright">
                <p>© 2023 北京交通大学计算机与信息技术学院. 保留所有权利. 本科教学平台 · 版本 1.0</p>
            </div>
        </div>
    </div>
</template>
  
<script>
    export default {
      data() {
        return {}
      },
      methods: {},
      created() {},
      mounted() {}
   }
</script>
  
<style>
.footer {
    width: 100%;
    background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
    padding: 15px 0;
    margin-top: 30px;
    position: relative;
    overflow: hidden;
    box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.1);
}

.footer::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 100%;
    height: 100%;
    background: radial-gradient(circle at top right, rgba(255, 255, 255, 0.15), transparent 70%);
    z-index: 0;
}

.footer-content {
    max-width: 1200px;
    margin: 0 auto;
    text-align: center;
    position: relative;
    z-index: 1;
}

.footer-copyright {
    color: rgba(255, 255, 255, 0.7);
    font-size: 14px;
    max-width: 800px;
    margin: 0 auto;
    line-height: 1.5;
}

@media (max-width: 768px) {
    .footer-copyright {
        font-size: 12px;
        padding: 0 20px;
    }
}
</style>