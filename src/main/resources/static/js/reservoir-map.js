(() => {
    const container = document.getElementById("reservoir-leaflet-map");
    if (!container) return;

    const googleLink = document.getElementById("reservoir-google-map");
    const status = container.querySelector(".rd-map-status");
    const coordinatePattern = "(-?\\d+(?:\\.\\d+)?)";

    function coordinates(latitude, longitude, marker = false) {
        const lat = Number(latitude);
        const lng = Number(longitude);
        if (!latitude || !longitude || !Number.isFinite(lat) || !Number.isFinite(lng) ||
            Math.abs(lat) > 85.05112878 || Math.abs(lng) > 180) return null;
        return { lat, lng, marker };
    }

    function parseMapUrl(value) {
        try {
            const url = new URL(value);
            const params = url.searchParams;
            const pb = params.get("pb") || "";
            const place = pb.match(new RegExp("!3d" + coordinatePattern + "!4d" + coordinatePattern));
            const center = pb.match(new RegExp("!2d" + coordinatePattern + "!3d" + coordinatePattern));
            let location = place ? coordinates(place[1], place[2], true) : null;

            for (const key of ["q", "query", "ll", "center"]) {
                if (location) break;
                const pair = (params.get(key) || "").match(new RegExp("^\\s*(?:loc:)?\\s*" + coordinatePattern + "\\s*,\\s*" + coordinatePattern + "\\s*$"));
                if (pair) location = coordinates(pair[1], pair[2], key === "q" || key === "query");
            }
            if (!location && center) location = coordinates(center[2], center[1]);

            const cid = pb.match(/!1s0x[\da-f]+:0x([\da-f]+)/i);
            if (cid) {
                googleLink.href = "https://maps.google.com/?cid=" + BigInt("0x" + cid[1]).toString();
            } else if (location && location.marker) {
                googleLink.href = "https://www.google.com/maps/search/?api=1&query=" +
                    encodeURIComponent(location.lat + "," + location.lng);
            }
            if (location) {
                const zoom = Number(params.get("z"));
                location.zoom = zoom >= 1 && zoom <= 19 ? Math.round(zoom) : 13;
            }
            return location;
        } catch {
            return null;
        }
    }

    const location = parseMapUrl(container.dataset.mapUrl);
    if (!location) {
        status.textContent = "Местоположението може да се види в Google Maps.";
        return;
    }

    function loadLeaflet() {
        return new Promise((resolve, reject) => {
            const stylesheet = document.createElement("link");
            stylesheet.rel = "stylesheet";
            stylesheet.href = "https://unpkg.com/leaflet@1.9.4/dist/leaflet.css";
            stylesheet.integrity = "sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=";
            stylesheet.crossOrigin = "anonymous";
            stylesheet.onload = () => {
                const script = document.createElement("script");
                script.src = "https://unpkg.com/leaflet@1.9.4/dist/leaflet.js";
                script.integrity = "sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=";
                script.crossOrigin = "anonymous";
                script.onload = resolve;
                script.onerror = reject;
                document.head.append(script);
            };
            stylesheet.onerror = reject;
            document.head.append(stylesheet);
        });
    }

    async function initializeMap() {
        try {
            await loadLeaflet();
            const surface = document.createElement("div");
            surface.className = "rd-map-surface";
            container.append(surface);
            const map = L.map(surface, { scrollWheelZoom: false }).setView([location.lat, location.lng], location.zoom);
            const tiles = L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
                maxZoom: 19,
                attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
                referrerPolicy: "strict-origin-when-cross-origin"
            });
            tiles.once("tileload", () => status.remove());
            tiles.on("tileerror", () => {
                if (status.isConnected) status.textContent = "Картата временно не е достъпна. Отвори в Google Maps.";
            });
            tiles.addTo(map);
            if (location.marker) {
                L.marker([location.lat, location.lng], { title: container.dataset.mapName }).addTo(map);
            }
        } catch {
            status.textContent = "Картата временно не е достъпна. Отвори в Google Maps.";
        }
    }

    if ("IntersectionObserver" in window) {
        const observer = new IntersectionObserver(entries => {
            if (entries.some(entry => entry.isIntersecting)) {
                observer.disconnect();
                initializeMap();
            }
        }, { rootMargin: "200px" });
        observer.observe(container);
    } else {
        initializeMap();
    }
})();