(() => {
    const form = document.getElementById('gallery-upload');
    if (!form) return;

    const input = document.getElementById('pictures');
    const warning = document.getElementById('gallery-warning');
    const selection = document.getElementById('gallery-selection');
    const preview = document.getElementById('gallery-preview');
    const limit = Number(form.dataset.limit);
    const urls = [];

    function showWarning(message) {
        warning.textContent = message;
        warning.hidden = !message;
        input.setAttribute('aria-invalid', String(Boolean(message)));
    }

    // Only the pending flag belongs to this history entry. Never store files or names.
    function markPending(pending) {
        history.replaceState({...history.state, galleryPending: pending}, '');
    }

    function clearPreview() {
        urls.forEach(url => URL.revokeObjectURL(url));
        urls.length = 0;
        preview.replaceChildren();
        selection.hidden = true;
    }

    function showSelection() {
        clearPreview();
        const files = Array.from(input.files);
        if (files.length > limit || files.some(file => !file.size || (file.type && !file.type.startsWith('image/')))) {
            input.value = '';
            markPending(false);
            showWarning(files.length > limit
                ? (limit === 1 ? 'Изберете само една снимка.' : 'Изберете до ' + limit + ' снимки.')
                : 'Изберете само непразни файлове със снимки.');
            return;
        }

        showWarning('');
        markPending(files.length > 0);
        selection.hidden = !files.length;
        document.getElementById('gallery-count').textContent = 'Избрани снимки – ' + files.length;
        for (const file of files) {
            const figure = document.createElement('figure');
            const image = document.createElement('img');
            const caption = document.createElement('figcaption');
            const url = URL.createObjectURL(file);
            urls.push(url);
            image.src = url;
            image.alt = 'Преглед на ' + file.name;
            caption.textContent = file.name;
            figure.append(image, caption);
            preview.append(figure);
        }
    }

    input.addEventListener('change', showSelection);
    form.addEventListener('reset', () => {
        markPending(false);
        clearPreview();
        showWarning('');
    });
    form.addEventListener('submit', event => {
        if (!input.files.length) {
            event.preventDefault();
            if (warning.hidden) showWarning('Изберете снимки, преди да ги качите.');
            input.focus();
            return;
        }
        markPending(false);
    });
    window.addEventListener('pageshow', () => {
        if (input.files.length) {
            showSelection();
        } else if (history.state?.galleryPending) {
            clearPreview();
            showWarning('След презареждането избраните снимки са изчистени. Изберете ги отново, за да ги качите.');
        }
    });
})();
