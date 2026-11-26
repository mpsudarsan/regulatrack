/**
 * Utility functions for calculating live alert countdown timers.
 * Formats time remaining into HH:MM:SS and determines color category.
 */

/**
 * Calculates remaining time given a deadline and server-client clock offset.
 *
 * @param {string|Date} deadline - Deadline timestamp from backend
 * @param {number} serverOffsetMs - Offset between server clock and client clock (serverTime - Date.now())
 * @returns {{ text: string, color: string, isExpired: boolean, remainingMs: number }}
 */
export function getTimeLeft(deadline, serverOffsetMs = 0) {
  if (!deadline) {
    return { text: 'N/A', color: '#64748b', isExpired: false, remainingMs: 0 };
  }

  const deadlineMs = new Date(deadline).getTime();
  const currentServerTime = Date.now() + serverOffsetMs;
  const remainingMs = deadlineMs - currentServerTime;

  if (remainingMs <= 0) {
    return {
      text: 'EXPIRED',
      color: '#991b1b', // Dark red
      isExpired: true,
      remainingMs: 0
    };
  }

  const totalSeconds = Math.floor(remainingMs / 1000);
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;

  const pad = (n) => String(n).padStart(2, '0');
  const text = `${pad(hours)}:${pad(minutes)}:${pad(seconds)}`;

  // Green above 8 hours, Orange from 4 to 8 hours, Red below 4 hours
  let color = '#16a34a'; // Green (> 8h)
  if (hours < 4) {
    color = '#dc2626'; // Red (< 4h)
  } else if (hours < 8) {
    color = '#ea580c'; // Orange (4h - 8h)
  }

  return { text, color, isExpired: false, remainingMs };
}
