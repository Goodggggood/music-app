import request from '@/utils/request'
import type { User } from '@/stores/user'

export interface LoginForm {
  phone: string
  password: string
}

export interface RegisterForm {
  phone: string
  password: string
  nickname: string
}

export interface LoginResult {
  user: User
  accessToken: string
  refreshToken: string
}

export const authApi = {
  // 登录
  login(data: LoginForm): Promise<LoginResult> {
    return request.post('/auth/login', data)
  },
  
  // 注册
  register(data: RegisterForm): Promise<User> {
    return request.post('/auth/register', data)
  }
}
