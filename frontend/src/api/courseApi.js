import client from './client.js';

export const courseApi = {
  getAll: () => client.get('/courses').then((r) => r.data),
  getById: (id) => client.get(`/courses/${id}`).then((r) => r.data),
  search: (keyword, category) =>
    client
      .get('/courses/search', { params: { keyword: keyword || undefined, category: category || undefined } })
      .then((r) => r.data),
  categories: () => client.get('/courses/categories').then((r) => r.data),
  create: (course) => client.post('/courses', course).then((r) => r.data),
  update: (id, course) => client.put(`/courses/${id}`, course).then((r) => r.data),
  remove: (id) => client.delete(`/courses/${id}`),
};
