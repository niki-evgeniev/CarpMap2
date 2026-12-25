document.querySelectorAll('[data-profile-field]').forEach(button => {
    button.addEventListener('click', () => {
        const tab = document.querySelector('[data-bs-target="#profile-edit"]');
        const field = document.querySelector('#profile-edit input[name="' + button.dataset.profileField + '"]');
        const focus = () => {
            field.focus({ preventScroll: true });
            field.scrollIntoView({ block: 'center' });
        };
        if (tab.classList.contains('active')) {
            focus();
        } else {
            tab.addEventListener('shown.bs.tab', focus, { once: true });
            tab.click();
        }
    });
});
