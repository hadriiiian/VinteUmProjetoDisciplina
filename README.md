<table>
  <tr>
    <td valign="top" width="210">
      <p align="center">
        <img src="src/main/resources/icone_vinteum_transparente.png" alt="Logo VinteUm" width="150" />
      </p>

      <h3>VinteUm<br/>Blackjack</h3>

      <p>
        <img src="https://img.shields.io/badge/JAVA-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" /><br/>
        <img src="https://img.shields.io/badge/INTERFACE-SWING-1E6F50?style=flat-square" alt="Java Swing" /><br/>
        <img src="https://img.shields.io/badge/REDE-SOCKETS%20TCP-2F80ED?style=flat-square" alt="Sockets TCP" />
      </p>

      <h4>Tecnologias</h4>

      <p>
        <img src="https://img.shields.io/badge/Java_SE_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java SE 21" />
        <img src="https://img.shields.io/badge/Java_Swing-2E7D32?style=flat-square" alt="Java Swing" />
        <img src="https://img.shields.io/badge/POO-6A1B9A?style=flat-square" alt="POO" />
        <img src="https://img.shields.io/badge/Gson_2.14-4285F4?style=flat-square&logo=google&logoColor=white" alt="Gson" />
        <img src="https://img.shields.io/badge/JavaMail-D14836?style=flat-square&logo=gmail&logoColor=white" alt="JavaMail" />
        <img src="https://img.shields.io/badge/Eclipse_IDE-2C2255?style=flat-square&logo=eclipseide&logoColor=white" alt="Eclipse" />
        <img src="https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white" alt="Git" />
      </p>

      <h4>Equipe</h4>

      <p>
        <b>Hádrian Renê</b><br/>
        <b>Eduardo Hipólito</b><br/>
        <b>João Augusto</b>
      </p>
    </td>
    <td valign="top">

## VinteUm (Blackjack) · Java 21 · Swing · Sockets TCP · POO

### Principais funcionalidades

- 🃏 **Modo Solo** contra o croupier nos níveis Fácil, Médio e Difícil, com cálculo dinâmico do Ás (1 ou 11), apostas e histórico de partidas
- 🌐 **Multiplayer em rede** para 2, 3 ou 4 jogadores via Sockets TCP (porta `8439`), com sala de espera, turnos alternados, croupier no servidor e suporte a servidor dedicado ou host
- 🔐 **Autenticação e segurança** com cadastro único, senha em hash SHA-256, verificação de conta e recuperação de senha via código OTP de 6 dígitos enviado por e-mail
- 🏆 **Rankings e perfil** com tabelas Solo e Competitivo independentes (excluindo administradores), busca de jogadores, edição de conta e saldo fictício de fichas
- 🛡️ **Painel administrativo** com definição automática do primeiro usuário como admin, promoção de contas, ativação ou inativação preservando histórico e envio de avisos
- 💾 **Persistência atômica** em arquivo único (`central.json`) utilizando Google Gson e gravação segura via arquivo temporário

### 🎓 Contexto acadêmico

Projeto da disciplina de **Programação Orientada a Objetos (2026.2)** no curso de Análise e Desenvolvimento de Sistemas (IFPB Campus Santa Rita), orientado pelo Prof. Me. Cleyton Caetano de Souza.

### 📁 Estrutura do projeto

| Pacote / Arquivo | Descrição |
| --- | --- |
| `src/main/java/app` | Ponto de entrada (`Main.java`) e rotinas de teste |
| `src/main/java/modelo` | `Central`, `Usuario`, `Carta`, `Baralho`, `Mao`, `Partida`, `Aviso` e enums |
| `src/main/java/logica` | Regras de jogo, `AuthService`, `EmailService`, `Sessao` e `AdminController` |
| `src/main/java/dados` | Persistência atômica em JSON (`Persistencia.java`) |
| `src/main/java/rede` | `Protocolo`, `Servidor`, `ClienteHandler`, `GerenciadorClientes` e `ClienteRede` |
| `src/main/java/gui` | Telas escritas à mão em Java Swing e `ControladorJogoRede` |
| `src/main/resources` | Baralho em português, fundos de mesa, ícones e fonte `Henny Penny` |
| `lib/` | `gson-2.14.0.jar`, `javax.mail-1.6.2.jar` e `activation-1.1.1.jar` |

### 🚀 Como executar

Com **Java 21** instalado, execute diretamente pelos arquivos `.jar` na raiz do repositório:

```bash
# Abrir o cliente do jogo
java -jar VinteUmSemLookAndFeel.jar

# Subir o servidor dedicado multiplayer (porta padrão 8439)
java -jar VinteUmServidor.jar

# Alternativa: iniciar o servidor em console via Main
java -cp "bin;lib/*" app.Main --servidor 8439
```

Para rodar no **Eclipse IDE**, importe o projeto (`File > Open Projects from File System...`), verifique o JRE **JavaSE-21** com as bibliotecas da pasta `lib/` no Build Path e execute `app.Main`.

### ✉️ E-mail e persistência

O envio de códigos via SMTP pode ser configurado criando `email.properties` na raiz (com `EMAIL_USUARIO`, `EMAIL_SENHA`, `EMAIL_HOST` e `EMAIL_PORTA`) ou pelas mesmas variáveis de ambiente. Sem configuração, o sistema entra automaticamente em `[EMAIL - MODO DEV]` e exibe o código no console. Os dados ficam salvos em `central.json` na raiz de execução.

    </td>
  </tr>
</table>
