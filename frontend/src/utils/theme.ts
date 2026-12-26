/** 分类速览卡片渐变（对齐 poetize-ui 的 sortColor 配色） */
export const SORT_COLORS = [
  'linear-gradient(to right, #358bff, #15c6ff)',
  'linear-gradient(to right, #18e7ae, #1eebeb)',
  'linear-gradient(to right, #ff6655, #ffbf37)',
  'linear-gradient(120deg, #ff27e8 0%, #ff8000 100%)',
  'linear-gradient(120deg, #5b27ff 0%, #00d4ff 100%)',
]

export function sortColor(index: number): string {
  return SORT_COLORS[index % SORT_COLORS.length]
}

/** 标签胶囊配色（马卡龙色系） */
export const TAG_COLORS = [
  '#ffb74d',
  '#4dd0e1',
  '#81c784',
  '#ba68c8',
  '#f06292',
  '#64b5f6',
  '#ffd54f',
  '#9fa8da',
  '#4db6ac',
]

export function tagColor(index: number): string {
  return TAG_COLORS[index % TAG_COLORS.length]
}
