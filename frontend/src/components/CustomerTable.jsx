function CustomerTable({
  customers,
  isLoading,
  error,
  onEdit,
  onDelete,
  isDeleting = false,
  deletingCustomerId = null,
}) {
  return (
    <section className="customer-list" aria-labelledby="customer-table-heading">
      <h2 id="customer-table-heading">Customers</h2>

      {isLoading && <p role="status">Loading customers…</p>}
      {!isLoading && error && (
        <p className="customer-list__error" role="alert">
          {error}
        </p>
      )}
      {!isLoading && !error && customers.length === 0 && (
        <p role="status">No customers found.</p>
      )}

      {!isLoading && !error && customers.length > 0 && (
        <div className="customer-table-wrapper">
          <table className="customer-table">
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Name</th>
                <th scope="col">Email</th>
                <th scope="col">Phone</th>
                <th scope="col">Actions</th>
              </tr>
            </thead>
            <tbody>
              {customers.map((customer) => (
                <tr key={customer.id}>
                  <td>{customer.id}</td>
                  <td>{customer.name}</td>
                  <td>{customer.email}</td>
                  <td>{customer.phone}</td>
                  <td>
                    <div className="customer-table__actions">
                      <button
                        className="customer-table__edit"
                        type="button"
                        onClick={() => onEdit(customer)}
                        disabled={isDeleting}
                      >
                        Edit
                      </button>
                      <button
                        className="customer-table__delete"
                        type="button"
                        onClick={() => onDelete(customer)}
                        disabled={isDeleting}
                      >
                        {isDeleting && deletingCustomerId === customer.id
                          ? 'Deleting…'
                          : 'Delete'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

export default CustomerTable
