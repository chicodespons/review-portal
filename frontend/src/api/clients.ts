import {api} from "@/api/http.ts";

export interface Client {
  id: string
  name: string
  email: string
  createdAt: string
}

export function listClients(): Promise<Client[]> {
  return api<Client[]>('/api/clients')
}

export function createClient(name: string, email: string): Promise<Client> {
  return api<Client>('/api/clients', {
    method: 'POST',
    body: JSON.stringify({ name, email })
  })
}
