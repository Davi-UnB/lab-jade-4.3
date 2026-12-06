# Respostas das perguntas

## Exercício 1

1. A mensagem não tinha **nenhum destinatário**. O `send()` entrega uma cópia para cada destinatário da lista; com a lista vazia, não há a quem entregar.
2. Cada receptor vê a **lista completa** (`receptor1 receptor2`). A lista de destinatários faz parte da mensagem, então todos sabem quem mais recebeu.
3. O `createReply()`. Ele cria a resposta já com o destinatário (o remetente original), o mesmo `conversation-id` e o `in-reply-to` igual ao `reply-with` da mensagem original. A linguagem e a ontologia também são copiadas.
4. Não reclama. O JADE **transporta** a mensagem, mas não verifica se o conteúdo está na linguagem nem na ontologia indicadas. Garantir que os agentes se entendam é responsabilidade de quem programa os agentes, que precisam concordar sobre a linguagem e a ontologia (capítulo 2, subcamadas FIPA).

## Exercício 2

1. Sem `block()`, o behaviour cíclico está sempre pronto para executar. Pela figura 4.3, a thread do agente pega um behaviour, executa o `action()` e passa para o próximo, sem parar. Como o `receive()` devolve `null` imediatamente quando não há mensagem, o `action()` termina rápido e é chamado de novo, milhões de vezes por segundo, ocupando 100% de um núcleo.
2. Não. O `block()` não para nada na hora: ele só **marca** o behaviour como bloqueado. A marcação vale quando o `action()` retorna. A partir daí, o JADE deixa de escalar esse behaviour, e a thread fica livre para os outros behaviours (ou dorme, se não houver nenhum).
3. A chegada de uma **mensagem nova** na fila do agente. Quando isso acontece, o JADE desbloqueia **todos** os behaviours bloqueados desse agente, para que cada um tenha a chance de verificar se a mensagem é dele. (Um `block(ms)` também acorda quando o tempo acaba.)
4. Porque o bloqueio é **por behaviour**, não por agente. Só o servidor fica bloqueado; o medidor continua sendo escalado normalmente. É o escalonamento cooperativo da seção 4.2.1.

## Exercício 3

1. O `receive()` sem argumento tira da fila **a primeira mensagem**, seja ela qual for. Quando um servidor pegava uma mensagem que não era dele, ela já tinha saído da fila, e o outro servidor nunca a recebia.
2. Ela **fica na fila**. O `receive(modelo)` devolve a primeira mensagem que combina com o modelo e ignora as outras, sem removê-las. Assim, o outro servidor ainda consegue pegá-la.
3. Ela fica na fila **para sempre**, ocupando memória e sendo verificada inutilmente a cada `receive()`. Em um agente que roda por muito tempo, mensagens não tratadas se acumulam. Por isso é bom ter um servidor que trate "todo o resto".

**Desafio:**

```java
private class ServidorDesconhecidas extends CyclicBehaviour {
    private final MessageTemplate modelo = MessageTemplate.not(MessageTemplate.or(
            MessageTemplate.MatchPerformative(ACLMessage.REQUEST),
            MessageTemplate.MatchPerformative(ACLMessage.INFORM)));

    ServidorDesconhecidas() { super(Monitor.this); }

    @Override
    public void action() {
        ACLMessage msg = myAgent.receive(modelo);
        if (msg == null) { block(); return; }
        ACLMessage resposta = msg.createReply();
        resposta.setPerformative(ACLMessage.NOT_UNDERSTOOD);
        resposta.setContent("Só entendo dúvidas (REQUEST) e avisos (INFORM).");
        myAgent.send(resposta);
    }
}
```

## Exercício 4

1. Para que **conversas de estudantes diferentes não se misturem**. Os monitores respondem copiando o `conversation-id`, então cada estudante filtra só as respostas da própria conversa. Rode o `ex4-desafio`: os dois estudantes negociam ao mesmo tempo com os mesmos monitores sem confusão.
2. Uma conversa tem **várias rodadas**. Dentro da mesma conversa, o estudante recebe respostas ao `CFP` e, depois, a resposta ao `ACCEPT_PROPOSAL`. O `reply-with` marca cada mensagem enviada, e o `in-reply-to` da resposta diz a qual delas ela responde. Assim, o template do passo 3 aceita só a resposta ao aceite, e não uma proposta atrasada da rodada anterior.
3. O passo 1 espera **para sempre**, porque o contador de respostas nunca chega ao número de monitores. A solução é um prazo: usar o campo `reply-by` no `CFP` e, no passo 1, usar `block(ms)` com o tempo que falta até o prazo. Quando o prazo passar, o estudante segue para o passo 2 com as propostas que já tem.
4. O protocolo é o **Contract Net**, e a classe é a `jade.proto.ContractNetInitiator` (do lado de quem pede) junto com a `ContractNetResponder` (do lado de quem responde). Elas fazem toda essa máquina de estados por você.

**Desafio (ideia):** guarde todas as propostas em uma lista ordenada por preço, em vez de só a melhor. No passo 3, se chegar `FAILURE`, remova a proposta que falhou e volte ao passo 2 com a próxima da lista. Se a lista acabar, desista.

## Exercício 5

1. O `blockingReceive()` **trava a thread do agente** até chegar uma mensagem. Como todos os behaviours de um agente dividem a mesma thread, o ticker também ficou parado durante os 3 segundos. Foi o mesmo problema do `Thread.sleep()` dentro de um `action()`.
2. O `block()` só marca o behaviour como bloqueado e retorna na hora; os outros behaviours continuam rodando. O `blockingReceive()` **não retorna** até chegar uma mensagem, segurando a thread inteira.
3. No `setup()` e no `takeDown()`, porque ali nenhum behaviour está rodando ainda (ou não está mais), então não há nada para travar.

**Desafio:**

```java
@Override
protected void setup() {
    inicio = System.currentTimeMillis();
    log("Esperando o sinal para começar...");
    ACLMessage sinal = blockingReceive();   // aqui pode: nenhum behaviour existe ainda
    log("Sinal recebido: " + sinal.getContent());

    addBehaviour(new TickerBehaviour(this, 500) {
        @Override
        protected void onTick() {
            log("tic " + getTickCount());
            if (getTickCount() == 12) {
                myAgent.doDelete();
            }
        }
    });
}
```
