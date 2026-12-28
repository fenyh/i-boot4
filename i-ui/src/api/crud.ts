import request from '@/utils/request'

export type CrudRow = Record<string, string | number | undefined> & { id?: string }
export type Field = { name: string; label: string; required: boolean; numeric: boolean; length?: number }
type PageQuery = { keyword: string; pageIndex: number; pageSize: number }
type Page = { list: CrudRow[]; size: number }

export function createCrudApi(base: string) {
  return {
    async page(params: PageQuery) {
      const result = await request.get<unknown, { data: Page }>(base + '/page', { params })
      return result.data
    },
    add: (row: CrudRow) => request.post(base + '/add', row),
    update: (row: CrudRow) => request.post(base + '/update', row),
    del: (id: string) => request.post(base + '/del', { id })
  }
}

export type CrudApi = ReturnType<typeof createCrudApi>
