(() => {
    const dialog = document.querySelector('#photo-editor');
    if (!dialog) return;
    const form = dialog.querySelector('form');
    const file = form.querySelector('[type=file]');
    const zoom = form.querySelector('[type=range]');
    const canvas = form.querySelector('canvas');
    const ctx = canvas.getContext('2d');
    const save = form.querySelector('[type=submit]');
    const status = form.querySelector('[role=status]');
    const drop = form.querySelector('.photo-drop');
    let image, drag, x, y, revision = 0, saving = false;

    function draw() {
        const scale = 512 / Math.min(image.width, image.height) * Number(zoom.value);
        const w = image.width * scale, h = image.height * scale;
        x = Math.max(256 - w / 2, Math.min(w / 2 - 256, x));
        y = Math.max(256 - h / 2, Math.min(h / 2 - 256, y));
        ctx.fillStyle = '#fff';
        ctx.fillRect(0, 0, 512, 512);
        ctx.drawImage(image, 256 - w / 2 + x, 256 - h / 2 + y, w, h);
    }

    function reset() {
        revision++;
        image?.close();
        image = drag = null;
        form.reset();
        form.classList.remove('has-photo');
        status.textContent = '';
        save.disabled = true;
    }

    async function select(source) {
        if (!source || saving) return;
        reset();
        const current = revision;
        if (!['image/jpeg', 'image/png', 'image/webp'].includes(source.type) || source.size > 5 * 1024 * 1024) {
            status.textContent = 'Избери JPG, PNG или WebP до 5 MB.';
            return;
        }
        try {
            const decoded = await createImageBitmap(source);
            if (current !== revision) return decoded.close();
            image = decoded;
            x = y = 0;
            draw();
            form.classList.add('has-photo');
            save.disabled = false;
        } catch {
            if (current === revision) status.textContent = 'Снимката не може да се отвори.';
        }
    }

    document.querySelectorAll('[data-photo-open]').forEach(button => {
        button.onclick = () => dialog.showModal();
    });
    dialog.onclose = reset;
    dialog.oncancel = event => { if (saving) event.preventDefault(); };
    form.querySelector('[data-cancel]').onclick = () => dialog.close();
    file.onchange = () => select(file.files[0]);
    drop.ondragover = event => { event.preventDefault(); drop.classList.add('over'); };
    drop.ondragleave = () => drop.classList.remove('over');
    drop.ondrop = event => {
        event.preventDefault();
        drop.classList.remove('over');
        select(event.dataTransfer.files[0]);
    };
    zoom.oninput = () => draw();
    canvas.onpointerdown = event => {
        if (saving) return;
        canvas.setPointerCapture(event.pointerId);
        drag = { left: event.clientX, top: event.clientY, x, y };
    };
    canvas.onlostpointercapture = () => { drag = null; };
    canvas.onpointermove = event => {
        if (!drag || saving) return;
        const ratio = 512 / canvas.clientWidth;
        x = drag.x + (event.clientX - drag.left) * ratio;
        y = drag.y + (event.clientY - drag.top) * ratio;
        draw();
    };
    canvas.onkeydown = event => {
        if (!event.key.startsWith('Arrow') || saving) return;
        event.preventDefault();
        x += event.key === 'ArrowRight' ? 10 : event.key === 'ArrowLeft' ? -10 : 0;
        y += event.key === 'ArrowDown' ? 10 : event.key === 'ArrowUp' ? -10 : 0;
        draw();
    };

    form.onsubmit = async event => {
        event.preventDefault();
        if (!image || saving) return;
        saving = true;
        status.textContent = 'Запазване…';
        const data = new FormData(form);
        form.querySelector('fieldset').disabled = true;
        try {
            const blob = await new Promise(resolve => canvas.toBlob(resolve, 'image/jpeg', 0.92));
            data.set('photo', blob, 'avatar.jpg');
            const response = await fetch(form.action, { method: 'POST', body: data, redirect: 'error' });
            if (response.status !== 204) throw new Error();
            const avatar = document.getElementById('profile-avatar');
            avatar.src = form.action + '?v=' + Date.now();
            avatar.hidden = false;
            document.querySelector('.profile-monogram').hidden = true;
            dialog.close();
        } catch {
            status.textContent = 'Неуспешно запазване. Опитай отново.';
        } finally {
            saving = false;
            form.querySelector('fieldset').disabled = false;
        }
    };
})();
