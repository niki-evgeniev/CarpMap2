let periodRequest;

document.addEventListener("click", async (event) => {
    const link = event.target.closest("#water-level-diagram .diagram-period");
    if (!link || event.defaultPrevented || event.button !== 0 ||
        event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
        return;
    }

    event.preventDefault();
    periodRequest?.abort();
    const request = new AbortController();
    periodRequest = request;

    const diagram = link.closest("#water-level-diagram");
    const pageUrl = new URL(link.href);
    const fragmentUrl = new URL(pageUrl);
    fragmentUrl.hash = "";
    fragmentUrl.searchParams.set("diagramOnly", "true");
    diagram.setAttribute("aria-busy", "true");

    try {
        const response = await fetch(fragmentUrl, { signal: request.signal });
        if (!response.ok) {
            throw new Error("Diagram request failed");
        }
        const html = await response.text();
        const replacement = new DOMParser().parseFromString(html, "text/html")
            .getElementById("water-level-diagram");
        if (!replacement) {
            throw new Error("Diagram is missing");
        }
        const restoreFocus = document.activeElement === link;
        diagram.replaceWith(replacement);
        history.replaceState(history.state, "", pageUrl);
        if (restoreFocus) {
            replacement.querySelector('[aria-current="true"]')?.focus({ preventScroll: true });
        }
    } catch (error) {
        if (error.name !== "AbortError") {
            window.location.assign(pageUrl);
        }
    }
});
