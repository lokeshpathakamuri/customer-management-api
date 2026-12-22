function FeedbackMessage({ message = '', type = 'info' }) {
  if (!message) {
    return null
  }

  return (
    <p className={`feedback-message feedback-message--${type}`} role="status">
      {message}
    </p>
  )
}

export default FeedbackMessage
