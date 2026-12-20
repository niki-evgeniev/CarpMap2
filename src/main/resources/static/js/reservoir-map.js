(() => {
    const frame = document.getElementById("reservoir-google-frame");
    const iframe = frame?.querySelector("iframe");
    const googleLink = document.getElementById("reservoir-google-map");
    if (!frame || !iframe) return;

    // Convert an embedded Google Maps place URL to a normal Maps link when possible.
    if (googleLink) {
        try {
            const url = new URL(iframe.src);
            const pb = url.searchParams.get("pb") || "";
            const cid = pb.match(/!1s0x[\da-f]+:0x([\da-f]+)/i);
            const place = pb.match(/!3d(-?\d+(?:\.\d+)?)!4d(-?\d+(?:\.\d+)?)/);
            if (cid) {
                googleLink.href = "https://maps.google.com/?cid=" + BigInt("0x" + cid[1]).toString();
            } else if (place) {
                googleLink.href = "https://www.google.com/maps/search/?api=1&query=" +
                    encodeURIComponent(place[1] + "," + place[2]);
            }
        } catch {
            // The original embedded URL remains available.
        }
    }
})();