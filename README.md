# VinteUmProjetoDisciplina (Blackjack)

Aplicação desktop de Blackjack (Vinte e Um) desenvolvida em Java SE 21 com interface gráfica escrita à mão em Java Swing, persistência atômica em JSON e suporte a partidas multiplayer em rede via Sockets TCP.

Projeto desenvolvido para a disciplina de Programação Orientada a Objetos (2026.2) do curso de Análise e Desenvolvimento de Sistemas no IFPB Campus Santa Rita, sob orientação do Prof. Me. Cleyton Caetano de Souza.

## Funcionalidades

- Autenticação completa com cadastro único, senha protegida por hash SHA-256, verificação de conta e recuperação de senha via código OTP de 6 dígitos enviado por e-mail.
- Definição automática do primeiro usuário cadastrado como administrador do sistema.
- Perfil do jogador com estatísticas, edição de nome, alteração de senha, busca de outros usuários e gerenciamento fictício de fichas (depósito e saque).
- Modo Solo contra o croupier nos níveis Fácil, Médio e Difícil, com cálculo dinâmico do Ás (1 ou 11), apostas e registro de histórico.
- Modo Multiplayer em rede para 2, 3 ou 4 jogadores via Sockets TCP (porta padrão `8439`), com sala de espera, apostas, turnos alternados, croupier controlado pelo servidor e suporte a servidor dedicado ou host.
- Rankings Solo e Competitivo independentes, excluindo contas administrativas.
- Painel administrativo para gerenciar contas (promover ou rebaixar administradores, ativar ou inativar jogadores preservando histórico) e enviar avisos.
- Persistência em arquivo único (`central.json`) com gravação atômica via arquivo temporário.

## Tecnologias e Bibliotecas

- **Java SE 21** (`javax.swing`, `java.awt`, `java.net.Socket`, `java.time`, `java.security.MessageDigest`)
- **Eclipse IDE** (projeto Java puro, sem Maven)
- **Bibliotecas em `lib/`:**
  - `gson-2.14.0.jar` (serialização e desserialização de `central.json`)
  - `javax.mail-1.6.2.jar` e `activation-1.1.1.jar` (envio de e-mails via SMTP)

## Estrutura do Projeto

```text
VinteUmProjetoDisciplina/
├── lib/                       # Bibliotecas externas (.jar)
├── src/main/
│   ├── java/
│   │   ├── app/               # Ponto de entrada (Main.java) e classes de teste
│   │   ├── dados/             # Persistência atômica em JSON (Persistencia.java)
│   │   ├── gui/               # Interfaces gráficas em Swing puro e controlador de rede
│   │   ├── logica/            # Regras do jogo, AuthService, EmailService, Sessao, AdminController
│   │   ├── modelo/            # Central, Usuario, Carta, Baralho, Mao, Partida, Aviso e enums
│   │   └── rede/              # Protocolo, Servidor, ClienteHandler, GerenciadorClientes e ClienteRede
│   └── resources/             # Cartas do baralho, ícones, fundos de mesa e fonte Henny Penny
├── VinteUmSemLookAndFeel.jar  # Executável principal da aplicação
└── VinteUmServidor.jar        # Executável do servidor dedicado multiplayer
```

## Como Executar

### 1. Pelos arquivos `.jar`

Certifique-se de ter o **Java 21** instalado.

Para abrir o jogo (cliente):

```bash
java -jar VinteUmSemLookAndFeel.jar
```

Para iniciar o servidor dedicado multiplayer (porta padrão `8439`):

```bash
java -jar VinteUmServidor.jar
```

Também é possível subir o servidor em modo console diretamente pelo `Main` passando a flag `--servidor` (e uma porta opcional):

```bash
java -cp "bin;lib/*" app.Main --servidor 8439
```

### 2. Pelo Eclipse IDE

1. Importe o diretório do projeto no Eclipse (`File > Open Projects from File System...`).
2. Confirme que o JRE do projeto está apontando para o **JavaSE-21** e que os `.jar` da pasta `lib/` estão no Build Path.
3. Execute a classe `app.Main`.

## Configuração de E-mail (Opcional)

O envio de códigos de verificação e recuperação de senha utiliza SMTP via JavaMail. Você pode configurar as credenciais de duas formas:

1. Criando ou editando o arquivo `email.properties` na raiz do projeto:

```properties
EMAIL_USUARIO=seu_email@gmail.com
EMAIL_SENHA=sua_senha_de_app
EMAIL_HOST=smtp.gmail.com
EMAIL_PORTA=587
```

2. Ou definindo as variáveis de ambiente `EMAIL_USUARIO`, `EMAIL_SENHA`, `EMAIL_HOST` e `EMAIL_PORTA`.

Caso nenhuma configuração seja informada, o sistema opera automaticamente em modo de desenvolvimento (`[EMAIL - MODO DEV]`), imprimindo o código de verificação no console.

## Persistência

Os dados de usuários, partidas solo, partidas multiplayer e avisos são salvos automaticamente no arquivo `central.json`, criado na raiz de execução do projeto.

## Equipe

- **Hádrian Renê**
- **Eduardo Hipólito**
- **João Augusto dos Santos**
