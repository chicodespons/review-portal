import { api } from '@/api/http.ts'

export interface Project {
  id: string
  name: string
  description: string | null
  status: 'ACTIVE' | 'ARCHIVED'
  createdAt: string
}

export interface Design {
  id: string
  projectId: string
  title: string
  originalFilename: string
  contentType: string
  sizeBytes: number
  uploadedAt: string
}

export function listProjects(): Promise<Project[]> {
  return api<Project[]>('/api/projects')
}

export function getProject(id: string): Promise<Project> {
  return api<Project>(`/api/projects/${id}`)
}

export function createProject(name: string, description: string): Promise<Project> {
  return api<Project>('/api/projects', {
    method: 'POST',
    body: JSON.stringify({ name, description: description || null }),
  })
}

export function listDesigns(projectId: string): Promise<Design[]> {
  return api<Design[]>(`/api/projects/${projectId}/designs`)
}

export function uploadDesign(projectId: string, file: File, title: string): Promise<Design> {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('title', title)
  return api<Design>(`/api/projects/${projectId}/designs`, {
    method: 'POST',
    body: formData
  })
}

export function designImageUrl(designId: string): string {
  return `/api/designs/${designId}/content`
}
