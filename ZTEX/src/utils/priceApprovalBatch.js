export function normalizeText(value) {
  return value === undefined || value === null ? '' : String(value).trim()
}

function pad(value) {
  return String(value).padStart(2, '0')
}

function formatBatchTimestamp(date = new Date()) {
  return [
    date.getFullYear(),
    pad(date.getMonth() + 1),
    pad(date.getDate()),
    pad(date.getHours()),
    pad(date.getMinutes()),
    pad(date.getSeconds())
  ].join('')
}

export function generatePriceBatch(existingRows = [], date = new Date()) {
  const existingBatches = new Set(
    existingRows
      .map(item => normalizeText(item && item['价格批次']))
      .filter(Boolean)
  )
  const timestamp = formatBatchTimestamp(date)
  let sequence = 1
  let batch = `PC${timestamp}`

  while (existingBatches.has(batch)) {
    batch = `PC${timestamp}${String(sequence).padStart(2, '0')}`
    sequence += 1
  }

  return batch
}
