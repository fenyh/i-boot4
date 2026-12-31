import request from '@/utils/request'

export interface CrudRow {
  id?: string
  [key: string]: string | number | boolean | null | undefined | CrudRow[]
}
export type Field = {
  name: string
  label: string
  required: boolean
  numeric: boolean
  lookup?: boolean
  parent?: boolean
  dictType?: string
  upload?: 'image' | 'attachment'
  range?: boolean
  kind?: 'bool' | 'date' | 'timestamp'
  length?: number
}
type PageQuery = { [key: string]: string | number | undefined; keyword: string; pageIndex: number; pageSize: number }
type Page = { list: CrudRow[]; size: number }

export function createCrudApi(base: string) {
  return {
    async page(params: PageQuery) {
      const result = await request.get<unknown, { data: Page }>(base + '/page', { params })
      return result.data
    },
    async parents() {
      return (await request.get<unknown, { data: CrudRow[] }>(base + '/parents')).data
    },
    async choices() {
      return (await request.get<unknown, { data: { value: string; label: string }[] }>(base + '/choices')).data
    },
    async details(id: string) {
      return (await request.get<unknown, { data: CrudRow[] }>(base + '/details', { params: { id } })).data
    },
    add: (row: CrudRow) => request.post(base + '/add', row),
    update: (row: CrudRow) => request.post(base + '/update', row),
    del: (id: string) => request.post(base + '/del', { id })
  }
}

export type CrudApi = ReturnType<typeof createCrudApi>
