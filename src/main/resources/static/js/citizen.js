const form = document.getElementById('complaint-form');
let editingId = null; // null means the form creates a new complaint

function setEditing(complaint) {
    editingId = complaint ? complaint.id : null;
    form.reset();
    if (complaint) {
        form.elements.title.value = complaint.title;
        form.elements.address.value = complaint.address;
        form.elements.description.value = complaint.description;
        form.elements.title.focus();
    }
    document.getElementById('form-title').textContent =
        complaint ? `Edit complaint #${complaint.id}` : 'Report a problem';
    document.getElementById('save').textContent = complaint ? 'Save changes' : 'Submit complaint';
    document.getElementById('cancel').hidden = !complaint;
}

async function loadComplaints() {
    renderComplaints(await api('GET', '/api/complaints/mine'), (card, complaint) => {
        if (complaint.status !== 'SUBMITTED') {
            return; // work has started, so it can no longer be changed
        }
        addButton(card, 'Edit', 'secondary', () => setEditing(complaint));
        addButton(card, 'Delete', 'danger', () => {
            if (confirm(`Delete complaint #${complaint.id}?`)) {
                run(async () => {
                    await api('DELETE', `/api/complaints/${complaint.id}`);
                    if (editingId === complaint.id) {
                        setEditing(null);
                    }
                    showMessage('Complaint deleted');
                    await loadComplaints();
                });
            }
        });
    });
}

form.onsubmit = (event) => {
    event.preventDefault();
    run(async () => {
        const data = Object.fromEntries(new FormData(form));
        if (editingId) {
            await api('PUT', `/api/complaints/${editingId}`, data);
            showMessage('Complaint updated');
        } else {
            const saved = await api('POST', '/api/complaints', data);
            showMessage(`Complaint submitted. Your complaint number is ${saved.id}.`);
        }
        setEditing(null);
        await loadComplaints();
    });
};

document.getElementById('cancel').onclick = () => setEditing(null);

run(async () => {
    await startPage('CITIZEN');
    await loadComplaints();
});
