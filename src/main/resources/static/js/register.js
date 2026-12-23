document.getElementById('register-form').onsubmit = (event) => {
    event.preventDefault();
    run(async () => {
        await api('POST', '/api/users/register', Object.fromEntries(new FormData(event.target)));
        location.href = 'index.html?registered';
    });
};
