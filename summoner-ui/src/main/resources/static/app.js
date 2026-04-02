const grid = document.getElementById("grid");
const loading = document.getElementById("loading");
const alertEl = document.getElementById("alert");
const lastPurchase = document.getElementById("lastPurchase");
const summonerInput = document.getElementById("summonerId");
const refreshBtn = document.getElementById("refreshBtn");

function showAlert(kind, message) {
  alertEl.classList.remove("alert--hidden", "alert--err", "alert--ok");
  alertEl.classList.add(kind === "err" ? "alert--err" : "alert--ok");
  alertEl.textContent = message;
}

function hideAlert() {
  alertEl.classList.add("alert--hidden");
}

async function api(path, options = {}) {
  const res = await fetch(path, {
    ...options,
    headers: {
      Accept: "application/json",
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });
  const text = await res.text();
  let data;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }
  if (!res.ok) {
    const msg =
      typeof data === "object" && data?.error
        ? data.error
        : typeof data === "string"
          ? data
          : res.statusText;
    throw new Error(msg || `HTTP ${res.status}`);
  }
  return data;
}

async function fetchStock(itemId) {
  try {
    const v = await api(`/api/stock/check?itemId=${itemId}`);
    return v === true;
  } catch {
    return null;
  }
}

function stockPill(available) {
  if (available === true) {
    return '<span class="stock-pill stock-pill--yes">● In stock</span>';
  }
  if (available === false) {
    return '<span class="stock-pill stock-pill--no">● Out of stock</span>';
  }
  return '<span class="stock-pill stock-pill--unk">● Stock unknown</span>';
}

function renderCard(item, stockOk) {
  const wrap = document.createElement("div");
  wrap.className = "card";
  wrap.innerHTML = `
    <h3 class="card__name"></h3>
    <p class="card__meta"></p>
    <div class="card__gold"></div>
    <p class="card__stats"></p>
    <div class="stock-slot"></div>
    <button type="button" class="btn btn--buy" data-item-id="${item.id}">Checkout</button>
  `;
  wrap.querySelector(".card__name").textContent = item.name;
  wrap.querySelector(".card__meta").textContent = item.category ?? "—";
  wrap.querySelector(".card__gold").textContent = `${item.goldCost ?? item.gold_cost ?? 0} gold`;
  wrap.querySelector(".card__stats").textContent = item.stats ?? "";
  wrap.querySelector(".stock-slot").innerHTML = stockPill(stockOk);

  const btn = wrap.querySelector(".btn--buy");
  btn.addEventListener("click", () => doPurchase(item.id, btn));
  return wrap;
}

async function doPurchase(itemId, btn) {
  hideAlert();
  const summonerId = parseInt(summonerInput.value, 10);
  if (!Number.isFinite(summonerId) || summonerId < 1) {
    showAlert("err", "Enter a valid Summoner ID (positive number).");
    return;
  }
  btn.disabled = true;
  try {
    const body = JSON.stringify({ summonerId, itemId });
    const res = await fetch("/api/purchases", {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body,
    });
    const text = await res.text();
    let data;
    try {
      data = text ? JSON.parse(text) : null;
    } catch {
      data = text;
    }
    if (!res.ok) {
      const msg =
        typeof data === "object" && data?.error
          ? data.error
          : typeof data === "string"
            ? data
            : res.statusText;
      throw new Error(msg || `HTTP ${res.status}`);
    }
    lastPurchase.textContent = JSON.stringify(data, null, 2);
    showAlert("ok", `Legendary! Purchase recorded — ${data.itemName ?? "item"} for summoner ${data.summonerId}. Check herald logs for the announcement.`);
    await loadCatalog();
  } catch (e) {
    showAlert("err", e.message || String(e));
    lastPurchase.textContent = `—\n(error: ${e.message})`;
  } finally {
    btn.disabled = false;
  }
}

async function loadCatalog() {
  hideAlert();
  loading.classList.remove("loading--hidden");
  grid.classList.add("grid--hidden");
  grid.replaceChildren();

  try {
    const items = await api("/api/items");
    if (!Array.isArray(items) || items.length === 0) {
      showAlert("err", "Catalog empty or invalid response from item-service.");
      loading.textContent = "No items returned.";
      return;
    }

    const withStock = await Promise.all(
      items.map(async (item) => ({
        item,
        stock: await fetchStock(item.id),
      })),
    );

    for (const { item, stock } of withStock) {
      grid.appendChild(renderCard(item, stock));
    }

    loading.classList.add("loading--hidden");
    grid.classList.remove("grid--hidden");
  } catch (e) {
    loading.textContent = "";
    showAlert("err", e.message || String(e));
  }
}

refreshBtn.addEventListener("click", () => {
  loading.textContent = "Loading the Rift shop…";
  loadCatalog();
});

loadCatalog();
