# AcademiaDev - Protótipo Clean Architecture

Esse é o protótipo da plataforma de cursos **AcademiaDev**. O foco principal desse projeto não foi só fazer funcionar, mas organizar o código seguindo a **Clean Architecture**. A ideia é ter um sistema fácil de manter, onde a regra de negócio não fica misturada com banco de dados ou telas.

## 1. Organização das Camadas (Regra da Dependência)

Nós dividimos o projeto em três pacotes principais, seguindo a regra de ouro: **quem está dentro não sabe nada de quem está fora**.

* **`domain` (O Coração):**
    * Aqui só colocamos as classes principais (`Student`, `Course`, etc.) e as regras de negócio puras.
    * **Por que fizemos assim:** Essa camada não importa nada de fora. Isso garante que nós podemos mudar o banco de dados, a interface ou qualquer ferramenta que a lógica do nosso sistema continua intacta.

* **`application` (O que o sistema faz):**
    * Aqui ficam os "Casos de Uso", que comandam as ações (tipo `MatricularAluno`).
    * **Por que fizemos assim:** Para salvar dados, essa camada usa apenas **Interfaces**. Ela não faz ideia de como os dados são salvos, só sabe que existe um contrato para isso.

* **`infrastructure` (Detalhes técnicos):**
    * É a camada de fora. Aqui ficam as implementações reais (banco em memória, menus, leitura de arquivos). É a única parte que "conhece" as outras camadas.

---

## 2. Isolando os Detalhes

Seguindo o conceito de que "Banco de Dados e Interface são detalhes", nós isolamos essas partes para não sujar a regra de negócio.

* **Banco em Memória:**
    * Criamos classes "Repository" que usam `Map` e `List` do Java para guardar os dados na memória RAM. Elas ficam na pasta de infraestrutura.
    * **Vantagem:** Se amanhã nós quisermos plugar um MySQL ou PostgreSQL, é só criar classes novas aqui. O resto do código (domain e application) nem vai ficar sabendo da mudança.

* **Exportação CSV:**
    * A classe que gera o CSV (`CsvExporter`) fica isolada em `utils`. O sistema manda os dados brutos e ela se vira para formatar o arquivo. Assim, a regra de negócio não precisa saber lidar com arquivos.

---

## 3. Como tudo se conecta (O Main)

Para fazer as camadas conversarem sem quebrar a regra de dependência, usamos o `Main.java` para ligar os pontos.

Ele funciona como uma "fábrica":
1.  Primeiro, ele cria os repositórios (banco em memória).
2.  Depois, ele cria os Casos de Uso e passa os repositórios para eles (Injeção de Dependência).
3.  Por fim, ele cria os Menus e passa os Casos de Uso prontos.

Dessa forma, as classes de negócio recebem tudo o que precisam pronto, sem precisar dar `new` em coisas que elas não deveriam conhecer.

---

## 4. Estruturas de Dados

Para resolver os problemas sem usar um banco de verdade, escolhemos as seguintes coleções do Java:

* **HashMap:** Usamos para guardar Alunos e Cursos. É ótimo porque a busca é muito rápida e já garante que não vamos ter e-mails ou nomes de cursos duplicados.
* **Chave Composta:** Na hora de matricular, criamos uma chave juntando "Email + Nome do Curso" para garantir que o aluno não entre duas vezes na mesma turma.
* **LinkedList/Ordenação:** Para os Tickets de Suporte, precisamos garantir a ordem de chegada (FIFO). Então, na hora de listar, o sistema ordena pela data de criação para garantir que quem pediu ajuda primeiro seja atendido primeiro.