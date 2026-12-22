import { useEffect, useState } from 'react'
import { createCustomer, updateCustomer } from '../api/customers.js'

const EMPTY_FORM = {
  name: '',
  email: '',
  phone: '',
}

function CustomerForm({
  customerToEdit,
  onCustomerCreated,
  onCustomerUpdated,
  onCancelEdit,
}) {
  const isEditing = Boolean(customerToEdit)
  const [formData, setFormData] = useState(EMPTY_FORM)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [validationErrors, setValidationErrors] = useState({})

  useEffect(() => {
    setFormData(
      customerToEdit
        ? {
            name: customerToEdit.name,
            email: customerToEdit.email,
            phone: customerToEdit.phone,
          }
        : EMPTY_FORM,
    )
    setError('')
    setValidationErrors({})
  }, [customerToEdit])

  function handleChange(event) {
    const { name, value } = event.target
    setFormData((currentForm) => ({ ...currentForm, [name]: value }))
    setValidationErrors((currentErrors) => ({ ...currentErrors, [name]: [] }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (isSubmitting) {
      return
    }

    setError('')
    setValidationErrors({})
    setIsSubmitting(true)

    try {
      const savedCustomer = isEditing
        ? await updateCustomer(customerToEdit.id, formData)
        : await createCustomer(formData)

      if (isEditing) {
        onCustomerUpdated(savedCustomer)
      } else {
        setFormData(EMPTY_FORM)
        onCustomerCreated(savedCustomer)
      }
    } catch (requestError) {
      setError(requestError.message || 'Unable to create customer.')
      setValidationErrors(requestError.validationErrors || {})
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <section className="customer-form-section" aria-labelledby="customer-form-heading">
      <h2 id="customer-form-heading">
        {isEditing ? 'Edit Customer' : 'Customer Form'}
      </h2>
      {error && <p className="customer-form__error" role="alert">{error}</p>}

      <form className="customer-form" onSubmit={handleSubmit}>
        <div className="customer-form__field">
          <label htmlFor="customer-name">Name</label>
          <input
            id="customer-name"
            name="name"
            type="text"
            autoComplete="name"
            value={formData.name}
            onChange={handleChange}
            aria-invalid={Boolean(validationErrors.name?.length)}
            aria-describedby={validationErrors.name?.length ? 'customer-name-error' : undefined}
            required
          />
          {validationErrors.name?.length > 0 && (
            <p className="customer-form__field-error" id="customer-name-error">
              {validationErrors.name.join(' ')}
            </p>
          )}
        </div>

        <div className="customer-form__field">
          <label htmlFor="customer-email">Email</label>
          <input
            id="customer-email"
            name="email"
            type="email"
            autoComplete="email"
            value={formData.email}
            onChange={handleChange}
            aria-invalid={Boolean(validationErrors.email?.length)}
            aria-describedby={validationErrors.email?.length ? 'customer-email-error' : undefined}
            required
          />
          {validationErrors.email?.length > 0 && (
            <p className="customer-form__field-error" id="customer-email-error">
              {validationErrors.email.join(' ')}
            </p>
          )}
        </div>

        <div className="customer-form__field">
          <label htmlFor="customer-phone">Phone</label>
          <input
            id="customer-phone"
            name="phone"
            type="tel"
            autoComplete="tel"
            value={formData.phone}
            onChange={handleChange}
            aria-invalid={Boolean(validationErrors.phone?.length)}
            aria-describedby={validationErrors.phone?.length ? 'customer-phone-error' : undefined}
            required
          />
          {validationErrors.phone?.length > 0 && (
            <p className="customer-form__field-error" id="customer-phone-error">
              {validationErrors.phone.join(' ')}
            </p>
          )}
        </div>

        <div className="customer-form__actions">
          <button type="submit" disabled={isSubmitting}>
            {isSubmitting
              ? isEditing
                ? 'Saving changes…'
                : 'Creating customer…'
              : isEditing
                ? 'Save changes'
                : 'Create customer'}
          </button>
          {isEditing && (
            <button
              className="customer-form__cancel"
              type="button"
              onClick={() => {
                setFormData(EMPTY_FORM)
                setError('')
                setValidationErrors({})
                onCancelEdit()
              }}
              disabled={isSubmitting}
            >
              Cancel
            </button>
          )}
        </div>
      </form>
    </section>
  )
}

export default CustomerForm
