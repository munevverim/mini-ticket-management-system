export type AuthResponse = { accessToken: string; refreshToken: string; tokenType: string; expiresIn: number };
export type LoginInput = { email: string; password: string; rememberMe: boolean };
export type RegisterInput = { name: string; surname: string; email: string; password: string; passwordConfirm: string; terms: boolean };
