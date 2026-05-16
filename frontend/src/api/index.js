import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const reportEnergy = (data) => api.post('/energy/report', data)
export const getAggregatedData = () => api.get('/energy/aggregated')
export const getDevices = () => api.get('/devices')
export const addDevice = (data) => api.post('/devices', data)
export const updateDeviceStatus = (id, status) => api.put(`/devices/${id}/status?status=${status}`)
export const getPeakValleyRules = () => api.get('/peak-valley-rules')
export const addPeakValleyRule = (data) => api.post('/peak-valley-rules', data)
export const getAreaConfigs = () => api.get('/area-configs')
export const addAreaConfig = (data) => api.post('/area-configs', data)
export const releaseAreaLimit = (name) => api.put(`/area-configs/${name}/release`)
export const getTasks = () => api.get('/tasks')
export const updateTaskStatus = (id, status, handler) => api.put(`/tasks/${id}/status?status=${status}&handler=${handler || ''}`)
export const getEvents = () => api.get('/high-risk-events')
export const updateEventStatus = (id, status) => api.put(`/high-risk-events/${id}/status?status=${status}`)
export const getStrategies = () => api.get('/strategies')
export const addStrategy = (data) => api.post('/strategies', data)
export const activateStrategy = (id) => api.put(`/strategies/${id}/activate`)
export const getStrategyComparison = (id) => api.get(`/strategies/${id}/comparison`)
export const getStatistics = () => api.get('/statistics')

export default api
