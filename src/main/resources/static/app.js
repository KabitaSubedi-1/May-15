const state = {
    categories: [],
    products: [],
    selectedCategoryId: "",
    keyword: "",
    page: 0,
    size: 6,
    totalPages: 1,
    totalElements: 0
};

const elements = {
    categoryFilters: document.getElementById("category-filters"),
    featuredContent: document.getElementById("featured-content"),
    nextPage: document.getElementById("next-page"),
    pageIndicator: document.getElementById("page-indicator"),
    prevPage: document.getElementById("prev-page"),
    productGrid: document.getElementById("product-grid"),
    resultsSummary: document.getElementById("results-summary"),
    searchForm: document.getElementById("search-form"),
    searchInput: document.getElementById("search-input"),
    statCategories: document.getElementById("stat-categories"),
    statProducts: document.getElementById("stat-products"),
    statusBanner: document.getElementById("status-banner"),
    template: document.getElementById("product-card-template")
};

document.addEventListener("DOMContentLoaded", () => {
    bindEvents();
    initializeStorefront();
});

function bindEvents() {
    elements.searchForm.addEventListener("submit", (event) => {
        event.preventDefault();
        state.keyword = elements.searchInput.value.trim();
        state.page = 0;
        loadProducts();
    });

    elements.prevPage.addEventListener("click", () => {
        if (state.page > 0) {
            state.page -= 1;
            loadProducts();
        }
    });

    elements.nextPage.addEventListener("click", () => {
        if (state.page + 1 < state.totalPages) {
            state.page += 1;
            loadProducts();
        }
    });

    elements.categoryFilters.addEventListener("click", (event) => {
        const button = event.target.closest("[data-category]");

        if (!button) {
            return;
        }

        state.selectedCategoryId = button.dataset.category;
        state.page = 0;
        syncActiveCategory();
        loadProducts();
    });
}

async function initializeStorefront() {
    try {
        clearStatus();
        await loadCategories();
        await loadProducts();
    } catch (error) {
        showStatus(error.message || "Unable to load storefront data.");
    }
}

async function loadCategories() {
    const response = await fetch("/api/categories");
    const payload = await parseJson(response, "Unable to fetch categories.");

    state.categories = Array.isArray(payload.data) ? payload.data : [];
    elements.statCategories.textContent = String(state.categories.length);
    renderCategoryFilters();
}

async function loadProducts() {
    try {
        clearStatus();
        elements.resultsSummary.textContent = "Loading catalog...";

        const params = new URLSearchParams({
            page: String(state.page),
            size: String(state.size),
            sortBy: "id",
            sortDir: "asc"
        });

        if (state.keyword) {
            params.set("keyword", state.keyword);
        }

        if (state.selectedCategoryId) {
            params.set("categoryId", state.selectedCategoryId);
        }

        const response = await fetch(`/api/products?${params.toString()}`);
        const payload = await parseJson(response, "Unable to fetch products.");
        const pageData = payload.data || {};

        state.products = Array.isArray(pageData.content) ? pageData.content : [];
        state.totalPages = Math.max(pageData.totalPages || 1, 1);
        state.totalElements = pageData.totalElements || 0;

        elements.statProducts.textContent = String(state.totalElements);
        renderProducts();
        renderPagination();
        renderSummary();

        if (state.products.length > 0) {
            renderFeaturedProduct(state.products[0]);
        } else {
            renderEmptyFeatured();
        }
    } catch (error) {
        state.products = [];
        renderProducts();
        renderEmptyFeatured();
        renderPagination();
        showStatus(error.message || "Unable to load products.");
    }
}

function renderCategoryFilters() {
    const chips = [
        `<button class="chip ${state.selectedCategoryId === "" ? "active" : ""}" data-category="">All products</button>`
    ];

    state.categories.forEach((category) => {
        const active = String(category.id) === state.selectedCategoryId ? "active" : "";
        chips.push(
            `<button class="chip ${active}" data-category="${category.id}">${escapeHtml(category.name)} (${category.productCount})</button>`
        );
    });

    elements.categoryFilters.innerHTML = chips.join("");
}

function renderProducts() {
    elements.productGrid.innerHTML = "";

    if (state.products.length === 0) {
        elements.productGrid.innerHTML = `
            <article class="mini-panel">
                <p class="section-label">No products</p>
                <h3>No matching products found.</h3>
                <p class="featured-description">Try another keyword or switch to a different category.</p>
            </article>
        `;
        return;
    }

    const fragment = document.createDocumentFragment();

    state.products.forEach((product) => {
        const node = elements.template.content.firstElementChild.cloneNode(true);
        const media = node.querySelector(".product-media");

        if (product.imageUrl) {
            media.style.backgroundImage = `linear-gradient(135deg, rgba(203, 95, 45, 0.14), rgba(69, 118, 103, 0.22)), url("${product.imageUrl}")`;
        }

        node.querySelector(".product-category").textContent = product.categoryName || "Uncategorized";
        node.querySelector(".product-sku").textContent = product.sku || "No SKU";
        node.querySelector(".product-name").textContent = product.name;
        node.querySelector(".product-description").textContent =
            product.description || "No description available for this product.";
        node.querySelector(".product-price").textContent = formatPrice(product.price);
        node.querySelector(".ghost-button").addEventListener("click", () => renderFeaturedProduct(product));
        node.addEventListener("click", () => renderFeaturedProduct(product));

        fragment.appendChild(node);
    });

    elements.productGrid.appendChild(fragment);
}

function renderFeaturedProduct(product) {
    const mediaStyle = product.imageUrl
        ? `style="background-image: linear-gradient(135deg, rgba(203, 95, 45, 0.12), rgba(69, 118, 103, 0.22)), url('${escapeAttribute(product.imageUrl)}')"`
        : "";

    elements.featuredContent.innerHTML = `
        <div class="featured-details">
            <div class="featured-card-media" ${mediaStyle}></div>
            <div class="featured-top">
                <div>
                    <p class="section-label">${escapeHtml(product.categoryName || "Product")}</p>
                    <h3>${escapeHtml(product.name)}</h3>
                </div>
                <span class="price-tag">${formatPrice(product.price)}</span>
            </div>
            <p class="featured-description">${escapeHtml(product.description || "No description available.")}</p>
            <span class="stock-tag">${product.stockQuantity} in stock</span>
        </div>
    `;
}

function renderEmptyFeatured() {
    elements.featuredContent.className = "featured-empty";
    elements.featuredContent.textContent = "No product is selected right now.";
}

function renderPagination() {
    elements.pageIndicator.textContent = `Page ${state.page + 1} of ${state.totalPages}`;
    elements.prevPage.disabled = state.page === 0;
    elements.nextPage.disabled = state.page + 1 >= state.totalPages;
}

function renderSummary() {
    const category = state.categories.find((item) => String(item.id) === state.selectedCategoryId);
    const categoryLabel = category ? category.name : "All categories";
    const searchLabel = state.keyword ? `, keyword "${state.keyword}"` : "";

    elements.resultsSummary.textContent =
        `${state.totalElements} results in ${categoryLabel}${searchLabel}`;
}

function syncActiveCategory() {
    [...elements.categoryFilters.querySelectorAll("[data-category]")].forEach((button) => {
        button.classList.toggle("active", button.dataset.category === state.selectedCategoryId);
    });
}

function showStatus(message) {
    elements.statusBanner.hidden = false;
    elements.statusBanner.textContent = message;
}

function clearStatus() {
    elements.statusBanner.hidden = true;
    elements.statusBanner.textContent = "";
}

async function parseJson(response, fallbackMessage) {
    const payload = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(payload?.message || fallbackMessage);
    }

    return payload;
}

function formatPrice(value) {
    const amount = Number(value || 0);

    return new Intl.NumberFormat("en-US", {
        style: "currency",
        currency: "USD"
    }).format(amount);
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

function escapeAttribute(value) {
    return String(value).replaceAll("'", "\\'");
}
