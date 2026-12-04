import client from './client.js';

export const enrollmentApi = {
  enroll: (courseId) => client.post('/enrollments', { courseId }).then((r) => r.data),
  byStudent: (studentId) => client.get(`/enrollments/student/${studentId}`).then((r) => r.data),
  check: (courseId) => client.get('/enrollments/check', { params: { courseId } }).then((r) => r.data),
  cancel: (enrollmentId) => client.put(`/enrollments/${enrollmentId}/cancel`).then((r) => r.data),
  all: () => client.get('/enrollments').then((r) => r.data),
};
