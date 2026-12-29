const STUDENTS_URL = '/api/students';

async function request(url, options = {}) {
  let response;
  try {
    response = await fetch(url, options);
  } catch {
    throw new Error('Cannot reach the Spring Boot API. Check that the student service is running on port 8081.');
  }

  if (response.status === 204) return null;

  const contentType = response.headers.get('content-type') || '';
  const body = contentType.includes('application/json')
    ? await response.json().catch(() => null)
    : await response.text().catch(() => '');

  if (!response.ok) {
    const message = typeof body === 'object' ? body?.message || body?.error : body;
    throw new Error(message || `Request failed with status ${response.status}.`);
  }
  return body;
}

export const studentsApi = {
  list: () => request(STUDENTS_URL),
  create: (student) => request(STUDENTS_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student),
  }),
  update: (id, student) => request(`${STUDENTS_URL}/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student),
  }),
  remove: (id) => request(`${STUDENTS_URL}/${id}`, { method: 'DELETE' }),
};
