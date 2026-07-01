# Editor de Desenho Vetorial Interativo

Este projeto é um editor de desenho vetorial interativo desenvolvido em Java utilizando a tecnologia JavaFX. O software permite criar, selecionar, transformar (translação, escala, rotação e cisalhamento), agrupar/desagrupar e persistir formas geométricas 2D sobre uma tela interativa, aplicando padrões clássicos de projeto do GoF e seguindo a arquitetura MVC.

## Requisitos Técnicos
- **Java:** Versão 17 LTS ou superior (código compatível com compiladores anteriores).
- **Interface Gráfica:** JavaFX.
- **Gerenciador:** Apache Maven.
- **Persistência:** Serialização nativa de dados (extensão `.vdr`).



##  Melhorias Arquiteturais e Padrões Aplicados

Este projeto foi construído corrigindo pontos críticos da modelagem original para seguir à risca os requisitos e boas práticas de POO:

1. **Composite Pattern Real (Agrupamento de Formas):**
   Foi criada a classe `GrupoFormas` que implementa a interface `FormaGeometrica`. Essa classe atua como o *Composite* clássico da GoF. Ela delega todas as transformações geométricas e de estilo aos seus filhos recursivamente, permitindo que um grupo seja tratado de forma transparente como uma única forma lógica.
2. **Desacoplamento de Persistência (MVC):**
   A lógica de leitura, gravação e I/O de arquivos foi removida da View (`ContainerApp`) e encapsulada no serviço dedicado `PersistenciaService`. A View apenas interage com os diálogos do sistema e repassa a solicitação ao serviço, gerantindo a separação de responsabilidades.
3. **Mecanismo de Histórico Robusto (Undo/Redo com Memento):**
   A classe `HistoricoController` mantém duas pilhas (`undoStack` e `redoStack`) de listas contendo cópias profundas das formas (`FormaGeometrica.clonar()`). Isso assegura o encapsulamento de estado e restauração de tela sem corrupção de referências.
4. **Respeito ao Princípio de Substituição de Liskov (LSP):**
   Nas subclasses de formas regulares como `Quadrado` e `Hexagono`, o método `adicionarPonto()` lança uma exceção `UnsupportedOperationException`. Isso impede que elementos externos adicionem vértices arbitrários a formas com números fixos de lados, preservando a integridade das invariantes geométricas dessas figuras.
5. **Comunicação Desacoplada Controller-View (Observer Pattern):**
   A classe `EditorContext` (Controller) notifica a View (`ContainerApp`) sobre alterações de estado e solicitações de redesenho através da interface `EditorContext.Listener`. Isso remove a dependência direta do Controller para com a View, reduzindo o acoplamento do sistema.



##  Funcionalidades Gráficas
- **Desenho Dinâmico (Polígonos):** Clique na tela com a ferramenta "Linha Livre / Desenhar" selecionada para adicionar vértices e clique duplo para fechar a forma.
- **Formas Rápidas:** Insira Quadrados, Círculos ou Hexágonos clicando e arrastando para definir o tamanho da forma.
- **Transformações Dinâmicas:** Transladar (arrastar), Escalar, Rotacionar e Cisalhar formas selecionadas em relação ao seu centroide.
- **Snap to Grid (Grade Magnética):** Arredondamento automático das coordenadas do cursor para alinhar pontos à grade (20px).
- **Gerenciador de Camadas:** Funções para trazer formas selecionadas para a frente ou enviá-las para trás.
- **Barra de Status:** Exibe as coordenadas atuais do mouse, o total de formas no canvas e calcula a soma da área e perímetro em tempo real para as formas selecionadas.
