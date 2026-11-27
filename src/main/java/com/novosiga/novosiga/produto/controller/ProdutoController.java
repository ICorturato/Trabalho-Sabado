package com.novosiga.novosiga.produto.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.novosiga.novosiga.produto.dto.ProdutoSugestaoDTO;
import com.novosiga.novosiga.produto.entity.Produto;
import com.novosiga.novosiga.produto.service.ProdutoService;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping("/listar")
    public String listar(
            @RequestParam(value = "marca", required = false) String marcaFiltro,
            @RequestParam(value = "precoMin", required = false) Double precoMin,
            @RequestParam(value = "precoMax", required = false) Double precoMax,
            @RequestParam(value = "busca", required = false) String termoBusca,
            Model model) {
        List<Produto> todosProdutos = produtoService.findAll();

        List<String> marcas = todosProdutos.stream()
                .map(Produto::getMarcaProduto)
                .filter(m -> m != null && !m.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        model.addAttribute("produtos", todosProdutos);
        model.addAttribute("marcasDisponiveis", marcas);
        model.addAttribute("filtroMarca", marcaFiltro);
        model.addAttribute("filtroPrecoMin", precoMin);
        model.addAttribute("filtroPrecoMax", precoMax);
        model.addAttribute("filtroBusca", termoBusca);
        return "produto/listarProdutos";
    }

    @GetMapping("/api/sugestoes")
    @ResponseBody
    public ResponseEntity<List<ProdutoSugestaoDTO>> obterSugestoes(
            @RequestParam(value = "termo", required = false, defaultValue = "") String termo) {
        List<Produto> produtos = produtoService.findAll();
        String termoLower = termo != null ? termo.toLowerCase().trim() : "";
        List<ProdutoSugestaoDTO> sugestoes = produtos.stream()
                .filter(p -> {
                    if (termoLower.isEmpty()) return true;
                    String desc = p.getDescricaoProduto() != null ? p.getDescricaoProduto().toLowerCase() : "";
                    String marca = p.getMarcaProduto() != null ? p.getMarcaProduto().toLowerCase() : "";
                    String modelo = p.getModeloProduto() != null ? p.getModeloProduto().toLowerCase() : "";
                    return desc.contains(termoLower) || marca.contains(termoLower) || modelo.contains(termoLower);
                })
                .limit(8)
                .map(p -> new ProdutoSugestaoDTO(
                        p.getIdProduto(),
                        p.getDescricaoProduto(),
                        p.getMarcaProduto(),
                        p.getModeloProduto(),
                        p.getValorProduto(),
                        p.getFotoProduto() != null ? "/produtos/foto/" + p.getIdProduto() : null
                ))
                .toList();
        return ResponseEntity.ok(sugestoes);
    }

    @GetMapping("/criar")
    public String criarForm(Model model) {
        model.addAttribute("produto", new Produto());
        return "produto/formularioProduto";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Produto produto = produtoService.findById(id);
        if (produto == null) {
            return "redirect:/produtos/listar";
        }
        model.addAttribute("produto", produto);
        return "produto/formularioProduto";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Produto produto, @RequestParam("foto") MultipartFile foto, RedirectAttributes redirectAttributes) {
        try {
            if (produto.getDescricaoProduto() != null) {
                String desc = produto.getDescricaoProduto().trim();
                produto.setDescricaoProduto(desc.length() > 120 ? desc.substring(0, 120) : desc);
            }
            if (produto.getMarcaProduto() != null) {
                String marca = produto.getMarcaProduto().trim();
                produto.setMarcaProduto(marca.length() > 60 ? marca.substring(0, 60) : marca);
            }
            if (produto.getModeloProduto() != null) {
                String modelo = produto.getModeloProduto().trim();
                produto.setModeloProduto(modelo.length() > 80 ? modelo.substring(0, 80) : modelo);
            }

            if (!foto.isEmpty()) {
                produto.setFotoProduto(foto.getBytes());
                produto.setTipoFoto(foto.getContentType());
            } else if (produto.getIdProduto() != null) {
                Produto produtoExistente = produtoService.findById(produto.getIdProduto());
                if (produtoExistente != null) {
                    produto.setFotoProduto(produtoExistente.getFotoProduto());
                    produto.setTipoFoto(produtoExistente.getTipoFoto());
                }
            }
            produtoService.save(produto);
            redirectAttributes.addFlashAttribute("sucesso", "Produto salvo com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar produto: " + e.getMessage());
        }
        return "redirect:/produtos/listar";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            produtoService.deleteById(id);
            redirectAttributes.addFlashAttribute("sucesso", "Produto excluído com sucesso!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("erro", "O produto não pode ser excluído por estar vinculado a pedidos existentes.");
        }
        return "redirect:/produtos/listar";
    }

    @GetMapping("/foto/{id}")
    public ResponseEntity<byte[]> foto(@PathVariable Integer id) {
        Produto produto = produtoService.findById(id);
        if (produto == null || produto.getFotoProduto() == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType = MediaType.IMAGE_JPEG;
        if (produto.getTipoFoto() != null && !produto.getTipoFoto().isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(produto.getTipoFoto());
            } catch (Exception ignored) {
            }
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(produto.getFotoProduto());
    }
}
