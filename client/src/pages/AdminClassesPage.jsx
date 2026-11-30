import { useEffect, useState } from 'react';
import { createClass, deleteClass, getClasses, updateClass } from '../api/gymApi';

export default function AdminClassesPage() {
  const [classes, setClasses] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({
    title: '',
    description: '',
    trainerId: 1,
    startTime: '',
    durationMinutes: 60,
    maxCapacity: 15,
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const loadClasses = async () => {
    const res = await getClasses();
    setClasses(res.data);
  };

  useEffect(() => {
    loadClasses();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    // Client-side validation
    if (!form.title.trim() || !form.startTime || form.maxCapacity < 1 || form.durationMinutes < 15) {
      setError('Please fill all required fields with valid positive numbers.');
      return;
    }

    setLoading(true);
    try {
      const payload = {
        ...form,
        trainerId: Number(form.trainerId),
        durationMinutes: Number(form.durationMinutes),
        maxCapacity: Number(form.maxCapacity),
      };
      if (editingId) {
        await updateClass(editingId, payload);
        setEditingId(null);
      } else {
        await createClass(payload);
      }
      setForm({ title: '', description: '', trainerId: 1, startTime: '', durationMinutes: 60, maxCapacity: 15 });
      loadClasses();
    } catch (err) {
      setError(err.response?.data?.message || 'Error saving class.');
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (c) => {
    setEditingId(c.id);
    setForm({
      title: c.title,
      description: c.description || '',
      trainerId: c.trainerId,
      startTime: c.startTime.slice(0, 16),
      durationMinutes: c.durationMinutes,
      maxCapacity: c.maxCapacity,
    });
  };

  const handleDelete = async (id) => {
    try {
      await deleteClass(id);
      loadClasses();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete class.');
    }
  };

  return (
    <div>
      <h2>Manage Studio Schedule</h2>
      {error && <p style={{ color: 'crimson' }}>{error}</p>}

      <form onSubmit={handleSubmit} style={{ display: 'grid', gap: '0.5rem', maxWidth: '450px', marginBottom: '2rem' }}>
        <input
          placeholder="Class Title (e.g. Pilates)"
          value={form.title}
          onChange={(e) => setForm({ ...form, title: e.target.value })}
          required
        />
        <input
          placeholder="Description"
          value={form.description}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
        />
        <input
          type="number"
          placeholder="Trainer User ID"
          value={form.trainerId}
          onChange={(e) => setForm({ ...form, trainerId: e.target.value })}
          required
        />
        <input
          type="datetime-local"
          value={form.startTime}
          onChange={(e) => setForm({ ...form, startTime: e.target.value })}
          required
        />
        <input
          type="number"
          placeholder="Duration (minutes)"
          value={form.durationMinutes}
          onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })}
          required
        />
        <input
          type="number"
          placeholder="Max Capacity"
          value={form.maxCapacity}
          onChange={(e) => setForm({ ...form, maxCapacity: e.target.value })}
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Saving...' : editingId ? 'Update Class' : 'Add Class'}
        </button>
      </form>

      <table border="1" cellPadding="8" style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>
            <th>Title</th>
            <th>Trainer</th>
            <th>Start Time</th>
            <th>Capacity</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {classes.map((c) => (
            <tr key={c.id}>
              <td>{c.title}</td>
              <td>{c.trainerName}</td>
              <td>{new Date(c.startTime).toLocaleString()}</td>
              <td>{c.maxCapacity}</td>
              <td>
                <button onClick={() => handleEdit(c)}>Edit</button>
                <button onClick={() => handleDelete(c.id)} style={{ marginLeft: '0.5rem' }}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}