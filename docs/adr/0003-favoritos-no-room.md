# Favoritos ficam no aparelho, com Room

A Fase 2 (parte 2) da disciplina pede MVVM, UI State, injeção de dependência com Koin e persistência com Room. Os Anúncios já vivem no Firestore, então o Room guarda algo que é do aparelho: os Favoritos. No Perfil público, o coração salva o Anúncio na tabela `favoritos`; a aba Favoritos lista, abre e remove. Decisão do Caio em 2026-12-07.

O Favorito guarda uma cópia do que aparece no card (id, nome, Categoria e Área atendida), para a lista abrir mesmo sem internet. Ao abrir o perfil, os dados completos vêm do Firestore.

## Considered Options

- Cópia offline do catálogo: rejeitada, quase não aparece na tela e é mais difícil de demonstrar.
- Buscas recentes: rejeitada, pouco valor para quem usa o app.
