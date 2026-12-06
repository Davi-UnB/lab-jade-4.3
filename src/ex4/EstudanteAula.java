package ex4;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Exercício 4 (seção 4.3.5): uma conversa complexa no estilo Contract Net.
 * Argumentos: disciplina, preço máximo, nomes dos monitores.
 * Exemplo: estudante:ex4.EstudanteAula(EDA2,50,monitor1,monitor2,monitor3)
 *
 *   passo 0: envia CFP a todos os monitores
 *   passo 1: recebe todas as respostas (PROPOSE ou REFUSE) e guarda a melhor
 *   passo 2: envia ACCEPT_PROPOSAL ao melhor e REJECT_PROPOSAL aos outros
 *   passo 3: espera a confirmação (INFORM) ou a falha (FAILURE)
 *   passo 4: fim
 */
public class EstudanteAula extends Agent {

    private String disciplina;
    private int precoMaximo;
    private final List<AID> monitores = new ArrayList<>();

    @Override
    protected void setup() {
        Object[] args = getArguments();
        disciplina = (String) args[0];
        precoMaximo = Integer.parseInt((String) args[1]);
        for (int i = 2; i < args.length; i++) {
            monitores.add(new AID((String) args[i], AID.ISLOCALNAME));
        }
        System.out.println("[" + getLocalName() + "] Quero aula de " + disciplina + " pagando no máximo R$" + precoMaximo);
        addBehaviour(new NegociarAula());
    }

    private class NegociarAula extends Behaviour {
        private int passo = 0;
        private MessageTemplate modelo;
        private final String idConversa = "aula-reforco-" + getLocalName();

        private int respostas = 0;
        private AID melhorMonitor = null;
        private int melhorPreco = 0;
        private final List<AID> quemPropos = new ArrayList<>();

        NegociarAula() { super(EstudanteAula.this); }

        @Override
        public void action() {
            switch (passo) {
                case 0: {
                    ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
                    for (AID m : monitores) {
                        cfp.addReceiver(m);
                    }
                    cfp.setContent(disciplina);
                    cfp.setConversationId(idConversa);
                    cfp.setReplyWith("cfp-" + System.currentTimeMillis());
                    myAgent.send(cfp);
                    System.out.println("[" + getLocalName() + "] CFP enviado a " + monitores.size() + " monitores.");

                    // Só aceita respostas DESTA conversa e DESTE CFP
                    modelo = MessageTemplate.and(
                            MessageTemplate.MatchConversationId(idConversa),
                            MessageTemplate.MatchInReplyTo(cfp.getReplyWith()));
                    passo = 1;
                    break;
                }
                case 1: {
                    // TODO (passo 1): receba as respostas dos monitores usando o "modelo".
                    //  - Se não houver mensagem: block() e return.
                    //  - Some 1 em "respostas".
                    //  - Se for PROPOSE: o conteúdo é o preço (Integer.parseInt). Guarde o
                    //    remetente em "quemPropos" e, se for o mais barato até agora,
                    //    atualize "melhorMonitor" e "melhorPreco".
                    //  - Se for REFUSE: só mostre o motivo (getContent()).
                    //  - Quando "respostas" chegar ao número de monitores, vá para o passo 2.
                    passo = 4;   // APAGUE esta linha quando implementar o passo
                    break;
                }
                case 2: {
                    // TODO (passo 2): decida.
                    //  - Se ninguém propôs, ou se o melhor preço passa de "precoMaximo":
                    //    mostre uma mensagem e vá para o passo 4.
                    //  - Senão:
                    //    a) envie REJECT_PROPOSAL a quem propôs e não foi escolhido;
                    //    b) envie ACCEPT_PROPOSAL ao "melhorMonitor", com o mesmo
                    //       conversation-id e um reply-with novo ("aceite-" + tempo);
                    //    c) troque o "modelo" para aceitar só a resposta deste aceite
                    //       (MatchConversationId + MatchInReplyTo, como no passo 0);
                    //    d) vá para o passo 3.
                    passo = 4;   // APAGUE esta linha quando implementar o passo
                    break;
                }
                case 3: {
                    // TODO (passo 3): espere a resposta do monitor escolhido.
                    //  - Se não houver mensagem: block() e return.
                    //  - INFORM: a aula foi agendada. FAILURE: não deu certo.
                    //  - Mostre o conteúdo e vá para o passo 4.
                    passo = 4;   // APAGUE esta linha quando implementar o passo
                    break;
                }
            }
        }

        @Override
        public boolean done() {
            return passo == 4;
        }
    }
}
