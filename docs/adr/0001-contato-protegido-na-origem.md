---
status: accepted (Fase 2, 2026-12-07)
---

# Contato do Anúncio fica num documento separado, protegido pelas regras do Firestore

A RNF05 pede que o WhatsApp seja protegido na origem dos dados, não só escondido na tela. Na Fase 2, quando houver login, o Contato não fica no documento público do Anúncio: fica num subdocumento privado do Anúncio (`anuncios/{uid}/privado/contato`), e as regras do Firestore só liberam esse subdocumento para usuários logados. O documento público é legível por qualquer pessoa apenas quando o Anúncio está ativo, e só o dono (o Prestador cujo uid é o id do Anúncio) escreve nos dois.

Implementado na Fase 2: o id do Anúncio é o uid do Prestador, o WhatsApp fica em `anuncios/{uid}/privado/contato` e `firestore.rules` aplica estas regras. Só usuários do tipo Prestador criam Anúncios. Os Anúncios de exemplo da Fase 1 não têm dono, então ninguém consegue mais editá-los ou excluí-los.

## Considered Options

- Guardar o número no Anúncio e esconder na tela: rejeitado, qualquer leitura direta do banco entrega o número (viola RNF05).
- Uma Cloud Function que devolve o número: rejeitada, exige o plano pago (Blaze) e acrescenta código de servidor sem ganho para a disciplina.
