import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

async function api(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });

  if (!response.ok) {
    throw new Error(`Request failed: ${response.status}`);
  }

  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

function App() {
  const [users, setUsers] = useState([]);
  const [buildings, setBuildings] = useState([]);
  const [attempts, setAttempts] = useState([]);
  const [message, setMessage] = useState('');

  const [userForm, setUserForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    employeeNumber: '',
    role: 'EMPLOYEE',
  });
  const [badgeForm, setBadgeForm] = useState({ userId: '', badgeNumber: '' });
  const [buildingForm, setBuildingForm] = useState({ name: '', address: '' });
  const [locationForm, setLocationForm] = useState({ buildingId: '', name: '', type: 'FLOOR' });
  const [turnstileForm, setTurnstileForm] = useState({ buildingId: '', locationId: '', name: '' });
  const [permissionForm, setPermissionForm] = useState({
    userId: '',
    buildingId: '',
    locationId: '',
    validFrom: '',
    validTo: '',
  });
  const [accessForm, setAccessForm] = useState({
    badgeNumber: '',
    buildingId: '',
    locationId: '',
    turnstileId: '',
  });
  const [accessResult, setAccessResult] = useState(null);

  async function refresh() {
    const [nextUsers, nextBuildings, nextAttempts] = await Promise.all([
      api('/users'),
      api('/buildings'),
      api('/access-attempts'),
    ]);
    setUsers(nextUsers);
    setBuildings(nextBuildings);
    setAttempts(nextAttempts);
  }

  useEffect(() => {
    refresh().catch((error) => setMessage(error.message));
  }, []);

  async function runAction(action, successMessage) {
    try {
      await action();
      await refresh();
      setMessage(successMessage);
    } catch (error) {
      setMessage(error.message);
    }
  }

  function update(setter, field) {
    return (event) => setter((current) => ({ ...current, [field]: event.target.value }));
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">Local Microservices Lab</p>
          <h1>Building Access Management</h1>
        </div>
        <button onClick={() => refresh().catch((error) => setMessage(error.message))}>Refresh</button>
      </header>

      {message && <div className="status">{message}</div>}

      <section className="panel">
        <div className="panel-header">
          <h2>Users</h2>
          <button
            onClick={() =>
              runAction(() => api('/users/import-from-hr', { method: 'POST' }), 'Imported sample HR users')
            }
          >
            Import users from HR
          </button>
        </div>
        <form
          className="form-grid"
          onSubmit={(event) => {
            event.preventDefault();
            runAction(
              () => api('/users', { method: 'POST', body: JSON.stringify(userForm) }),
              'User created'
            );
          }}
        >
          <input placeholder="First name" value={userForm.firstName} onChange={update(setUserForm, 'firstName')} />
          <input placeholder="Last name" value={userForm.lastName} onChange={update(setUserForm, 'lastName')} />
          <input placeholder="Email" value={userForm.email} onChange={update(setUserForm, 'email')} />
          <input
            placeholder="Employee number"
            value={userForm.employeeNumber}
            onChange={update(setUserForm, 'employeeNumber')}
          />
          <select value={userForm.role} onChange={update(setUserForm, 'role')}>
            <option>EMPLOYEE</option>
            <option>FACILITY_MANAGER</option>
            <option>VISITOR</option>
          </select>
          <button>Create user</button>
        </form>
        <form
          className="form-grid compact"
          onSubmit={(event) => {
            event.preventDefault();
            runAction(
              () =>
                api(`/users/${badgeForm.userId}/badges`, {
                  method: 'POST',
                  body: JSON.stringify({ badgeNumber: badgeForm.badgeNumber }),
                }),
              'Badge assigned'
            );
          }}
        >
          <input placeholder="User ID" value={badgeForm.userId} onChange={update(setBadgeForm, 'userId')} />
          <input
            placeholder="Badge number"
            value={badgeForm.badgeNumber}
            onChange={update(setBadgeForm, 'badgeNumber')}
          />
          <button>Assign badge</button>
        </form>
        <DataTable
          columns={['id', 'firstName', 'lastName', 'email', 'employeeNumber', 'role', 'active']}
          rows={users}
        />
      </section>

      <section className="panel">
        <div className="panel-header">
          <h2>Buildings</h2>
        </div>
        <form
          className="form-grid compact"
          onSubmit={(event) => {
            event.preventDefault();
            runAction(
              () => api('/buildings', { method: 'POST', body: JSON.stringify(buildingForm) }),
              'Building created'
            );
          }}
        >
          <input placeholder="Name" value={buildingForm.name} onChange={update(setBuildingForm, 'name')} />
          <input placeholder="Address" value={buildingForm.address} onChange={update(setBuildingForm, 'address')} />
          <button>Create building</button>
        </form>
        <form
          className="form-grid"
          onSubmit={(event) => {
            event.preventDefault();
            runAction(
              () =>
                api(`/buildings/${locationForm.buildingId}/locations`, {
                  method: 'POST',
                  body: JSON.stringify({ name: locationForm.name, type: locationForm.type }),
                }),
              'Location created'
            );
          }}
        >
          <input
            placeholder="Building ID"
            value={locationForm.buildingId}
            onChange={update(setLocationForm, 'buildingId')}
          />
          <input placeholder="Location name" value={locationForm.name} onChange={update(setLocationForm, 'name')} />
          <select value={locationForm.type} onChange={update(setLocationForm, 'type')}>
            <option>FLOOR</option>
            <option>ROOM</option>
            <option>LOBBY</option>
            <option>PARKING</option>
          </select>
          <button>Add location</button>
        </form>
        <form
          className="form-grid"
          onSubmit={(event) => {
            event.preventDefault();
            runAction(
              () =>
                api(`/buildings/${turnstileForm.buildingId}/turnstiles`, {
                  method: 'POST',
                  body: JSON.stringify({
                    locationId: Number(turnstileForm.locationId),
                    name: turnstileForm.name,
                    active: true,
                  }),
                }),
              'Turnstile created'
            );
          }}
        >
          <input
            placeholder="Building ID"
            value={turnstileForm.buildingId}
            onChange={update(setTurnstileForm, 'buildingId')}
          />
          <input
            placeholder="Location ID"
            value={turnstileForm.locationId}
            onChange={update(setTurnstileForm, 'locationId')}
          />
          <input placeholder="Turnstile name" value={turnstileForm.name} onChange={update(setTurnstileForm, 'name')} />
          <button>Add turnstile</button>
        </form>
        <DataTable columns={['id', 'name', 'address']} rows={buildings} />
      </section>

      <section className="panel two-column">
        <div>
          <div className="panel-header">
            <h2>Permissions</h2>
          </div>
          <form
            className="stacked-form"
            onSubmit={(event) => {
              event.preventDefault();
              runAction(
                () =>
                  api('/permissions', {
                    method: 'POST',
                    body: JSON.stringify({
                      userId: Number(permissionForm.userId),
                      buildingId: Number(permissionForm.buildingId),
                      locationId: Number(permissionForm.locationId),
                      validFrom: permissionForm.validFrom || null,
                      validTo: permissionForm.validTo || null,
                      active: true,
                    }),
                  }),
                'Permission created'
              );
            }}
          >
            <input placeholder="User ID" value={permissionForm.userId} onChange={update(setPermissionForm, 'userId')} />
            <input
              placeholder="Building ID"
              value={permissionForm.buildingId}
              onChange={update(setPermissionForm, 'buildingId')}
            />
            <input
              placeholder="Location ID"
              value={permissionForm.locationId}
              onChange={update(setPermissionForm, 'locationId')}
            />
            <input type="date" value={permissionForm.validFrom} onChange={update(setPermissionForm, 'validFrom')} />
            <input type="date" value={permissionForm.validTo} onChange={update(setPermissionForm, 'validTo')} />
            <button>Create permission</button>
          </form>
        </div>

        <div>
          <div className="panel-header">
            <h2>Access check simulator</h2>
          </div>
          <form
            className="stacked-form"
            onSubmit={(event) => {
              event.preventDefault();
              runAction(async () => {
                const result = await api('/access/check', {
                  method: 'POST',
                  body: JSON.stringify({
                    badgeNumber: accessForm.badgeNumber,
                    buildingId: Number(accessForm.buildingId),
                    locationId: Number(accessForm.locationId),
                    turnstileId: Number(accessForm.turnstileId),
                  }),
                });
                setAccessResult(result);
              }, 'Access check completed');
            }}
          >
            <input
              placeholder="Badge number"
              value={accessForm.badgeNumber}
              onChange={update(setAccessForm, 'badgeNumber')}
            />
            <input placeholder="Building ID" value={accessForm.buildingId} onChange={update(setAccessForm, 'buildingId')} />
            <input placeholder="Location ID" value={accessForm.locationId} onChange={update(setAccessForm, 'locationId')} />
            <input placeholder="Turnstile ID" value={accessForm.turnstileId} onChange={update(setAccessForm, 'turnstileId')} />
            <button>Check access</button>
          </form>
          {accessResult && (
            <div className={accessResult.granted ? 'result granted' : 'result denied'}>
              <strong>{accessResult.granted ? 'Granted' : 'Denied'}</strong>
              <span>{accessResult.reason}</span>
            </div>
          )}
        </div>
      </section>

      <section className="panel">
        <div className="panel-header">
          <h2>Access attempt history</h2>
        </div>
        <DataTable
          columns={['id', 'badgeNumber', 'userId', 'buildingId', 'locationId', 'turnstileId', 'granted', 'reason', 'timestamp']}
          rows={attempts}
        />
      </section>
    </main>
  );
}

function DataTable({ columns, rows }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column}>{column}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.length === 0 ? (
            <tr>
              <td colSpan={columns.length}>No records</td>
            </tr>
          ) : (
            rows.map((row) => (
              <tr key={row.id}>
                {columns.map((column) => (
                  <td key={column}>{String(row[column] ?? '')}</td>
                ))}
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}

createRoot(document.getElementById('root')).render(<App />);
