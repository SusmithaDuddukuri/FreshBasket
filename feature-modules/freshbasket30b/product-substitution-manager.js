/**
 * Add product substitution manager
 *
 * Maintain alternative product suggestions when requested grocery items are unavailable.
 *
 * Standalone FreshBasket feature module.
 */

export class ProductSubstitutionManager {
    constructor(options = {}) {
        this.records = new Map();
        this.nextId = 1;
        this.options = { ...options };
    }

    create(data) {
        if (!data || typeof data !== "object" || Array.isArray(data)) {
            throw new TypeError("A valid record object is required.");
        }

        const now = new Date().toISOString();
        const id = String(this.nextId++);

        const record = {
            ...data,
            id,
            status: data.status ?? "active",
            createdAt: now,
            updatedAt: now
        };

        this.records.set(id, record);
        return { ...record };
    }

    getById(id) {
        const record = this.records.get(String(id));
        return record ? { ...record } : null;
    }

    update(id, changes) {
        const key = String(id);
        const existing = this.records.get(key);

        if (!existing) {
            return null;
        }

        if (!changes || typeof changes !== "object" || Array.isArray(changes)) {
            throw new TypeError("A valid update object is required.");
        }

        const updated = {
            ...existing,
            ...changes,
            id: key,
            createdAt: existing.createdAt,
            updatedAt: new Date().toISOString()
        };

        this.records.set(key, updated);
        return { ...updated };
    }

    remove(id) {
        return this.records.delete(String(id));
    }

    list(filters = {}) {
        return Array.from(this.records.values())
            .filter(record =>
                Object.entries(filters).every(([key, value]) =>
                    record[key] === value
                )
            )
            .map(record => ({ ...record }));
    }

    count() {
        return this.records.size;
    }

    clear() {
        const removed = this.records.size;
        this.records.clear();
        return removed;
    }

    summary() {
        const records = Array.from(this.records.values());
        const byStatus = {};

        for (const record of records) {
            const status = record.status ?? "unknown";
            byStatus[status] = (byStatus[status] ?? 0) + 1;
        }

        return {
            total: records.length,
            byStatus
        };
    }
}

export default ProductSubstitutionManager;
