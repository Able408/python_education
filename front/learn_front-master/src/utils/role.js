/**
 * 用户角色工具函数
 */

/**
 * 获取用户信息
 * @returns {Object} 用户信息对象
 */
export function getUserInfo() {
  try {
    const userInfoStr = localStorage.getItem('user_info')
    return userInfoStr ? JSON.parse(userInfoStr) : {}
  } catch (error) {
    console.error('解析用户信息失败:', error)
    return {}
  }
}

/**
 * 获取用户角色
 * @returns {string} 用户角色 ('admin', 'teacher', 'student')
 */
export function getUserRole() {
  const userInfo = getUserInfo()
  const roleKey = userInfo.roleKey
  
  if (roleKey === 'admin') {
    return 'admin'
  } else if (roleKey === 'teacher') {
    return 'teacher'
  } else {
    return 'student'
  }
}

/**
 * 检查用户是否为管理员
 * @returns {boolean} 是否为管理员
 */
export function isAdmin() {
  return getUserRole() === 'admin'
}

/**
 * 检查用户是否为教师
 * @returns {boolean} 是否为教师
 */
export function isTeacher() {
  return getUserRole() === 'teacher'
}

/**
 * 检查用户是否为学生
 * @returns {boolean} 是否为学生
 */
export function isStudent() {
  return getUserRole() === 'student'
}

/**
 * 检查是否有权限访问作业提交页面
 * @returns {boolean} 是否有权限
 */
export function canAccessHomeworkSubmit() {
  const role = getUserRole()
  return role === 'admin' || role === 'student'
}

/**
 * 检查是否有权限访问作业下载页面
 * @returns {boolean} 是否有权限
 */
export function canAccessHomeworkDownload() {
  const role = getUserRole()
  return role === 'admin' || role === 'teacher'
} 