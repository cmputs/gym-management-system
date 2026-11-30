import { useState } from 'react';
import { getMonthlyRevenue } from '../api/gymApi';

export default function AdminRevenuePage() {
  const [year, setYear] = useState(2026);
  const [month, setMonth] = useState(11);
  const [report, setReport] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleFetch = async (e) => {
    e.preventDefault();
    if (month < 1 || month > 12 || year < 2000) {
      setError('Enter a valid year and month (1-12).');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await getMonthlyRevenue(year, month);
      setReport(res.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load revenue report.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h2>Monthly Revenue Report</h2>
      {error && <p style={{ color: 'crimson' }}>{error}</p>}

      <form onSubmit={handleFetch} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
        <input type="number" value={year} onChange={(e) => setYear(Number(e.target.value))} placeholder="Year" />
        <input type="number" min="1" max="12" value={month} onChange={(e) => setMonth(Number(e.target.value))} placeholder="Month" />
        <button type="submit" disabled={loading}>
          {loading ? 'Loading...' : 'Generate Report'}
        </button>
      </form>

      <table border="1" cellPadding="8" style={{ width: '60%', borderCollapse: 'collapse' }}>
        <thead>
          <tr>
            <th>Membership Type</th>
            <th>Payment Count</th>
            <th>Total Revenue (₪)</th>
          </tr>
        </thead>
        <tbody>
          {report.length === 0 ? (
            <tr><td colSpan="3">No approved payments for this period.</td></tr>
          ) : (
            report.map((item) => (
              <tr key={item.membershipType}>
                <td>{item.membershipType}</td>
                <td>{item.paymentCount}</td>
                <td>{item.totalRevenue}</td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}