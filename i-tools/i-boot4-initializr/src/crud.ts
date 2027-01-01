import { execFileSync } from 'node:child_process'
import { createHash } from 'node:crypto'
import * as fs from 'node:fs'
import * as path from 'node:path'

type Column = { name: string; type: string; label: string; required: boolean; length?: number }
const types: Record<string, string> = {
  varchar: 'String', text: 'String', int4: 'Integer', int8: 'Long', numeric: 'java.math.BigDecimal',
  bool: 'Boolean', date: 'java.time.LocalDate', timestamp: 'java.time.LocalDateTime'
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
  { name: 'cover_url', type: 'text', label: '封面', required: false },
  { name: 'manual_url', type: 'text', label: '说明书', required: false },
  { name: 'featured', type: 'varchar', length: 1, label: '是否推荐', required: false },
  { name: 'product_name', type: 'varchar', length: 100, label: '商品名称', required: true },
  { name: 'price', type: 'numeric', label: '价格', required: true },
  { name: 'available', type: 'bool', label: '是否在售', required: true },
  { name: 'production_date', type: 'date', label: '生产日期', required: false },
  { name: 'listed_at', type: 'timestamp', label: '上架时间', required: false },
  { name: 'remark', type: 'varchar', length: 200, label: '备注', required: false }
]

function bindDictionaries(fields: Column[], bindings: string[]) {
  const dicts = new Map<string, string>()
  for (const binding of bindings) {
    const match = /^([a-z][a-z0-9_]*)=([a-zA-Z0-9_-]+)$/.exec(binding)
    if (!match) throw new Error('字典绑定格式为 列名=字典编码：' + binding)
    const [, column, code] = match
    const field = fields.find(c => c.name === column)
    if (!field) throw new Error('找不到可绑定的业务列：' + column)
    if (!['varchar', 'text', 'int4', 'int8'].includes(field.type)) throw new Error('字典仅支持文本或整数列：' + column)
    if (['keyword', 'pageIndex', 'pageSize'].includes(camel(column))) throw new Error('字典列与分页参数冲突：' + column)
    if (dicts.has(column)) throw new Error('重复绑定字典：' + column)
    dicts.set(column, code)
  }
  return dicts
}

type FieldOptions = { tree?: string; lookup?: string; detail?: string; dict?: string[]; image?: string[]; attachment?: string[]; range?: string[] }

function bindFields(fields: Column[], options: FieldOptions) {
  const dicts = bindDictionaries(fields, options.dict || [])
  const uploads = new Map<string, string>()
  const ranges = new Set<string>()
  for (const mode of ['image', 'attachment', 'range'] as const) {
    for (const column of options[mode] || []) {
      const field = fields.find(c => c.name === column)
      if (!field) throw new Error('找不到可绑定的业务列：' + column)
      if (dicts.has(column) || uploads.has(column) || ranges.has(column)) throw new Error('字段绑定冲突：' + column)
      if (mode === 'range') {
        if (!['int4', 'int8', 'numeric', 'date', 'timestamp'].includes(field.type)) throw new Error('范围仅支持数值或日期时间列：' + column)
        ranges.add(column)
      } else {
        if (types[field.type] !== 'String') throw new Error('文件地址需要文本列：' + column)
        uploads.set(column, mode)
      }
    }
  }
  return { dicts, uploads, ranges }
}

function javaFields(name: string, fields: Column[]) {
  const keywords = new Set('abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null'.split(' '))
  if (keywords.has(name) || fields.some(c => keywords.has(camel(c.name)))) throw new Error('表名或列名与 Java 关键字冲突')
  return fields.map(c => {
    if (!identifier.test(c.name) || !Object.hasOwn(types, c.type)) throw new Error('不支持字段 ' + c.name + ':' + c.type)
    const required = c.required ? (types[c.type] === 'String' ? '    @NotBlank\n' : '    @NotNull\n') : ''
    const length = c.length ? `    @Size(max = ${c.length})\n` : ''
    const format = c.type === 'timestamp' ? '    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")\n' : ''
    return `${required}${length}${format}    private ${types[c.type]} ${camel(c.name)};`
  }).join('\n\n')
}

function relations(fields: Column[], options: FieldOptions, read: (table: string) => Column[]) {
  const parent = options.tree
  const lookup = options.lookup?.split('=')[0]
  const [lookupTable, lookupLabel] = options.lookup?.split('=')[1]?.split('.') || []
  const [detailTable, fk] = options.detail?.split('.') || []
  if (parent && !fields.some(c => c.name === parent && c.type === 'int8' && !c.required)) {
    throw new Error('树形上级必须为可空 bigint 列')
  }
  if (options.lookup) {
    if (!lookup || lookup === parent || !fields.some(c => c.name === lookup && c.type === 'int8')
        || !lookupTable || !identifier.test(lookupTable) || !lookupLabel || !identifier.test(lookupLabel)
        || options.lookup !== lookup + '=' + lookupTable + '.' + lookupLabel) {
      throw new Error('关联格式为 bigint列=关联表.文本列')
    }
    const target = read(lookupTable)
    if (!target.some(c => c.name === 'id' && c.type === 'int8') ||
        !target.some(c => c.name === lookupLabel && types[c.type] === 'String')) throw new Error('关联表缺少 bigint 主键或显示文本列')
  }
  let lines: Column[] = []
  if (options.detail) {
    if (!detailTable || !identifier.test(detailTable) || !fk || !identifier.test(fk)
        || options.detail !== detailTable + '.' + fk || fields.some(c => c.name === 'details')) {
      throw new Error('明细格式为 明细表.外键列，主表不能有 details 列')
    }
    const cols = read(detailTable)
    lines = cols.filter(c => c.name !== 'id' && c.name !== fk)
    if (fk === 'id' || !lines.length || !cols.some(c => c.name === 'id' && c.type === 'int8')
        || !cols.some(c => c.name === fk && c.type === 'int8')) throw new Error('明细表需要 bigint 主键、外键和业务列')
  }
  return { parent, lookup, lookupTable, lookupLabel, detailTable, fk, lines }
}

function validateSource(table: string, title: string, schema: string) {
  if (!identifier.test(table) || !/^[a-z][a-z0-9_-]*$/.test(schema) || !/^[\p{L}\p{N} _-]{1,28}$/u.test(title)) {
    throw new Error('请使用小写下划线表名和 1–28 字的菜单名')
  }
}

export function designCrud(opts: { table: string; title?: string; schema: string; local?: boolean; output: string; design: string; ai?: string }) {
  const { table, title = table, schema, local = false, output, design, ai } = opts
  validateSource(table, title, schema)
  const columns = columnsOf(output, table, schema, local).filter(c => c.name !== 'id')
  if (!columns.length) throw new Error('没有找到可设计的业务列')
  const prompt = [
    '为 PostgreSQL 表配置 i-boot4 CRUD，仅返回 JSON 对象：键是列名，值为 range、image、attachment、tree 或 dict:字典编码。',
    '范围只用于数值和日期；图片、附件用文本列；tree 只用于可空 bigint 上级列。状态使用 dict:sys_status_code。至少保留一个普通文本列。无把握请省略。',
    JSON.stringify({ table, columns })
  ].join('\\n')
  const suggestions = ai ? JSON.parse(execFileSync(ai, [], { input: prompt, encoding: 'utf8', timeout: 90000 })) : {}
  const data = JSON.stringify({ table, title, schema, local, output: path.resolve(output), columns, prompt, suggestions })
  const template = fs.readFileSync(path.join(__dirname, '../templates/design.html'), 'utf8')
  fs.writeFileSync(design, template.replace('{{source}}', () => data.replace(/</g, '\\u003c')), { flag: 'wx' })
  console.log('打开本地配置页：' + path.resolve(design))
}

export function generateCrud(root: string, table: string, title: string, schema = 'public', local = false, example = false, options: FieldOptions = {}) {
  validateSource(table, title, schema)
  const { backend, web, pkg } = JSON.parse(fs.readFileSync(path.join(root, 'iboot.json'), 'utf8'))
  const cols = example ? product : columnsOf(root, table, schema, local)
  const fields = cols.filter(c => c.name !== 'id')
  const { dicts, uploads, ranges } = bindFields(fields, options)
  const { parent, lookup, lookupTable, lookupLabel, detailTable, fk, lines } = relations(fields, options, target => {
    if (target === table) throw new Error('自关联请使用 --tree')
    return columnsOf(root, target, schema, local)
  })
  for (const col of [parent, lookup]) {
    if (col && (dicts.has(col) || ranges.has(col))) throw new Error('关联列不能同时绑定字典或范围：' + col)
  }
  const filters = fields.flatMap(c => {
    if (dicts.has(c.name) || c.name === lookup) return [{ c, op: 'eq', suffix: '' }]
    if (ranges.has(c.name)) return [{ c, op: 'ge', suffix: 'Start' }, { c, op: 'le', suffix: 'End' }]
    return []
  })
  const params = filters.map(({ c, suffix }) => camel(c.name) + suffix)
  if (new Set(params).size !== params.length) throw new Error('字典与范围查询参数重名')
  const search = fields.find(c => types[c.type] === 'String' && !dicts.has(c.name) && !uploads.has(c.name))
  if (!cols.some(c => c.name === 'id' && c.type === 'int8') || !search) {
    throw new Error('需要非自增 bigint 单主键 id 和至少一个未绑定字典或文件的文本查询字段')
  }
  const key = table.replace(/^biz_/, '')
  if (!/^[a-z]/.test(key)) throw new Error('业务名须以字母开头')
  const name = camel(key)
  const model = name[0].toUpperCase() + name.slice(1)
  const dir = path.join(root, backend, 'src/main')
  const base = path.join(dir, 'java', ...pkg.split('.'), 'business', name)
  const migrations = path.join(dir, 'resources/db/migration')
  const ui = path.join(root, web, 'src')
  const declarations = javaFields(name, fields)
  const labels = (columns: Column[], main: boolean) => columns.map(c => ({ name: camel(c.name), label: c.label, numeric: ['int4', 'int8', 'numeric'].includes(c.type),
    ...(main ? { dictType: dicts.get(c.name), upload: uploads.get(c.name), range: ranges.has(c.name) || undefined,
      parent: c.name === parent || undefined, lookup: c.name === lookup || undefined } : {}),
    kind: ['bool', 'date', 'timestamp'].includes(c.type) ? c.type : undefined,
    required: c.required, length: c.length || undefined }))
  const context: Record<string, string> = {
    package: pkg + '.business.' + name, model, table, title, name, key, declarations,
    parent: camel('_' + parent), fk: camel('_' + fk), lookupTable, lookupLabel,
    lineFields: JSON.stringify(labels(lines, false), null, 2).replace(/</g, '\\u003c'),
    filterFields: filters.map(({ c, suffix }) => `\n    private ${types[c.type]} ${camel(c.name)}${suffix};`).join(''),
    filterConditions: filters.map(({ c, suffix, op }) => {
      const getter = 'get' + camel('_' + c.name)
      const value = `query.${getter}${suffix}()`
      const present = types[c.type] === 'String' ? `StringUtils.hasText(${value})` : `${value} != null`
      return `\n                .${op}(${model}::${getter}, ${value}, ${present})`
    }).join(''),
    fields: JSON.stringify(labels(fields, true), null, 2).replace(/</g, '\\u003c'),
    search: camel('_' + search.name), id: String(BigInt('0x' + createHash('sha256').update(table).digest('hex').slice(0, 14)) * 10n)
  }
  const templates = path.join(__dirname, '../templates/crud')
  const output = new Map<string, string>()
  const sections: Record<string, boolean> = { tree: !!parent, flat: !parent, lookup: !!lookup, detail: !!detailTable }
  function render(file: string, target: string, vars = context) {
    const text = fs.readFileSync(path.join(templates, file), 'utf8')
    const body = text.replace(/\{\{#(\w+)\}\}([\s\S]*?)\{\{\/\1\}\}/g,
      (_, section, content) => vars === context && sections[section] ? content : '')
    output.set(target, body.replace(/\{\{(\w+)\}\}/g, (_, k) => vars[k]))
  }
  for (const suffix of ['', 'Mapper', 'Service', 'Controller', 'PageDto', 'Configuration']) {
    render('Model' + suffix + '.java', path.join(base, model + suffix + '.java'))
  }
  if (detailTable) {
    const line = { ...context, table: detailTable, model: model + 'Line',
      declarations: '    private Long ' + camel(fk) + ';\n\n' + javaFields(fk, lines) }
    render('Model.java', path.join(base, line.model + '.java'), line)
    render('ModelMapper.java', path.join(base, line.model + 'Mapper.java'), line)
    render('LineService.java', path.join(base, line.model + 'Service.java'), line)
  }
  if (example) render('ProductFlowTest.java', path.join(dir, '../test/java', ...context.package.split('.'), 'ProductFlowTest.java'))
  render('List.vue', path.join(ui, 'views/business', key, 'List.vue'))
  render('api.ts', path.join(ui, 'api/business', name + '.ts'))
  const versions = fs.readdirSync(migrations).map(f => Number(/^V(\d+)__/.exec(f)?.[1] || 0))
  const version = Math.max(20270101, ...versions) + 1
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
