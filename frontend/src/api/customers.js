export const CUSTOMERS_API_PATH = '/api/customers'

export async function getCustomers() {
  const response = await fetch(CUSTOMERS_API_PATH)

  if (!response.ok) {
    throw new Error(
      `Unable to load customers: ${response.status} ${response.statusText}`.trim(),
    )
  }

  return response.json()
}

export async function createCustomer(customerData) {
  const response = await fetch(CUSTOMERS_API_PATH, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(customerData),
  })

  if (!response.ok) {
    const errorResponse = await response.json().catch(() => null)
    const error = new Error(
      errorResponse?.message ||
        `Unable to create customer: ${response.status} ${response.statusText}`.trim(),
    )
    error.validationErrors = errorResponse?.validationErrors || {}
    throw error
  }

  return response.json()
}

export async function updateCustomer(id, customerData) {
  const response = await fetch(`${CUSTOMERS_API_PATH}/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(customerData),
  })

  if (!response.ok) {
    const errorResponse = await response.json().catch(() => null)
    const error = new Error(
      errorResponse?.message ||
        `Unable to update customer: ${response.status} ${response.statusText}`.trim(),
    )
    error.validationErrors = errorResponse?.validationErrors || {}
    throw error
  }

  return response.json()
}

export async function deleteCustomer(id) {
  const response = await fetch(`${CUSTOMERS_API_PATH}/${id}`, {
    method: 'DELETE',
  })

  if (!response.ok) {
    const errorResponse = await response.json().catch(() => null)
    throw new Error(
      errorResponse?.message ||
        `Unable to delete customer: ${response.status} ${response.statusText}`.trim(),
    )
  }

  return null
}
