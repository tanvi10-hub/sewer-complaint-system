const filter = document.getElementById('filter');

// Current status -> the next one, and the button text for it
const NEXT_STEP = {
    SUBMITTED: { status: 'IN_PROGRESS', label: 'Start work' },
    IN_PROGRESS: { status: 'RESOLVED', label: 'Mark as resolved' }
};

async function loadComplaints() {
    const query = filter.value ? `?status=${filter.value}` : '';
    renderComplaints(await api('GET', '/api/complaints' + query), (card, complaint) => {
        const next = NEXT_STEP[complaint.status];
        if (next) {
            addButton(card, next.label, '', () => run(async () => {
                await api('PATCH', `/api/complaints/${complaint.id}/status`, { status: next.status });
                showMessage(`Complaint #${complaint.id} is now: ${STATUS_LABELS[next.status]}`);
                await loadComplaints();
            }));
        }
    });
}

filter.onchange = () => run(loadComplaints);

run(async () => {
    await startPage('ADMIN');
    await loadComplaints();
});
