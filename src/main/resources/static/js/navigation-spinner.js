(() => {
    const template = document.getElementById("navigation-spinner-template");
    if (!template) return;
    let navigating = false;

    function hideSpinner() {
        setTimeout(() => {
            if (!navigating) document.getElementById("spinner")?.classList.remove("show");
        }, 1);
    }

    function showSpinner() {
        navigating = true;
        let spinner = document.getElementById("spinner");
        if (!spinner) {
            document.body.append(template.content.cloneNode(true));
            spinner = document.getElementById("spinner");
        }
        spinner?.classList.add("show");
    }

    hideSpinner();
    window.addEventListener("pageshow", event => {
        if (event.persisted) {
            navigating = false;
            hideSpinner();
        }
    });

    document.addEventListener("click", event => {
        if (event.defaultPrevented || event.button !== 0 || event.ctrlKey ||
            event.metaKey || event.shiftKey || event.altKey) return;

        const link = event.target.closest("a[href]");
        if (!link || link.hasAttribute("download") ||
            (link.target && link.target !== "_self") ||
            link.classList.contains("diagram-period")) return;

        const url = new URL(link.href, location.href);
        if (url.origin !== location.origin ||
            (url.pathname === location.pathname && url.search === location.search)) return;

        if (url.pathname === "/info" || url.pathname.startsWith("/reservoirs/") ||
            url.pathname.startsWith("/fish-list-type/")) {
            showSpinner();
        }
    });
})();