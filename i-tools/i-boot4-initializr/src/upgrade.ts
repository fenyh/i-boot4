import * as fs from 'node:fs'
import * as path from 'node:path'

const shared = [
  'api/crud.ts', 'api/system/file.ts', 'components/ICrud.vue', 'components/CrudInput.vue',
  'components/CrudFileLink.vue', 'components/DictSelect.vue', 'components/DictText.vue', 'utils/dictionary.ts',
  'api/system/job.ts', 'views/system/job/List.vue', 'utils/request.ts'
]

export function upgrade(root: string, version: string, destination?: string) {
  const config = JSON.parse(fs.readFileSync(path.join(root, 'iboot.json'), 'utf8'))
  const changes = new Map<string, string>()
  const versions = new Set<string>()
  const modules = fs.readdirSync(root, { withFileTypes: true })
    .filter(dir => dir.isDirectory() && fs.existsSync(path.join(root, dir.name, 'pom.xml')))
  for (const file of ['pom.xml', ...modules.map(dir => dir.name + '/pom.xml')]) {
    const text = fs.readFileSync(path.join(root, file), 'utf8')
    const updated = text.replace(
      /(<groupId>com\.i\.boot<\/groupId>\s*<artifactId>i-boot4(?:-[\w-]+)?<\/artifactId>\s*<version>)(\d+\.\d+\.\d+)(<\/version>)/g,
      (_, prefix, current, suffix) => {
        versions.add(current)
        return prefix + version + suffix
      })
    if (updated !== text) changes.set(file, updated)
  }
  if (!versions.size) throw new Error('未识别到脚手架生成的 i-boot4 依赖版本')
  if (path.basename(config.web) !== config.web || ['.', '..'].includes(config.web)) throw new Error('无效管理端目录')
  for (const name of shared) {
    const file = path.join(config.web, 'src', name)
    const current = path.join(root, file)
    const template = fs.readFileSync(path.join(__dirname, '../templates/admin-web/src', name), 'utf8')
    if (!fs.existsSync(current) || fs.readFileSync(current, 'utf8') !== template) changes.set(file, template)
  }
  console.log('依赖：' + [...versions].join(', ') + ' → ' + version + '，待对比文件：' + changes.size)
  for (const file of changes.keys()) console.log(file)
  if (destination && changes.size) {
    fs.mkdirSync(destination)
    for (const [file, content] of changes) {
      const target = path.join(destination, file)
      fs.mkdirSync(path.dirname(target), { recursive: true })
      fs.writeFileSync(target, content)
    }
    console.log('候选文件已导出，请逐项合并业务定制：' + destination)
  }
  return changes
}
