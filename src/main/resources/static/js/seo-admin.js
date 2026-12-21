(() => {
    const title = document.getElementById('title');
    if (title) {
        const description = document.getElementById('description');
        const image = document.getElementById('imageUrl');
        const refresh = () => {
            document.querySelectorAll('.seo-count').forEach(counter => {
                const input = document.getElementById(counter.dataset.count);
                counter.textContent = `${input.value.length} символа (препоръчително около ${counter.dataset.target})`;
            });
            for (const prefix of ['google', 'social']) {
                document.getElementById(`${prefix}Title`).textContent = title.value;
                document.getElementById(`${prefix}Description`).textContent = description.value;
            }
            const preview = document.getElementById('socialImage');
            const valid = /^https?:\/\//i.test(image.value);
            preview.hidden = !valid;
            if (valid && preview.getAttribute('src') !== image.value) preview.src = image.value;
        };
        [title, description, image].forEach(input => input.addEventListener('input', refresh));
        refresh();
    }
    const search = document.getElementById('seoSearch');
    const filter = document.getElementById('seoFilter');
    if (search && filter) {
        const refresh = () => document.querySelectorAll('.seo-table tbody tr').forEach(row => {
            const selected = filter.value;
            const match = selected === 'all' || selected === row.dataset.kind || selected === row.dataset.status || (selected === 'issue' && row.dataset.issue === 'true');
            row.hidden = !match || !row.textContent.toLowerCase().includes(search.value.trim().toLowerCase());
        });
        search.addEventListener('input', refresh);
        filter.addEventListener('change', refresh);
    }
})();