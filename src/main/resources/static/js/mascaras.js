document.addEventListener('DOMContentLoaded', () => {
    initMascaras();
    initViaCep();
    initPhotoPreview();
    initFormSanitizer();
    initTableSearch();
});

function initMascaras() {
    const cpfInputs = [
        document.getElementById('cpf'),
        document.getElementById('cpfAluno'),
        document.getElementById('cpfProfessor'),
        document.getElementById('cpfUsuario')
    ].filter(Boolean);

    cpfInputs.forEach(input => {
        if (input.value) input.value = formatCPF(input.value);
        input.setAttribute('maxlength', '14');
        input.setAttribute('placeholder', '000.000.000-00');
        input.addEventListener('input', (e) => {
            e.target.value = formatCPF(e.target.value);
        });
    });

    const cepInputs = [
        document.getElementById('cep'),
        document.getElementById('cepAluno')
    ].filter(Boolean);

    cepInputs.forEach(input => {
        if (input.value) input.value = formatCEP(input.value);
        input.setAttribute('maxlength', '9');
        input.setAttribute('placeholder', '00000-000');
        input.addEventListener('input', (e) => {
            e.target.value = formatCEP(e.target.value);
        });
    });

    const telInputs = [
        document.getElementById('telefone'),
        document.getElementById('telefoneAluno'),
        document.getElementById('telefoneProfessor')
    ].filter(Boolean);

    telInputs.forEach(input => {
        if (input.value) input.value = formatTelefone(input.value);
        input.setAttribute('maxlength', '15');
        input.setAttribute('placeholder', '(00) 00000-0000');
        input.addEventListener('input', (e) => {
            e.target.value = formatTelefone(e.target.value);
        });
    });

    const estadoInputs = [
        document.getElementById('estado'),
        document.getElementById('estadoAluno')
    ].filter(Boolean);

    estadoInputs.forEach(input => {
        input.setAttribute('maxlength', '2');
        input.addEventListener('input', (e) => {
            e.target.value = e.target.value.toUpperCase().replace(/[^A-Z]/g, '').slice(0, 2);
        });
    });
}

function formatCPF(valor) {
    let v = String(valor || '').replace(/\D/g, '');
    if (v.length > 11) v = v.slice(0, 11);
    v = v.replace(/(\d{3})(\d)/, '$1.$2');
    v = v.replace(/(\d{3})(\d)/, '$1.$2');
    v = v.replace(/(\d{3})(\d{1,2})$/, '$1-$2');
    return v;
}

function formatCEP(valor) {
    let v = String(valor || '').replace(/\D/g, '');
    if (v.length > 8) v = v.slice(0, 8);
    v = v.replace(/(\d{5})(\d)/, '$1-$2');
    return v;
}

function formatTelefone(valor) {
    let v = String(valor || '').replace(/\D/g, '');
    if (v.length > 11) v = v.slice(0, 11);
    if (v.length > 10) {
        return v.replace(/(\d{2})(\d{5})(\d{4})/, '($1) $2-$3');
    } else if (v.length > 6) {
        return v.replace(/(\d{2})(\d{4})(\d{0,4})/, '($1) $2-$3');
    } else if (v.length > 2) {
        return v.replace(/(\d{2})(\d{0,5})/, '($1) $2');
    } else if (v.length > 0) {
        return v.replace(/(\d*)/, '($1');
    }
    return v;
}

function initViaCep() {
    const cepInput = document.getElementById('cepAluno') || document.getElementById('cep');
    if (!cepInput) return;

    cepInput.addEventListener('blur', () => {
        const cepLimpo = cepInput.value.replace(/\D/g, '');
        if (cepLimpo.length === 8) {
            const enderecoInput = document.getElementById('enderecoAluno') || document.getElementById('endereco');
            const bairroInput = document.getElementById('bairroAluno') || document.getElementById('bairro');
            const cidadeInput = document.getElementById('cidadeAluno') || document.getElementById('cidade');
            const estadoInput = document.getElementById('estadoAluno') || document.getElementById('estado');

            cepInput.style.opacity = '0.7';

            fetch(`https://viacep.com.br/ws/${cepLimpo}/json/`)
                .then(res => res.json())
                .then(data => {
                    cepInput.style.opacity = '1';
                    if (!data.erro) {
                        if (enderecoInput && (!enderecoInput.value || enderecoInput.dataset.autofilled === 'true')) {
                            enderecoInput.value = data.logradouro || '';
                            enderecoInput.dataset.autofilled = 'true';
                        }
                        if (bairroInput && (!bairroInput.value || bairroInput.dataset.autofilled === 'true')) {
                            bairroInput.value = data.bairro || '';
                            bairroInput.dataset.autofilled = 'true';
                        }
                        if (cidadeInput && (!cidadeInput.value || cidadeInput.dataset.autofilled === 'true')) {
                            cidadeInput.value = data.localidade || '';
                            cidadeInput.dataset.autofilled = 'true';
                        }
                        if (estadoInput && (!estadoInput.value || estadoInput.dataset.autofilled === 'true')) {
                            estadoInput.value = data.uf || '';
                            estadoInput.dataset.autofilled = 'true';
                        }
                    }
                })
                .catch(() => {
                    cepInput.style.opacity = '1';
                });
        }
    });
}

function initPhotoPreview() {
    const fotoInput = document.getElementById('foto');
    if (!fotoInput) return;

    fotoInput.addEventListener('change', function () {
        const file = this.files[0];
        if (!file) return;

        if (file.size > 2 * 1024 * 1024) {
            alert('A foto selecionada deve ter no máximo 2 MB.');
            this.value = '';
            return;
        }

        const previewImg = document.getElementById('photo-preview-img');
        const previewPlaceholder = document.getElementById('photo-preview-placeholder');

        if (previewImg) {
            const reader = new FileReader();
            reader.onload = (e) => {
                previewImg.src = e.target.result;
                previewImg.style.display = 'block';
                if (previewPlaceholder) previewPlaceholder.style.display = 'none';
            };
            reader.readAsDataURL(file);
        }
    });
}

function initFormSanitizer() {
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', () => {
            const inputsParaLimpar = [
                form.querySelector('#cpf'),
                form.querySelector('#cpfAluno'),
                form.querySelector('#cpfProfessor'),
                form.querySelector('#cpfUsuario'),
                form.querySelector('#cep'),
                form.querySelector('#cepAluno'),
                form.querySelector('#telefone'),
                form.querySelector('#telefoneAluno'),
                form.querySelector('#telefoneProfessor')
            ];

            inputsParaLimpar.forEach(input => {
                if (input && input.value) {
                    input.value = input.value.replace(/\D/g, '');
                }
            });

            const estadoInput = form.querySelector('#estado') || form.querySelector('#estadoAluno');
            if (estadoInput && estadoInput.value) {
                estadoInput.value = estadoInput.value.trim().toUpperCase().slice(0, 2);
            }
        });
    });
}

function initTableSearch() {
    const searchInput = document.getElementById('table-search-input');
    const table = document.querySelector('table');
    const countDisplay = document.getElementById('table-count-value');

    if (!searchInput || !table) return;
    if (table.classList.contains('product-table') || 
        table.classList.contains('student-table') || 
        table.classList.contains('teacher-table') || 
        table.classList.contains('course-table') || 
        table.classList.contains('discipline-table') || 
        table.classList.contains('order-table')) return;

    const tbody = table.querySelector('tbody');
    if (!tbody) return;

    const rows = Array.from(tbody.querySelectorAll('tr'));
    const totalRows = rows.length;

    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.toLowerCase().trim();
        let visibleCount = 0;

        rows.forEach(row => {
            const text = row.innerText.toLowerCase();
            if (text.includes(query)) {
                row.style.display = '';
                visibleCount++;
            } else {
                row.style.display = 'none';
            }
        });

        if (countDisplay) {
            countDisplay.innerText = visibleCount;
        }

        let emptyRow = tbody.querySelector('.search-empty-row');
        if (visibleCount === 0 && totalRows > 0) {
            if (!emptyRow) {
                emptyRow = document.createElement('tr');
                emptyRow.className = 'search-empty-row';
                const colSpan = table.querySelector('thead tr') ? table.querySelector('thead tr').children.length : 8;
                emptyRow.innerHTML = `
                    <td colspan="${colSpan}" style="text-align: center; padding: 2.5rem 1rem; color: var(--academic-muted);">
                        <i class="fa-solid fa-search" style="font-size: 1.5rem; display: block; margin-bottom: 0.5rem; opacity: 0.5;"></i>
                        Nenhum registro encontrado para "<strong>${query.replace(/[&<>"']/g, '')}</strong>"
                    </td>
                `;
                tbody.appendChild(emptyRow);
            }
        } else if (emptyRow) {
            emptyRow.remove();
        }
    });
}
