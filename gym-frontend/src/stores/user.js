import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    id: null,
    username: '',
    real_name: '',
    role: '',
    token: ''
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    userInfo: (state) => ({
      id: state.id,
      username: state.username,
      real_name: state.real_name,
      role: state.role
    })
  },

  actions: {
    login(userData) {
      this.id = userData.id
      this.username = userData.username
      this.real_name = userData.real_name
      this.role = userData.role
      this.token = userData.token
      
      localStorage.setItem('userInfo', JSON.stringify({
        id: userData.id,
        username: userData.username,
        real_name: userData.real_name,
        role: userData.role,
        token: userData.token
      }))
    },

    logout() {
      this.id = null
      this.username = ''
      this.real_name = ''
      this.role = ''
      this.token = ''
      
      localStorage.removeItem('userInfo')
    },

    updateUserInfo(userInfo) {
      this.id = userInfo.id || this.id
      this.username = userInfo.username || this.username
      this.real_name = userInfo.real_name || this.real_name
      this.role = userInfo.role || this.role
      
      localStorage.setItem('userInfo', JSON.stringify({
        id: this.id,
        username: this.username,
        real_name: this.real_name,
        role: this.role,
        token: this.token
      }))
    },

    loadUserInfo() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        const parsed = JSON.parse(userInfo)
        this.id = parsed.id
        this.username = parsed.username
        this.real_name = parsed.real_name
        this.role = parsed.role.toUpperCase()
        this.token = parsed.token
      }
    }
  }
})