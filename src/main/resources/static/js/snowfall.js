(() => {
    const motion = window.matchMedia('screen and (prefers-reduced-motion: no-preference)');
    const smallScreen = window.matchMedia('(max-width: 767px)');
    const snow = document.createElement('div');
    snow.setAttribute('aria-hidden', 'true');
    snow.style.cssText = 'position:fixed;inset:0;overflow:hidden;pointer-events:none;user-select:none;z-index:1020;color:white;text-shadow:0 0 2px #356287cc,0 1px 3px #35628799';

    function renderSnow() {
        snow.replaceChildren();
        if (!motion.matches) {
            snow.remove();
            return;
        }

        const count = smallScreen.matches ? 10 : 26;
        for (let i = 0; i < count; i++) {
            const flake = document.createElement('span');
            flake.textContent = '❄︎';
            flake.style.cssText = 'position:absolute;top:-24px;line-height:1';
            flake.style.left = ((i + 0.25 + Math.random() * 0.5) * 100 / count) + '%';
            flake.style.fontSize = (10 + Math.random() * 7) + 'px';
            snow.append(flake);

            const duration = 18000 + Math.random() * 12000;
            const opacity = 0.4 + Math.random() * 0.3;
            const drift = i % 2 ? '2vw' : '-2vw';
            flake.animate([
                { transform: 'translate(0, 0)', opacity: 0 },
                { opacity, offset: 0.1 },
                { transform: `translate(${drift}, 50vh) rotate(60deg)`, opacity },
                { opacity, offset: 0.9 },
                { transform: 'translate(0, calc(100vh + 24px)) rotate(120deg)', opacity: 0 }
            ], {
                duration,
                delay: -Math.random() * duration,
                iterations: Infinity
            });
        }
        document.body.append(snow);
    }

    motion.addEventListener('change', renderSnow);
    smallScreen.addEventListener('change', renderSnow);
    renderSnow();
})();
