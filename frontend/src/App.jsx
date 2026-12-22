import { useCallback, useEffect, useState } from 'react'
import { getCustomers } from './api/customers.js'
import CustomerForm from './components/CustomerForm.jsx'
import CustomerTable from './components/CustomerTable.jsx'
import FeedbackMessage from './components/FeedbackMessage.jsx'

function App() {
  const [customers, setCustomers] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [customersError, setCustomersError] = useState('')
  const [feedback, setFeedback] = useState({ message: '', type: 'info' })
  const [customerToEdit, setCustomerToEdit] = useState(null)

  const refreshCustomers = useCallback(async () => {
    setIsLoading(true)
    setCustomersError('')

    try {
      setCustomers(await getCustomers())
    } catch (requestError) {
      setCustomersError(requestError.message || 'Unable to load customers.')
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    refreshCustomers()
  }, [refreshCustomers])

  async function handleCustomerCreated() {
    setFeedback({ message: 'Customer created successfully.', type: 'success' })
    await refreshCustomers()
  }

  function handleEditCustomer(customer) {
    setFeedback({ message: '', type: 'info' })
    setCustomerToEdit(customer)
  }

  async function handleCustomerUpdated() {
    setCustomerToEdit(null)
    setFeedback({ message: 'Customer updated successfully.', type: 'success' })
    await refreshCustomers()
  }

  return (
    <main className="app">
      <header className="app-header">
        <h1>Customer Management</h1>
      </header>

      <div className="app-content">
        <FeedbackMessage message={feedback.message} type={feedback.type} />
        <CustomerForm
          customerToEdit={customerToEdit}
          onCustomerCreated={handleCustomerCreated}
          onCustomerUpdated={handleCustomerUpdated}
          onCancelEdit={() => setCustomerToEdit(null)}
        />
        <CustomerTable
          customers={customers}
          isLoading={isLoading}
          error={customersError}
          onEdit={handleEditCustomer}
        />
      </div>
    </main>
  )
}

export default App
