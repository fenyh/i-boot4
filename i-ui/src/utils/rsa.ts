import JSEncrypt from 'jsencrypt'
import { getRsaPublicKey } from '@/api/system/auth'

let encryptor: JSEncrypt | null = null
let publicKeyCache = ''

// 懒加载并缓存 RSA 公钥（公钥不变，仅在首次加密时获取）
export async function ensureRsaPublicKey(): Promise<string> {
  if (publicKeyCache) {
    return publicKeyCache
  }
  const res: any = await getRsaPublicKey()
  const key = res?.data?.rsaPublicKey || res?.rsaPublicKey || ''
  if (!key) {
    throw new Error('获取 RSA 公钥失败')
  }
  publicKeyCache = key
  encryptor = new JSEncrypt()
  encryptor.setPublicKey(key)
  return key
}

// 使用后端 RSA 公钥加密明文（后端登录时使用私钥解密）
export async function encryptByRsa(plainText: string): Promise<string> {
  await ensureRsaPublicKey()
  if (!encryptor) {
    throw new Error('RSA 加密器未初始化')
  }
  const encrypted = encryptor.encrypt(plainText)
  if (!encrypted) {
    throw new Error('密码 RSA 加密失败')
  }
  return encrypted
}
