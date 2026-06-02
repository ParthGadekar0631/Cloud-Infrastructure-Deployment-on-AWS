const tasksElement = document.querySelector("#tasks");
const healthElement = document.querySelector("#health");
const form = document.querySelector("#task-form");
const refreshButton = document.querySelector("#refresh");

async function checkHealth() {
    try {
        const response = await fetch("/api/health");
        const payload = await response.json();
        healthElement.textContent = `${payload.status} - DB ${payload.database.connected ? "connected" : "offline"}`;
        healthElement.classList.toggle("down", payload.status !== "UP");
    } catch (error) {
        healthElement.textContent = "API unavailable";
        healthElement.classList.add("down");
    }
}

async function loadTasks() {
    tasksElement.innerHTML = "<p>Loading tasks...</p>";
    const response = await fetch("/api/tasks");
    const tasks = await response.json();
    if (!tasks.length) {
        tasksElement.innerHTML = "<p>No deployment tasks yet.</p>";
        return;
    }

    tasksElement.innerHTML = tasks.map(task => `
        <article class="task">
            <h3>${escapeHtml(task.title)}</h3>
            <p>${escapeHtml(task.description)}</p>
            <div class="meta">
                <span class="pill">${escapeHtml(task.environment)}</span>
                <span class="pill">${escapeHtml(task.status)}</span>
                <span class="pill">${escapeHtml(task.priority)}</span>
                <span class="pill">${escapeHtml(task.owner)}</span>
            </div>
            <button class="delete" type="button" data-id="${task.id}">Delete</button>
        </article>
    `).join("");
}

form.addEventListener("submit", async event => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(form).entries());
    const response = await fetch("/api/tasks", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
    });

    if (!response.ok) {
        const error = await response.json();
        alert(error.message || "Task creation failed");
        return;
    }

    form.reset();
    await loadTasks();
});

tasksElement.addEventListener("click", async event => {
    if (!event.target.matches("button[data-id]")) {
        return;
    }
    await fetch(`/api/tasks/${event.target.dataset.id}`, { method: "DELETE" });
    await loadTasks();
});

refreshButton.addEventListener("click", loadTasks);

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#039;");
}

checkHealth();
loadTasks();
