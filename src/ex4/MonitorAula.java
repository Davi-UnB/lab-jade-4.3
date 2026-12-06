package ex4;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

/**
 * Exercício 4: monitor que oferece aulas de reforço (já pronto).
 * Argumentos: disciplina, preço. Exemplo: monitor1:ex4.MonitorAula(EDA2,40)
 * Ele tem UMA vaga: depois de agendar uma aula, recusa as outras.
 */
public class MonitorAula extends Agent {

    private String disciplina;
    private int preco;
    private boolean temVaga = true;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        disciplina = (String) args[0];
        preco = Integer.parseInt((String) args[1]);
        System.out.println("[" + getLocalName() + "] Ofereço aula de " + disciplina + " por R$" + preco);

        addBehaviour(new ServidorPedidos());
        addBehaviour(new ServidorAceites());
        addBehaviour(new ServidorRecusas());
    }

    /** CFP: "você dá aula desta disciplina? por quanto?" */
    private class ServidorPedidos extends CyclicBehaviour {
        private final MessageTemplate modelo = MessageTemplate.MatchPerformative(ACLMessage.CFP);

        ServidorPedidos() { super(MonitorAula.this); }

        @Override
        public void action() {
            ACLMessage cfp = myAgent.receive(modelo);
            if (cfp == null) { block(); return; }

            ACLMessage resposta = cfp.createReply();
            if (disciplina.equalsIgnoreCase(cfp.getContent()) && temVaga) {
                resposta.setPerformative(ACLMessage.PROPOSE);
                resposta.setContent(String.valueOf(preco));
                System.out.println("[" + getLocalName() + "] PROPOSE R$" + preco + " para " + cfp.getSender().getLocalName());
            } else {
                resposta.setPerformative(ACLMessage.REFUSE);
                resposta.setContent(temVaga ? "não dou aula de " + cfp.getContent() : "sem vaga");
                System.out.println("[" + getLocalName() + "] REFUSE para " + cfp.getSender().getLocalName()
                        + " (" + resposta.getContent() + ")");
            }
            myAgent.send(resposta);
        }
    }

    /** ACCEPT_PROPOSAL: "aceito, quero a aula". */
    private class ServidorAceites extends CyclicBehaviour {
        private final MessageTemplate modelo = MessageTemplate.MatchPerformative(ACLMessage.ACCEPT_PROPOSAL);

        ServidorAceites() { super(MonitorAula.this); }

        @Override
        public void action() {
            ACLMessage aceite = myAgent.receive(modelo);
            if (aceite == null) { block(); return; }

            ACLMessage resposta = aceite.createReply();
            if (temVaga) {
                temVaga = false;
                resposta.setPerformative(ACLMessage.INFORM);
                resposta.setContent("Aula de " + disciplina + " agendada com " + getLocalName() + " por R$" + preco);
            } else {
                // Alguém pegou a vaga entre a proposta e o aceite
                resposta.setPerformative(ACLMessage.FAILURE);
                resposta.setContent("a vaga já foi ocupada");
            }
            System.out.println("[" + getLocalName() + "] " + ACLMessage.getPerformative(resposta.getPerformative())
                    + " para " + aceite.getSender().getLocalName() + ": " + resposta.getContent());
            myAgent.send(resposta);
        }
    }

    /** REJECT_PROPOSAL: "obrigado, escolhi outro monitor". */
    private class ServidorRecusas extends CyclicBehaviour {
        private final MessageTemplate modelo = MessageTemplate.MatchPerformative(ACLMessage.REJECT_PROPOSAL);

        ServidorRecusas() { super(MonitorAula.this); }

        @Override
        public void action() {
            ACLMessage recusa = myAgent.receive(modelo);
            if (recusa == null) { block(); return; }
            System.out.println("[" + getLocalName() + "] Minha proposta foi recusada por " + recusa.getSender().getLocalName());
        }
    }
}
