// FreshBasket feature module: Add order notification event tracking
// Standalone extension foundation; not automatically integrated.

export const featureName = "order-notification-events";

export const featureDescription = "Record order placement, seller assignment, dispatch, and delivery notification events.";

export function createRecord(input = {}) {
  if (!input || typeof input !== "object" || Array.isArray(input)) {
    throw new TypeError("Input must be an object.");
  }

  return {
    id: input.id ?? null,
    ...input,
    feature: featureName,
    createdAt: input.createdAt ?? new Date().toISOString(),
    updatedAt: new Date().toISOString()
  };
}

export function validateRecord(record) {
  const errors = [];

  if (!record || typeof record !== "object" || Array.isArray(record)) {
    return { valid: false, errors: ["A record object is required."] };
  }

  const requiredFields = [
    "id"
  ];

  for (const field of requiredFields) {
    if (
      record[field] === undefined ||
      record[field] === null ||
      String(record[field]).trim() === ""
    ) {
      errors.push("Missing required field: " + field);
    }
  }

  if (record.feature !== featureName) {
    errors.push("Invalid feature identifier.");
  }

  return {
    valid: errors.length === 0,
    errors
  };
}

export function calculatePercentage(completed, total) {
  const safeTotal = Math.max(0, Number(total) || 0);
  const safeCompleted = Math.max(
    0,
    Math.min(Number(completed) || 0, safeTotal)
  );

  if (safeTotal === 0) return 0;

  return Number(((safeCompleted / safeTotal) * 100).toFixed(2));
}
