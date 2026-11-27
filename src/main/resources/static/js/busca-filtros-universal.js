/**
 * SISTEMA NOVO SIGA - SUÍTE UNIVERSAL DE ENCONTRABILIDADE
 * Recursos de Encontrabilidade implementados em todas as telas:
 * 1. Breadcrumbs (Migalhas de Pão) [Recurso 4]
 * 2. Sugestões de Busca Inteligentes (Autocomplete em Tempo Real) [Recurso 8]
 * 3. Filtros de Pesquisa Multifacetados e Ordenação [Recurso 3]
 */

document.addEventListener('DOMContentLoaded', () => {
    initUniversalFindability();
});

function initUniversalFindability() {
    const table = document.querySelector('table');
    if (!table) return;

    // Detectar qual tipo de tela estamos operando
    const isProduct = table.classList.contains('product-table') || document.querySelector('.filters-card [data-type="produto"]') !== null;
    const isStudent = table.classList.contains('student-table') || document.querySelector('.filters-card [data-type="aluno"]') !== null;
    const isTeacher = table.classList.contains('teacher-table') || document.querySelector('.filters-card [data-type="professor"]') !== null;
    const isCourse = table.classList.contains('course-table') || document.querySelector('.filters-card [data-type="curso"]') !== null;
    const isDiscipline = table.classList.contains('discipline-table') || document.querySelector('.filters-card [data-type="disciplina"]') !== null;
    const isOrder = table.classList.contains('order-table') || document.querySelector('.filters-card [data-type="pedido"]') !== null;

    if (!isProduct && !isStudent && !isTeacher && !isCourse && !isDiscipline && !isOrder) {
        return; // Tabela comum sem suíte avançada
    }

    const tbody = table.querySelector('tbody');
    if (!tbody) return;

    // Elementos de Busca e Sugestões
    const searchInput = document.getElementById('table-search-input');
    const searchWrapper = document.getElementById('search-box-wrapper');
    const clearSearchBtn = document.getElementById('search-clear-btn');
    const suggestionsDropdown = document.getElementById('search-suggestions-dropdown');

    // Elementos de Filtro
    const filterSelect1 = document.getElementById('filter-select-1');
    const filterSelect2 = document.getElementById('filter-select-2');
    const filterMinInput = document.getElementById('filter-min-input');
    const filterMaxInput = document.getElementById('filter-max-input');
    const sortSelect = document.getElementById('filter-sort');
    const clearFiltersBtn = document.getElementById('btn-clear-filters');
    const activeFiltersContainer = document.getElementById('active-filters-container');
    const activeFiltersList = document.getElementById('active-filters-list');
    const countDisplay = document.getElementById('table-count-value');

    // Linhas da tabela originais
    const originalRows = Array.from(tbody.querySelectorAll('tr:not(.empty-row)'));
    const totalOriginal = originalRows.length;

    // Extrair dados estruturados das linhas
    const itemsData = originalRows.map((row, index) => {
        const cells = Array.from(row.querySelectorAll('td'));
        const textContent = row.innerText.toLowerCase();

        // Extrai metadados por atributos data-* ou pelo conteúdo das células
        let title = '';
        let subtitle = '';
        let badge = '';
        let iconHtml = '<i class="fa-solid fa-file-lines"></i>';
        let valNumeric = 0;

        if (isProduct) {
            const photoImg = row.querySelector('.product-photo');
            iconHtml = photoImg ? `<img src="${photoImg.getAttribute('src')}" alt="Foto">` : `<i class="fa-solid fa-box-open"></i>`;
            const nameEl = row.querySelector('.product-name');
            title = nameEl ? nameEl.innerText.trim() : (cells[1] ? cells[1].innerText.trim() : '');
            const marca = cells[2] ? cells[2].innerText.trim() : '';
            const modelo = cells[3] ? cells[3].innerText.trim() : '';
            subtitle = `${marca} ${modelo}`.trim();
            badge = cells[4] ? cells[4].innerText.trim() : '';
            valNumeric = parseNumber(badge);
        } else if (isStudent) {
            const photoImg = row.querySelector('.student-photo');
            iconHtml = photoImg ? `<img src="${photoImg.getAttribute('src')}" alt="Foto">` : `<i class="fa-solid fa-user-graduate"></i>`;
            title = cells[1] ? cells[1].innerText.trim() : '';
            subtitle = cells[2] ? cells[2].innerText.trim() : ''; // Curso
            badge = cells[4] ? `CPF: ${cells[4].innerText.trim()}` : '';
        } else if (isTeacher) {
            iconHtml = `<i class="fa-solid fa-chalkboard-user"></i>`;
            title = cells[0] ? cells[0].innerText.trim() : '';
            subtitle = cells[4] ? cells[4].innerText.trim() : ''; // Graduação / Titulação
            badge = cells[3] ? `Tel: ${cells[3].innerText.trim()}` : '';
        } else if (isCourse) {
            iconHtml = `<i class="fa-solid fa-book-open"></i>`;
            title = cells[0] ? cells[0].innerText.trim() : '';
            subtitle = cells[1] ? cells[1].innerText.trim() : '';
            const cargaText = cells[2] ? cells[2].innerText.trim() : '0';
            badge = cargaText;
            valNumeric = parseNumber(cargaText);
        } else if (isDiscipline) {
            iconHtml = `<i class="fa-solid fa-book"></i>`;
            title = cells[0] ? cells[0].innerText.trim() : '';
            const sigla = cells[1] ? cells[1].innerText.trim() : '';
            const curso = cells[3] ? cells[3].innerText.trim() : '';
            subtitle = `${sigla} • ${curso}`.trim();
            badge = cells[2] ? cells[2].innerText.trim() : '';
            valNumeric = parseNumber(badge);
        } else if (isOrder) {
            iconHtml = `<i class="fa-solid fa-receipt"></i>`;
            title = cells[0] ? `Pedido ${cells[0].innerText.trim()}` : '';
            subtitle = cells[1] ? `Aluno: ${cells[1].innerText.trim()}` : '';
            badge = cells[4] ? cells[4].innerText.trim() : '';
            valNumeric = parseNumber(badge);
        }

        return {
            element: row,
            originalIndex: index,
            id: row.getAttribute('data-id') || String(index),
            title: title || (cells[0] ? cells[0].innerText.trim() : `Item #${index + 1}`),
            subtitle: subtitle,
            badge: badge,
            iconHtml: iconHtml,
            valNumeric: valNumeric,
            textContent: textContent,
            attr1: (row.getAttribute('data-attr1') || subtitle || '').trim().toLowerCase(),
            attr2: (row.getAttribute('data-attr2') || badge || '').trim().toLowerCase(),
            cells: cells
        };
    });

    // Povoar dinamicamente os selects de filtro caso estejam vazios
    popularSelectDinamico(filterSelect1, itemsData.map(i => i.attr1));
    popularSelectDinamico(filterSelect2, itemsData.map(i => i.attr2));

    let selectedSuggestionIndex = -1;
    let debounceTimer = null;

    // -------------------------------------------------------------
    // 1. AUTOCOMPLETE / SUGESTÕES DE BUSCA EM TEMPO REAL
    // -------------------------------------------------------------
    if (searchInput && suggestionsDropdown) {
        searchInput.addEventListener('input', (e) => {
            const query = e.target.value.trim();
            if (clearSearchBtn) {
                clearSearchBtn.style.display = query ? 'block' : 'none';
            }

            clearTimeout(debounceTimer);
            debounceTimer = setTimeout(() => {
                applyAllFilters();
                if (query.length >= 1) {
                    carregarSugestoes(query);
                } else {
                    fecharSugestoes();
                }
            }, 160);
        });

        // Navegação por teclado nas sugestões
        searchInput.addEventListener('keydown', (e) => {
            const items = suggestionsDropdown.querySelectorAll('.suggestion-item');
            if (!suggestionsDropdown.classList.contains('show') || items.length === 0) {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    applyAllFilters();
                }
                return;
            }

            if (e.key === 'ArrowDown') {
                e.preventDefault();
                selectedSuggestionIndex = (selectedSuggestionIndex + 1) % items.length;
                updateSelectedSuggestion(items);
            } else if (e.key === 'ArrowUp') {
                e.preventDefault();
                selectedSuggestionIndex = (selectedSuggestionIndex - 1 + items.length) % items.length;
                updateSelectedSuggestion(items);
            } else if (e.key === 'Enter') {
                e.preventDefault();
                if (selectedSuggestionIndex >= 0 && items[selectedSuggestionIndex]) {
                    items[selectedSuggestionIndex].click();
                } else {
                    fecharSugestoes();
                    applyAllFilters();
                }
            } else if (e.key === 'Escape') {
                fecharSugestoes();
            }
        });

        // Fechar ao clicar fora
        document.addEventListener('click', (e) => {
            if (searchWrapper && !searchWrapper.contains(e.target)) {
                fecharSugestoes();
            }
        });

        // Botão de limpar
        if (clearSearchBtn) {
            clearSearchBtn.addEventListener('click', () => {
                searchInput.value = '';
                clearSearchBtn.style.display = 'none';
                fecharSugestoes();
                searchInput.focus();
                applyAllFilters();
            });
        }
    }

    function carregarSugestoes(query) {
        const queryLower = query.toLowerCase();

        // Se for produtos e houver endpoint, tenta backend, com fallback local imediato
        if (isProduct) {
            fetch(`/produtos/api/sugestoes?termo=${encodeURIComponent(query)}`)
                .then(res => res.ok ? res.json() : Promise.reject())
                .then(data => {
                    const adaptadas = data.map(d => ({
                        id: d.id,
                        title: d.descricao,
                        subtitle: `${d.marca || ''} ${d.modelo || ''}`.trim(),
                        badge: typeof d.valor === 'number' ? `R$ ${d.valor.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}` : '',
                        iconHtml: d.fotoUrl ? `<img src="${d.fotoUrl}" alt="Foto">` : `<i class="fa-solid fa-box-open"></i>`
                    }));
                    renderizarSugestoes(adaptadas, query);
                })
                .catch(() => {
                    buscarLocalmente(queryLower);
                });
        } else {
            buscarLocalmente(queryLower);
        }
    }

    function buscarLocalmente(queryLower) {
        const matches = itemsData.filter(item =>
            item.title.toLowerCase().includes(queryLower) ||
            item.subtitle.toLowerCase().includes(queryLower) ||
            item.badge.toLowerCase().includes(queryLower) ||
            item.textContent.includes(queryLower)
        ).slice(0, 8);
        renderizarSugestoes(matches, queryLower);
    }

    function renderizarSugestoes(sugestoes, query) {
        suggestionsDropdown.innerHTML = '';
        selectedSuggestionIndex = -1;

        if (!sugestoes || sugestoes.length === 0) {
            suggestionsDropdown.innerHTML = `
                <div class="suggestion-empty">
                    <i class="fa-solid fa-magnifying-glass"></i>
                    Nenhum resultado correspondente a "<strong>${escapeHtml(query)}</strong>"
                </div>
            `;
            suggestionsDropdown.classList.add('show');
            return;
        }

        const header = document.createElement('div');
        header.className = 'suggestions-header';
        header.innerHTML = `
            <span><i class="fa-solid fa-bolt"></i> Sugestões Inteligentes</span>
            <span>${sugestoes.length} resultado(s)</span>
        `;
        suggestionsDropdown.appendChild(header);

        sugestoes.forEach((item) => {
            const div = document.createElement('div');
            div.className = 'suggestion-item';
            div.setAttribute('role', 'option');

            const highlightedTitle = destacarTermo(item.title, query);
            const highlightedSub = destacarTermo(item.subtitle, query);

            div.innerHTML = `
                <div class="suggestion-thumb">${item.iconHtml}</div>
                <div class="suggestion-info">
                    <div class="suggestion-title">${highlightedTitle}</div>
                    ${item.subtitle ? `<div class="suggestion-meta">${highlightedSub}</div>` : ''}
                </div>
                ${item.badge ? `<div class="suggestion-price">${escapeHtml(item.badge)}</div>` : ''}
            `;

            div.addEventListener('click', () => {
                searchInput.value = item.title;
                if (clearSearchBtn) clearSearchBtn.style.display = 'block';
                fecharSugestoes();
                applyAllFilters();

                // Destaque visual da linha correspondente na tabela
                const matchedItem = itemsData.find(i =>
                    (item.id && String(i.id) === String(item.id)) ||
                    i.title.toLowerCase() === item.title.toLowerCase()
                );
                if (matchedItem && matchedItem.element) {
                    matchedItem.element.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    matchedItem.element.classList.remove('row-highlight');
                    void matchedItem.element.offsetWidth;
                    matchedItem.element.classList.add('row-highlight');
                }
            });

            suggestionsDropdown.appendChild(div);
        });

        suggestionsDropdown.classList.add('show');
    }

    function updateSelectedSuggestion(items) {
        items.forEach((it, idx) => {
            if (idx === selectedSuggestionIndex) {
                it.classList.add('selected');
                it.scrollIntoView({ block: 'nearest' });
            } else {
                it.classList.remove('selected');
            }
        });
    }

    function fecharSugestoes() {
        if (suggestionsDropdown) {
            suggestionsDropdown.classList.remove('show');
            suggestionsDropdown.innerHTML = '';
            selectedSuggestionIndex = -1;
        }
    }

    // -------------------------------------------------------------
    // 2. FILTROS DE PESQUISA MULTIFACETADOS E ORDENAÇÃO
    // -------------------------------------------------------------
    if (filterSelect1) filterSelect1.addEventListener('change', () => applyAllFilters());
    if (filterSelect2) filterSelect2.addEventListener('change', () => applyAllFilters());
    if (filterMinInput) filterMinInput.addEventListener('input', () => applyAllFilters());
    if (filterMaxInput) filterMaxInput.addEventListener('input', () => applyAllFilters());
    if (sortSelect) sortSelect.addEventListener('change', () => applyAllFilters());

    if (clearFiltersBtn) {
        clearFiltersBtn.addEventListener('click', () => resetAllFilters());
    }

    function applyAllFilters() {
        const query = searchInput ? searchInput.value.trim().toLowerCase() : '';
        const sel1 = filterSelect1 ? filterSelect1.value.trim().toLowerCase() : '';
        const sel2 = filterSelect2 ? filterSelect2.value.trim().toLowerCase() : '';
        const minVal = filterMinInput && filterMinInput.value !== '' ? parseFloat(filterMinInput.value) : null;
        const maxVal = filterMaxInput && filterMaxInput.value !== '' ? parseFloat(filterMaxInput.value) : null;
        const sortMode = sortSelect ? sortSelect.value : 'default';

        const matchedItems = itemsData.filter(item => {
            // Busca textual global
            if (query && !item.textContent.includes(query)) {
                return false;
            }

            // Filtro 1 (ex: Curso, Marca, Titulação, etc.)
            if (sel1 && !item.textContent.includes(sel1) && !item.attr1.includes(sel1)) {
                return false;
            }

            // Filtro 2 (ex: Cidade, Professor, etc.)
            if (sel2 && !item.textContent.includes(sel2) && !item.attr2.includes(sel2)) {
                return false;
            }

            // Filtro Numérico Mínimo (Preço, Carga Horária, Total)
            if (minVal !== null && !isNaN(minVal) && item.valNumeric < minVal) {
                return false;
            }

            // Filtro Numérico Máximo (Preço, Carga Horária, Total)
            if (maxVal !== null && !isNaN(maxVal) && item.valNumeric > maxVal) {
                return false;
            }

            return true;
        });

        // Ordenação
        matchedItems.sort((a, b) => {
            switch (sortMode) {
                case 'name-asc':
                    return a.title.localeCompare(b.title, 'pt-BR');
                case 'name-desc':
                    return b.title.localeCompare(a.title, 'pt-BR');
                case 'val-asc':
                case 'price-asc':
                case 'hours-asc':
                    return a.valNumeric - b.valNumeric;
                case 'val-desc':
                case 'price-desc':
                case 'hours-desc':
                    return b.valNumeric - a.valNumeric;
                default:
                    return a.originalIndex - b.originalIndex;
            }
        });

        const matchedElementsSet = new Set(matchedItems.map(i => i.element));

        const prevEmpty = tbody.querySelector('.search-empty-row');
        if (prevEmpty) prevEmpty.remove();

        itemsData.forEach(i => {
            if (!matchedElementsSet.has(i.element)) {
                i.element.style.display = 'none';
            }
        });

        matchedItems.forEach(i => {
            i.element.style.display = '';
            tbody.appendChild(i.element);
        });

        const visibleCount = matchedItems.length;
        if (countDisplay) {
            countDisplay.innerText = visibleCount;
        }

        // Estado vazio se 0 resultados
        if (visibleCount === 0 && totalOriginal > 0) {
            const emptyTr = document.createElement('tr');
            emptyTr.className = 'search-empty-row';
            const colSpan = table.querySelector('thead tr') ? table.querySelector('thead tr').children.length : 8;
            emptyTr.innerHTML = `
                <td colspan="${colSpan}" style="text-align: center; padding: 2.5rem 1rem; color: var(--text-muted);">
                    <i class="fa-solid fa-filter-circle-xmark" style="font-size: 2.2rem; display: block; margin-bottom: 0.6rem; color: var(--c-primary-400);"></i>
                    <p style="margin: 0; font-size: 1rem; font-weight: 600; color: var(--text-primary);">Nenhum registro encontrado com os filtros aplicados.</p>
                    <p style="margin: 4px 0 14px 0; font-size: 0.85rem;">Tente ajustar as palavras-chave ou as opções de filtro.</p>
                    <button type="button" class="btn btn-sm btn-outline-danger" id="btn-empty-reset" style="border-radius: 20px; padding: 4px 18px; font-weight: 600;">
                        <i class="fa-solid fa-rotate-left"></i> Redefinir Filtros
                    </button>
                </td>
            `;
            tbody.appendChild(emptyTr);

            const resetBtn = document.getElementById('btn-empty-reset');
            if (resetBtn) {
                resetBtn.addEventListener('click', resetAllFilters);
            }
        }

        // Renderizar chips de filtros ativos
        renderActiveChips({
            query,
            sel1: filterSelect1 && filterSelect1.value ? (filterSelect1.options[filterSelect1.selectedIndex]?.text || filterSelect1.value) : '',
            sel2: filterSelect2 && filterSelect2.value ? (filterSelect2.options[filterSelect2.selectedIndex]?.text || filterSelect2.value) : '',
            minVal,
            maxVal,
            sortMode
        });
    }

    function renderActiveChips({ query, sel1, sel2, minVal, maxVal, sortMode }) {
        if (!activeFiltersContainer || !activeFiltersList) return;

        activeFiltersList.innerHTML = '';
        const chips = [];

        if (query) {
            chips.push({
                label: `Busca: "${query}"`,
                clear: () => {
                    if (searchInput) searchInput.value = '';
                    if (clearSearchBtn) clearSearchBtn.style.display = 'none';
                    applyAllFilters();
                }
            });
        }

        if (sel1) {
            chips.push({
                label: sel1,
                clear: () => {
                    if (filterSelect1) filterSelect1.value = '';
                    applyAllFilters();
                }
            });
        }

        if (sel2) {
            chips.push({
                label: sel2,
                clear: () => {
                    if (filterSelect2) filterSelect2.value = '';
                    applyAllFilters();
                }
            });
        }

        if (minVal !== null && !isNaN(minVal) && maxVal !== null && !isNaN(maxVal)) {
            chips.push({
                label: `Faixa: ${minVal} até ${maxVal}`,
                clear: () => {
                    if (filterMinInput) filterMinInput.value = '';
                    if (filterMaxInput) filterMaxInput.value = '';
                    applyAllFilters();
                }
            });
        } else if (minVal !== null && !isNaN(minVal)) {
            chips.push({
                label: `Mínimo: ${minVal}`,
                clear: () => {
                    if (filterMinInput) filterMinInput.value = '';
                    applyAllFilters();
                }
            });
        } else if (maxVal !== null && !isNaN(maxVal)) {
            chips.push({
                label: `Máximo: ${maxVal}`,
                clear: () => {
                    if (filterMaxInput) filterMaxInput.value = '';
                    applyAllFilters();
                }
            });
        }

        if (sortMode && sortMode !== 'default') {
            const sortLabel = sortSelect.options[sortSelect.selectedIndex]?.text || 'Ordenação';
            chips.push({
                label: `Ordem: ${sortLabel}`,
                clear: () => {
                    if (sortSelect) sortSelect.value = 'default';
                    applyAllFilters();
                }
            });
        }

        if (chips.length > 0) {
            activeFiltersContainer.style.display = 'flex';
            chips.forEach(chip => {
                const tag = document.createElement('span');
                tag.className = 'filter-chip';
                tag.innerHTML = `
                    <span>${escapeHtml(chip.label)}</span>
                    <span class="filter-chip-remove" title="Remover filtro">&times;</span>
                `;
                tag.querySelector('.filter-chip-remove').addEventListener('click', chip.clear);
                activeFiltersList.appendChild(tag);
            });
        } else {
            activeFiltersContainer.style.display = 'none';
        }
    }

    function resetAllFilters() {
        if (searchInput) searchInput.value = '';
        if (clearSearchBtn) clearSearchBtn.style.display = 'none';
        if (filterSelect1) filterSelect1.value = '';
        if (filterSelect2) filterSelect2.value = '';
        if (filterMinInput) filterMinInput.value = '';
        if (filterMaxInput) filterMaxInput.value = '';
        if (sortSelect) sortSelect.value = 'default';

        fecharSugestoes();
        applyAllFilters();
    }

    function popularSelectDinamico(selectEl, valores) {
        if (!selectEl || selectEl.options.length > 1) return;
        const unicos = [...new Set(valores.filter(Boolean))].sort((a, b) => a.localeCompare(b, 'pt-BR'));
        unicos.forEach(v => {
            const opt = document.createElement('option');
            opt.value = v;
            opt.textContent = capitalizar(v);
            selectEl.appendChild(opt);
        });
    }

    // Utilitários
    function parseNumber(text) {
        if (!text) return 0;
        const cleaned = text.replace(/[^\d,\.-]/g, '').replace(/\./g, '').replace(',', '.');
        const num = parseFloat(cleaned);
        return isNaN(num) ? 0 : num;
    }

    function destacarTermo(texto, termo) {
        if (!termo || !texto) return escapeHtml(texto || '');
        const regex = new RegExp(`(${escapeRegex(termo)})`, 'gi');
        return escapeHtml(texto).replace(regex, '<mark>$1</mark>');
    }

    function escapeHtml(str) {
        if (!str) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    }

    function escapeRegex(str) {
        return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    }

    function capitalizar(str) {
        if (!str) return '';
        return str.charAt(0).toUpperCase() + str.slice(1);
    }
}
