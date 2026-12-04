/**
 * SGI Inventory Web — small browser interactions. No external dependencies.
 * Server-side validation in the servlets is always the one that counts.
 */

// Sidebar toggle on small screens (same behavior as the GA6 prototype).
function initSidebarToggle() {
  const toggle = document.querySelector("[data-sidebar-toggle]");
  const sidebar = document.querySelector(".sidebar");
  if (!toggle || !sidebar) return;
  toggle.addEventListener("click", () => sidebar.classList.toggle("is-open"));
}

// Asks for confirmation before submitting forms marked with data-confirm.
function initConfirmForms() {
  document.querySelectorAll("form[data-confirm]").forEach((form) => {
    form.addEventListener("submit", (event) => {
      if (!window.confirm(form.getAttribute("data-confirm"))) {
        event.preventDefault();
      }
    });
  });
}

document.addEventListener("DOMContentLoaded", () => {
  initSidebarToggle();
  initConfirmForms();
});
