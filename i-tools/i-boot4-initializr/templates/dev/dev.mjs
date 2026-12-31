import { randomBytes } from 'node:crypto'
import { existsSync, readFileSync, writeFileSync } from 'node:fs'
import { execFileSync, spawn } from 'node:child_process'
import { fileURLToPath } from 'node:url'

process.chdir(fileURLToPath(new URL('.', import.meta.url)))
const { backend, web, cache } = JSON.parse(readFileSync('iboot.json', 'utf8'))
const secrets = '.env.dev.local'
if (!existsSync(secrets)) {
  const names = ['POSTGRES_PASSWORD', 'REDIS_PASSWORD', 'SBA_PASSWORD', 'ACTUATOR_PASSWORD', 'IBOOT_ADMIN_PASSWORD']
  writeFileSync(secrets, names.map(k => k + '=' + randomBytes(18).toString('hex')).join('\n'), { mode: 0o600 })
}
const env = process.env
Object.assign(env, Object.fromEntries(readFileSync(secrets, 'utf8').trim().split('\n').map(s => s.split('='))))
const compose = (...args) => execFileSync('docker', ['compose', '-f', 'compose.dev.yml', ...args], { encoding: 'utf8' })
if (process.argv[2] === 'down') {
  compose('--profile', 'redis', 'down')
  process.exit()
}
compose('up', '-d', '--wait', 'db', ...(cache === 'redis' ? ['redis'] : []))
env.POSTGRES_PORT = compose('port', 'db', '5432').trim().split(':').pop()
env.POSTGRES_HOST = env.REDIS_HOST = '127.0.0.1'
env.POSTGRES_USERNAME = env.POSTGRES_DATABASE = 'postgres'
env.POSTGRES_SCHEMA = 'public'
env.SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:' + env.POSTGRES_PORT + '/postgres?currentSchema=public'
env.SPRING_DATASOURCE_USERNAME = 'postgres'
env.SPRING_DATASOURCE_PASSWORD = env.POSTGRES_PASSWORD
if (cache === 'redis') env.REDIS_PORT = compose('port', 'redis', '6379').trim().split(':').pop()
env.SPRING_BOOT_ADMIN_CLIENT_ENABLED = 'false'
env.SPRING_PROFILES_ACTIVE = 'dev'
const run = (cmd, args) => execFileSync(cmd, args, { stdio: 'inherit' })
if (process.argv[2] === 'verify') {
  env.IBOOT_VERIFY_LOCAL = 'true'
  env.IBOOT_FILE_DIR = process.cwd() + '/target/verify-files/'
  run('mvn', ['clean', 'verify'])
  run('pnpm', ['--dir', web, 'install', '--ignore-workspace', '--frozen-lockfile'])
  run('pnpm', ['--dir', web, 'test'])
  run('pnpm', ['--dir', web, 'build'])
  process.exit()
}
if (backend !== '.') run('mvn', ['install', '-Dmaven.test.skip=true'])
run('pnpm', ['--dir', web, 'install', '--ignore-workspace', '--frozen-lockfile'])
console.log('本地超管 iboot，初始密码见 .env.dev.local 的 IBOOT_ADMIN_PASSWORD。')
const children = [
  spawn('mvn', ['-f', backend + '/pom.xml', 'spring-boot:run'], { stdio: 'inherit' }),
  spawn('pnpm', ['--dir', web, 'dev'], { stdio: 'inherit' })
]
for (const child of children) child.on('exit', code => {
  for (const other of children) if (other !== child) other.kill()
  if (code) process.exitCode = code
})
