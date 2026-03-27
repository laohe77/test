import http from './http'

export interface Customer {
  id?: number
  name: string
  phone?: string
  email?: string
  company?: string
  status?: string
  remark?: string
  createdAt?: string
  updatedAt?: string
}

export interface PageResult {
  items: Customer[]
  total: number
  page: number
  size: number
}

export async function fetchCustomers(page: number, size: number, keyword?: string) {
  const { data } = await http.get<PageResult>('customers', {
    params: { page, size, keyword: keyword || undefined },
  })
  return data
}

export async function getCustomer(id: number) {
  const { data } = await http.get<Customer>(`customers/${id}`)
  return data
}

export async function createCustomer(body: Customer) {
  const { data } = await http.post<Customer>('customers', body)
  return data
}

export async function updateCustomer(id: number, body: Customer) {
  const { data } = await http.put<Customer>(`customers/${id}`, body)
  return data
}

export async function deleteCustomer(id: number) {
  await http.delete(`customers/${id}`)
}
