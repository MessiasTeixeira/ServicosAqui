# Requisitos: onde cada um está no código

Guia para a apresentação. Para cada requisito: onde está o código e como mostrar no app.

Os caminhos abaixo começam em `app/src/main/java/com/example/servicosaqui/`. Os testes ficam em `app/src/test/java/com/example/servicosaqui/model/` e `.../data/`.

Atualize este arquivo sempre que mover ou criar um arquivo de requisito.

## 1. Requisitos da disciplina

| Requisito | Arquivo e função/classe | Como mostrar no app |
|---|---|---|
| Interface com Compose e Material, adaptada a qualquer tela | `ui/theme/Theme.kt` (`ServicosAquiTheme`), `ui/theme/Color.kt`; componentes Material em `ui/screens/InicioScreen.kt` (`FilterChip`, `Card`), `ui/screens/AnunciosScreen.kt` (`FloatingActionButton`, `Switch`, `AlertDialog`) e `ui/navigation/AppNavigation.kt` (`Scaffold`, `NavigationBar`); formulários com `verticalScroll` em `ui/screens/AnuncioFormScreen.kt` | Abra o app, mostre as cores e a barra inferior, aumente a fonte do sistema e veja as telas rolarem. |
| Busca com filtro | `model/FiltroCatalogo.kt` (`filtrarAnuncios`); `viewmodels/CatalogoViewModel.kt` (`alterarTermo`, `alternarCategoria`); tela em `ui/screens/InicioScreen.kt` (`InicioScreen`); testes em `FiltroCatalogoTest.kt` | No Início, toque numa Categoria e digite "eletrica": a lista muda enquanto você digita. |
| Navegação entre telas | `ui/navigation/AppNavigation.kt` (`AppNavigation`, com `NavHost` e rotas `inicio`, `perfil/{id}`, `anuncios`, `formulario?id={id}`, `login`, `cadastro`) | Toque num card para abrir o Perfil, volte, e troque de aba na barra inferior. |
| CRUD no Cloud Firestore | `model/AnuncioDao.kt` (`listarAtivos`, `buscarPorId`, `salvar`, `excluir`); `viewmodels/AnunciosViewModel.kt` (`carregar`, `alternarAtivo`, `excluir`); `viewmodels/AnuncioFormViewModel.kt` (`salvar`); telas `ui/screens/AnunciosScreen.kt` e `ui/screens/AnuncioFormScreen.kt`; regras em `firestore.rules` | Logado como Prestador, na aba Meu anúncio, crie, edite, desative e exclua o anúncio; feche e abra o app e veja que os dados continuam. |
| API REST com Retrofit | `clientservice/EnderecoAPI.kt` (`getEnderecoByCEP`); `clientservice/CepRepository.kt` (`getEnderecoByCEP`, devolve `Result`); `viewmodels/AnuncioFormViewModel.kt` (`buscarCep`); `model/AreaAtendida.kt` (`montarAreaAtendida`); testes em `AreaAtendidaTest.kt` | No formulário, digite um CEP, toque em Buscar e veja a Área atendida preenchida. |

## 2. Requisitos da Fase 2 (parte 2)

| Requisito | Arquivo e função/classe | Como explicar |
|---|---|---|
| Arquitetura MVVM | Model: `model/` (Firestore) e `data/` (Room). ViewModel: `viewmodels/` (um por tela). View: `ui/screens/` | A tela só desenha o estado e chama funções do ViewModel; o ViewModel fala com o DAO ou o repositório; nenhuma tela acessa banco ou API. |
| Padrão UI State | Uma `data class ...UIState` em cada ViewModel (`CatalogoUIState`, `PerfilUIState`, `AnunciosUIState`, `AnuncioFormUIState`, `FavoritosUIState`), num `MutableStateFlow` alterado com `copy`; as telas leem com `collectAsState()` | Mostre `PerfilViewModel.kt`: `carregando`, `erro`, `anuncio` e `favorito` num só objeto. |
| Injeção de dependência com Koin | `koin/AppModule.kt` (`databaseModule`, `appModule`); `koin/ServicosAquiApplication.kt` (`startKoin`, registrado no `AndroidManifest.xml`); ViewModels recebem as dependências no construtor; telas usam `koinViewModel()` | O `PerfilViewModel` recebe `AnuncioDao` e `FavoritoRepository` prontos; ninguém cria `AnuncioDao()` dentro do ViewModel. |
| Persistência com Room | `data/FavoritoEntity.kt` (`@Entity`), `data/FavoritoDao.kt` (`@Dao`: `listarTodos`, `buscarPorId`, `inserir`, `excluir`), `data/AppDatabase.kt` (`@Database`), `data/FavoritoRepository.kt`; teste em `app/src/test/.../data/FavoritoTest.kt` | Abra um Perfil, toque no coração, vá à aba Favoritos, feche e reabra o app (continua lá), desligue a internet (a lista abre), e remova pelo coração do card. |

## 3. Requisitos do deck cobertos na Fase 1

Os códigos são os do deck da Fase I (slides 8 a 13).

| Código | O que a Fase 1 faz | Arquivo(s) |
|---|---|---|
| RF01 | O app abre no catálogo, sem login, com as Categorias no topo | `ui/navigation/AppNavigation.kt` (`startDestination = "inicio"`), `ui/screens/InicioScreen.kt` |
| RF02 | Busca por termo e filtro por Categoria, combinados | `model/FiltroCatalogo.kt` (`filtrarAnuncios`) |
| RF03 | Cada card mostra nome, Categoria e Área atendida | `ui/screens/InicioScreen.kt` (`CartaoCatalogo`) |
| RF04 | Perfil público com a descrição completa e a Área atendida | `ui/screens/PerfilScreen.kt`, `viewmodels/PerfilViewModel.kt` |
| RF08 | Criar e editar um Anúncio no mesmo formulário, com validação | `ui/screens/AnuncioFormScreen.kt`, `viewmodels/AnuncioFormViewModel.kt` (`carregar`, `salvar`) |
| RF09 | Ativar ou desativar um Anúncio e ver o catálogo mudar | `viewmodels/AnunciosViewModel.kt` (`alternarAtivo`), `model/AnuncioDao.kt` (`salvar`) |
| RN01 | Nome, Categoria, descrição e Área atendida são obrigatórios (o WhatsApp entra na Fase 2) | `model/ValidacaoAnuncio.kt` (`validarAnuncio`) |
| RN02 | O catálogo mostra só Anúncios ativos | `model/AnuncioDao.kt` (`listarAtivos`), `viewmodels/CatalogoViewModel.kt` |
| RN05 | Sem preços, notas ou certificações | `model/Anuncio.kt` (o Anúncio não tem esses campos) |
| RN06 | Sem pedidos, agenda, pagamento ou comissão | Os modelos `Solicitacao`, `ServicoPrestador` e afins foram removidos |
| RNF02 | Telas se adaptam ao tamanho e à fonte ampliada | Telas com rolagem: `ui/screens/AnuncioFormScreen.kt`, `ui/screens/PerfilScreen.kt`, `ui/screens/LoginScreen.kt` |
| RNF03 | Rótulos claros e bom contraste | `ui/theme/Theme.kt`, `ui/theme/Color.kt` |
| RNF04 | Dados salvos na nuvem e só HTTPS | `model/AnuncioDao.kt` (Firestore), `clientservice/CepRepository.kt` (`https://viacep.com.br`) |
| RNF07 | Falhas viram mensagem na tela, sem fechar o app | Blocos `try/catch` em `viewmodels/` e `CepRepository.getEnderecoByCEP` |

## 4. Login, conta e contato (Fase 2)

| Código | O que o app faz | Arquivo(s) | Como mostrar |
|---|---|---|---|
| RF05 | Cadastro (nome, e-mail, senha, Cliente ou Prestador) e login com Firebase Auth; "Esqueceu a senha?" envia e-mail de redefinição | `model/AuthRepository.kt`, `model/ValidacaoConta.kt` (`validarCadastro`), `viewmodels/LoginViewModel.kt`, `viewmodels/CadastroViewModel.kt`, `ui/screens/LoginScreen.kt`, `ui/screens/CadastroScreen.kt`; testes em `ValidacaoContaTest.kt` | Aba Conta → Criar conta; depois Sair e Entrar de novo. |
| RF05 | Aba Conta como perfil do usuário: avatar com iniciais, nome, e-mail, tipo, editar nome, "Ver meu perfil público" (Prestador) e Sair | `viewmodels/ContaViewModel.kt` (`salvarNome`), `ui/screens/ContaScreen.kt`, `ui/screens/Avatar.kt`, `model/Iniciais.kt`; testes em `IniciaisTest.kt` | Aba Conta logado; toque em Editar nome. |
| RF06, RN03, RN04 | "Contatar pelo WhatsApp" no Perfil: sem login vai para o login e volta ao mesmo perfil; logado abre o WhatsApp | `viewmodels/PerfilViewModel.kt` (`contatar`), `ui/screens/PerfilScreen.kt`, `model/ValidacaoConta.kt` (`linkWhatsapp`) | Deslogado, toque em Contatar; entre; toque de novo. |
| RF07 | Só Prestador logado anuncia; um Anúncio por Prestador (o id do Anúncio é o uid) e só o dono edita | `viewmodels/AnunciosViewModel.kt`, `viewmodels/AnuncioFormViewModel.kt`, `ui/screens/AnunciosScreen.kt` (aba "Meu anúncio") | Entre como Prestador, crie, desative e exclua o seu anúncio. |
| RN01 | WhatsApp obrigatório no Anúncio, com DDD | `model/ValidacaoConta.kt` (`whatsappValido`), `viewmodels/AnuncioFormViewModel.kt` (`salvar`) | Tente salvar sem WhatsApp. |
| RNF05 | Contato protegido na origem: o número fica em `anuncios/{uid}/privado/contato`, que só usuário logado lê (ADR 0001) | `firestore.rules`, `model/AnuncioDao.kt` (`buscarWhatsapp`, `salvarWhatsapp`) | Mostre as regras no console do Firebase. |

As regras em `firestore.rules` e o login por e-mail e senha são publicados no projeto `servicosaqui-d6562` com o Firebase CLI: `firebase deploy --only auth,firestore` (configuração em `firebase.json` e `.firebaserc`).

## 5. Ainda não feito

- Pedidos, agenda, pagamento, comissão (RN06); preços, avaliações e certificações (RN05); categorias editáveis.
- Testes instrumentados e testes automatizados das regras do Firestore.
