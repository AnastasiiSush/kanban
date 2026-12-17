// Address of the backend. Empty string = the same server that served this page.
// If the frontend is hosted elsewhere (e.g. GitHub Pages), put the backend URL here.
const API_BASE = '';

const STATUSES = ['TODO', 'IN_PROGRESS', 'DONE'];
const STATUS_TITLES = { TODO: 'To do', IN_PROGRESS: 'In progress', DONE: 'Done' };

const boardElement = document.getElementById('board');
const errorElement = document.getElementById('error');
const taskForm = document.getElementById('task-form');
const searchForm = document.getElementById('search-form');
const searchInput = document.getElementById('search');

let searchQuery = '';

// ---------- Talking to the API ----------

async function api(path, options = {}) {
    const response = await fetch(API_BASE + path, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
    });
    if (!response.ok) {
        let message = `${response.status} ${response.statusText}`;
        try {
            const problem = await response.json();   // ProblemDetail from Spring
            message = problem.detail || problem.title || message;
        } catch {
            // the body was not JSON: keep the status text
        }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

async function loadBoard() {
    try {
        const board = await api('/api/board');
        let columns = board.columns;

        if (searchQuery) {
            const param = searchQuery.startsWith('#')
                ? 'tag=' + encodeURIComponent(searchQuery.slice(1))
                : 'q=' + encodeURIComponent(searchQuery);
            const found = await api('/api/tasks?' + param);
            columns = {};
            for (const status of STATUSES) {
                columns[status] = found.filter(task => task.status === status);
            }
        }

        document.getElementById('board-name').textContent = board.name;
        document.title = board.name + ' · Kanban';
        renderBoard(columns);
        hideError();
    } catch (error) {
        showError('Could not load the board: ' + error.message);
    }
}

async function createTask(form) {
    const data = new FormData(form);
    const body = {
        title: data.get('title').trim(),
        priority: data.get('priority'),
        deadline: data.get('deadline') || null,
        tags: data.get('tags').split(',').map(tag => tag.trim()).filter(tag => tag !== ''),
    };
    await api('/api/tasks', { method: 'POST', body: JSON.stringify(body) });
}

async function moveTask(id, status) {
    await api(`/api/tasks/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
}

async function deleteTask(id) {
    await api(`/api/tasks/${id}`, { method: 'DELETE' });
}

// Runs an action, shows its error if it fails, and reloads the board.
async function run(action) {
    try {
        await action();
        await loadBoard();
    } catch (error) {
        showError(error.message);
    }
}

// ---------- Drawing ----------

function renderBoard(columns) {
    boardElement.replaceChildren(...STATUSES.map(status => renderColumn(status, columns[status] || [])));
}

function renderColumn(status, tasks) {
    const column = element('section', 'column');
    column.dataset.status = status;

    const header = element('h2');
    header.append(element('span', '', STATUS_TITLES[status]), element('span', '', String(tasks.length)));
    column.append(header);

    if (tasks.length === 0) {
        column.append(element('p', 'empty', 'No tasks'));
    }
    for (const task of tasks) {
        column.append(renderCard(task));
    }

    // Drag and drop: the column is a place where a card can be dropped.
    column.addEventListener('dragover', event => {
        event.preventDefault();               // without this the browser forbids dropping
        column.classList.add('drop-target');
    });
    column.addEventListener('dragleave', () => column.classList.remove('drop-target'));
    column.addEventListener('drop', event => {
        event.preventDefault();
        column.classList.remove('drop-target');
        const id = event.dataTransfer.getData('text/plain');
        const from = event.dataTransfer.getData('application/x-status');
        if (id && from !== status) {
            run(() => moveTask(id, status));
        }
    });

    return column;
}

function renderCard(task) {
    const card = element('article', 'card priority-' + task.priority);
    card.draggable = true;
    card.addEventListener('dragstart', event => {
        event.dataTransfer.setData('text/plain', task.id);
        event.dataTransfer.setData('application/x-status', task.status);
        card.classList.add('dragging');
    });
    card.addEventListener('dragend', () => card.classList.remove('dragging'));

    card.append(element('p', 'card-title', task.title));

    const meta = element('div', 'card-meta');
    meta.append(element('span', '', task.priority.toLowerCase()));
    if (task.deadline) {
        const text = task.overdue ? `due ${task.deadline} · overdue` : `due ${task.deadline}`;
        meta.append(element('span', task.overdue ? 'deadline overdue' : 'deadline', text));
    }
    for (const tag of task.tags) {
        meta.append(element('span', 'tag', '#' + tag));
    }
    card.append(meta);

    // Buttons: phones have no drag and drop, so cards can also be moved with arrows.
    const actions = element('div', 'card-actions');
    const index = STATUSES.indexOf(task.status);

    const left = element('button', '', '◀');
    left.title = 'Move left';
    left.disabled = index === 0;
    left.addEventListener('click', () => run(() => moveTask(task.id, STATUSES[index - 1])));

    const right = element('button', '', '▶');
    right.title = 'Move right';
    right.disabled = index === STATUSES.length - 1;
    right.addEventListener('click', () => run(() => moveTask(task.id, STATUSES[index + 1])));

    const remove = element('button', 'delete', '✕');
    remove.title = 'Delete';
    remove.addEventListener('click', () => {
        if (confirm(`Delete "${task.title}"?`)) {
            run(() => deleteTask(task.id));
        }
    });

    actions.append(left, right, remove);
    card.append(actions);
    return card;
}

// Creates an element. textContent (not innerHTML) keeps user text from being run as HTML.
function element(tag, className = '', text = '') {
    const node = document.createElement(tag);
    if (className) {
        node.className = className;
    }
    if (text) {
        node.textContent = text;
    }
    return node;
}

function showError(message) {
    errorElement.textContent = message;
    errorElement.hidden = false;
}

function hideError() {
    errorElement.hidden = true;
}

// ---------- Events ----------

taskForm.addEventListener('submit', event => {
    event.preventDefault();                   // do not reload the page
    run(async () => {
        await createTask(taskForm);
        taskForm.reset();
        taskForm.elements.title.focus();
    });
});

searchForm.addEventListener('submit', event => event.preventDefault());

searchInput.addEventListener('input', () => {
    searchQuery = searchInput.value.trim();
    loadBoard();
});

loadBoard();
