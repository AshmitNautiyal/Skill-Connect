/** Turns an Axios error into a message that can be shown to the user. */
export function getErrorMessage(error, fallback = 'Something went wrong. Please try again.') {
  if (!error) return fallback;
  if (error.response) {
    const data = error.response.data;
    if (data && typeof data === 'object' && data.message) return data.message;
    if (error.response.status === 503 || error.response.status === 502) {
      return 'A backend service is unavailable. Please make sure all services are running.';
    }
    return fallback;
  }
  if (error.request) {
    return 'Cannot reach the server. Please check that the API Gateway is running.';
  }
  return error.message || fallback;
}

/** Field errors returned by the backend validation ({ fieldErrors: { field: message } }). */
export function getFieldErrors(error) {
  return error?.response?.data?.fieldErrors || {};
}
