# Sistema Novo Siga - Gestão Acadêmica Integrada

> **Disciplina:** Projeto de Encontrabilidade  
> **Curso:** Tecnologia em Sistemas para Internet  
> **Avaliação Final:** Recursos de Encontrabilidade em Projetos Web  

---

## 👥 Identificação da Equipe

- **Integrante 1:** Igor Teixeira Corturato
- **Integrante 2:** Elisa Mendonça Rodrigues
- **Integrante 3:** Clara Mendonça Rodrigues

---

## 📖 Descrição do Projeto

O **Sistema Novo Siga** é uma aplicação web completa voltada para a gestão acadêmica e catálogo de produtos e serviços institucionais. O sistema permite o gerenciamento integrado de:
- **Alunos** (matrículas, dados cadastrais e visualização por curso);
- **Professores** (titulações, especialidades e alocações);
- **Cursos e Disciplinas** (matrizes curriculares, cargas horárias e docentes responsáveis);
- **Produtos / Catálogo Acadêmico** (equipamentos, materiais didáticos, marcas, preços e fotos);
- **Pedidos** (controle de compras e valores financeiros);
- **Relatórios** (exportação e geração de relatórios oficiais em formato PDF).

Para atender aos objetivos pedagógicos e práticos da disciplina de **Encontrabilidade**, foram selecionados e implementados **três recursos avançados de encontrabilidade**, garantindo que o usuário consiga localizar informações com agilidade, clareza espacial e precisão.

---

## 🔍 Recursos de Encontrabilidade Implementados em Todo o Sistema

A aplicação conta com uma **suíte completa e universal de encontrabilidade** aplicada a **todos os módulos cadastrais do sistema** (Alunos, Professores, Cursos, Disciplinas, Pedidos e Produtos):

### 1. Filtros de Pesquisa Multifacetados e Específicos por Módulo (Recurso 3)
- **Onde foi aplicado:** Em todas as listagens cadastrais do sistema:
  - **Produtos (`/produtos/listar`):** Filtro por Marca, Faixa de Preço (R$ Mín e Máx) e Ordenação por valor ou nome.
  - **Alunos (`/alunos/listar`):** Filtro por Curso de graduação, Cidade/Bairro e Ordenação alfabética (A-Z, Z-A).
  - **Professores (`/professores/listar`):** Filtro por Titulação acadêmica (Doutores, Mestres, Especialistas) e Ordenação alfabética.
  - **Cursos (`/cursos/listar`):** Filtro por faixa de Carga Horária curricular (horas mínimas e máximas) e Ordenação por carga ou nome.
  - **Disciplinas (`/disciplinas/listar`):** Filtro por Curso vinculado, Professor responsável e Ordenação curricular.
  - **Pedidos (`/pedidos/listar`):** Filtro por Aluno solicitante, Faixa de Valor Total (R$) e Ordenação cronológica e financeira.
- **Como funciona:**
  - Menus suspensos inteligentes povoados dinamicamente.
  - **Badges/Chips de Filtros Ativos:** Tags visuais mostram os filtros aplicados com remoção individual no botão `✕`.
  - **Contador Dinâmico e Feedback:** Atualização imediata do total de registros e tela de estado vazio (*empty state*) com botão para redefinir filtros.

---

### 2. Breadcrumb / Migalhas de Pão (Recurso 4)
- **Onde foi aplicado:** Em **100%** das páginas internas da aplicação (listagens, formulários de criação/edição e relatórios).
- **Como funciona:**
  - Trilha de navegação estrutural e semântica (`Início > Seção > Ação Atual`).
  - Marcação acessível semântica (`<nav aria-label="breadcrumb">`, `<ol>`, `<li>`, `aria-current="page"`).
  - Links clicáveis para os níveis superiores e botão contextual de retorno rápido (`Voltar`).
- **Contribuição para a Encontrabilidade:** Responde com exatidão: *“Onde estou?”*, *“De onde vim?”* e *“Para onde posso voltar?”*.

---

### 3. Sugestões de Busca Inteligentes / Autocomplete em Tempo Real (Recurso 8)
- **Onde foi aplicado:** Em todos os campos de pesquisa do sistema (`#table-search-input`).
- **Como funciona:**
  - Ao digitar no campo de busca (a partir de 1 caractere), um painel flutuante inteligente exibe sugestões correspondentes em tempo real.
  - **Realce de Termos Coincidentes (`<mark>`):** As letras correspondentes ao que foi digitado ganham destaque amarelo instantâneo.
  - **Visual Rico:** Exibe miniaturas de fotos, avatares, ícones temáticos de cada módulo, subtítulos e badges de identificação (CPF, sigla, horas ou preços).
  - **Navegação por Teclado:** Suporte completo com as setas para cima/baixo (`ArrowUp` / `ArrowDown`), tecla `Enter` para selecionar e `Escape` para fechar.
  - Ao clicar ou selecionar com Enter, a tela rola suavemente até o registro e aplica um efeito visual de pulso (`row-highlight`).

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem & Framework:** Java 17, Spring Boot 3
- **Camada Web & Templates:** Spring MVC, Thymeleaf, Spring Security
- **Persistência de Dados:** Spring Data JPA, Hibernate, PostgreSQL
- **Frontend & Estilização:** HTML5 Semântico, CSS3 Moderno (Custom Properties, Flexbox, CSS Grid), JavaScript Vanilla (ES6+)
- **Bibliotecas Visuais:** Bootstrap 5.3, FontAwesome 6.5, Google Fonts (*Outfit* e *Plus Jakarta Sans*)
- **Gerenciador de Dependências:** Apache Maven (`mvnw`)

---

## 🚀 Instruções para Executar a Aplicação

### Pré-requisitos:
1. **Java JDK 17** ou superior instalado e configurado no PATH.
2. **PostgreSQL** instalado e em execução (ou container Docker equivalente).
   - Banco de dados sugerido: `db_novosiga`
   - Configurações padrão em `src/main/resources/application.properties`:
     ```properties
     spring.datasource.url=jdbc:postgresql://localhost:5432/db_novosiga
     spring.datasource.username=postgres
     spring.datasource.password=123
     spring.jpa.hibernate.ddl-auto=update
     ```

### Passos de Execução:

1. **Clonar ou abrir o repositório:**
   ```bash
   cd novosiga
   ```

2. **Compilar e baixar as dependências:**
   ```bash
   ./mvnw clean compile
   ```
   *(No Windows PowerShell, utilize `.\mvnw.cmd clean compile`)*

3. **Executar a aplicação:**
   ```bash
   ./mvnw spring-boot:run
   ```
   *(No Windows PowerShell, utilize `.\mvnw.cmd spring-boot:run`)*

4. **Acessar no navegador:**
   - URL: [http://localhost:8080](http://localhost:8080)
   - **Usuário Padrão (Administrador):**
     - **Login:** `admin`
     - **Senha:** `admin123`


