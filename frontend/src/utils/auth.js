/**
 * 认证工具类
 */
export function getToken() {
  return localStorage.getItem('token')
}

export function setToken(token) {
  localStorage.setItem('token', token)
}

export function removeToken() {
  localStorage.removeItem('token')
}

export function getRole() {
  return localStorage.getItem('role')
}

export function setRole(role) {
  localStorage.setItem('role', role)
}

export function removeRole() {
  localStorage.removeItem('role')
}

export function getUsername() {
  return localStorage.getItem('username')
}

export function setUsername(username) {
  localStorage.setItem('username', username)
}

export function removeUsername() {
  localStorage.removeItem('username')
}

export function getUserId() {
  return localStorage.getItem('userId')
}

export function setUserId(userId) {
  if (userId) {
    localStorage.setItem('userId', userId.toString())
  } else {
    localStorage.removeItem('userId')
  }
}

export function removeUserId() {
  localStorage.removeItem('userId')
}

export function clearAuth() {
  removeToken()
  removeRole()
  removeUsername()
  removeUserId()
}

