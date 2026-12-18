// HTML required catches empty fields. This check also catches spaces and newlines alone.
for (const field of document.querySelectorAll('[data-nonblank]')) {
    const check = () => {
        const onlySpaces = field.value.length > 0 && !field.value.trim();
        field.setCustomValidity(onlySpaces ? 'Enter at least one visible character.' : '');
    };
    field.addEventListener('input', check);
    check();
}

// Both registration forms share these fields. Recheck the match when either changes.
const confirmation = document.getElementById('confirmPassword');
if (confirmation) {
    const password = document.getElementById('password');
    const checkPasswords = () => {
        const value = password.value;
        const valid = value.trim() && [...value].length >= 6 && new TextEncoder().encode(value).length <= 72;
        password.setCustomValidity(value && !valid ? 'Use 6 or more characters, up to 72 UTF-8 bytes.' : '');
        const mismatch = confirmation.value && confirmation.value !== value;
        confirmation.setCustomValidity(mismatch ? 'The passwords do not match.' : '');
    };
    password.addEventListener('input', checkPasswords);
    confirmation.addEventListener('input', checkPasswords);
}

// Ask only after native validation succeeds. Deletions have their own confirmation page.
for (const form of document.querySelectorAll('form[data-confirm]')) {
    form.addEventListener('submit', event => {
        if (!window.confirm(form.dataset.confirm)) {
            event.preventDefault();
        }
    });
}
