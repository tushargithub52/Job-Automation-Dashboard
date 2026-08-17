import client from './client'

export const fetchJobs = (search = '') =>
  client.get('/jobs', { params: search ? { search } : {} }).then(r => r.data)

export const fetchJob = (id) =>
  client.get(`/jobs/${id}`).then(r => r.data)

export const triggerScrape = () =>
  client.post('/jobs/scrape').then(r => r.data)
