import request from '@/utils/request'
import requestPython from "@/utils/requestPython";

export function getHomeworkList(data) {
  return request({
    url: '/assignment/getPage',
    method: 'post',
    data
  })
}

export function saveHomework(params) {
  return request({
    url: '/assignment/save',
    method: 'post',
    data: params
  })
}
export function removeHomework(params) {
  return request({
    url: '/assignment/remove',
    method: 'get',
    params
  })
}

export function getHomeworkDetail(params) {
  return request({
    url: '/assignment/getById',
    method: 'get',
    params
  })
}

export function getRunCodeResult(data) {
  return requestPython({
    url: '/api/run-code',
    method: 'post',
    data: data,
  })
}

export function analyze(data) {
  return requestPython({
    url: '/analyze-code',
    method: 'post',
    data: data,
  })
}


// 运行学生代码
export function runStudentCode(data) {
  return request({
    url: '/api/code/run-student',
    method: 'post',
    data
  })
}

// 批改作业
export function gradeSubmission(data) {
  return request({
    url: '/api/assignment/grade',
    method: 'post',
    data
  })
}

// 获取课程学生列表
export function getCourseStudents(data) {
  return request({
    url: '/student/getApeTaskStudentPage',
    method: 'post',
    data
  })
}
