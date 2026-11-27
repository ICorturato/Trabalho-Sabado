/**
 * RECURSOS DE ENCONTRABILIDADE:
 * 1. Campo de Pesquisa com Sugestões de Busca (Autocomplete) [Recurso 8]
 * 2. Filtros de Pesquisa Multifacetados (Marca, Faixa de Preço, Ordenação) [Recurso 3]
 * Sistema Novo Siga
 */

document.addEventListener('DOMContentLoaded', () => {
    initProdutosFindability();
});

function initProdutosFindability() {
    const table = document.querySelector('table.product-table');
    if (!table) return;

    const tbody = table.querySelector('tbody');
    if (!tbody) return;

    // Elementos de Busca e Sugestões
    const searchInput = document.getElementById('table-search-input');
    const searchWrapper = document.getElementById('search-box-wrapper');
    const clearSearchBtn = document.getElementById('search-clear-btn');
    const suggestionsDropdown = document.getElementById('search-suggestions-dropdown');

    // Elementos de Filtro
    const brandSelect = document.getElementById('filter-brand');
    const minPriceInput = document.getElementById('filter-min-price');
    const maxPriceInput = document.getElementById('filter-max-price');
    const sortSelect = document.getElementById('filter-sort');
    const clearFiltersBtn = document.getElementById('btn-clear-filters');
    const activeFiltersContainer = document.getElementById('active-filters-container');
    const activeFiltersList = document.getElementById('active-filters-list');
    const countDisplay = document.getElementById('table-count-value');

    // Cache inicial de linhas da tabela
    const originalRows = Array.from(tbody.querySelectorAll('tr:not(.empty-row)'));
    const totalOriginal = originalRows.length;

    // Cache de dados dos produtos extraídos da tabela
    const productsData = originalRows.map((row, index) => {
        const photoImg = row.querySelector('.product-photo');
        const photoSrc = photoImg ? photoImg.getAttribute('src') : null;
        const nameEl = row.querySelector('.product-name');
        const desc = nameEl ? nameEl.innerText.trim() : '';

        const cells = row.querySelectorAll('td');
        const marca = cells.length > 2 ? cells[2].innerText.trim() : '';
        const modelo = cells.length > 3 ? cells[3].innerText.trim() : '';
        const valText = cells.length > 4 ? cells[4].innerText.trim() : '0';

        // Converte "R$ 1.250,50" -> 1250.50
        const numericVal = parseCurrency(valText);

        return {
            element: row,
            originalIndex: index,
            id: row.getAttribute('data-id') || String(index),
            descricao: desc,
            marca: marca,
            modelo: modelo,
            valor: numericVal,
            valorFormatado: valText,
            fotoSrc: photoSrc
        };
    });

    // Povoar dinamicamente o select de marcas caso ainda não esteja completo
    if (brandSelect && brandSelect.options.length <= 1) {
        const marcasUnicas = [...new Set(productsData.map(p => p.marca).filter(Boolean))].sort((a, b) => a.localeCompare(b, 'pt-BR'));
        marcasUnicas.forEach(m => {
            const opt = document.createElement('option');
            opt.value = m;
            const count = productsData.filter(p => p.marca.toLowerCase() === m.toLowerCase()).length;
            opt.textContent = `${m} (${count})`;
            brandSelect.appendChild(opt);
        });
    }

    // Variáveis de controle para sugestões
    let selectedSuggestionIndex = -1;
    let debounceTimer = null;

    // -------------------------------------------------------------
    // 1. AUTOCOMPLETE / SUGESTÕES DE BUSCA (Recurso 8)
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
            }, 180);
        });

        // Navegação por teclado nas sugestões (Cima, Baixo, Enter, Esc)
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

        // Botão de limpar texto da busca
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

        // Tenta buscar via endpoint REST /produtos/api/sugestoes; caso falhe, usa dados locais
        fetch(`/produtos/api/sugestoes?termo=${encodeURIComponent(query)}`)
            .then(res => {
                if (!res.ok) throw new Error('API offline');
                return res.json();
            })
            .then(data => {
                renderizarSugestoes(data, query);
            })
            .catch(() => {
                // Fallback local caso o endpoint não responda
                const locais = productsData.filter(p =>
                    p.descricao.toLowerCase().includes(queryLower) ||
                    p.marca.toLowerCase().includes(queryLower) ||
                    p.modelo.toLowerCase().includes(queryLower)
                ).slice(0, 8);
                renderizarSugestoes(locais, query);
            });
    }

    function renderizarSugestoes(sugestoes, query) {
        suggestionsDropdown.innerHTML = '';
        selectedSuggestionIndex = -1;

        if (!sugestoes || sugestoes.length === 0) {
            suggestionsDropdown.innerHTML = `
                <div class="suggestion-empty">
                    <i class="fa-solid fa-magnifying-glass"></i>
                    Nenhum produto correspondente a "<strong>${escapeHtml(query)}</strong>"
                </div>
            `;
            suggestionsDropdown.classList.add('show');
            return;
        }

        const header = document.createElement('div');
        header.className = 'suggestions-header';
        header.innerHTML = `
            <span><i class="fa-solid fa-bolt"></i> Sugestões de Busca</span>
            <span>${sugestoes.length} encontrado(s)</span>
        `;
        suggestionsDropdown.appendChild(header);

        sugestoes.forEach((item) => {
            const div = document.createElement('div');
            div.className = 'suggestion-item';
            div.setAttribute('role', 'option');

            const fotoHtml = (item.fotoUrl || item.fotoSrc)
                ? `<div class="suggestion-thumb"><img src="${item.fotoUrl || item.fotoSrc}" alt="Foto"></div>`
                : `<div class="suggestion-thumb"><i class="fa-solid fa-box-open"></i></div>`;

            const highlightedTitle = destacarTermo(item.descricao, query);
            const precoFormatado = typeof item.valor === 'number'
                ? `R$ ${item.valor.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`
                : (item.valorFormatado || 'R$ 0,00');

            div.innerHTML = `
                ${fotoHtml}
                <div class="suggestion-info">
                    <div class="suggestion-title">${highlightedTitle}</div>
                    <div class="suggestion-meta">
                        <span><i class="fa-solid fa-tag"></i> ${escapeHtml(item.marca || 'Sem marca')}</span>
                        ${item.modelo ? `<span>• ${escapeHtml(item.modelo)}</span>` : ''}
                    </div>
                </div>
                <div class="suggestion-price">${precoFormatado}</div>
            `;

            div.addEventListener('click', () => {
                searchInput.value = item.descricao;
                if (clearSearchBtn) clearSearchBtn.style.display = 'block';
                fecharSugestoes();
                applyAllFilters();

                // Destaque visual temporário da linha correspondente na tabela
                const matchedRow = productsData.find(p =>
                    (item.id && String(p.id) === String(item.id)) ||
                    p.descricao.toLowerCase() === item.descricao.toLowerCase()
                );
                if (matchedRow && matchedRow.element) {
                    matchedRow.element.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    matchedRow.element.classList.remove('row-highlight');
                    void matchedRow.element.offsetWidth; // trigger reflow
                    matchedRow.element.classList.add('row-highlight');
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
    // 2. FILTROS DE PESQUISA (Recurso 3)
    // -------------------------------------------------------------
    if (brandSelect) {
        brandSelect.addEventListener('change', () => applyAllFilters());
    }
    if (minPriceInput) {
        minPriceInput.addEventListener('input', () => applyAllFilters());
    }
    if (maxPriceInput) {
        maxPriceInput.addEventListener('input', () => applyAllFilters());
    }
    if (sortSelect) {
        sortSelect.addEventListener('change', () => applyAllFilters());
    }

    if (clearFiltersBtn) {
        clearFiltersBtn.addEventListener('click', () => {
            resetAllFilters();
        });
    }

    function applyAllFilters() {
        const query = searchInput ? searchInput.value.trim().toLowerCase() : '';
        const selectedBrand = brandSelect ? brandSelect.value.trim().toLowerCase() : '';
        const minPrice = minPriceInput && minPriceInput.value ? parseFloat(minPriceInput.value) : null;
        const maxPrice = maxPriceInput && maxPriceInput.value ? parseFloat(maxPriceInput.value) : null;
        const sortMode = sortSelect ? sortSelect.value : 'default';

        // Filtragem
        const matchedProducts = productsData.filter(p => {
            // Filtro de Texto (busca)
            if (query) {
                const matchDesc = p.descricao.toLowerCase().includes(query);
                const matchMarca = p.marca.toLowerCase().includes(query);
                const matchModelo = p.modelo.toLowerCase().includes(query);
                if (!matchDesc && !matchMarca && !matchModelo) return false;
            }

            // Filtro de Marca
            if (selectedBrand && p.marca.toLowerCase() !== selectedBrand) {
                return false;
            }

            // Filtro de Preço Mínimo
            if (minPrice !== null && !isNaN(minPrice) && p.valor < minPrice) {
                return false;
            }

            // Filtro de Preço Máximo
            if (maxPrice !== null && !isNaN(maxPrice) && p.valor > maxPrice) {
                return false;
            }

            return true;
        });

        // Ordenação
        matchedProducts.sort((a, b) => {
            switch (sortMode) {
                case 'price-asc':
                    return a.valor - b.valor;
                case 'price-desc':
                    return b.valor - a.valor;
                case 'name-asc':
                    return a.descricao.localeCompare(b.descricao, 'pt-BR');
                case 'name-desc':
                    return b.descricao.localeCompare(a.descricao, 'pt-BR');
                default:
                    return a.originalIndex - b.originalIndex;
            }
        });

        // Reordenar e alternar visibilidade no DOM
        const matchedElementsSet = new Set(matchedProducts.map(p => p.element));

        // Remove mensagem vazia prévia
        const prevEmpty = tbody.querySelector('.search-empty-row');
        if (prevEmpty) prevEmpty.remove();

        // Oculta linhas que não combinam
        productsData.forEach(p => {
            if (!matchedElementsSet.has(p.element)) {
                p.element.style.display = 'none';
            }
        });

        // Exibe e reposiciona as linhas na ordem certa
        matchedProducts.forEach(p => {
            p.element.style.display = '';
            tbody.appendChild(p.element);
        });

        // Atualiza contador
        const visibleCount = matchedProducts.length;
        if (countDisplay) {
            countDisplay.innerText = visibleCount;
        }

        // Se 0 resultados, adiciona linha amigável com botão de limpar
        if (visibleCount === 0 && totalOriginal > 0) {
            const emptyTr = document.createElement('tr');
            emptyTr.className = 'search-empty-row';
            emptyTr.innerHTML = `
                <td colspan="6" style="text-align: center; padding: 2.5rem 1rem; color: var(--text-muted);">
                    <i class="fa-solid fa-filter-circle-xmark" style="font-size: 2rem; display: block; margin-bottom: 0.6rem; color: var(--c-primary-400);"></i>
                    <p style="margin: 0; font-size: 1rem; font-weight: 600; color: var(--text-primary);">Nenhum produto encontrado com os filtros aplicados.</p>
                    <p style="margin: 4px 0 14px 0; font-size: 0.85rem;">Tente ajustar as palavras-chave ou a faixa de valores.</p>
                    <button type="button" class="btn btn-sm btn-outline-danger" id="btn-empty-reset" style="border-radius: 20px; padding: 4px 16px; font-weight: 600;">
                        <i class="fa-solid fa-rotate-left"></i> Redefinir Todos os Filtros
                    </button>
                </td>
            `;
            tbody.appendChild(emptyTr);

            const resetBtn = document.getElementById('btn-empty-reset');
            if (resetBtn) {
                resetBtn.addEventListener('click', resetAllFilters);
            }
        }

        // Atualizar lista de Chips / Badges de Filtros Ativos
        renderActiveFilters({
            query,
            brand: selectedBrand ? (brandSelect.options[brandSelect.selectedIndex]?.text || selectedBrand) : '',
            minPrice,
            maxPrice,
            sortMode
        });
    }

    function renderActiveFilters({ query, brand, minPrice, maxPrice, sortMode }) {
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

        if (brand) {
            chips.push({
                label: `Marca: ${brand}`,
                clear: () => {
                    if (brandSelect) brandSelect.value = '';
                    applyAllFilters();
                }
            });
        }

        if (minPrice !== null && !isNaN(minPrice) && maxPrice !== null && !isNaN(maxPrice)) {
            chips.push({
                label: `Preço: R$ ${minPrice} a R$ ${maxPrice}`,
                clear: () => {
                    if (minPriceInput) minPriceInput.value = '';
                    if (maxPriceInput) maxPriceInput.value = '';
                    applyAllFilters();
                }
            });
        } else if (minPrice !== null && !isNaN(minPrice)) {
            chips.push({
                label: `Preço mín: R$ ${minPrice}`,
                clear: () => {
                    if (minPriceInput) minPriceInput.value = '';
                    applyAllFilters();
                }
            });
        } else if (maxPrice !== null && !isNaN(maxPrice)) {
            chips.push({
                label: `Preço máx: R$ ${maxPrice}`,
                clear: () => {
                    if (maxPriceInput) maxPriceInput.value = '';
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
                    <span class="filter-chip-remove" title="Remover este filtro">&times;</span>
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
        if (brandSelect) brandSelect.value = '';
        if (minPriceInput) minPriceInput.value = '';
        if (maxPriceInput) maxPriceInput.value = '';
        if (sortSelect) sortSelect.value = 'default';

        fecharSugestoes();
        applyAllFilters();
    }

    // Utilitários
    function parseCurrency(text) {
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
}
