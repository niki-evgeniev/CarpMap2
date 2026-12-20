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
        initializeResponsiveDiagram(replacement);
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

function initializeResponsiveDiagram(section) {
    const wrapper = section?.querySelector(".chart-wrap");
    const svg = wrapper?.querySelector(".lc-svg");
    const readout = wrapper?.querySelector(".chart-point-details");
    if (!svg || !readout) return;

    const points = [...svg.querySelectorAll(".chart-point")];
    points.forEach(point => {
        const label = point.querySelector("title")?.textContent;
        if (!label) return;
        point.setAttribute("tabindex", "0");
        point.setAttribute("aria-label", label);
        const show = () => { readout.textContent = label; };
        point.addEventListener("focus", show);
        point.addEventListener("pointerenter", show);
    });

    svg.addEventListener("pointerdown", event => {
        if (points.length === 0) return;
        const bounds = svg.getBoundingClientRect();
        const x = (event.clientX - bounds.left) * svg.viewBox.baseVal.width / bounds.width;
        const nearest = points.reduce((best, point) => {
            const distance = item => Math.abs(Number(item.querySelector(".pt.total").getAttribute("cx")) - x);
            return distance(point) < distance(best) ? point : best;
        });
        readout.textContent = nearest.querySelector("title").textContent;
    });
}

initializeResponsiveDiagram(document.getElementById("water-level-diagram"));