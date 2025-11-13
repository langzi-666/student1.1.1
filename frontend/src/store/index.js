import { createStore } from 'vuex'
import { getToken, getRole, getUsername, getUserId, setToken, setRole, setUsername, setUserId, clearAuth } from '@/utils/auth'

export default createStore({
  state: {
    user: {
      token: getToken() || '',
      username: getUsername() || '',
      role: getRole() || '',
      userId: getUserId() || null
    },
    app: {
      sidebarCollapsed: localStorage.getItem('sidebarCollapsed') === 'true' || false,
      loading: false
    }
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.user.token = token
      setToken(token)
    },
    SET_USERNAME(state, username) {
      state.user.username = username
      setUsername(username)
    },
    SET_ROLE(state, role) {
      state.user.role = role
      setRole(role)
    },
    SET_USER_ID(state, userId) {
      state.user.userId = userId
      setUserId(userId)
    },
    CLEAR_USER(state) {
      state.user.token = ''
      state.user.username = ''
      state.user.role = ''
      state.user.userId = null
      clearAuth()
    },
    SET_SIDEBAR_COLLAPSED(state, collapsed) {
      state.app.sidebarCollapsed = collapsed
      localStorage.setItem('sidebarCollapsed', collapsed.toString())
    },
    SET_LOADING(state, loading) {
      state.app.loading = loading
    }
  },
  actions: {
    login({ commit }, { token, username, role, id }) {
      commit('SET_TOKEN', token)
      commit('SET_USERNAME', username)
      commit('SET_ROLE', role)
      if (id) {
        commit('SET_USER_ID', id)
      }
    },
    logout({ commit }) {
      commit('CLEAR_USER')
    },
    toggleSidebar({ commit, state }) {
      commit('SET_SIDEBAR_COLLAPSED', !state.app.sidebarCollapsed)
    },
    setSidebarCollapsed({ commit }, collapsed) {
      commit('SET_SIDEBAR_COLLAPSED', collapsed)
    },
    setLoading({ commit }, loading) {
      commit('SET_LOADING', loading)
    }
  },
  getters: {
    isAuthenticated: (state) => !!state.user.token,
    isAdmin: (state) => state.user.role === 'admin',
    isStudent: (state) => state.user.role === 'student',
    username: (state) => state.user.username,
    role: (state) => state.user.role,
    userId: (state) => state.user.userId
  },
  modules: {
  }
})

