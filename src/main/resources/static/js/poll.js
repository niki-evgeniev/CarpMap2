(() => {
    const form = document.querySelector('#home-poll form');
    const choices = form.querySelectorAll('input[name="choices"]');
    const counter = form.querySelector('[data-limit]');
    const limit = Number(counter.dataset.limit);

    function update() {
        const count = form.querySelectorAll('input[name="choices"]:checked').length;
        choices.forEach(input => {
            input.disabled = input.type === 'checkbox' && count >= limit && !input.checked;
        });
        counter.textContent = 'Избрани ' + count + ' от ' + limit;
        form.querySelector('button').disabled = count === 0;
    }

    form.addEventListener('change', update);
    window.addEventListener('pageshow', update);
    update();
})();
