import { execFileSync } from 'node:child_process'
import { copyFileSync, mkdirSync, readFileSync, readdirSync, writeFileSync } from 'node:fs'
import { resolve, join, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'
import { createHash } from 'node:crypto'

const cli = fileURLToPath(new URL('..', import.meta.url))
const root = resolve(cli, '../..')
const { version } = JSON.parse(readFileSync(join(cli, 'package.json'), 'utf8'))
const out = resolve(cli, process.argv[2] || 'target/release-' + version)
const run = (cwd, cmd, ...args) => execFileSync(cmd, args, { cwd, stdio: 'inherit' })
run(cli, 'pnpm', 'test')
mkdirSync(resolve(out, '..'), { recursive: true })
mkdirSync(out)
const starters = ['admin', 'api'].map(type => 'i-web/i-boot4-' + type + '-web-starter').join(',')
const args = ['-B', '-ntp', '-Dstyle.color=never', '-pl', starters, '-am', 'install']
if (process.env.IBOOT_OFFLINE === 'true') args.unshift('-o')
let log
try {
  log = execFileSync('mvn', args, { cwd: root, encoding: 'utf8', maxBuffer: 16 * 1024 * 1024 })
} catch (error) {
  console.error(error.stdout)
  throw error
}
// 只收集本次 Maven reactor 安装的制品，避免把本机同版本的旧模块混入交付包。
for (const line of log.split(/\r?\n/)) {
  const match = /Installing .* to (.*\/(com\/i\/boot\/.*\.(?:jar|pom)))$/.exec(line)
  if (!match) continue
  const target = join(out, 'maven', match[2])
  mkdirSync(dirname(target), { recursive: true })
  copyFileSync(match[1], target)
}
for (const module of starters.split(',')) {
  const artifact = module.split('/')[1]
  for (const ext of ['jar', 'pom']) {
    const file = join(out, 'maven/com/i/boot', artifact, version, artifact + '-' + version + '.' + ext)
    if (!readFileSync(file).length) throw new Error('缺少制品：' + file)
  }
}
run(cli, 'pnpm', 'pack', '--pack-destination', out)
const files = {}
function inventory(dir) {
  for (const entry of readdirSync(join(out, dir), { withFileTypes: true })) {
    const name = join(dir, entry.name)
    if (entry.isDirectory()) inventory(name)
    else if (/\.(jar|pom|tgz)$/.test(name)) {
      files[name] = createHash('sha256').update(readFileSync(join(out, name))).digest('hex')
    }
  }
}
inventory('')
if (!Object.keys(files).some(name => name.endsWith('.tgz'))) throw new Error('未生成 CLI 压缩包')
writeFileSync(join(out, 'manifest.json'), JSON.stringify({ version, sha256: files }, null, 2) + '\n')
console.log('本地交付目录：' + out)
