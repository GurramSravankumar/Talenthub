import React, { useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import { notificationApi } from '../api/endpoints';
import { getApiErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import { formatDateTime } from '../utils/formatters';

export default function NotificationsPage() {
  const { showToast } = useToast();
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadNotifications = () => {
    setLoading(true);
    notificationApi
      .getMine()
      .then(setNotifications)
      .catch((err) => showToast(getApiErrorMessage(err, 'Failed to load alerts'), 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadNotifications();
  }, []);

  const handleMarkRead = async (id) => {
    try {
      await notificationApi.markAsRead(id);
      setNotifications((prev) =>
        prev.map((n) => (n.id === id ? { ...n, read: true } : n))
      );
      window.dispatchEvent(new Event('talenthub:notifications-refresh'));
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not mark notification as read'), 'error');
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
      window.dispatchEvent(new Event('talenthub:notifications-refresh'));
      showToast('All notifications marked as read', 'success');
    } catch (err) {
      showToast(getApiErrorMessage(err, 'Could not mark all notifications as read'), 'error');
    }
  };

  const unreadCount = notifications.filter((n) => !n.read).length;

  return (
    <div className="page-container" style={{ maxWidth: 820 }}>
      <div className="card">
        <div className="card-header">
          <h1 className="card-title">
            <Bell size={18} color="var(--violet-600)" />
            <span>Notifications & Activity Alerts</span>
          </h1>
          <div className="row" style={{ gap: 8 }}>
            <span className="badge badge-violet">{unreadCount} unread</span>
            {unreadCount > 0 && (
              <button type="button" className="btn btn-outline-sky btn-sm" onClick={handleMarkAllRead}>
                <CheckCheck size={14} />
                <span>Mark all read</span>
              </button>
            )}
          </div>
        </div>

        {loading ? (
          <div className="empty-state">Loading notifications...</div>
        ) : notifications.length === 0 ? (
          <div className="empty-state">You're all caught up — no notifications yet.</div>
        ) : (
          <div>
            {notifications.map((n) => (
              <div
                key={n.id}
                style={{
                  padding: '16px 20px',
                  borderBottom: '1px solid var(--border-color)',
                  background: n.read ? '#fff' : 'var(--sky-50)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'flex-start',
                  gap: 12,
                }}
              >
                <div>
                  <div className="row" style={{ gap: 8 }}>
                    <span style={{ fontWeight: 700, fontSize: 14.5 }}>{n.title}</span>
                    <span className="badge badge-sky">{n.type}</span>
                    {!n.read && <span className="badge badge-violet">New</span>}
                  </div>
                  <p style={{ margin: '6px 0 4px', fontSize: 13.5, color: 'var(--gray-700)' }}>
                    {n.message}
                  </p>
                  <span className="muted" style={{ fontSize: 12 }}>
                    {formatDateTime(n.createdAt)}
                  </span>
                </div>

                {!n.read && (
                  <button
                    type="button"
                    className="btn btn-outline-sky btn-sm"
                    onClick={() => handleMarkRead(n.id)}
                  >
                    <CheckCheck size={14} />
                    <span>Mark read</span>
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
