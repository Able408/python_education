module.exports = {
	transpileDependencies: true,
	publicPath:'/',
	outputDir: 'dist', // 输出文件目录：在npm run build时，生成文件的目录名称
  	assetsDir: 'assets', // 放置生成的静态资源 (js、css、img、fonts) 的 (相对于 outputDir 的) 目录
	devServer: {
		host: '127.0.0.1',
		port: 3001, // 端口
		open: true,
		client: {
			overlay: false,
		},
		proxy: {
			"/pyServer": {
				target: "http://localhost:5000", // 目标服务器（代理到这里）
				changeOrigin: true, // 允许跨域
				pathRewrite: { "^/pyServer": "" },
			},
			"/api": {
				// 目标服务器地址，即您 Java 后端的地址和端口
				target: "http://localhost:8080",
				// 允许跨域
				changeOrigin: true,
				// 关键！我们不需要重写路径。
				// 前端请求 /api/jupyter/login，代理后仍然是 /api/jupyter/login
				pathRewrite: { "^/api": "/api" }, // 或者直接不写 pathRewrite 也可以
			}
		}
	},
	/* 修改html标题 */
	chainWebpack: config => {
		config.plugin('html')
			.tap(args => {
				args[0].title = "智能教培一体机系统";
				return args;
			})
	},
}
