"use strict";

/* ==========================================================
   Ortaq kod: hem index.html (tasks), hem users.html bunu istifade edir.
   Backend eyni origin-dedir (localhost:8080) -> CORS lazim deyil.
   ========================================================== */

const API_BASE = "/v1";

const $ = (selector) => document.querySelector(selector);

/* ----------------------------------------------------------
   DOM helper: element yaradir. String-ler text node olur,
   buna gore serverden gelen data HTML kimi icra olunmur (XSS-den qorunma).
   ---------------------------------------------------------- */
function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (key === "dataset") Object.assign(node.dataset, value);
    else if (key === "class") node.className = value;
    else if (value === true) node.setAttribute(key, "");
    else if (value !== false && value != null) node.setAttribute(key, value);
  }
  node.append(...children);
  return node;
}

/* ----------------------------------------------------------
   API layer: fetch + async/await + error handling
   ---------------------------------------------------------- */
class ApiError extends Error {
  constructor(status, body) {
    super((body && body.message) || `Request failed (status ${status})`);
    this.status = status;
    this.errors = (body && body.errors) || null; // 400 validation: { field: message }
  }
}

async function api(path, { method = "GET", body, params } = {}) {
  const url = new URL(API_BASE + path, window.location.origin);
  if (params) {
    for (const [key, value] of Object.entries(params)) {
      if (value !== "" && value != null) url.searchParams.set(key, value);
    }
  }

  const options = { method, headers: { Accept: "application/json" } };
  if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(url, options);
  } catch {
    // server isleyir? internet var? -> fetch ozu reject edir
    throw new ApiError(0, { message: "Cannot reach the server. Is the Spring Boot app running?" });
  }

  // POST/PATCH/PUT/DELETE controller-leri void-dir -> body bos gelir, buna gore evvelce text oxuyuruq
  const text = await response.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = null; }
  }

  if (!response.ok) throw new ApiError(response.status, data);
  return data;
}

/* ----------------------------------------------------------
   Toast notifications
   ---------------------------------------------------------- */
function toast(message, kind = "info") {
  const node = el("div", { class: `toast ${kind}`, role: kind === "error" ? "alert" : "status" }, message);
  node.addEventListener("click", () => node.remove());
  $("#toasts").append(node);
  setTimeout(() => node.remove(), 5000);
}

function showError(error) {
  toast(error.message, "error");
}

/* ----------------------------------------------------------
   Form errors (task, user ve password formalari ucun eyni)
   ---------------------------------------------------------- */
function clearErrors(formEl) {
  const banner = formEl.querySelector(".banner");
  banner.hidden = true;
  banner.textContent = "";
  formEl.querySelectorAll("[data-error-for]").forEach((p) => (p.textContent = ""));
  formEl.querySelectorAll("[aria-invalid]").forEach((input) => input.removeAttribute("aria-invalid"));
}

function setFieldError(formEl, name, message) {
  const target = formEl.querySelector(`[data-error-for="${CSS.escape(name)}"]`);
  const input = formEl.elements[name];
  if (!target || !input) return false;
  target.textContent = message;
  input.setAttribute("aria-invalid", "true");
  return true;
}

function showFormError(formEl, message) {
  const banner = formEl.querySelector(".banner");
  banner.textContent = message;
  banner.hidden = false;
}

// 400 + errors Map-i: { fieldName: message } -> her input-un altinda goster.
// 400 (errors olmadan), 404, 409, 422 ve s. -> message formun yuxarisinda.
function applyServerError(formEl, error) {
  if (error.status === 400 && error.errors) {
    const unmatched = [];
    for (const [field, message] of Object.entries(error.errors)) {
      if (!setFieldError(formEl, field, message)) unmatched.push(`${field}: ${message}`);
    }
    if (unmatched.length) showFormError(formEl, unmatched.join("; "));
    return;
  }
  showFormError(formEl, error.message);
}

/* ----------------------------------------------------------
   List page helpers (loading + pagination)
   ---------------------------------------------------------- */
function setLoading(isLoading) {
  $("#list-card").setAttribute("aria-busy", String(isLoading));
}

// pageNumber, pageSize, hasNext, totalPages, totalElements
function renderPagination(page, singular, plural) {
  const totalPages = Math.max(page.totalPages, 1);
  const noun = page.totalElements === 1 ? singular : plural;
  $("#page-info").textContent =
    `Page ${page.pageNumber + 1} of ${totalPages}, ${page.totalElements} ${noun}`;
  $("#prev-btn").disabled = page.pageNumber === 0;
  $("#next-btn").disabled = !page.hasNext;
}
