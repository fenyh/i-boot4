import { execFileSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'
import { readFileSync } from 'node:fs'

process.chdir(fileURLToPath(new URL('.', import.meta.url)))
const { web } = JSON.parse(readFileSync('iboot.json', 'utf8'))
const run = (name, ...args) => execFileSync(name, args, { stdio: 'inherit' })
run('mvn', 'clean', 'verify')
run('pnpm', '--dir', web, 'install', '--ignore-workspace', '--frozen-lockfile')
run('pnpm', '--dir', web, 'test')
run('pnpm', '--dir', web, 'build')
const compose = ['compose', '-f', 'docker-compose.yml', '-f', 'compose.release.yml']
run('docker', ...compose, 'build')
if (process.argv[2] === 'up') {
  run('docker', ...compose, 'up', '-d', '--wait')
}
