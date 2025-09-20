import axios from 'axios'
import store from '@/store'
import { Message, MessageBox } from 'element-ui'  //导入element-ui组件库

// 创建axios的对象
const instance = axios.create({
    baseURL: process.env.VUE_APP_BASE_API || "/pyServer",  //配置固定域名，支持环境变量配置
    timeout: 10000 // 增加超时时间
})

// 请求拦截
// 所有的网络请求都会走这个方法,可以在请求添加自定义内容
instance.interceptors.request.use(
    function (config) {
        // 如果是FormData，不修改数据，直接传递
        if (config.data instanceof FormData) {
            config.headers['Content-Type'] = 'multipart/form-data';
            return config;
        }
        if (config.method === 'post') {
            config.data = {
              ...config.data,
              _t: Date.parse(new Date()) / 1000 // 时间戳
            }
        } else if (config.method === 'get') {
            config.params = {
              random: Math.random(), // 随机数
              ...config.params
            }
        }
        config.headers.x_access_token = window.localStorage.getItem("user_token") // 请求头添加token值
        return config
    },
    function (err) {
        return Promise.request(err)
    }
)

// 响应拦截
// 此处可以根据服务器返回的状态码做相应的数据
instance.interceptors.response.use(
    function (response) {
        const res = response
        if (res.data.code === 1011 || res.data.code == 1008 || res.data.code == 1006) {
            MessageBox.alert('系统登陆已过期，请重新登录', '错误', {
                confirmButtonText: '确定',
                type: 'error'
            }).then(() => {
                store.dispatch('logout').then(() => {
                    window.localStorage.removeItem("user_token")
                    location.reload()
                })
            })
            return Promise.reject('error')
        } else if(res.data.code == 1009) {
            MessageBox.alert('该账号已被锁定', '错误', {
                confirmButtonText: '确定',
                type: 'error'
            }).then(() => {
                store.dispatch('logout').then(() => {
                    window.localStorage.removeItem("user_token")
                    location.reload()
                })
            })
            return Promise.reject('error')
        } else if (res.status != 200) {
            MessageBox.alert('系统内部错误，请联系管理员维护', '错误', {
                confirmButtonText: '确定',
                type: 'error'
            })
            return Promise.reject('error')
        } else {
            return res.data
        }
    },
    function (err) {
        console.error('API请求错误:', err);

        if (err.response) {
            // 服务器返回了错误状态码
            if (err.response.status === 404) {
                Message({
                    message: '请求的资源不存在 (404)',
                    type: 'error',
                    duration: 3000
                });
            } else if (err.response.status === 500) {
                Message({
                    message: '服务器内部错误 (500)',
                    type: 'error',
                    duration: 3000
                });
            } else {
                Message({
                    message: `请求失败: ${err.response.status}`,
                    type: 'error',
                    duration: 3000
                });
            }
        } else if (err.request) {
            // 请求发出但没有收到响应
            Message({
                message: '服务器无响应，请检查网络连接',
                type: 'error',
                duration: 3000
            });
        } else {
            // 请求配置出错
            Message({
                message: '请求配置错误',
                type: 'error',
                duration: 3000
            });
        }

        return Promise.reject(err)
    }
)

// 封装get和post请求
export function get(url, params) {
    return instance.get(url, {params})
}

export function post(url, data) {
    return instance.post(url, data)
}

// 检查课程ID是否有效的辅助函数
export function isValidId(id) {
    return id !== null && id !== undefined && id !== "" && id.trim() !== "";
}

export default instance;
