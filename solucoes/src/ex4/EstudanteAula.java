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
                    ACLMessage resposta = myAgent.receive(modelo);
                    if (resposta == null) {
                        block();
                        return;
                    }
                    respostas++;
                    if (resposta.getPerformative() == ACLMessage.PROPOSE) {
                        int preco = Integer.parseInt(resposta.getContent());
                        quemPropos.add(resposta.getSender());
                        System.out.println("[" + getLocalName() + "] Proposta de " + resposta.getSender().getLocalName() + ": R$" + preco);
                        if (melhorMonitor == null || preco < melhorPreco) {
                            melhorMonitor = resposta.getSender();
                            melhorPreco = preco;
                        }
                    } else {
                        System.out.println("[" + getLocalName() + "] " + resposta.getSender().getLocalName()
                                + " recusou: " + resposta.getContent());
                    }
                    if (respostas == monitores.size()) {
                        passo = 2;
                    }
                    break;
                }
                case 2: {
                    if (melhorMonitor == null || melhorPreco > precoMaximo) {
                        System.out.println("[" + getLocalName() + "] Nenhuma proposta aceitável. Fim.");
                        passo = 4;
                        break;
                    }

                    // Recusa educadamente quem propôs e não foi escolhido
                    ACLMessage recusa = new ACLMessage(ACLMessage.REJECT_PROPOSAL);
                    for (AID m : quemPropos) {
                        if (!m.equals(melhorMonitor)) {
                            recusa.addReceiver(m);
                        }
                    }
                    recusa.setConversationId(idConversa);
                    myAgent.send(recusa);

                    ACLMessage aceite = new ACLMessage(ACLMessage.ACCEPT_PROPOSAL);
                    aceite.addReceiver(melhorMonitor);
                    aceite.setContent(disciplina);
                    aceite.setConversationId(idConversa);
                    aceite.setReplyWith("aceite-" + System.currentTimeMillis());
                    myAgent.send(aceite);
                    System.out.println("[" + getLocalName() + "] ACCEPT_PROPOSAL enviado a " + melhorMonitor.getLocalName()
                            + " (R$" + melhorPreco + ")");

                    modelo = MessageTemplate.and(
                            MessageTemplate.MatchConversationId(idConversa),
                            MessageTemplate.MatchInReplyTo(aceite.getReplyWith()));
                    passo = 3;
                    break;
                }
                case 3: {
                    ACLMessage confirmacao = myAgent.receive(modelo);
                    if (confirmacao == null) {
                        block();
                        return;
                    }
                    if (confirmacao.getPerformative() == ACLMessage.INFORM) {
                        System.out.println("[" + getLocalName() + "] SUCESSO: " + confirmacao.getContent());
                    } else {
                        System.out.println("[" + getLocalName() + "] Não deu certo: " + confirmacao.getContent());
                    }
                    passo = 4;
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
