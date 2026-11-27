let itens = [];

function adicionarItem() {
    const produtoInput = document.getElementById("produto").value;
    const quantidade = Number(document.getElementById("quantidade").value);

    if (!produtoInput || !quantidade || quantidade <= 0) {
        alert("Preencha corretamente o produto e a quantidade!");
        return;
    }

    const partes = produtoInput.split(" - ");
    const produtoId = partes[0].trim();
    const produtoNome = partes.slice(1).join(" - ").trim();
    const options = document.querySelectorAll("#listaProdutos option");
    let preco = null;
    let fotoUrl = null;

    options.forEach(opt => {
        if (opt.value === produtoInput) {
            preco = Number(opt.getAttribute("data-preco"));
            fotoUrl = opt.getAttribute("data-foto");
        }
    });

    if (preco === null || isNaN(preco)) {
        alert("Produto inválido! Selecione um produto válido da lista.");
        return;
    }

    const subtotal = quantidade * preco;

    itens.push({
        produto: { idProduto: produtoId },
        nomeProduto: produtoNome,
        fotoUrl: fotoUrl,
        quantidade: quantidade,
        preco: preco,
        subtotal: subtotal
    });

    document.getElementById("produto").value = "";
    document.getElementById("quantidade").value = "1";
    renderTabela();
}

function removerItem(index) {
    itens.splice(index, 1);
    renderTabela();
}

function renderTabela() {
    const tabela = document.getElementById("tabela-itens");
    if (!tabela) return;

    tabela.innerHTML = "";

    if (itens.length === 0) {
        tabela.innerHTML = `<tr class="empty-row"><td colspan="6">Nenhum produto adicionado ao pedido.</td></tr>`;
        const totalEl = document.getElementById("totalPedido");
        if (totalEl) totalEl.innerText = "0,00";
        return;
    }

    let total = 0;

    itens.forEach((item, index) => {
        total += item.subtotal;
        const fotoHtml = item.fotoUrl
            ? `<img class="product-thumb" src="${item.fotoUrl}" alt="${item.nomeProduto}" onerror="this.parentElement.innerHTML='<span class=\\'no-photo\\'><i class=\\'fa-solid fa-box\\'></i></span>';" />`
            : `<span class="no-photo"><i class="fa-solid fa-box"></i></span>`;

        tabela.innerHTML += `
            <tr>
                <td>${fotoHtml}</td>
                <td><strong>${item.nomeProduto}</strong></td>
                <td>${item.quantidade}</td>
                <td>R$ ${item.preco.toFixed(2).replace('.', ',')}</td>
                <td>R$ ${item.subtotal.toFixed(2).replace('.', ',')}</td>
                <td>
                    <button type="button" class="btn-action btn-delete" onclick="removerItem(${index})">
                        <i class="fa-solid fa-trash"></i> Remover
                    </button>
                </td>
            </tr>
        `;
    });

    const totalEl = document.getElementById("totalPedido");
    if (totalEl) {
        totalEl.innerText = total.toFixed(2).replace('.', ',');
    }
}

function salvarPedido() {
    const alunoInput = document.getElementById("aluno").value;

    if (!alunoInput) {
        alert("Selecione um aluno antes de salvar!");
        return;
    }

    if (itens.length === 0) {
        alert("Adicione ao menos um produto ao pedido!");
        return;
    }

    const alunoId = alunoInput.split(" - ")[0].trim();

    const pedido = {
        aluno: { idAluno: alunoId },
        itens: itens
    };

    fetch("/pedidos", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(pedido)
    })
    .then(res => {
        if (!res.ok) {
            throw new Error("Falha ao salvar pedido: " + res.status);
        }
        return res.json();
    })
    .then(() => {
        alert("Pedido salvo com sucesso!");
        location.href = "/pedidos/listar";
    })
    .catch(err => {
        alert("Erro ao salvar o pedido. Tente novamente.");
        console.error(err);
    });
}
