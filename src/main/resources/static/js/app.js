document.querySelectorAll("[data-sidebar-toggle]").forEach((toggle) => {
    toggle.addEventListener("click", () => {
        const isOpen = document.body.classList.toggle("sidebar-open");
        toggle.setAttribute("aria-expanded", String(isOpen));
    });
});
