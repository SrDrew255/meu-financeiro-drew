# Meu Financeiro Drew

Aplicativo Android de controle financeiro pessoal, escrito em Java nativo.

## O que já funciona

- Cadastro local no aparelho e acesso ao painel
- Registro de receitas e despesas por categoria
- Escolha e edição da data de receitas, despesas e imprevistos
- Edição e exclusão de movimentações
- Contas a pagar, com seleção do vencimento por calendário e acompanhamento de pagamento
- Navegação por mês no resumo, nos gráficos, no assistente e nos históricos de movimentações e imprevistos
- Limites mensais por categoria, com indicação visual quando o gasto se aproxima ou ultrapassa o limite
- Exportação de receitas, despesas, contas, renda mensal e limites de categoria para CSV

## Exportar seus dados

No app, abra **Relatórios** e toque em **Exportar dados em CSV**. O seletor de arquivos do Android permite escolher onde salvar o arquivo. O CSV usa UTF-8, separador ponto e vírgula e valores no formato brasileiro.

O arquivo contém registros de três tipos: `MOVIMENTAÇÃO`, `CONTA` e `CONFIGURAÇÃO`; as configurações incluem renda mensal e limites de categoria. Uma conta marcada como paga também gera uma movimentação de despesa; por isso, o CSV mantém os dois tipos de registro e os identifica separadamente.

Como o arquivo pode conter informações financeiras pessoais, escolha com cuidado onde salvá-lo e com quem compartilhá-lo.

## Armazenamento e contas

Os lançamentos são guardados em um banco SQLite no aparelho. O cadastro e a senha também são locais; o código atual não autentica usuários pelo Firebase e não sincroniza dados entre aparelhos. As dependências Firebase presentes no Gradle ainda não representam uma integração ativa.

O login local não deve ser tratado como uma conta comercial ou como proteção equivalente a um serviço de autenticação. Antes de oferecer o app comercialmente, será necessário definir autenticação real, isolamento dos dados por usuário, sincronização e recuperação segura, além de revisar privacidade, segurança, acessibilidade e suporte.

## Gerar o APK

O projeto usa Android Gradle Plugin e Java 17 no fluxo de CI. Para gerar uma versão de depuração em um ambiente com Android SDK e Gradle configurados:

```sh
gradle assembleDebug
```

O APK é gerado em `app/build/outputs/apk/debug/`.
