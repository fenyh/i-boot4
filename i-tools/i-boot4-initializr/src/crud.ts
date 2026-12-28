import { execFileSync } from 'node:child_process'
import { createHash } from 'node:crypto'
import * as fs from 'node:fs'
import * as path from 'node:path'

type Column = { name: string; type: string; label: string; required: boolean; length?: number }
const types: Record<string, string> = {
  varchar: 'String', text: 'String', int4: 'Integer', int8: 'Long', numeric: 'java.math.BigDecimal'
}
const camel = (s: string) => s.replace(/_([a-z0-9])/g, (_, c) => c.toUpperCase())
const identifier = /^[a-z][a-z0-9]*(_[a-z0-9]+)*$/

function columnsOf(root: string, table: string, schema: string, local: boolean): Column[] {
  const sql = `SELECT json_agg(json_build_object(
    'name', column_name, 'type', udt_name, 'length', character_maximum_length,
    'required', is_nullable = 'NO',
    'label', coalesce(col_description(('"${schema}"."${table}"')::regclass, ordinal_position), column_name)
    ) ORDER BY ordinal_position)
    FROM information_schema.columns
    WHERE table_schema='${schema}' AND table_name='${table}' AND is_generated='NEVER' AND is_identity='NO'
    AND EXISTS (SELECT 1 FROM pg_index i WHERE i.indrelid='"${schema}"."${table}"'::regclass
      AND i.indisprimary AND pg_get_indexdef(i.indexrelid, 1, true)='id' AND i.indnkeyatts=1)`
  const args = ['-XAt', '-v', 'ON_ERROR_STOP=1', '-c', sql]
  const result = local
    ? execFileSync('docker', ['compose', '--env-file', '.env.dev.local', '-f', 'compose.dev.yml',
      'exec', '-T', 'db', 'psql', '-U', 'postgres', ...args], { cwd: root })
    : execFileSync('psql', args)
  return JSON.parse(result.toString().trim() || '[]')
}

const product: Column[] = [
  { name: 'id', type: 'int8', label: '编号', required: true },
  { name: 'product_name', type: 'varchar', length: 100, label: '商品名称', required: true },
  { name: 'price', type: 'numeric', label: '价格', required: true },
  { name: 'remark', type: 'varchar', length: 200, label: '备注', required: false }
]

export function generateCrud(root: string, table: string, title: string, schema = 'public', local = false, example = false) {
  if (!identifier.test(table) || !/^[a-z][a-z0-9_-]*$/.test(schema) || !/^[\p{L}\p{N} _-]{1,28}$/u.test(title)) {
    throw new Error('请使用小写下划线表名和 1–28 字的菜单名')
  }
  const { backend, web, pkg } = JSON.parse(fs.readFileSync(path.join(root, 'iboot.json'), 'utf8'))
  const cols = example ? product : columnsOf(root, table, schema, local)
  const fields = cols.filter(c => c.name !== 'id')
  const search = fields.find(c => types[c.type] === 'String')
  if (!cols.some(c => c.name === 'id' && c.type === 'int8') || !search) {
    throw new Error('需要非自增 bigint 单主键 id 和至少一个文本查询字段')
  }
  const key = table.replace(/^biz_/, '')
  if (!/^[a-z]/.test(key)) throw new Error('业务名须以字母开头')
  const name = camel(key)
  const model = name[0].toUpperCase() + name.slice(1)
  const dir = path.join(root, backend, 'src/main')
  const base = path.join(dir, 'java', ...pkg.split('.'), 'business', name)
  const migrations = path.join(dir, 'resources/db/migration')
  const ui = path.join(root, web, 'src')
  const keywords = new Set('abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null'.split(' '))
  if (keywords.has(name) || fields.some(c => keywords.has(camel(c.name)))) throw new Error('表名或列名与 Java 关键字冲突')
  const declarations = fields.map(c => {
    if (!identifier.test(c.name) || !Object.hasOwn(types, c.type)) throw new Error('不支持字段 ' + c.name + ':' + c.type)
    const required = c.required ? (types[c.type] === 'String' ? '    @NotBlank\n' : '    @NotNull\n') : ''
    const length = c.length ? `    @Size(max = ${c.length})\n` : ''
    return `${required}${length}    private ${types[c.type]} ${camel(c.name)};`
  }).join('\n\n')
  const labels = fields.map(c => ({ name: camel(c.name), label: c.label, numeric: types[c.type] !== 'String',
    required: c.required, length: c.length || undefined }))
  const context: Record<string, string> = {
    package: pkg + '.business.' + name, model, table, title, name, key, declarations,
    fields: JSON.stringify(labels, null, 2).replace(/</g, '\\u003c'),
    search: camel('_' + search.name), id: String(BigInt('0x' + createHash('sha256').update(table).digest('hex').slice(0, 14)) * 10n)
  }
  const templates = path.join(__dirname, '../templates/crud')
  const output = new Map<string, string>()
  function render(file: string, target: string) {
    const text = fs.readFileSync(path.join(templates, file), 'utf8')
    output.set(target, text.replace(/\{\{(\w+)\}\}/g, (_, k) => context[k]))
  }
  for (const suffix of ['', 'Mapper', 'Service', 'Controller', 'PageDto', 'Configuration']) {
    render('Model' + suffix + '.java', path.join(base, model + suffix + '.java'))
  }
  if (example) render('ProductFlowTest.java', path.join(dir, '../test/java', ...context.package.split('.'), 'ProductFlowTest.java'))
  render('List.vue', path.join(ui, 'views/business', key, 'List.vue'))
  render('api.ts', path.join(ui, 'api/business', name + '.ts'))
  const versions = fs.readdirSync(migrations).map(f => Number(/^V(\d+)__/.exec(f)?.[1] || 0))
  const version = Math.max(20261228, ...versions) + 1
  const sql = path.join(migrations, `V${version}__${table}_menu.sql`)
  render('menu.sql', sql)
  if (example) output.set(sql, fs.readFileSync(path.join(templates, 'product.sql'), 'utf8') + output.get(sql))
  for (const file of output.keys()) {
    if (fs.existsSync(file)) throw new Error('文件已存在，未覆盖：' + file)
  }
  for (const [file, content] of output) {
    fs.mkdirSync(path.dirname(file), { recursive: true })
    fs.writeFileSync(file, content)
  }
  console.log(`已生成 ${model}，重启管理端后访问 /business/${key}`)
}
