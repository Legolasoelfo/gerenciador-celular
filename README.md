# Gerenciador de Celular

Programa para gerenciar um celular Android pelo computador, com cabo USB. Roda localmente e não envia nada para a internet.

![Tela do programa em modo demonstração](docs/tela.jpg)

## O que faz

- Reconhece sozinho o celular conectado.
- Mostra bateria, temperatura, memória e versão do Android.
- Captura a tela e salva a imagem.
- Lista, abre, encerra e desinstala aplicativos.
- Navega pelas pastas, baixa e envia arquivos.
- Copia as fotos da câmera para o computador, sob demanda ou automaticamente.

Sem o `adb` instalado, o programa abre em **modo demonstração**, com um celular fictício.

## Como usar

Requisitos: Linux, Java 17 ou mais novo, Maven e Node.js 22.

```bash
./iniciar.sh
```

O script compila o que faltar, inicia o programa e abre <http://localhost:8090>.

### Conectar um celular de verdade

1. Instale o adb: `sudo apt install adb`.
2. No celular, em **Sobre o telefone**, toque sete vezes em **Número da versão**.
3. Em **Opções do desenvolvedor**, ligue a **Depuração USB**.
4. Conecte o cabo, aceite o aviso no celular e abra o programa de novo.

### Abrir junto com o computador

```bash
./iniciar-com-o-computador.sh ligar
```

Use `desligar` para desfazer.

## Tecnologias

| Parte | Tecnologia |
|---|---|
| Backend | Java 17 e Spring Boot 3.5 |
| Frontend | React 18, TypeScript e Vite |
| Comunicação com o celular | adb, a ferramenta oficial do Android |
| Testes | JUnit 5, AssertJ, Vitest e Testing Library |

## Organização do código

O backend separa as regras do programa dos detalhes técnicos. A aplicação só conhece a porta `CelularGateway`; o adb e a demonstração são duas implementações dela.

```
backend/src/main/java/br/com/gerenciadorcelular
├── dominio           Celular, arquivo, aplicativo e suas validações
├── aplicacao         Backup de fotos e a porta CelularGateway
├── adaptadores
│   ├── adb           Celular real
│   ├── demonstracao  Celular fictício
│   └── web           API REST e tratamento de erros
└── infraestrutura    Configuração e montagem das peças

frontend/src
├── api               Chamadas ao backend
├── componentes       Partes da tela
├── estilos           Cores e layout
└── util              Formatação e consultas periódicas
```

## Segurança

- O servidor só aceita conexões do próprio computador.
- Sites abertos no navegador não conseguem dar comandos ao celular pela API.
- Caminhos ficam restritos a `/sdcard`, e nomes de aplicativos são validados antes de virar comando.
- O envio não substitui arquivos existentes, e o backup nunca apaga nada.

## Configuração

| Variável | Padrão | Para que serve |
|---|---|---|
| `PORTA` | `8090` | Porta do programa |
| `CELULAR_MODO` | `automatico` | `automatico`, `adb` ou `demonstracao` |
| `ADB_CAMINHO` | `adb` | Local do adb |
| `CELULAR_DADOS` | `~/GerenciadorCelular` | Pasta dos backups |

## Testes

```bash
cd backend && mvn verify
```

```bash
cd frontend && npm ci && npm test
```

## Limitações

- As operações com o adb foram testadas com um adb simulado. Falta validar em aparelhos reais.
- Funciona só com Android. O iPhone não oferece esse tipo de acesso.
