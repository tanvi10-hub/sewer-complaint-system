// Shared by every page.

const STATUS_LABELS = { SUBMITTED: 'Submitted', IN_PROGRESS: 'In progress', RESOLVED: 'Resolved' };

function csrfToken() {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return match ? decodeURIComponent(match[1]) : '';
}

// Calls the backend. Objects are sent as JSON; the login form is sent as normal form data.
async function api(method, url, body) {
    const options = { method, headers: { 'X-XSRF-TOKEN': csrfToken() } };
    if (body instanceof URLSearchParams) {
        options.body = body;
    } else if (body) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        const error = new Error(data?.message || 'Something went wrong. Please try again.');
        error.status = response.status;
        throw error;
    }
    return data;
}

function showMessage(text, isError = false) {
    const element = document.getElementById('message');
    element.textContent = text;
    element.className = isError ? 'error' : 'success';
}

// Runs an action and shows any error. An expired session goes back to the login page.
async function run(action) {
    try {
        await action();
    } catch (error) {
        if (error.status === 401) {
            location.href = 'index.html';
        } else {
            showMessage(error.message, true);
        }
    }
}

function homePage(user) {
    return user.role === 'ADMIN' ? 'admin.html' : 'citizen.html';
}

// Checks who is logged in, and sends people on the wrong page to their own page.
async function startPage(role) {
    const user = await api('GET', '/api/users/me');
    if (user.role !== role) {
        location.href = homePage(user);
    }
    document.getElementById('user-name').textContent = user.name;
    document.getElementById('logout').onclick = () => run(async () => {
        await api('POST', '/api/logout');
        location.href = 'index.html';
    });
}

// textContent (not innerHTML) stops a complaint from injecting HTML or scripts into the page.
function addElement(parent, tag, text, className = '') {
    const element = document.createElement(tag);
    element.textContent = text;
    element.className = className;
    parent.append(element);
    return element;
}

function addButton(parent, text, className, onClick) {
    addElement(parent, 'button', text, className).onclick = onClick;
}

// addActions(card, complaint) adds the buttons for the current page.
function renderComplaints(complaints, addActions) {
    const list = document.getElementById('complaints');
    list.replaceChildren();
    if (complaints.length === 0) {
        addElement(list, 'p', 'No complaints to show.');
    }
    for (const complaint of complaints) {
        const card = addElement(list, 'article', '', 'card');
        addElement(card, 'span', STATUS_LABELS[complaint.status], 'status ' + complaint.status);
        addElement(card, 'h3', `#${complaint.id} ${complaint.title}`);
        addElement(card, 'p', complaint.description);
        const date = new Date(complaint.createdAt).toLocaleString();
        addElement(card, 'p', `${complaint.address} | ${complaint.citizenName} | ${date}`, 'details');
        addActions(card, complaint);
    }
}
