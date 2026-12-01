export async function api(path, method = 'GET', body) {
  const t = localStorage.getItem('token')
  const r = await fetch('/api' + path, { method, headers: { 'Content-Type': 'application/json', ...(t && { Authorization: 'Bearer ' + t }) }, body: body && JSON.stringify(body) })
  const data = await r.json().catch(() => ({}))
  if (!r.ok) throw new Error(data.error || (r.status === 401 ? 'Please log in again' : 'Request failed'))
  return data
}
