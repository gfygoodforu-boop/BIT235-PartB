// HTML required catches empty fields. This check also catches spaces and newlines alone.
for (const field of document.querySelectorAll('[data-nonblank]')) {
    const check = () => {
        const onlySpaces = field.value.length > 0 && !field.value.trim();
        field.setCustomValidity(onlySpaces ? 'Enter at least one visible character.' : '');
    };
    field.addEventListener('input', check);
    check();
}

// Ask only after native validation succeeds. Deletions have their own confirmation page.
for (const form of document.querySelectorAll('form[data-confirm]')) {
    form.addEventListener('submit', event => {
        if (!window.confirm(form.dataset.confirm)) {
            event.preventDefault();
        }
    });
}
