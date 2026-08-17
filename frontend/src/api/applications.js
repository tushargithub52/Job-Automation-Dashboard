import client from './client'

export const applyToJob = (jobId) =>
  client.post(`/applications/${jobId}/apply`).then(r => r.data)

export const applyToAll = () =>
  client.post('/applications/apply-all').then(r => r.data)

export const fetchStatus = (jobId) =>
  client.get(`/applications/${jobId}/status`).then(r => r.data)

// Returns the screenshot URL with a cache-busting timestamp
export const screenshotUrl = (jobId) => `/api/applications/${jobId}/screenshot?t=${Date.now()}`
