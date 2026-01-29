const api = {
  users: "/api/users",
  tasks: "/api/tasks"
};

const logEl = document.getElementById("log");
const usersTable = document.getElementById("usersTable");
const tasksTable = document.getElementById("tasksTable");

const userForm = document.getElementById("userForm");
const userId = document.getElementById("userId");
const userName = document.getElementById("userName");
const userEmail = document.getElementById("userEmail");
const userRole = document.getElementById("userRole");
const userSubmit = document.getElementById("userSubmit");
const userCancel = document.getElementById("userCancel");
const refreshUsers = document.getElementById("refreshUsers");

const taskForm = document.getElementById("taskForm");
const taskId = document.getElementById("taskId");
const taskTitle = document.getElementById("taskTitle");
const taskDescription = document.getElementById("taskDescription");
const taskStatus = document.getElementById("taskStatus");
const taskDeadline = document.getElementById("taskDeadline");
const taskAssignedUserId = document.getElementById("taskAssignedUserId");
const taskSubmit = document.getElementById("taskSubmit");
const taskCancel = document.getElementById("taskCancel");
const refreshTasks = document.getElementById("refreshTasks");

function log(message) {
  const timestamp = new Date().toLocaleTimeString();
  logEl.textContent = `[${timestamp}] ${message}\n` + logEl.textContent;
}

async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || res.statusText);
  }
  if (res.status === 204) return null;
  return res.json();
}

function resetUserForm() {
  userId.value = "";
  userName.value = "";
  userEmail.value = "";
  userRole.value = "LEADER";
  userSubmit.textContent = "Create User";
}

function resetTaskForm() {
  taskId.value = "";
  taskTitle.value = "";
  taskDescription.value = "";
  taskStatus.value = "TODO";
  taskDeadline.value = "";
  taskAssignedUserId.value = "";
  taskSubmit.textContent = "Create Task";
}

function renderUsers(users) {
  usersTable.innerHTML = "";
  users.forEach((user) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${user.id}</td>
      <td>${user.name}</td>
      <td>${user.email}</td>
      <td>${user.role}</td>
      <td class="actions">
        <button data-action="edit" data-id="${user.id}">Edit</button>
        <button data-action="delete" data-id="${user.id}" class="ghost">Delete</button>
      </td>
    `;
    usersTable.appendChild(row);
  });
}

function renderTasks(tasks) {
  tasksTable.innerHTML = "";
  tasks.forEach((task) => {
    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${task.id}</td>
      <td>${task.title}</td>
      <td>${task.status}</td>
      <td>${task.deadline ?? "-"}</td>
      <td>${task.assignedUserId}</td>
      <td class="actions">
        <button data-action="edit" data-id="${task.id}">Edit</button>
        <button data-action="delete" data-id="${task.id}" class="ghost">Delete</button>
      </td>
    `;
    tasksTable.appendChild(row);
  });
}

async function loadUsers() {
  const users = await request(api.users);
  renderUsers(users);
}

async function loadTasks() {
  const tasks = await request(api.tasks);
  renderTasks(tasks);
}

usersTable.addEventListener("click", async (event) => {
  const button = event.target.closest("button");
  if (!button) return;
  const id = button.dataset.id;
  const action = button.dataset.action;
  if (action === "edit") {
    const user = await request(`${api.users}/${id}`);
    userId.value = user.id;
    userName.value = user.name;
    userEmail.value = user.email;
    userRole.value = user.role;
    userSubmit.textContent = "Update User";
  } else if (action === "delete") {
    await request(`${api.users}/${id}`, { method: "DELETE" });
    log(`Deleted user ${id}`);
    await loadUsers();
  }
});

tasksTable.addEventListener("click", async (event) => {
  const button = event.target.closest("button");
  if (!button) return;
  const id = button.dataset.id;
  const action = button.dataset.action;
  if (action === "edit") {
    const task = await request(`${api.tasks}/${id}`);
    taskId.value = task.id;
    taskTitle.value = task.title;
    taskDescription.value = task.description ?? "";
    taskStatus.value = task.status ?? "TODO";
    taskDeadline.value = task.deadline ?? "";
    taskAssignedUserId.value = task.assignedUserId;
    taskSubmit.textContent = "Update Task";
  } else if (action === "delete") {
    await request(`${api.tasks}/${id}`, { method: "DELETE" });
    log(`Deleted task ${id}`);
    await loadTasks();
  }
});

userForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const payload = {
    name: userName.value.trim(),
    email: userEmail.value.trim(),
    role: userRole.value
  };
  if (!payload.name || !payload.email) return;

  if (userId.value) {
    const user = await request(`${api.users}/${userId.value}`, {
      method: "PUT",
      body: JSON.stringify(payload)
    });
    log(`Updated user ${user.id}`);
  } else {
    const user = await request(api.users, {
      method: "POST",
      body: JSON.stringify(payload)
    });
    log(`Created user ${user.id}`);
  }
  resetUserForm();
  await loadUsers();
});

taskForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const payload = {
    title: taskTitle.value.trim(),
    description: taskDescription.value.trim() || null,
    status: taskStatus.value || "TODO",
    deadline: taskDeadline.value || null,
    assignedUserId: Number(taskAssignedUserId.value)
  };
  if (!payload.title || !payload.assignedUserId) return;

  if (taskId.value) {
    const task = await request(`${api.tasks}/${taskId.value}`, {
      method: "PUT",
      body: JSON.stringify(payload)
    });
    log(`Updated task ${task.id}`);
  } else {
    const task = await request(api.tasks, {
      method: "POST",
      body: JSON.stringify(payload)
    });
    log(`Created task ${task.id}`);
  }
  resetTaskForm();
  await loadTasks();
});

userCancel.addEventListener("click", resetUserForm);
taskCancel.addEventListener("click", resetTaskForm);
refreshUsers.addEventListener("click", loadUsers);
refreshTasks.addEventListener("click", loadTasks);
document.getElementById("clearLog").addEventListener("click", () => {
  logEl.textContent = "";
});

async function init() {
  try {
    await Promise.all([loadUsers(), loadTasks()]);
    log("Dashboard ready");
  } catch (error) {
    log(`Init error: ${error.message}`);
  }
}

init();
