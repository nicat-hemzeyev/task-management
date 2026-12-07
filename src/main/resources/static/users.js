"use strict";

/* ==========================================================
   Users page
   Endpoint-ler: GET/POST /v1/users, GET/PUT/DELETE /v1/users/{id},
                 PATCH /v1/users/password/{id}
   Ortaq helper-ler (api, el, toast ...) common.js-dedir
   ========================================================== */

const state = {
  pageNumber: 0,
  pageSize: 10,
  totalElements: 0,
  editingId: null, // null = create mode, number = edit mode
  passwordUserId: null,
};

/* ----------------------------------------------------------
   User list
   ---------------------------------------------------------- */
async function loadUsers() {
  setLoading(true);
  try {
    const page = await api("/users", {
      params: { pageNumber: state.pageNumber, pageSize: state.pageSize },
    });

    // Son sehifedeki son user silinibse, bir evvelki sehifeye qayit
    if (page.content.length === 0 && page.pageNumber > 0) {
      state.pageNumber = Math.max(0, page.totalPages - 1);
      return await loadUsers();
    }

    // List response-da yalniz id ve username var (UserSummaryResponse).
    // Email ve ad ucun her user-in detalini GET /v1/users/{id} ile paralel alirig.
    const details = await Promise.all(
      page.content.map((user) => api(`/users/${user.id}`).catch(() => null))
    );

    state.totalElements = page.totalElements;
    renderUsers(page.content, details);
    renderPagination(page, "user", "users");
  } catch (error) {
    showError(error);
    renderLoadError(error.message);
  } finally {
    setLoading(false);
  }
}

function renderUsers(users, details) {
  $("#user-body").replaceChildren(...users.map((user, i) => userRow(user, details[i])));

  const isEmpty = users.length === 0;
  $("#user-table").hidden = isEmpty;
  const empty = $("#empty");
  empty.hidden = !isEmpty;
  if (isEmpty) empty.textContent = "No users yet. Use New user to create the first one.";
}

function renderLoadError(message) {
  $("#user-table").hidden = true;
  const empty = $("#empty");
  empty.hidden = false;
  empty.textContent = `Could not load users. ${message}`;
  $("#page-info").textContent = "";
  $("#prev-btn").disabled = true;
  $("#next-btn").disabled = true;
}

function userRow(user, detail) {
  const fullName = detail ? [detail.firstName, detail.lastName].filter(Boolean).join(" ") : "";

  const editBtn = el("button", { type: "button", class: "btn btn-small" }, "Edit");
  editBtn.addEventListener("click", () => openEdit(user.id));

  const passwordBtn = el("button", { type: "button", class: "btn btn-small" }, "Password");
  passwordBtn.addEventListener("click", () => openPasswordDialog(user));

  const deleteBtn = el("button", { type: "button", class: "btn btn-small btn-danger" }, "Delete");
  deleteBtn.addEventListener("click", () => deleteUser(user));

  return el(
    "tr",
    {},
    el("td", { class: "cell-title", dataset: { label: "Username" } }, user.username),
    el("td", { class: "cell-muted", dataset: { label: "Email" } }, detail?.email || "-"),
    el("td", { class: "cell-muted", dataset: { label: "Name" } }, fullName || "-"),
    el("td", { class: "cell-actions" }, editBtn, passwordBtn, deleteBtn)
  );
}

/* ----------------------------------------------------------
   Delete: DELETE /v1/users/{id}
   ---------------------------------------------------------- */
async function deleteUser(user) {
  if (!window.confirm(`Delete user "${user.username}"?`)) return;
  try {
    await api(`/users/${user.id}`, { method: "DELETE" });
    toast("User deleted", "success");
    await loadUsers();
  } catch (error) {
    showError(error);
    if (error.status === 404 || error.status === 409) await loadUsers();
  }
}

/* ----------------------------------------------------------
   Create / Edit dialog
   POST /v1/users      { username, email, password }
   PUT  /v1/users/{id} { username, email, firstName, lastName }
   ---------------------------------------------------------- */
const userDialog = $("#user-dialog");
const userForm = $("#user-form");

function openUserDialog(user) {
  const isEdit = user != null;
  state.editingId = isEdit ? user.id : null;

  clearErrors(userForm);
  userForm.reset();
  $("#user-dialog-title").textContent = isEdit ? "Edit user" : "New user";
  $("#user-submit-btn").textContent = isEdit ? "Save changes" : "Create user";

  // password yalniz create zamani (edit-de ayrica "Password" dialog-u var)
  $("#create-only").hidden = isEdit;
  $("#edit-only").hidden = !isEdit;

  if (isEdit) {
    userForm.elements.username.value = user.username ?? "";
    userForm.elements.email.value = user.email ?? "";
    userForm.elements.firstName.value = user.firstName ?? "";
    userForm.elements.lastName.value = user.lastName ?? "";
  }

  userDialog.showModal();
  userForm.elements.username.focus();
}

async function openEdit(id) {
  try {
    const user = await api(`/users/${id}`);
    openUserDialog(user);
  } catch (error) {
    showError(error);
    if (error.status === 404) await loadUsers();
  }
}

userForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearErrors(userForm);

  const isCreate = state.editingId === null;
  const payload = {
    username: userForm.elements.username.value.trim(),
    email: userForm.elements.email.value.trim(),
  };
  if (isCreate) {
    payload.password = userForm.elements.password.value; // password-u trim etmirik
  } else {
    // Backend updateEntity-de firstName/lastName uzerinde trim() cagirir:
    // null gonderilse NullPointerException (500) olar -> hemise string gonderirik
    payload.firstName = userForm.elements.firstName.value.trim();
    payload.lastName = userForm.elements.lastName.value.trim();
  }

  const submitBtn = $("#user-submit-btn");
  submitBtn.disabled = true;
  try {
    if (isCreate) {
      await api("/users", { method: "POST", body: payload });
    } else {
      await api(`/users/${state.editingId}`, { method: "PUT", body: payload });
    }
    userDialog.close();
    toast(isCreate ? "User created" : "User updated", "success");
    // Yeni user siyahinin sonuna duser -> o sehifeye kec ki, gorunsun
    if (isCreate) state.pageNumber = Math.floor(state.totalElements / state.pageSize);
    await loadUsers();
  } catch (error) {
    applyServerError(userForm, error); // 400: errors Map-i, 409/404 ve s.: message
    if (error.status === 404) loadUsers();
  } finally {
    submitBtn.disabled = false;
  }
});

/* ----------------------------------------------------------
   Change password: PATCH /v1/users/password/{id}
   { oldPassword, newPassword, confirmPassword }
   ---------------------------------------------------------- */
const passwordDialog = $("#password-dialog");
const passwordForm = $("#password-form");

function openPasswordDialog(user) {
  state.passwordUserId = user.id;
  clearErrors(passwordForm);
  passwordForm.reset();
  $("#password-dialog-title").textContent = `Change password for ${user.username}`;
  passwordDialog.showModal();
  passwordForm.elements.oldPassword.focus();
}

passwordForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearErrors(passwordForm);

  const payload = {
    oldPassword: passwordForm.elements.oldPassword.value,
    newPassword: passwordForm.elements.newPassword.value,
    confirmPassword: passwordForm.elements.confirmPassword.value,
  };

  const submitBtn = $("#password-submit-btn");
  submitBtn.disabled = true;
  try {
    await api(`/users/password/${state.passwordUserId}`, { method: "PATCH", body: payload });
    passwordDialog.close();
    toast("Password changed", "success");
  } catch (error) {
    // 400 errors Map-i hər input-un altinda, "old password is incorrect" kimi mesajlar yuxarida
    applyServerError(passwordForm, error);
    if (error.status === 404) loadUsers();
  } finally {
    submitBtn.disabled = false;
  }
});

/* ----------------------------------------------------------
   Events
   ---------------------------------------------------------- */
$("#new-user-btn").addEventListener("click", () => openUserDialog(null));
$("#user-cancel-btn").addEventListener("click", () => userDialog.close());
$("#password-cancel-btn").addEventListener("click", () => passwordDialog.close());

$("#page-size").addEventListener("change", (e) => {
  state.pageSize = Number(e.target.value);
  state.pageNumber = 0;
  loadUsers();
});

$("#prev-btn").addEventListener("click", () => {
  if (state.pageNumber > 0) {
    state.pageNumber -= 1;
    loadUsers();
  }
});

$("#next-btn").addEventListener("click", () => {
  state.pageNumber += 1;
  loadUsers();
});

// Ilk acilis
loadUsers();
