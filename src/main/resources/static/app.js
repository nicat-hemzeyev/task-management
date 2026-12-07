"use strict";

/* ==========================================================
   Task Management frontend
   Ortaq helper-ler (api, el, toast ...) common.js-dedir
   ========================================================== */

const STATUS_LABELS = { TODO: "To do", IN_PROGRESS: "In progress", DONE: "Done" };
const PRIORITY_LABELS = { LOW: "Low", MEDIUM: "Medium", HIGH: "High" };

// Cari veziyyet (state): hansi sehifedeyik, filterler, user siyahisi, edit olunan task
const state = {
  pageNumber: 0,
  pageSize: 10,
  status: "",
  priority: "",
  users: [],
  editingId: null, // null = create mode, number = edit mode
};

/* ----------------------------------------------------------
   Task list
   ---------------------------------------------------------- */
async function loadTasks() {
  setLoading(true);
  try {
    const page = await api("/task", {
      params: {
        pageNumber: state.pageNumber,
        pageSize: state.pageSize,
        status: state.status,
        priority: state.priority,
      },
    });

    // Son sehifedeki son task silinibse, bir evvelki sehifeye qayit
    if (page.content.length === 0 && page.pageNumber > 0) {
      state.pageNumber = Math.max(0, page.totalPages - 1);
      return await loadTasks();
    }

    renderTasks(page.content);
    renderPagination(page, "task", "tasks");
  } catch (error) {
    showError(error);
    renderLoadError(error.message);
  } finally {
    setLoading(false);
  }
}

function renderTasks(tasks) {
  const body = $("#task-body");
  body.replaceChildren(...tasks.map(taskRow));

  const isEmpty = tasks.length === 0;
  $("#task-table").hidden = isEmpty;
  const empty = $("#empty");
  empty.hidden = !isEmpty;
  if (isEmpty) {
    empty.textContent = state.status || state.priority
      ? "No tasks match these filters."
      : "No tasks yet. Use New task to create the first one.";
  }
}

function renderLoadError(message) {
  $("#task-table").hidden = true;
  const empty = $("#empty");
  empty.hidden = false;
  empty.textContent = `Could not load tasks. ${message}`;
  $("#page-info").textContent = "";
  $("#prev-btn").disabled = true;
  $("#next-btn").disabled = true;
}

function taskRow(task) {
  const statusSelect = el(
    "select",
    {
      class: "status-select",
      "aria-label": `Status of ${task.title}`,
      dataset: { status: task.taskStatus },
    },
    ...Object.entries(STATUS_LABELS).map(([value, label]) =>
      el("option", { value, selected: value === task.taskStatus }, label)
    )
  );
  statusSelect.addEventListener("change", () =>
    changeStatus(task.id, statusSelect, task.taskStatus)
  );

  const editBtn = el("button", { type: "button", class: "btn btn-small" }, "Edit");
  editBtn.addEventListener("click", () => openEdit(task.id));

  const deleteBtn = el("button", { type: "button", class: "btn btn-small btn-danger" }, "Delete");
  deleteBtn.addEventListener("click", () => deleteTask(task));

  return el(
    "tr",
    { dataset: { priority: task.taskPriority } },
    el("td", { class: "cell-title", dataset: { label: "Title" } }, task.title),
    el("td", { dataset: { label: "Status" } }, statusSelect),
    el(
      "td",
      { dataset: { label: "Priority" } },
      el("span", { class: "priority" }, PRIORITY_LABELS[task.taskPriority] ?? String(task.taskPriority))
    ),
    el("td", { dataset: { label: "Weight" } }, task.taskWeight != null ? String(task.taskWeight) : "-"),
    el("td", { dataset: { label: "Assignee" } }, task.assignee ? task.assignee.username : "-"),
    el("td", { class: "cell-actions" }, editBtn, deleteBtn)
  );
}

/* ----------------------------------------------------------
   Status change: PATCH /v1/task/taskStatus/{id}
   ---------------------------------------------------------- */
async function changeStatus(id, select, previousStatus) {
  select.disabled = true;
  try {
    await api(`/task/taskStatus/${id}`, { method: "PATCH", body: { taskStatus: select.value } });
    toast("Status updated", "success");
    await loadTasks();
  } catch (error) {
    select.value = previousStatus; // deyisiklik alinmadi -> kohne deyere qaytar
    showError(error);              // meselen 422: DONE task deyisdirile bilmez
  } finally {
    select.disabled = false;
  }
}

/* ----------------------------------------------------------
   Delete: DELETE /v1/task/{id}
   ---------------------------------------------------------- */
async function deleteTask(task) {
  if (!window.confirm(`Delete "${task.title}"?`)) return;
  try {
    await api(`/task/${task.id}`, { method: "DELETE" });
    toast("Task deleted", "success");
    await loadTasks();
  } catch (error) {
    showError(error);
    if (error.status === 404 || error.status === 409) await loadTasks();
  }
}

/* ----------------------------------------------------------
   Create / Edit dialog
   ---------------------------------------------------------- */
const dialog = $("#task-dialog");
const form = $("#task-form");

function fillUserSelects() {
  for (const select of [form.elements.createdBy, form.elements.assigneeId]) {
    const current = select.value;
    select.replaceChildren(
      el("option", { value: "" }, "Select user"),
      ...state.users.map((user) => el("option", { value: String(user.id) }, user.username))
    );
    select.value = current;
  }
}

async function loadUsers() {
  try {
    const page = await api("/users", { params: { pageNumber: 0, pageSize: 100 } });
    state.users = page.content;
    fillUserSelects();
  } catch (error) {
    showError(error);
  }
}

function openDialog(task) {
  const isEdit = task != null;
  state.editingId = isEdit ? task.id : null;

  clearErrors(form);
  form.reset();
  $("#dialog-title").textContent = isEdit ? "Edit task" : "New task";
  $("#submit-btn").textContent = isEdit ? "Save changes" : "Create task";

  // createdBy ve assigneeId yalniz create zamani gonderilir (PATCH body-sinde yoxdur)
  const createOnly = $("#create-only");
  createOnly.hidden = isEdit;
  form.elements.createdBy.disabled = isEdit;
  form.elements.assigneeId.disabled = isEdit;

  if (isEdit) {
    form.elements.title.value = task.title ?? "";
    form.elements.description.value = task.description ?? "";
    form.elements.taskPriority.value = task.taskPriority;
    form.elements.taskWeight.value = task.taskWeight ?? "";
  } else if (state.users.length === 0) {
    // User yoxdursa task yaratmaq olmaz -> istifadecini yonlendir
    loadUsers().then(() => {
      if (state.users.length === 0 && dialog.open && state.editingId === null) {
        showFormError(form, "There are no users yet. Close this form and create one on the Users page.");
      }
    });
  }

  dialog.showModal();
  form.elements.title.focus();
}

async function openEdit(id) {
  try {
    // List response-da description yoxdur, ona gore tam task-i GET ile alirig
    const task = await api(`/task/${id}`);
    openDialog(task);
  } catch (error) {
    showError(error);
    if (error.status === 404) await loadTasks();
  }
}

function readForm() {
  const weightRaw = form.elements.taskWeight.value.trim();
  const payload = {
    title: form.elements.title.value.trim(),
    description: form.elements.description.value.trim(),
    taskPriority: form.elements.taskPriority.value || null,
    taskWeight: weightRaw === "" ? null : Number(weightRaw),
  };
  if (state.editingId === null) {
    payload.createdBy = form.elements.createdBy.value ? Number(form.elements.createdBy.value) : null;
    payload.assigneeId = form.elements.assigneeId.value ? Number(form.elements.assigneeId.value) : null;
  }
  return payload;
}

form.addEventListener("submit", async (event) => {
  event.preventDefault(); // sehifenin reload olmasinin qarsisini al
  clearErrors(form);

  const payload = readForm();
  const isCreate = state.editingId === null;

  // Backend createdBy/assigneeId ucun validation qaytarmir, ona gore burada yoxlayiriq
  if (isCreate) {
    let missing = false;
    if (payload.createdBy === null) { setFieldError(form, "createdBy", "Select a user"); missing = true; }
    if (payload.assigneeId === null) { setFieldError(form, "assigneeId", "Select a user"); missing = true; }
    if (missing) return;
  }

  const submitBtn = $("#submit-btn");
  submitBtn.disabled = true;
  try {
    if (isCreate) {
      await api("/task", { method: "POST", body: payload });
    } else {
      await api(`/task/${state.editingId}`, { method: "PATCH", body: payload });
    }
    dialog.close();
    toast(isCreate ? "Task created" : "Task updated", "success");
    if (isCreate) state.pageNumber = 0;
    await loadTasks();
  } catch (error) {
    handleFormError(error);
  } finally {
    submitBtn.disabled = false;
  }
});

function handleFormError(error) {
  applyServerError(form, error);
  if (error.status === 404) loadTasks(); // task artiq yoxdur, siyahini yenile
}

/* ----------------------------------------------------------
   Events
   ---------------------------------------------------------- */
$("#new-task-btn").addEventListener("click", () => openDialog(null));
$("#cancel-btn").addEventListener("click", () => dialog.close());

$("#filter-status").addEventListener("change", (e) => {
  state.status = e.target.value;
  state.pageNumber = 0;
  loadTasks();
});

$("#filter-priority").addEventListener("change", (e) => {
  state.priority = e.target.value;
  state.pageNumber = 0;
  loadTasks();
});

$("#page-size").addEventListener("change", (e) => {
  state.pageSize = Number(e.target.value);
  state.pageNumber = 0;
  loadTasks();
});

$("#prev-btn").addEventListener("click", () => {
  if (state.pageNumber > 0) {
    state.pageNumber -= 1;
    loadTasks();
  }
});

$("#next-btn").addEventListener("click", () => {
  state.pageNumber += 1;
  loadTasks();
});

// Ilk acilis
loadUsers();
loadTasks();
