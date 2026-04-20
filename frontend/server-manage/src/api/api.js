const BASE_URL = '/api'

async function request(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  })

  let payload = null
  const contentType = response.headers.get('content-type') || ''
  if (contentType.includes('application/json')) {
    payload = await response.json()
  }

  if (!response.ok) {
    throw new Error(payload?.message || `HTTP ${response.status}`)
  }

  if (!payload) {
    return null
  }

  if (payload.code !== 0) {
    throw new Error(payload.message || 'Request failed')
  }

  return payload.data
}

export function getDevices(params) {
  const query = new URLSearchParams()
  Object.keys(params).forEach((key) => {
    const value = params[key]
    if (value !== null && value !== undefined && value !== '') {
      query.set(key, value)
    }
  })
  return request(`/devices?${query.toString()}`)
}

export function getDevice(id) {
  return request(`/devices/${id}`)
}

export function createDevice(body) {
  return request('/devices', {
    method: 'POST',
    body: JSON.stringify(body),
  })
}

export function updateDevice(id, body) {
  return request(`/devices/${id}`, {
    method: 'PUT',
    body: JSON.stringify(body),
  })
}

export function deleteDevice(id) {
  return request(`/devices/${id}`, {
    method: 'DELETE',
    headers: {},
  })
}

export async function importDeviceExcel(file) {
  const formData = new FormData()
  formData.append('file', file)

  const response = await fetch(`${BASE_URL}/devices/import/excel`, {
    method: 'POST',
    body: formData,
  })
  const payload = await response.json()

  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.message || '导入失败')
  }

  return payload.data
}

export function confirmApply(body) {
  return request('/apply-import/confirm', {
    method: 'POST',
    body: JSON.stringify(body),
  })
}

export function getApplyRecords(params) {
  const query = new URLSearchParams()
  Object.keys(params).forEach((key) => {
    const value = params[key]
    if (value !== null && value !== undefined && value !== '') {
      query.set(key, value)
    }
  })
  return request(`/apply-import/records?${query.toString()}`)
}

export function updateApplyRecord(applyId, body) {
  return request(`/apply-import/records/${applyId}`, {
    method: 'PUT',
    body: JSON.stringify(body),
  })
}


export function getScreenStats() {
  return request('/screen/stats')
}

export function getScreenApplyRecords(params) {
  const query = new URLSearchParams()
  Object.keys(params || {}).forEach((key) => {
    const value = params[key]
    if (value !== null && value !== undefined && value !== '') {
      query.set(key, value)
    }
  })
  return request(`/screen/apply-records?${query.toString()}`)
}

