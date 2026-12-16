
import './DeliveryPartnerDashboard.css';
import { useEffect, useState } from 'react';
import {
  getPartnerAssignments,
  updateDeliveryAssignmentStatus
} from '../services/api';

function DeliveryPartnerDashboard({ user, onLogout }) {
  const [assignments, setAssignments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [actionLoading, setActionLoading] = useState(false);

  async function loadAssignments() {
    try {
      setError('');
      const data = await getPartnerAssignments(user.id);
      setAssignments(data);
    } catch (err) {
      setError(err.message || 'Unable to load assigned deliveries.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAssignments();
  }, [user.id]);

  async function handleStatusUpdate(assignmentId, status) {
    try {
      setActionLoading(true);
      setError('');
      setSuccess('');

      let rejectionReason = '';

      if (status === 'REJECTED') {
        rejectionReason = window.prompt('Please enter rejection reason:');

        if (!rejectionReason || !rejectionReason.trim()) {
          setError('Rejection reason is required.');
          return;
        }
      }

      await updateDeliveryAssignmentStatus(
        assignmentId,
        status,
        rejectionReason
      );

      setSuccess(`Delivery status updated to ${status}.`);
      await loadAssignments();
    } catch (err) {
      setError(err.message || 'Unable to update delivery status.');
    } finally {
      setActionLoading(false);
    }
  }

  function getStatusColor(status) {
    switch (status) {
      case 'COMPLETED':
        return 'green';
      case 'REJECTED':
      case 'CANCELLED':
        return 'red';
      case 'ACCEPTED':
      case 'PICKED_UP':
        return 'blue';
      default:
        return 'orange';
    }
  }

  function renderActions(assignment) {
    switch (assignment.assignmentStatus) {
      case 'ASSIGNED':
        return (
          <>
            <button
              disabled={actionLoading}
              onClick={() =>
                handleStatusUpdate(assignment.id, 'ACCEPTED')
              }
            >
              Accept Delivery
            </button>

            <button
              disabled={actionLoading}
              onClick={() =>
                handleStatusUpdate(assignment.id, 'REJECTED')
              }
            >
              Reject Delivery
            </button>
          </>
        );

      case 'ACCEPTED':
        return (
          <button
            disabled={actionLoading}
            onClick={() =>
              handleStatusUpdate(assignment.id, 'PICKED_UP')
            }
          >
            Mark as Picked Up
          </button>
        );

      case 'PICKED_UP':
        return (
          <button
            disabled={actionLoading}
            onClick={() =>
              handleStatusUpdate(assignment.id, 'COMPLETED')
            }
          >
            Mark as Completed
          </button>
        );

      default:
        return <p>No actions available.</p>;
    }
  }

  return (
    <div className="delivery-partner-dashboard">
      <header>
        <h1>HomeBite Delivery Partner</h1>
        <p>Welcome, {user?.name || 'Delivery Partner'}!</p>
        <button type="button" onClick={onLogout}>
          Logout
        </button>
      </header>

      <main>
        <h2>My Delivery Dashboard</h2>

        <button
          type="button"
          onClick={loadAssignments}
          disabled={loading || actionLoading}
        >
          Refresh Deliveries
        </button>

        {error && <p style={{ color: 'red' }}>{error}</p>}
        {success && <p style={{ color: 'green' }}>{success}</p>}

        {loading ? (
          <p>Loading assigned deliveries...</p>
        ) : assignments.length === 0 ? (
          <p>No deliveries assigned to you yet.</p>
        ) : (
          <div className="assigned-deliveries">
            {assignments.map((assignment) => (
              <div className="delivery-card" key={assignment.id}>
                <h3>Order #{assignment.orderId}</h3>

                <p>
                  Assignment ID: {assignment.id}
                </p>

                <p>
                  Status:{' '}
                  <strong style={{
                    color: getStatusColor(assignment.assignmentStatus)
                  }}>
                    {assignment.assignmentStatus}
                  </strong>
                </p>

                <p>
                  Assigned At:{' '}
                  {assignment.assignedAt
                    ? new Date(assignment.assignedAt).toLocaleString()
                    : 'Not available'}
                </p>

                {assignment.acceptedAt && (
                  <p>
                    Accepted At:{' '}
                    {new Date(assignment.acceptedAt).toLocaleString()}
                  </p>
                )}

                {assignment.completedAt && (
                  <p>
                    Completed At:{' '}
                    {new Date(assignment.completedAt).toLocaleString()}
                  </p>
                )}

                {assignment.rejectionReason && (
                  <p>
                    Rejection Reason: {assignment.rejectionReason}
                  </p>
                )}

                <div className="delivery-actions">
                  {renderActions(assignment)}
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}

export default DeliveryPartnerDashboard;
