

document.addEventListener('DOMContentLoaded', function() {
    initTooltips();
    initAlerts();
    initForms();
    initModals();
    initDatePickers();
});


function initTooltips() {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}


function initAlerts() {
    const alerts = document.querySelectorAll('.alert:not(.alert-permanent)');
    alerts.forEach(alert => {
        setTimeout(() => {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });
}


function initForms() {
    const forms = document.querySelectorAll('.needs-validation');
    forms.forEach(form => {
        form.addEventListener('submit', event => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });
}


function initModals() {
    const modals = document.querySelectorAll('.modal');
    modals.forEach(modal => {
        modal.addEventListener('shown.bs.modal', () => {
            const input = modal.querySelector('input[autofocus]');
            if (input) input.focus();
        });
    });
}


function initDatePickers() {
    const dateInputs = document.querySelectorAll('input[type="date"]');
    dateInputs.forEach(input => {
        if (!input.value) {
            const today = new Date().toISOString().split('T')[0];
            input.value = today;
        }
    });
}


const SkillFitBox = {

    loadData: function(url, callback) {
        fetch(url)
            .then(response => response.json())
            .then(data => callback(data))
            .catch(error => console.error('Ошибка загрузки данных:', error));
    },


    submitForm: function(form, callback) {
        const formData = new FormData(form);
        fetch(form.action, {
            method: form.method,
            body: formData
        })
        .then(response => response.json())
        .then(data => callback(data))
        .catch(error => console.error('Ошибка отправки формы:', error));
    },


    confirmDelete: function(url, name) {
        if (confirm(`Вы уверены, что хотите удалить "${name}"?`)) {
            fetch(url, { method: 'DELETE' })
                .then(response => {
                    if (response.ok) {
                        window.location.reload();
                    } else {
                        alert('Ошибка при удалении');
                    }
                })
                .catch(error => console.error('Ошибка удаления:', error));
        }
    },


    updateStatus: function(url, status) {
        fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ status: status })
        })
        .then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Ошибка при обновлении статуса');
            }
        })
        .catch(error => console.error('Ошибка обновления статуса:', error));
    }
};


document.addEventListener('click', function(e) {

    if (e.target.matches('[data-confirm]')) {
        e.preventDefault();
        const message = e.target.getAttribute('data-confirm');
        const url = e.target.getAttribute('href') || e.target.closest('form').action;
        const name = e.target.getAttribute('data-name') || '';

        if (confirm(message)) {
            if (e.target.tagName === 'A') {
                window.location.href = url;
            } else {
                e.target.closest('form').submit();
            }
        }
    }


    if (e.target.matches('.btn-loading')) {
        e.target.innerHTML = '<span class="spinner-border spinner-border-sm" role="status"></span> Загрузка...';
        e.target.disabled = true;
    }
});


function initDataTable(tableId) {
    const table = document.getElementById(tableId);
    if (table) {

        const headers = table.querySelectorAll('th[data-sort]');
        headers.forEach(header => {
            header.style.cursor = 'pointer';
            header.addEventListener('click', () => {
                const column = header.getAttribute('data-sort');
                sortTable(table, column);
            });
        });
    }
}

function sortTable(table, column) {
    const tbody = table.querySelector('tbody');
    const rows = Array.from(tbody.querySelectorAll('tr'));

    rows.sort((a, b) => {
        const aVal = a.querySelector(`td:nth-child(${column})`).textContent.trim();
        const bVal = b.querySelector(`td:nth-child(${column})`).textContent.trim();
        return aVal.localeCompare(bVal);
    });


    tbody.innerHTML = '';
    rows.forEach(row => tbody.appendChild(row));
}

window.SkillFitBox = SkillFitBox;