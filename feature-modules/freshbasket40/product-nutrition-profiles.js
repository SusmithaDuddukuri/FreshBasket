/**
 * Add product nutrition profiles
 *
 * Maintain structured nutrition information for grocery products, including serving sizes and nutrient values.
 *
 * Standalone extension foundation for FreshBasket.
 */

export class ProductNutritionProfiles {
    constructor({
        id,
        name,
        description = "",
        active = true
    }) {
        if (!id || !String(id).trim()) {
            throw new TypeError("id is required");
        }

        if (!name || !String(name).trim()) {
            throw new TypeError("name is required");
        }

        this.id = String(id).trim();
        this.name = String(name).trim();
        this.description = String(description);
        this.active = Boolean(active);
        this.createdAt = new Date().toISOString();
    }

    updateDetails({ name, description } = {}) {
        if (name !== undefined) {
            if (!String(name).trim()) {
                throw new TypeError("name must not be empty");
            }
            this.name = String(name).trim();
        }

        if (description !== undefined) {
            this.description = String(description);
        }

        return this;
    }

    setActive(active) {
        this.active = Boolean(active);
        return this;
    }

    toJSON() {
        return {
            id: this.id,
            name: this.name,
            description: this.description,
            active: this.active,
            createdAt: this.createdAt
        };
    }
}

export default ProductNutritionProfiles;
