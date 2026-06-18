function setupForm(formId, endpoint, btnId, feedbackId) {
    const form = document.getElementById(formId);
    const btn = document.getElementById(btnId);
    const feedback = document.getElementById(feedbackId);

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        feedback.className = 'feedback';
        feedback.textContent = '';

        const email = form.email.value.trim();
        const password = form.password.value.trim();

        if (!email || !password) {
            showFeedback(feedback, 'error', 'Email and password are required.');
            return;
        }

        btn.disabled = true;
        btn.textContent = 'Please wait...';

        try {
            const res = await fetch(endpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });

            const text = await res.text();

            if (res.ok) {
                showFeedback(feedback, 'success', text);
                form.reset();
            } else {
                showFeedback(feedback, 'error', text);
            }
        } catch {
            showFeedback(feedback, 'error', 'Network error. Please try again.');
        } finally {
            btn.disabled = false;
            btn.textContent = btn.closest('form').id.includes('login') ? 'Login' : 'Register';
        }
    });
}

function showFeedback(el, type, message) {
    el.className = 'feedback ' + type;
    el.textContent = message;
}
