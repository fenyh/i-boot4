import request from '@/utils/request'

export interface DictOption {
  label: string
  value: string
}

const dictionaryCache = new Map<string, Promise<DictOption[]>>()

function normalizeOptions(data: unknown): DictOption[] {
  const payload: any = data
  const list = payload?.dicDataList || payload?.records || payload?.list || payload || []
  if (!Array.isArray(list)) return []

  return list
    .map((item: any) => {
      const label = item.dicName ?? item.dicDataName ?? item.label ?? item.name ?? item.dictLabel
      const value = item.dicValue ?? item.dicDataCode ?? item.value ?? item.code ?? item.dictValue
      return label == null || value == null ? undefined : { label: String(label), value: String(value) }
    })
    .filter((item): item is DictOption => item !== undefined)
}

export function getDictOptions(dictType: string): Promise<DictOption[]> {
  if (!dictType) return Promise.resolve([])

  const cached = dictionaryCache.get(dictType)
  if (cached) return cached

  const requestPromise = request
    .get('/apis/sys/admin/dic/type/one', { params: { dicTypeCode: dictType } })
    .then((res: any) => normalizeOptions(res?.data || res))
    .catch((error) => {
      dictionaryCache.delete(dictType)
      throw error
    })

  dictionaryCache.set(dictType, requestPromise)
  return requestPromise
}
