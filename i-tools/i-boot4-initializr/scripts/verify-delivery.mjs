import { execFileSync } from 'node:child_process'
import { copyFileSync, mkdirSync, mkdtempSync, readFileSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'

const cli = fileURLToPath(new URL('../dist/index.js', import.meta.url))
const root = mkdtempSync(join(tmpdir(), 'iboot4-check-'))
const run = (cmd, ...args) => execFileSync(cmd, args, { cwd: root, stdio: 'inherit' })
let passed = false
try {
  run('node', cli, 'init', '--example', '--artifactId', 'acceptance', '--groupId', 'com.acme',
    '--package', 'com.acme.acceptance', '--with', process.env.IBOOT_CACHE || 'caffeine', '-o', root)
  copyFileSync(new URL('./JobFlowTest.java', import.meta.url),
    join(root, 'src/test/java/com/acme/acceptance/business/product/JobFlowTest.java'))
  copyFileSync(new URL('./RuleFlowTest.java', import.meta.url),
    join(root, 'src/test/java/com/acme/acceptance/business/product/RuleFlowTest.java'))
  run('node', 'dev.mjs', 'verify')
  const sql = `CREATE TABLE biz_group (id bigint PRIMARY KEY, group_name text NOT NULL);
    CREATE TABLE biz_customer (id bigint PRIMARY KEY, parent_id bigint REFERENCES biz_customer(id),
    group_id bigint REFERENCES biz_group(id), photo text, contract_url text, customer_name varchar(60) NOT NULL, dic_status varchar(1), featured integer, score integer, active boolean, birthday date, joined_at timestamp);
    CREATE TABLE biz_item (id bigint PRIMARY KEY, customer_id bigint NOT NULL REFERENCES biz_customer(id),
    item_name text NOT NULL, quantity integer NOT NULL CHECK (quantity > 0));`
  run('docker', 'compose', '--env-file', '.env.dev.local', '-f', 'compose.dev.yml',
    'exec', '-T', 'db', 'psql', '-U', 'postgres', '-v', 'ON_ERROR_STOP=1', '-c', sql)
  run('node', cli, 'generate', 'crud', '--table', 'biz_customer', '--local', '--design', 'customer.html')
  run('node', cli, 'generate', 'crud', '--table', 'biz_customer', '--title', '客户管理', '--dict',
    'dic_status=sys_status_code', 'featured=sys_yes_no', '--image', 'photo', '--attachment', 'contract_url',
    '--range', 'score', 'birthday', 'joined_at', '--tree', 'parent_id', '--lookup', 'group_id=biz_group.group_name',
    '--detail', 'biz_item.customer_id', '--local')
  copyFileSync(new URL('./RelationFlowTest.java', import.meta.url),
    join(root, 'src/test/java/com/acme/acceptance/business/product/RelationFlowTest.java'))
  run('node', 'dev.mjs', 'verify')
  checkRateLimit()
  run('node', 'deliver.mjs')
  await checkImages()
  passed = true
} finally {
  if (passed) {
    run('docker', 'compose', '--env-file', '.env.dev.local', '-f', 'compose.dev.yml',
      '--profile', 'redis', 'down', '-v')
    rmSync(root, { recursive: true })
  } else {
    console.error('验收失败，保留隔离现场：' + root)
  }
}

function checkRateLimit() {
  const cache = process.env.IBOOT_CACHE || 'caffeine'
  const api = join(root, 'probe')
  run('node', cli, 'init', '--type', 'api', '--artifactId', 'probe', '--groupId', 'com.acme',
    '--package', 'com.acme.probe', '--with', cache, '-o', api)
  const tests = join(api, 'src/test/java/com/acme/probe')
  mkdirSync(tests, { recursive: true })
  copyFileSync(new URL('./RateLimitFlowTest.java', import.meta.url), join(tests, 'RateLimitFlowTest.java'))
  const secrets = readFileSync(join(root, '.env.dev.local'), 'utf8').trim().split('\n').map(line => line.split('='))
  const port = (service, number) => execFileSync('docker', ['compose', '--env-file', '.env.dev.local',
    '-f', 'compose.dev.yml', 'port', service, number], { cwd: root, encoding: 'utf8' }).trim().split(':').pop()
  const env = { ...process.env, ...Object.fromEntries(secrets), SPRING_BOOT_ADMIN_CLIENT_ENABLED: 'false',
    SPRING_PROFILES_ACTIVE: 'dev', POSTGRES_HOST: '127.0.0.1', POSTGRES_PORT: port('db', '5432'),
    POSTGRES_USERNAME: 'postgres', POSTGRES_DATABASE: 'postgres', POSTGRES_SCHEMA: 'public' }
  if (cache === 'redis') Object.assign(env, { REDIS_HOST: '127.0.0.1', REDIS_PORT: port('redis', '6379') })
  execFileSync('mvn', ['test'], { cwd: api, env, stdio: 'inherit' })
}

async function checkImages() {
  const docker = (...args) => execFileSync('docker', args, { cwd: root, encoding: 'utf8' }).trim()
  const compose = (...args) => docker('compose', '-f', 'docker-compose.yml', '-f', 'compose.release.yml', ...args)
  const db = docker('compose', '--env-file', '.env.dev.local', '-f', 'compose.dev.yml', 'ps', '-q', 'db')
  const network = docker('inspect', '-f', '{{range $k,$v := .NetworkSettings.Networks}}{{$k}}{{end}}', db)
  const containers = []
  try {
    const backend = docker('run', '-d', '--network', network, '--network-alias', 'acceptance',
      '--env-file', '.env.dev.local', '-e', 'SPRING_PROFILES_ACTIVE=prod', '-e', 'POSTGRES_HOST=db',
      '-e', 'POSTGRES_DATABASE=postgres', '-e', 'POSTGRES_USERNAME=postgres', '-e', 'POSTGRES_SCHEMA=public',
      '-e', 'REDIS_HOST=redis', '-e', 'IBOOT_FILE_UPLOAD=' + (process.env.IBOOT_FILE_UPLOAD || 'false'),
      compose('config', '--images', 'acceptance'))
    containers.push(backend)
    const web = docker('run', '-d', '--network', network, '-p', '127.0.0.1::80', compose('config', '--images', 'admin-web-ui').split('\n').find(name => name.endsWith('-admin-web-ui')))
    containers.push(web)
    const url = 'http://' + docker('port', web, '80')
    for (let attempt = 0; attempt < 45; attempt++) {
      try {
        const captcha = await fetch(url + '/apis/sys/admin/captcha/get2', { signal: AbortSignal.timeout(3000) })
        if (captcha.ok && (await captcha.json()).data?.captchaKey) {
          const page = await fetch(url + '/business/product')
          if (page.ok && (await page.text()).includes('id="app"')) return
        }
      } catch (error) {
        if (attempt === 44) throw error
      }
      await new Promise(resolve => setTimeout(resolve, 1000))
    }
    throw new Error('生产镜像未通过验证码接口和前端路由验收')
  } finally {
    if (containers.length) docker('rm', '-f', ...containers)
  }
}
