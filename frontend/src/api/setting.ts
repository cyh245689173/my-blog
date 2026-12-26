import { get } from '@/api/http'
import type { SettingsMap } from '@/api/types'

/** 公开站点设置（白名单 7 个键） */
export function fetchSettings(): Promise<SettingsMap> {
  return get<SettingsMap>('/settings')
}
