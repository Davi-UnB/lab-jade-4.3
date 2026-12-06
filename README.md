# Laboratório da seção 4.3: comunicação entre agentes

Cinco exercícios curtos, um para cada parte da seção 4.3 do livro *Developing Multi-Agent Systems with JADE*. A ideia é **ler uma subseção e logo em seguida fazer o exercício dela**.

| Exercício | Seção do livro | Conceito praticado |
|---|---|---|
| 1 | 4.3 e 4.3.1 | Os campos de uma `ACLMessage` e o envio com `send()` |
| 2 | 4.3.2 e 4.3.3 | `receive()` e `block()` |
| 3 | 4.3.4 | Filtrar mensagens com `MessageTemplate` |
| 4 | 4.3.5 | Conversas complexas: `conversation-id`, `reply-with` e `in-reply-to` |
| 5 | 4.3.6 | `blockingReceive()` e por que ele é perigoso dentro de um behaviour |

Todos os exemplos usam o mesmo tema: **monitoria de uma disciplina**, com alunos, monitores e avisos.

## Como usar

1. Copie o `jade.jar` para a pasta `lib/` deste laboratório.
2. Na pasta do laboratório, rode `chmod +x run.sh` (só na primeira vez).
3. Para cada exercício:
   1. Rode **antes de mudar qualquer coisa** e observe o problema: `./run.sh ex1`
   2. Resolva os `TODO`s nos arquivos da pasta `src/exN/`.
   3. Rode de novo e compare com o resultado esperado.
   4. Responda às perguntas. As respostas estão em `solucoes/RESPOSTAS.md`.
   5. Se travar, veja a solução em `solucoes/src/exN/` ou rode `./run.sh exN solucao`.
4. Para encerrar a plataforma JADE: **Ctrl+C**.

> **Dica:** para ver as mensagens desenhadas como setas, troque `-agents` por `-gui -agents` na última linha do `run.sh`, abra o **Sniffer** no RMA (*Tools → Start Sniffer*) e escolha os agentes. Como os exercícios começam a trocar mensagens logo no início, o Sniffer funciona melhor no exercício 2, que manda uma mensagem a cada 2 segundos.

No IntelliJ: classe principal `jade.Boot`, argumentos de programa `-agents` seguidos da lista de agentes que está no `run.sh` (sem as aspas), e marque as pastas `src` e `lib/jade.jar` no projeto.

---

## Exercício 1: montar e enviar uma mensagem (4.3 e 4.3.1)

**Arquivos:** `src/ex1/Remetente.java` (você completa) e `src/ex1/Receptor.java` (pronto, serve para observar).

O `Remetente` manda um aviso de monitoria. O `Receptor` imprime **cada campo** da mensagem que recebeu e responde com `CONFIRM`. Dois receptores estão rodando: `receptor1` e `receptor2`.

**Antes de mudar nada:** rode `./run.sh ex1`. O remetente diz que enviou, mas ninguém recebe nada. Por quê?

**O que fazer:** os `TODO 1` a `5` do `Remetente`: destinatários, conteúdo, linguagem, ontologia, `conversation-id`, `reply-with` e `reply-by`.

**Resultado esperado:** os dois receptores imprimem a mesma mensagem com todos os campos preenchidos, e o remetente recebe duas respostas `CONFIRM` com `in-reply-to=aviso-1`.

**Perguntas:**
1. Por que nada chegou antes do `TODO 1`?
2. Cada receptor vê só o próprio nome na lista de destinatários, ou vê a lista completa?
3. O `Receptor` não escreveu `conversation-id` nem `in-reply-to` na resposta. Quem preencheu esses campos?
4. Troque a linguagem para `"Klingon"`. O JADE reclama? O que isso mostra sobre quem é responsável por as mensagens serem entendidas?

**Extra:** no `Receptor`, imprima `msg.toString()`. Você vai ver a mensagem no formato de texto da FIPA-ACL, o mesmo do exemplo da Alice e do Bob no capítulo 2.

---

## Exercício 2: receber sem desperdiçar CPU (4.3.2 e 4.3.3)

**Arquivos:** `src/ex2/Servidor.java` (você completa) e `src/ex2/Emissor.java` (pronto).

O `Emissor` manda uma mensagem a cada 2 segundos. O `Servidor` responde com um eco e tem um **medidor**: a cada segundo, ele mostra quantas vezes o `action()` do servidor foi executado.

**Antes de mudar nada:** rode `./run.sh ex2`. Olhe o número do medidor. Se quiser, abra o **Monitor de Atividade** do Mac e veja o uso de CPU do processo `java`.

**O que fazer:** o `TODO` no `else` do `action()`.

**Resultado esperado:** o medidor cai de milhões para 0, 1 ou 2 execuções por segundo, e o eco continua funcionando.

**Perguntas:**
1. Por que, sem o `TODO`, o `action()` roda milhões de vezes por segundo? (Lembre da figura 4.3, o laço da thread do agente.)
2. O `block()` pausa a thread como um `Thread.sleep()`? O que ele faz de verdade?
3. O que "acorda" um behaviour bloqueado?
4. Por que o medidor (um `TickerBehaviour`) continua funcionando mesmo com o servidor bloqueado?

---

## Exercício 3: cada servidor com as suas mensagens (4.3.4)

**Arquivos:** `src/ex3/Monitor.java` (você completa) e `src/ex3/Aluno.java` (pronto).

O `Monitor` tem **dois servidores**: o `ServidorDuvidas` responde dúvidas (`REQUEST`) e o `ServidorAvisos` anota avisos (`INFORM`). O `Aluno` manda 3 dúvidas e 3 avisos de uma vez.

**Antes de mudar nada:** rode `./run.sh ex3`. Procure as linhas `PEGUEI UMA MENSAGEM QUE NÃO ERA MINHA`. Conte quantas dúvidas foram respondidas e quantos avisos foram anotados.

**O que fazer:** os `TODO`s do `Monitor`: um `MessageTemplate` em cada servidor e usar esse template no `receive()`.

**Resultado esperado:** as 3 dúvidas respondidas, os 3 avisos anotados e nenhuma mensagem perdida.

**Perguntas:**
1. Por que mensagens se perderam? O `receive()` sem argumento pega qual mensagem da fila?
2. Com o template, o que acontece com uma mensagem que não combina com ele?
3. E se chegar uma mensagem que **nenhum** template aceita, por exemplo um `CFP`? O que acontece com ela?

**Desafio:** crie um terceiro servidor que responde `NOT_UNDERSTOOD` a qualquer mensagem que não seja `REQUEST` nem `INFORM`. Isso segue a regra da FIPA do capítulo 2. (Dica: `MessageTemplate.not(...)`.)

---

## Exercício 4: uma conversa complexa (4.3.5)

**Arquivos:** `src/ex4/EstudanteAula.java` (você completa) e `src/ex4/MonitorAula.java` (pronto).

Um estudante quer uma **aula de reforço de EDA2** e pode pagar no máximo R$50. Três monitores estão disponíveis: `monitor1` (EDA2, R$40), `monitor2` (EDA2, R$35) e `monitor3` (Cálculo, R$20). Cada monitor tem **uma vaga**.

A conversa segue o protocolo **Contract Net** do capítulo 2:

```
estudante  ──CFP──────────────►  monitor1, monitor2, monitor3   "quem dá aula de EDA2?"
estudante  ◄──PROPOSE / REFUSE──  cada monitor                   "R$40" / "não dou aula disso"
estudante  ──ACCEPT_PROPOSAL──►  o mais barato                  "quero a aula"
estudante  ──REJECT_PROPOSAL──►  os outros que propuseram       "obrigado, escolhi outro"
estudante  ◄──INFORM / FAILURE──  o escolhido                    "agendada" / "a vaga já foi ocupada"
```

O behaviour `NegociarAula` é uma máquina de estados. O **passo 0 já está pronto** e serve de modelo: ele envia o `CFP` e monta o template que aceita só as respostas a esse `CFP`.

**Antes de mudar nada:** rode `./run.sh ex4`. Os monitores respondem, mas o estudante não faz nada com as respostas.

**O que fazer:** os passos 1, 2 e 3. Os comentários `TODO` explicam cada um. Apague as linhas `passo = 4;` marcadas com "APAGUE" à medida que implementar.

**Resultado esperado:** o estudante recebe duas propostas e uma recusa, aceita a do `monitor2` (R$35), recusa a do `monitor1` e recebe `SUCESSO: Aula de EDA2 agendada com monitor2 por R$35`.

**Perguntas:**
1. Por que o `conversation-id` inclui o nome do estudante?
2. Se a conversa já tem um `conversation-id`, para que servem o `reply-with` e o `in-reply-to`?
3. O que acontece se um monitor nunca responder ao `CFP`?
4. O JADE tem uma classe pronta para este protocolo. Qual? (Seção 5.4 do livro.)

**Desafio:** rode `./run.sh ex4-desafio`. Dois estudantes disputam a única vaga do `monitor2`, e um deles recebe `FAILURE`. Faça o estudante que falhou tentar o **segundo melhor** monitor em vez de desistir.

---

## Exercício 5: o perigo do `blockingReceive()` (4.3.6)

**Arquivos:** `src/ex5/Relogio.java` (você completa) e `src/ex5/Provocador.java` (pronto).

O `Relogio` tem um tique-taque a cada meio segundo e um behaviour que espera uma mensagem. O `Provocador` manda essa mensagem depois de 3 segundos.

**Antes de mudar nada:** rode `./run.sh ex5`. Olhe os tempos à esquerda. O que aconteceu com o tique-taque nos 3 primeiros segundos?

**O que fazer:** reescreva o behaviour `EsperarMensagem` sem `blockingReceive()`, usando `receive()` e `block()`. Ele precisa terminar depois de receber a mensagem, então não pode ser um `OneShotBehaviour`. Pense em qual tipo de behaviour usar.

**Resultado esperado:** `tic 1, tic 2, tic 3...` desde o começo, com o `Recebi: acorda!` aparecendo no meio, em torno de 3 segundos.

**Perguntas:**
1. Por que o tique-taque parou com o `blockingReceive()`?
2. Qual é a diferença entre `block()` e `blockingReceive()`?
3. Em quais métodos o livro diz que o `blockingReceive()` pode ser usado sem problema?

**Desafio:** faça o `Relogio` só começar o tique-taque depois de receber a mensagem do `Provocador`, usando `blockingReceive()` no lugar certo.
