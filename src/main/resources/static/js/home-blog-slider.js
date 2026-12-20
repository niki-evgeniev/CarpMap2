const blogSlider = document.getElementById("home-blog-slider");

if (blogSlider) {
    const buttons = document.querySelectorAll("[data-blog-direction]");
    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
    let timer;

    const updateControls = () => {
        const maxScroll = blogSlider.scrollWidth - blogSlider.clientWidth;
        buttons.forEach(button => {
            const previous = Number(button.dataset.blogDirection) < 0;
            button.disabled = previous ? blogSlider.scrollLeft <= 2 : blogSlider.scrollLeft >= maxScroll - 2;
        });
    };

    const slide = direction => {
        const card = blogSlider.querySelector("article");
        if (!card) return;
        const gap = parseFloat(getComputedStyle(blogSlider).columnGap) || 0;
        const distance = card.getBoundingClientRect().width + gap;
        blogSlider.scrollBy({
            left: direction * distance,
            behavior: reducedMotion.matches ? "instant" : "smooth"
        });
    };

    const stopAutoplay = () => {
        window.clearInterval(timer);
    };

    const startAutoplay = () => {
        stopAutoplay();
        if (document.hidden || reducedMotion.matches ||
            blogSlider.matches(":hover") || blogSlider.closest("section").matches(":focus-within")) return;

        timer = window.setInterval(() => {
            const maxScroll = blogSlider.scrollWidth - blogSlider.clientWidth;
            if (maxScroll <= 2) return;
            if (blogSlider.scrollLeft >= maxScroll - 2) {
                blogSlider.scrollTo({ left: 0, behavior: "smooth" });
            } else {
                slide(1);
            }
        }, 3000);
    };

    buttons.forEach(button => {
        button.addEventListener("click", () => {
            slide(Number(button.dataset.blogDirection));
            startAutoplay();
        });
    });

    const section = blogSlider.closest("section");
    section.addEventListener("mouseenter", stopAutoplay);
    section.addEventListener("mouseleave", startAutoplay);
    section.addEventListener("focusin", stopAutoplay);
    section.addEventListener("focusout", () => window.setTimeout(startAutoplay, 0));
    blogSlider.addEventListener("touchstart", stopAutoplay, { passive: true });
    blogSlider.addEventListener("touchend", startAutoplay, { passive: true });
    blogSlider.addEventListener("touchcancel", startAutoplay, { passive: true });
    blogSlider.addEventListener("scroll", updateControls, { passive: true });
    window.addEventListener("resize", updateControls);
    document.addEventListener("visibilitychange", startAutoplay);
    reducedMotion.addEventListener("change", startAutoplay);

    updateControls();
    startAutoplay();
}