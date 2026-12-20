(() => {
    const sections = [...document.querySelectorAll(".rl-page-cover, .home-subscribe .subscribe")];
    if (sections.length === 0) return;

    const mobile = window.matchMedia("(max-width: 850px), (pointer: coarse)");
    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
    let pending = false;

    function update() {
        pending = false;
        const enabled = mobile.matches && !reducedMotion.matches;
        sections.forEach(section => {
            section.classList.toggle("rl-parallax-ready", enabled);
            if (!enabled) return;
            const bounds = section.getBoundingClientRect();
            section.style.setProperty("--rl-parallax-height", window.innerHeight + "px");
            section.style.setProperty("--rl-parallax-offset", -bounds.top + "px");
        });
    }

    function scheduleUpdate() {
        if (pending) return;
        pending = true;
        requestAnimationFrame(update);
    }

    window.addEventListener("scroll", scheduleUpdate, { passive: true });
    window.addEventListener("resize", scheduleUpdate, { passive: true });
    mobile.addEventListener("change", scheduleUpdate);
    reducedMotion.addEventListener("change", scheduleUpdate);
    update();
})();