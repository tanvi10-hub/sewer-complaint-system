if (new URLSearchParams(location.search).has('registered')) {
    showMessage('Account created. You can log in now.');
}

document.getElementById('login-form').onsubmit = async (event) => {
    event.preventDefault();
    try {
        await api('POST', '/api/login', new URLSearchParams(new FormData(event.target)));
        location.href = homePage(await api('GET', '/api/users/me'));
    } catch (error) {
        showMessage(error.status === 401 ? 'Wrong email or password' : error.message, true);
    }
};
